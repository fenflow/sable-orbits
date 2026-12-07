package space.sableorbit;

import com.mojang.serialization.MapCodec;
import dev.ryanhcode.sable.Sable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class StationTrigger extends BaseEntityBlock {
    static final int MAX_ACTIONS = 24;
    static final int MAX_RADIUS = 32;
    private static final int MAX_VISITORS = 4096;
    private static final MapCodec<StationTrigger> CODEC = simpleCodec(StationTrigger::new);
    private static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final BooleanProperty MIRRORED = BooleanProperty.create("mirrored");
    private static final EnumProperty<Rotation> TURN = RocketPlacement.FOOTPRINT_ROTATION;
    private static final VoxelShape OUTLINE = box(4, 0, 4, 12, 3, 12);

    StationTrigger() {
        this(Properties.of().strength(1.5f).sound(SoundType.METAL).noOcclusion().noCollission().pushReaction(PushReaction.BLOCK));
    }

    private StationTrigger(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false).setValue(MIRRORED, false).setValue(TURN, Rotation.NONE));
    }

    enum Repeat {
        WRECK("Once per wreck"), VISITOR("Once per visitor"), ENTRY("Every entry");

        final String label;

        Repeat(String label) { this.label = label; }

        static Repeat read(String value) {
            for (var repeat : values()) if (repeat.name().equalsIgnoreCase(value)) return repeat;
            return WRECK;
        }
    }

    record Rule(int radius, boolean lineOfSight, Repeat repeat, int cooldown, boolean enabled, List<StationAction> actions) {
        static Rule read(CompoundTag data) {
            var actions = new ArrayList<StationAction>();
            var encoded = data.getList("Actions", Tag.TAG_COMPOUND);
            for (int i = 0; i < Math.min(encoded.size(), MAX_ACTIONS); i++) {
                var action = StationAction.decode(encoded.getCompound(i));
                if (action != null) actions.add(action);
            }
            return new Rule(data.contains("Radius") ? Math.clamp(data.getInt("Radius"), 1, MAX_RADIUS) : 4,
                data.getBoolean("LineOfSight"), Repeat.read(data.getString("Repeat")),
                Math.clamp(data.getInt("Cooldown"), 0, 3600), !data.contains("Enabled") || data.getBoolean("Enabled"),
                List.copyOf(actions));
        }

        CompoundTag write() {
            var data = new CompoundTag();
            data.putInt("Radius", radius);
            data.putBoolean("LineOfSight", lineOfSight);
            data.putString("Repeat", repeat.name().toLowerCase(Locale.ROOT));
            data.putInt("Cooldown", cooldown);
            data.putBoolean("Enabled", enabled);
            var encoded = new ListTag();
            for (var action : actions) encoded.add(action.encode());
            data.put("Actions", encoded);
            return data;
        }
    }

    @Override protected MapCodec<StationTrigger> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Tile(pos, state); }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return OUTLINE; }
    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }
    @Override protected boolean isSignalSource(BlockState state) { return true; }
    @Override protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) { return state.getValue(POWERED) ? 15 : 0; }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, TURN, MIRRORED);
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(TURN, state.getValue(TURN).getRotated(rotation));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) return state;
        var reversed = Rotation.NONE.getRotated(switch (state.getValue(TURN)) {
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
            case CLOCKWISE_180 -> Rotation.CLOCKWISE_180;
            case NONE -> Rotation.NONE;
        });
        if (mirror == Mirror.FRONT_BACK) reversed = reversed.getRotated(Rotation.CLOCKWISE_180);
        return state.setValue(TURN, reversed).cycle(MIRRORED);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel server
            ? createTickerHelper(type, StationBuilder.TRIGGER_TILE.get(), (ignored, pos, current, tile) -> tile.tick(server)) : null;
    }

    static BlockPos transform(BlockState state, BlockPos offset) {
        return StructureTemplate.transform(offset, state.getValue(MIRRORED) ? Mirror.LEFT_RIGHT : Mirror.NONE,
            state.getValue(TURN), BlockPos.ZERO);
    }

    static BlockPos toStoredOffset(BlockState state, BlockPos relative) {
        var north = transform(state, new BlockPos(0, 0, 1));
        var east = transform(state, new BlockPos(1, 0, 0));
        return new BlockPos(relative.getX() * east.getX() + relative.getZ() * east.getZ(), relative.getY(),
            relative.getX() * north.getX() + relative.getZ() * north.getZ());
    }

    static Vec3 worldPoint(Level level, BlockPos pos) {
        return worldPoint(level, pos, Vec3.atCenterOf(pos));
    }

    static Vec3 worldPoint(Level level, BlockPos pos, Vec3 local) {
        var hull = Sable.HELPER.getContaining(level, pos);
        return hull == null ? local : hull.logicalPose().transformPosition(local);
    }

    static void validateTemplate(CompoundTag data, BlockState state, BlockPos offset, Vec3i size, List<String> errors) {
        var rule = Rule.read(data);
        if (rule.actions().isEmpty()) errors.add("Trigger at " + offset.toShortString() + " has no actions");
        for (var action : rule.actions()) {
            var target = offset.offset(transform(state, action.offset()));
            if (target.getX() < 0 || target.getY() < 0 || target.getZ() < 0
                || target.getX() >= size.getX() || target.getY() >= size.getY() || target.getZ() >= size.getZ()) {
                errors.add("Trigger at " + offset.toShortString() + " links outside the selection");
            }
        }
    }

    static BlockPos readOffset(CompoundTag action) {
        var target = action.getCompound("target");
        return new BlockPos(target.getInt("x"), target.getInt("y"), target.getInt("z"));
    }

    static void writeOffset(CompoundTag data, BlockPos offset) {
        var target = new CompoundTag();
        target.putInt("x", offset.getX());
        target.putInt("y", offset.getY());
        target.putInt("z", offset.getZ());
        data.put("target", target);
    }

    static void enable(ServerLevel level, BlockPos pos, boolean enable) {
        if (level.getBlockEntity(pos) instanceof Tile tile) {
            tile.enabled = enable;
            tile.setChanged();
        }
    }

    static final class Tile extends BlockEntity {
        private Rule rule = Rule.read(new CompoundTag());
        private boolean draft = true;
        private boolean enabled = true;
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

        Tile(BlockPos pos, BlockState state) { super(StationBuilder.TRIGGER_TILE.get(), pos, state); }

        Rule rule() { return rule; }
        boolean draft() { return draft; }

        void configure(Rule next, boolean draft) {
            rule = next;
            this.draft = draft;
            enabled = next.enabled();
            fired = false;
            nextEntry = 0;
            visitors.clear();
            present.clear();
            arrivals.clear();
            activator = null;
            step = 0;
            if (level instanceof ServerLevel server) output(server, 0);
            setChanged();
        }

        private void output(ServerLevel level, int duration) {
            occupancyPower = duration < 0;
            boolean powered = duration != 0;
            poweredUntil = occupancyPower || duration == Integer.MAX_VALUE ? Long.MAX_VALUE
                : !powered ? 0 : level.getGameTime() + duration;
            var state = getBlockState();
            if (state.getValue(POWERED) != powered) {
                level.setBlock(worldPosition, state.setValue(POWERED, powered), Block.UPDATE_ALL);
            }
            setChanged();
        }

        private void tick(ServerLevel level) {
            long now = level.getGameTime();
            if (getBlockState().getValue(POWERED) && now >= poweredUntil) output(level, 0);
            boolean scan = now % 4 == Math.floorMod(worldPosition.hashCode(), 4);
            List<ServerPlayer> nearby = null;
            if (occupancyPower && scan) {
                nearby = nearby(level);
                if (nearby.isEmpty()) output(level, 0);
            }
            if (draft || !enabled || rule.actions().isEmpty()) return;
            if (scan && rule.repeat() == Repeat.ENTRY) {
                if (nearby == null) nearby = nearby(level);
                observeEntries(nearby);
            }
            if (activator == null) {
                if (!scan || (rule.repeat() == Repeat.WRECK && fired)) return;
                var player = entrant(nearby == null ? nearby(level) : nearby, now);
                if (player == null) return;
                activator = player.getUUID();
                if (rule.repeat() == Repeat.VISITOR) visitors.add(activator);
                arrivals.remove(activator);
                fired = true;
                nextEntry = now + 20L * rule.cooldown();
                step = 0;
                stepStarted = now;
                setChanged();
            }
            advance(level, now);
        }

        private List<ServerPlayer> nearby(ServerLevel level) {
            if (level.players().isEmpty()) return List.of();
            var center = worldPoint(level, worldPosition);
            return level.getPlayers(player -> player.isAlive() && !player.isSpectator()
                && player.position().distanceToSqr(center) <= (double)rule.radius() * rule.radius()
                && (!rule.lineOfSight() || sees(level, player, center)));
        }

        private void observeEntries(List<ServerPlayer> nearby) {
            if (nearby.isEmpty() && present.isEmpty()) return;
            var current = new HashSet<UUID>();
            for (var player : nearby) {
                var id = player.getUUID();
                current.add(id);
                if (!present.contains(id)) arrivals.add(id);
            }
            if (present.equals(current)) return;
            present.clear();
            present.addAll(current);
            arrivals.retainAll(current);
            setChanged();
        }

        private ServerPlayer entrant(List<ServerPlayer> nearby, long now) {
            if (rule.repeat() == Repeat.VISITOR && visitors.size() >= MAX_VISITORS) return null;
            if (rule.repeat() == Repeat.ENTRY && now < nextEntry) return null;
            for (var player : nearby) {
                var id = player.getUUID();
                if (rule.repeat() == Repeat.WRECK || (rule.repeat() == Repeat.VISITOR && !visitors.contains(id))
                    || (rule.repeat() == Repeat.ENTRY && arrivals.contains(id))) return player;
            }
            return null;
        }

        private boolean sees(ServerLevel level, ServerPlayer player, Vec3 center) {
            var hit = level.clip(new ClipContext(player.getEyePosition(), center, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
            return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(worldPosition);
        }

        private void advance(ServerLevel level, long now) {
            for (int work = 0; work < 8 && step < rule.actions().size(); work++) {
                var action = rule.actions().get(step);
                var player = level.getServer().getPlayerList().getPlayer(activator);
                if (player != null && player.serverLevel() != level) player = null;
                var result = execute(level, now, action, player);
                if (result == StationAction.Result.WAIT) return;
                if (result == StationAction.Result.FAILED) {
                    step = rule.actions().size();
                    break;
                }
                step += 1 + action.skip(level.random);
                stepStarted = now;
                setChanged();
                if (isRemoved()) return;
            }
            if (step >= rule.actions().size()) {
                activator = null;
                step = 0;
                setChanged();
            }
        }

        private StationAction.Result execute(ServerLevel level, long now, StationAction action, ServerPlayer player) {
            var data = action.data().copy();
            if (data.contains("target")) writeOffset(data, transform(getBlockState(), readOffset(data)));
            return new StationAction(action.type(), data).execute(new StationAction.Context(level, worldPosition,
                player, rule.radius(), (int)Math.clamp(now - stepStarted, 0, Integer.MAX_VALUE),
                ticks -> output(level, ticks), (target, value) -> enable(level, target, value),
                StationWorkshop.isPreview(level, worldPosition)));
        }

        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.merge(rule.write());
            if (draft) tag.putBoolean("Draft", true);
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
            tag.put("Runtime", runtime);
        }

        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            rule = Rule.read(tag);
            draft = tag.getBoolean("Draft");
            var runtime = tag.getCompound("Runtime");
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
            var seen = new ListTag();
            for (var player : players) seen.add(StringTag.valueOf(player.toString()));
            runtime.put(key, seen);
        }

        private static void readPlayers(CompoundTag runtime, String key, Set<UUID> players) {
            players.clear();
            var seen = runtime.getList(key, Tag.TAG_STRING);
            for (int i = 0; i < Math.min(seen.size(), MAX_VISITORS); i++) {
                try { players.add(UUID.fromString(seen.getString(i))); }
                catch (IllegalArgumentException ignored) {}
            }
        }
    }
}
