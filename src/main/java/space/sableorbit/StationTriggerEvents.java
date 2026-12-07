package space.sableorbit;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class StationTriggerEvents {
    private static final int MAX_VISITORS = 4096;
    private static final int ACTIONS_PER_TICK = 8;

    private final List<StationTrigger.Rule> rules;
    private final List<Event> events;

    StationTriggerEvents(List<StationTrigger.Rule> rules) {
        this.rules = rules.isEmpty() ? StationTrigger.readRules(new CompoundTag())
            : List.copyOf(rules.subList(0, Math.min(rules.size(), StationTrigger.MAX_RULES)));
        events = this.rules.stream().map(Event::new).toList();
    }

    List<StationTrigger.Rule> rules() { return rules; }

    void setEnabled(boolean enabled) {
        for (var event : events) event.enabled = enabled;
    }

    boolean tick(ServerLevel level, StationTrigger.Tile tile) {
        long now = level.getGameTime();
        var pos = tile.getBlockPos();
        boolean scan = now % 4 == Math.floorMod(pos.hashCode(), 4);
        var nearby = scan ? nearby(level, pos) : List.<Nearby>of();
        for (var event : events) {
            event.tick(level, tile, now, scan, nearby);
            if (tile.isRemoved()) return false;
        }
        return powered(now);
    }

    private boolean powered(long now) {
        for (var event : events) if (event.poweredUntil > now) return true;
        return false;
    }

    private record Nearby(ServerPlayer player, double distanceSquared, boolean visible) {}

    private List<Nearby> nearby(ServerLevel level, BlockPos pos) {
        if (level.players().isEmpty()) return List.of();
        int farthest = 0;
        int farthestVisible = 0;
        for (var event : events) {
            if (!event.watchesPlayers()) continue;
            int radius = event.rule.radius();
            farthest = Math.max(farthest, radius);
            if (event.rule.lineOfSight()) farthestVisible = Math.max(farthestVisible, radius);
        }
        if (farthest == 0) return List.of();
        var center = StationTrigger.worldPoint(level, pos);
        var result = new ArrayList<Nearby>();
        for (var player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) continue;
            double distance = player.position().distanceToSqr(center);
            if (distance > farthest * farthest) continue;
            result.add(new Nearby(player, distance, farthestVisible > 0 && distance <= farthestVisible * farthestVisible
                && sees(level, pos, player, center)));
        }
        return result;
    }

    static boolean sees(ServerLevel level, BlockPos pos, ServerPlayer player, Vec3 center) {
        var hit = level.clip(new ClipContext(player.getEyePosition(), center, ClipContext.Block.VISUAL,
            ClipContext.Fluid.NONE, new StationSight(player)));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(pos);
    }

    CompoundTag save() {
        var runtime = new CompoundTag();
        var encoded = new ListTag();
        for (var event : events) encoded.add(event.save());
        runtime.put("Rules", encoded);
        return runtime;
    }

    void load(CompoundTag runtime) {
        var encoded = runtime.getList("Rules", Tag.TAG_COMPOUND);
        if (encoded.isEmpty()) {
            events.getFirst().load(runtime);
            return;
        }
        for (int index = 0; index < Math.min(encoded.size(), events.size()); index++) {
            events.get(index).load(encoded.getCompound(index));
        }
    }

    private final class Event {
        private final StationTrigger.Rule rule;
        private boolean enabled;
        private boolean fired;
        private final Set<UUID> visitors = new HashSet<>();
        private final Set<UUID> present = new HashSet<>();
        private final Set<UUID> arrivals = new HashSet<>();
        private long nextEntry;
        private long poweredUntil;
        private boolean occupancyPower;
        private UUID activator;
        private int step;
        private long stepStarted;

        Event(StationTrigger.Rule rule) {
            this.rule = rule;
            enabled = rule.enabled();
        }

        private boolean watchesPlayers() {
            if (occupancyPower) return true;
            if (!enabled || rule.actions().isEmpty()) return false;
            return rule.repeat() == StationTrigger.Repeat.ENTRY
                || activator == null && (rule.repeat() == StationTrigger.Repeat.VISITOR ? visitors.size() < MAX_VISITORS : !fired);
        }

        private void tick(ServerLevel level, StationTrigger.Tile tile, long now, boolean scan, List<Nearby> contacts) {
            List<Nearby> nearby = List.of();
            if (scan && watchesPlayers()) {
                nearby = contacts.stream().filter(this::inRadius).toList();
                if (occupancyPower && nearby.isEmpty()) output(level, tile, now, 0);
                if (enabled && rule.repeat() == StationTrigger.Repeat.ENTRY && !rule.actions().isEmpty()) {
                    observeEntries(tile, nearby);
                }
            }
            if (!enabled || rule.actions().isEmpty()) return;
            if (activator == null) {
                if (!scan || (rule.repeat() == StationTrigger.Repeat.WRECK && fired)) return;
                var player = entrant(nearby, now);
                if (player == null) return;
                activator = player.getUUID();
                if (rule.repeat() == StationTrigger.Repeat.VISITOR) visitors.add(activator);
                arrivals.remove(activator);
                fired = true;
                nextEntry = now + 20L * rule.cooldown();
                step = 0;
                stepStarted = now;
                tile.setChanged();
            }
            advance(level, tile, now);
        }

        private boolean inRadius(Nearby contact) {
            return contact.distanceSquared() <= rule.radius() * rule.radius() && (!rule.lineOfSight() || contact.visible());
        }

        private void observeEntries(StationTrigger.Tile tile, List<Nearby> nearby) {
            if (nearby.isEmpty() && present.isEmpty()) return;
            var current = new HashSet<UUID>();
            for (var contact : nearby) {
                var id = contact.player().getUUID();
                current.add(id);
                if (!present.contains(id)) arrivals.add(id);
            }
            if (present.equals(current)) return;
            present.clear();
            present.addAll(current);
            arrivals.retainAll(current);
            tile.setChanged();
        }

        private ServerPlayer entrant(List<Nearby> nearby, long now) {
            if (rule.repeat() == StationTrigger.Repeat.VISITOR && visitors.size() >= MAX_VISITORS) return null;
            if (rule.repeat() == StationTrigger.Repeat.ENTRY && now < nextEntry) return null;
            for (var contact : nearby) {
                var player = contact.player();
                var id = player.getUUID();
                if (rule.repeat() == StationTrigger.Repeat.WRECK || (rule.repeat() == StationTrigger.Repeat.VISITOR && !visitors.contains(id))
                    || (rule.repeat() == StationTrigger.Repeat.ENTRY && arrivals.contains(id))) return player;
            }
            return null;
        }

        private void advance(ServerLevel level, StationTrigger.Tile tile, long now) {
            for (int work = 0; work < ACTIONS_PER_TICK && step < rule.actions().size(); work++) {
                var action = rule.actions().get(step);
                var player = level.getServer().getPlayerList().getPlayer(activator);
                if (player != null && player.serverLevel() != level) player = null;
                var result = execute(level, tile, now, action, player);
                if (result == StationAction.Result.WAIT) return;
                if (result == StationAction.Result.FAILED) {
                    step = rule.actions().size();
                    break;
                }
                step += 1 + action.skip(level.random);
                stepStarted = now;
                tile.setChanged();
                if (tile.isRemoved()) return;
            }
            if (step >= rule.actions().size()) {
                activator = null;
                step = 0;
                tile.setChanged();
            }
        }

        private StationAction.Result execute(ServerLevel level, StationTrigger.Tile tile, long now,
                                            StationAction action, ServerPlayer player) {
            if (action.data().contains("target", Tag.TAG_COMPOUND)) {
                var data = action.data().copy();
                StationTrigger.writeOffset(data, StationTrigger.transform(tile.getBlockState(), action.offset()));
                action = new StationAction(action.type(), data);
            }
            var pos = tile.getBlockPos();
            return action.execute(new StationAction.Context(level, pos, player, rule.radius(),
                (int)Math.clamp(now - stepStarted, 0, Integer.MAX_VALUE), ticks -> output(level, tile, now, ticks),
                (target, value) -> StationTrigger.enable(level, target, value), StationWorkshop.isPreview(level)));
        }

        private void output(ServerLevel level, StationTrigger.Tile tile, long now, int duration) {
            occupancyPower = duration < 0;
            poweredUntil = occupancyPower || duration == Integer.MAX_VALUE ? Long.MAX_VALUE
                : duration == 0 ? 0 : now + duration;
            tile.setChanged();
            tile.setPower(level, powered(now));
        }

        private CompoundTag save() {
            var runtime = new CompoundTag();
            runtime.putBoolean("Enabled", enabled);
            runtime.putBoolean("Fired", fired);
            runtime.putLong("NextEntry", nextEntry);
            runtime.putLong("PoweredUntil", poweredUntil);
            runtime.putBoolean("OccupancyPower", occupancyPower);
            if (activator != null) {
                runtime.putUUID("Activator", activator);
                runtime.putInt("Step", step);
                runtime.putLong("StepStarted", stepStarted);
            }
            writePlayers(runtime, "Visitors", visitors);
            writePlayers(runtime, "Present", present);
            writePlayers(runtime, "Arrivals", arrivals);
            return runtime;
        }

        private void load(CompoundTag runtime) {
            enabled = runtime.contains("Enabled") ? runtime.getBoolean("Enabled") : rule.enabled();
            fired = runtime.getBoolean("Fired");
            nextEntry = runtime.getLong("NextEntry");
            poweredUntil = runtime.getLong("PoweredUntil");
            occupancyPower = runtime.getBoolean("OccupancyPower");
            activator = runtime.hasUUID("Activator") ? runtime.getUUID("Activator") : null;
            step = Math.clamp(runtime.getInt("Step"), 0, rule.actions().size());
            stepStarted = runtime.getLong("StepStarted");
            readPlayers(runtime, "Visitors", visitors);
            readPlayers(runtime, "Present", present);
            readPlayers(runtime, "Arrivals", arrivals);
        }

        private static void writePlayers(CompoundTag runtime, String key, Set<UUID> players) {
            if (players.isEmpty()) return;
            var encoded = new ListTag();
            for (var player : players) encoded.add(StringTag.valueOf(player.toString()));
            runtime.put(key, encoded);
        }

        private static void readPlayers(CompoundTag runtime, String key, Set<UUID> players) {
            players.clear();
            var encoded = runtime.getList(key, Tag.TAG_STRING);
            for (int index = 0; index < Math.min(encoded.size(), MAX_VISITORS); index++) {
                try { players.add(UUID.fromString(encoded.getString(index))); }
                catch (IllegalArgumentException ignored) {}
            }
        }
    }
}
