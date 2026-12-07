package space.sableorbit;

import dev.golem.core.world.Protection;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

public final class SteelTethers {
    static final double MAX_LENGTH = 1024;
    private static final double STANDALONE_RANGE = 40;
    private static final int MAX_LINKS = 4096;
    private static final String SAVED = "sableorbits_steel_tethers";
    private static final String FIRST = "SteelTetherStart";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("sableorbits");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("sableorbits");
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "sableorbits");
    static final Supplier<SteelTetherAnchor> ANCHOR = BLOCKS.register("steel_tether_anchor", SteelTetherAnchor::new);
    static final Supplier<BlockEntityType<BlockEntity>> ANCHOR_TYPE = TYPES.register("steel_tether_anchor",
        () -> BlockEntityType.Builder.of(SteelTethers::newAnchor, ANCHOR.get()).build(null));
    private static final Supplier<BlockItem> ANCHOR_ITEM = ITEMS.registerSimpleBlockItem("steel_tether_anchor", ANCHOR);
    private static final Supplier<Item> TETHER = ITEMS.register("steel_tether", TetherItem::new);
    private static final SavedData.Factory<Storage> STORAGE = new SavedData.Factory<>(Storage::new, Storage::load);

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        bus.addListener(TetherSync::register);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(TETHER.get());
                event.accept(ANCHOR_ITEM.get());
            }
        });
        NeoForge.EVENT_BUS.addListener(SteelTethers::tick);
        NeoForge.EVENT_BUS.addListener(SteelTethers::shear);
    }

    static boolean simulatedLoaded() { return ModList.get().isLoaded("simulated"); }

    public static boolean isSteelTether(ItemStack stack) { return stack.is(TETHER.get()); }

    public static double placementRange() {
        return simulatedLoaded() ? SimulatedTetherAnchor.maxRopeRange() : STANDALONE_RANGE;
    }

    public static @Nullable BlockPos pendingStart(Level level, ItemStack stack) {
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(FIRST);
        if (!level.dimension().location().toString().equals(data.getString("Dimension"))) return null;
        var start = Endpoint.read(data);
        if (level instanceof ServerLevel server && (!start.ready(server) || !start.equals(Endpoint.at(server, start.pos)))) return null;
        return start.pos;
    }

    private static void rememberStart(Level level, ItemStack stack, @Nullable BlockPos pos) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> {
            if (pos == null) data.remove(FIRST);
            else {
                var saved = Endpoint.at(level, pos).write();
                saved.putString("Dimension", level.dimension().location().toString());
                data.put(FIRST, saved);
            }
        });
    }

    static BlockEntity newAnchor(BlockPos pos, BlockState state) {
        return simulatedLoaded() ? SimulatedTetherAnchor.create(pos, state) : new SteelTetherAnchor.Tile(pos, state);
    }

    private static Storage storage(ServerLevel level) { return level.getDataStorage().computeIfAbsent(STORAGE, SAVED); }

    public static boolean occupied(ServerLevel level, BlockPos pos) { return storage(level).byBlock.containsKey(pos); }

    public static boolean isSteelAnchor(ServerLevel level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockState(pos).getBlock() instanceof SteelTetherAnchor;
    }

    public static boolean mayChangeAnchor(ServerLevel level, Player player, BlockPos pos) {
        if (player.isSpectator() || !player.mayBuild() || !level.hasChunkAt(pos)) return false;
        var world = BlockPos.containing(Sable.HELPER.projectOutOfSubLevel(level, pos.getCenter()));
        return level.getWorldBorder().isWithinBounds(world) && level.mayInteract(player, world)
            && Protection.mayAlter(level, world, Protection.Source.of(player), Protection.Cause.PLACEMENT);
    }

    static boolean active(ServerLevel level, BlockPos pos) {
        var tether = storage(level).byBlock.get(pos);
        return tether != null && tether.rope != null && tether.rope.isActive();
    }

    static List<Vec3> points(ServerLevel level, BlockPos pos) {
        var tether = storage(level).byBlock.get(pos);
        return tether == null || tether.rope == null ? List.of() : tether.rope.getPoints().stream()
            .map(point -> new Vec3(point.x, point.y, point.z)).toList();
    }

    private static BlockEntity tile(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) return null;
        return level.getBlockEntity(pos);
    }

    private static Vec3 point(BlockEntity tile) {
        if (tile == null || tile.isRemoved()) return null;
        if (tile.getBlockState().getBlock() instanceof SteelTetherAnchor) {
            return SteelTetherAnchor.point(tile.getBlockPos(), tile.getBlockState());
        }
        return simulatedLoaded() ? SimulatedTetherAnchor.point(tile) : null;
    }

    private static Vec3 visualPoint(BlockEntity tile) {
        return tile.getBlockState().getBlock() instanceof SteelTetherAnchor
            ? SteelTetherAnchor.visualPoint(tile.getBlockPos(), tile.getBlockState())
            : SimulatedTetherAnchor.visualPoint(tile);
    }

    private static boolean usable(BlockEntity tile) {
        return point(tile) != null && (!simulatedLoaded() || !SimulatedTetherAnchor.occupied(tile));
    }

    record Link(BlockPos end, double length) {}

    static Link capture(BlockEntity start) {
        if (!(start.getLevel() instanceof ServerLevel level)) return null;
        var tether = storage(level).byBlock.get(start.getBlockPos());
        return tether == null || !tether.start.pos.equals(start.getBlockPos()) ? null
            : new Link(tether.end.pos, tether.length);
    }

    static BlockPos otherEndpoint(BlockEntity endpoint) {
        if (!(endpoint.getLevel() instanceof ServerLevel level)) return null;
        var tether = storage(level).byBlock.get(endpoint.getBlockPos());
        if (tether == null) return null;
        return tether.start.pos.equals(endpoint.getBlockPos()) ? tether.end.pos : tether.start.pos;
    }

    static void moveAnchor(ServerLevel level, BlockPos previous, BlockPos next) {
        var stored = storage(level);
        var tether = stored.byBlock.get(previous);
        if (tether == null || stored.byBlock.containsKey(next)) return;
        var rebased = Endpoint.at(level, next);
        var first = tether.start.pos.equals(previous) ? rebased : tether.start;
        var last = tether.end.pos.equals(previous) ? rebased : tether.end;
        stored.remove(level, tether);
        // Restore after the block move completes, when both new plot poses and chunks are ready.
        stored.add(new Tether(tether.id, first, last, tether.length, tether.recoverable));
    }

    public static void moveSimulatedAnchor(ServerLevel source, ServerLevel destination, BlockState state,
                                           BlockPos previous, BlockPos next) {
        if (source == destination && !previous.equals(next) && simulatedLoaded()
                && SimulatedTetherAnchor.isRopeHolder(state)) moveAnchor(source, previous, next);
    }

    static boolean restore(ServerLevel level, BlockPos start, BlockPos end, double length) {
        return place(level, start, end, length, false) != null;
    }

    static boolean connect(ServerLevel level, BlockPos start, BlockPos end, boolean recoverable, double range) {
        var first = tile(level, start);
        var second = tile(level, end);
        if (!usable(first) || !usable(second)) return false;
        double distance = world(first, Endpoint.at(level, start).plot(level))
            .distanceTo(world(second, Endpoint.at(level, end).plot(level)));
        return distance < range && place(level, start, end, distance, recoverable) != null;
    }

    private static Tether place(ServerLevel level, BlockPos start, BlockPos end, double length, boolean recoverable) {
        if (start.equals(end) || !validLength(length)) return null;
        var stored = storage(level);
        if (stored.tethers.size() >= MAX_LINKS || stored.byBlock.containsKey(start) || stored.byBlock.containsKey(end)) return null;
        var firstTile = tile(level, start);
        var secondTile = tile(level, end);
        if (!usable(firstTile) || !usable(secondTile)) return null;
        var first = Endpoint.at(level, start);
        var second = Endpoint.at(level, end);
        if (simulatedLoaded() && SimulatedTetherAnchor.isWinch(secondTile)) {
            if (SimulatedTetherAnchor.isWinch(firstTile)) return null;
            var swapEndpoint = first;
            first = second;
            second = swapEndpoint;
            var swapTile = firstTile;
            firstTile = secondTile;
            secondTile = swapTile;
        }
        Vec3 a = world(firstTile, first.plot(level));
        Vec3 b = world(secondTile, second.plot(level));
        double distance = a.distanceTo(b);
        if (!Double.isFinite(distance)) return null;
        var tether = new Tether(UUID.randomUUID(), first, second, length, recoverable);
        if (!tether.start(level, firstTile, secondTile)) return null;
        stored.add(tether);
        stored.setDirty();
        return tether;
    }

    private static boolean validLength(double length) {
        return Double.isFinite(length) && length > 1e-6 && length <= MAX_LENGTH;
    }

    static void cut(ServerLevel level, BlockPos endpoint, boolean drop) {
        var stored = storage(level);
        var tether = stored.byBlock.get(endpoint);
        if (tether == null) return;
        stored.remove(level, tether);
        if (drop && tether.recoverable) {
            Vec3 at = Sable.HELPER.projectOutOfSubLevel(level, endpoint.getCenter());
            Block.popResource(level, BlockPos.containing(at), TETHER.get().getDefaultInstance());
        }
    }

    public static boolean cutFromPlayer(ServerPlayer player, UUID id, boolean cutting) {
        var level = player.serverLevel();
        var stored = storage(level);
        var tether = stored.tethers.get(id);
        if (tether == null) return false;
        if (!cutting || !mayChangeAnchor(level, player, tether.start.pos)
                || !mayChangeAnchor(level, player, tether.end.pos)) return true;
        var nearest = reachablePoint(player, tether);
        if (nearest == null) return true;
        stored.remove(level, tether);
        if (tether.recoverable && !player.hasInfiniteMaterials()) {
            Block.popResource(level, BlockPos.containing(nearest), TETHER.get().getDefaultInstance());
        }
        return true;
    }

    public static boolean allowsSimulatedRide(ServerPlayer player, UUID id, boolean rideable) {
        var tether = storage(player.serverLevel()).tethers.get(id);
        return tether == null || rideable && !player.isSpectator() && !player.isPassenger() && reachablePoint(player, tether) != null;
    }

    public static boolean allowsSimulatedCut(ServerPlayer player, UUID id) {
        return !simulatedLoaded() || SimulatedTetherAnchor.mayCutOrdinaryRope(player, id);
    }

    private static Vec3 reachablePoint(ServerPlayer player, Tether tether) {
        if (tether.rope == null || !tether.rope.isActive() || !player.isAlive()) return null;
        var level = player.serverLevel();
        var eye = Sable.HELPER.projectOutOfSubLevel(level, player.getEyePosition());
        double reach = player.blockInteractionRange() + 1;
        Vec3 nearest = null;
        double nearestDistance = reach * reach;
        var points = tether.rope.getPoints();
        for (int i = 1; i < points.size(); i++) {
            var from = points.get(i - 1);
            var to = points.get(i);
            var a = new Vec3(from.x, from.y, from.z);
            var line = new Vec3(to.x, to.y, to.z).subtract(a);
            double lengthSquared = line.lengthSqr();
            if (lengthSquared < 1e-10) continue;
            var point = a.add(line.scale(Math.clamp(eye.subtract(a).dot(line) / lengthSquared, 0, 1)));
            double distance = eye.distanceToSqr(point);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = point;
            }
        }
        if (nearest == null) return null;
        var hit = level.clip(new ClipContext(eye, nearest, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.MISS
                && eye.distanceToSqr(Sable.HELPER.projectOutOfSubLevel(level, hit.getLocation())) + .02 < nearestDistance) return null;
        return nearest;
    }

    public static void removeFromPlot(ServerSubLevel plot) {
        var level = plot.getLevel();
        var stored = storage(level);
        var members = stored.byPlot.get(plot.getUniqueId());
        if (members != null) for (var tether : List.copyOf(members)) stored.remove(level, tether);
    }

    static List<SubLevel> dependencies(ServerSubLevel plot) {
        var result = new ArrayList<SubLevel>();
        var links = storage(plot.getLevel()).byPlot.get(plot.getUniqueId());
        if (links == null) return List.of();
        for (var tether : links) {
            var peer = plot.getUniqueId().equals(tether.start.hull) ? tether.end : tether.start;
            var other = peer.plot(plot.getLevel());
            if (other != null && other != plot) result.add(other);
        }
        return result;
    }

    static Transfer linksForTransfer(ServerLevel level, Set<UUID> plots) {
        var stored = storage(level);
        var touched = new LinkedHashSet<Tether>();
        for (var plot : plots) {
            var entries = stored.byPlot.get(plot);
            if (entries != null) touched.addAll(entries);
        }
        var internal = touched.stream().filter(tether -> tether.start.hull != null && tether.end.hull != null
            && plots.contains(tether.start.hull) && plots.contains(tether.end.hull)).toList();
        return new Transfer(internal);
    }

    static final class Transfer {
        private final List<Tether> internal;
        private final List<Tether> staged = new ArrayList<>();

        private Transfer(List<Tether> internal) {
            this.internal = internal;
        }

        void stage(ServerLevel destination) {
            for (var tether : internal) {
                var moved = place(destination, tether.start.pos, tether.end.pos, tether.length, tether.recoverable);
                if (moved == null) throw new IllegalStateException("Unable to restore a steel tether after station transfer");
                staged.add(moved);
            }
        }

        void rollback(ServerLevel destination) {
            if (staged.isEmpty()) return;
            var stored = storage(destination);
            for (var tether : staged) stored.remove(destination, tether);
        }
    }

    private static Vec3 world(BlockEntity tile, ServerSubLevel hull) {
        Vec3 local = point(tile);
        return hull == null ? local : hull.logicalPose().transformPosition(local);
    }

    private static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var stored = storage(level);
        if (stored.tethers.isEmpty()) {
            TetherSync.broadcast(level, List.of());
            return;
        }
        boolean collect = !level.players().isEmpty() && level.getGameTime() % TetherSync.INTERVAL == 0;
        var physics = SubLevelPhysicsSystem.get(level);
        boolean canWinch = simulatedLoaded() && physics != null && !physics.getPaused() && !OrbitSpaces.unoccupied(level);
        var updates = new ArrayList<TetherSync.Strand>();
        var expired = new ArrayList<Tether>();
        for (var tether : stored.tethers.values()) {
            if (!tether.start.ready(level) || !tether.end.ready(level)) {
                tether.stop(level);
                continue;
            }
            var first = tile(level, tether.start.pos);
            var second = tile(level, tether.end.pos);
            if (point(first) == null || point(second) == null) {
                expired.add(tether);
                continue;
            }
            if (tether.rope != null && !tether.rope.isActive()) tether.stop(level);
            if (tether.rope == null) tether.start(level, first, second);
            if (tether.rope == null || !tether.rope.isActive()) continue;
            // Sable stores solver positions separately from the Java collection exposed by getPoints().
            tether.rope.samplePose(physics);
            double winchMovement = canWinch ? SimulatedTetherAnchor.winchSpeed(first) : 0;
            if (winchMovement != 0) {
                double length = tether.rope.wind(winchMovement, placementRange(), SimulatedTetherAnchor.maxRopeStretch());
                if (validLength(length) && length != tether.length) {
                    tether.length = length;
                    stored.setDirty();
                }
            }
            if (collect) {
                var points = tether.rope.getPoints().stream().map(point -> new Vec3(point.x, point.y, point.z)).toList();
                updates.add(new TetherSync.Strand(tether.id, points,
                    new TetherSync.Anchor(tether.start.hull, visualPoint(first)),
                    new TetherSync.Anchor(tether.end.hull, visualPoint(second))));
            }
        }
        for (var tether : expired) cut(level, tether.start.pos, true);
        if (collect) TetherSync.broadcast(level, updates);
    }

    private static void shear(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !event.getItemStack().is(Items.SHEARS)
                || !event.getEntity().mayUseItemAt(event.getPos(), event.getFace(), event.getItemStack())) return;
        var tether = storage(level).byBlock.get(event.getPos());
        if (tether != null) {
            if (mayChangeAnchor(level, event.getEntity(), tether.start.pos) && mayChangeAnchor(level, event.getEntity(), tether.end.pos)) {
                cut(level, event.getPos(), !event.getEntity().hasInfiniteMaterials());
                event.getItemStack().hurtAndBreak(1, event.getEntity(), LivingEntity.getSlotForHand(event.getHand()));
            }
        } else if (!simulatedLoaded() || !(event.getEntity() instanceof ServerPlayer player)
                || !SimulatedTetherAnchor.cutOrdinaryRope(tile(level, event.getPos()), player)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static final class TetherItem extends Item {
        private TetherItem() { super(new Properties()); }

        @Override public InteractionResult useOn(UseOnContext context) {
            var level = context.getLevel();
            var player = context.getPlayer();
            var stack = context.getItemInHand();
            var pos = context.getClickedPos();
            if (player == null) return InteractionResult.PASS;
            if (player.isShiftKeyDown()) {
                rememberStart(level, stack, null);
                return InteractionResult.SUCCESS;
            }
            if (!usable(level.getBlockEntity(pos))) return InteractionResult.PASS;
            if (level instanceof ServerLevel server && (!player.mayUseItemAt(pos, context.getClickedFace(), stack)
                    || !mayChangeAnchor(server, player, pos) || occupied(server, pos))) {
                return InteractionResult.FAIL;
            }
            var start = pendingStart(level, stack);
            if (start == null) {
                rememberStart(level, stack, pos);
                return InteractionResult.SUCCESS;
            }
            rememberStart(level, stack, null);
            if (level instanceof ServerLevel server && mayChangeAnchor(server, player, start)
                    && connect(server, start, pos, !player.hasInfiniteMaterials(), placementRange())) {
                playAttachSound(server, start);
                playAttachSound(server, pos);
                stack.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }
    }

    private static void playAttachSound(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, .5f, 1);
    }

    private record Endpoint(BlockPos pos, UUID hull) {
        static Endpoint at(Level level, BlockPos pos) {
            var plot = Sable.HELPER.getContaining(level, pos);
            return new Endpoint(pos.immutable(), plot == null ? null : plot.getUniqueId());
        }

        ServerSubLevel plot(ServerLevel level) {
            var container = SubLevelContainer.getContainer(level);
            return hull != null && container != null && container.getSubLevel(hull) instanceof ServerSubLevel sub && !sub.isRemoved()
                ? sub : null;
        }

        boolean ready(ServerLevel level) {
            if (hull == null) return level.hasChunkAt(pos) && Sable.HELPER.getContaining(level, pos) == null;
            var sub = plot(level);
            return sub != null && sub.getPlot().getChunk(sub.getPlot().toLocal(new ChunkPos(pos))) != null;
        }

        CompoundTag write() {
            var tag = new CompoundTag();
            tag.putLong("Position", pos.asLong());
            if (hull != null) tag.putUUID("Hull", hull);
            return tag;
        }

        static Endpoint read(CompoundTag tag) {
            return new Endpoint(BlockPos.of(tag.getLong("Position")), tag.hasUUID("Hull") ? tag.getUUID("Hull") : null);
        }
    }

    private static final class Tether {
        private final UUID id;
        private final Endpoint start;
        private final Endpoint end;
        private double length;
        private final boolean recoverable;
        private SteelRopeStrand rope;

        private Tether(UUID id, Endpoint start, Endpoint end, double length, boolean recoverable) {
            this.id = id;
            this.start = start;
            this.end = end;
            this.length = length;
            this.recoverable = recoverable;
        }

        boolean start(ServerLevel level, BlockEntity first, BlockEntity second) {
            var system = SubLevelPhysicsSystem.get(level);
            if (system == null) return false;
            var hullA = start.plot(level);
            var hullB = end.plot(level);
            var firstAnchor = new SteelRopeStrand.End(hullA, point(first), first.getBlockPos().getCenter());
            var secondAnchor = new SteelRopeStrand.End(hullB, point(second), second.getBlockPos().getCenter());
            double distance = firstAnchor.world().distanceTo(secondAnchor.world());
            if (!Double.isFinite(distance)) return false;
            rope = new SteelRopeStrand(firstAnchor, secondAnchor, length);
            system.addObject(rope);
            return true;
        }

        void stop(ServerLevel level) {
            if (rope == null) return;
            var system = SubLevelPhysicsSystem.get(level);
            if (system != null) system.removeObject(rope);
            rope = null;
        }

        CompoundTag write() {
            var tag = new CompoundTag();
            tag.putUUID("id", id);
            tag.put("start", start.write());
            tag.put("end", end.write());
            tag.putDouble("length", length);
            tag.putBoolean("recoverable", recoverable);
            return tag;
        }
    }

    private static final class Storage extends SavedData {
        private final Map<UUID, Tether> tethers = new LinkedHashMap<>();
        private final Map<BlockPos, Tether> byBlock = new HashMap<>();
        private final Map<UUID, Set<Tether>> byPlot = new HashMap<>();

        void add(Tether tether) {
            tethers.put(tether.id, tether);
            for (var endpoint : List.of(tether.start, tether.end)) {
                byBlock.put(endpoint.pos, tether);
                if (endpoint.hull != null) byPlot.computeIfAbsent(endpoint.hull, key -> new LinkedHashSet<>()).add(tether);
            }
        }

        void remove(ServerLevel level, Tether tether) {
            if (!tethers.remove(tether.id, tether)) return;
            tether.stop(level);
            for (var endpoint : List.of(tether.start, tether.end)) {
                byBlock.remove(endpoint.pos, tether);
                if (endpoint.hull == null) continue;
                var peers = byPlot.get(endpoint.hull);
                if (peers != null && peers.remove(tether) && peers.isEmpty()) byPlot.remove(endpoint.hull);
            }
            setDirty();
        }

        static Storage load(CompoundTag root, HolderLookup.Provider registries) {
            var stored = new Storage();
            for (var entry : root.getList("Tethers", Tag.TAG_COMPOUND)) {
                if (stored.tethers.size() == MAX_LINKS) break;
                var tag = (CompoundTag) entry;
                if (!tag.hasUUID("id")) continue;
                double length = tag.getDouble("length");
                if (!validLength(length)) continue;
                var start = Endpoint.read(tag.getCompound("start"));
                var end = Endpoint.read(tag.getCompound("end"));
                UUID id = tag.getUUID("id");
                if (start.pos.equals(end.pos) || stored.tethers.containsKey(id)
                        || stored.byBlock.containsKey(start.pos) || stored.byBlock.containsKey(end.pos)) continue;
                stored.add(new Tether(id, start, end, length, tag.getBoolean("recoverable")));
            }
            return stored;
        }

        @Override public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
            var entries = new ListTag();
            for (var tether : tethers.values()) entries.add(tether.write());
            root.put("Tethers", entries);
            return root;
        }
    }
}
