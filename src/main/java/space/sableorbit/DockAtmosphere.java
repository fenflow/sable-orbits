package space.sableorbit;

import com.google.common.collect.Iterators;
import com.hbm.inventory.fluid.Fluids;
import com.ntmspace.atmosphere.AtmosphereBlob;
import com.ntmspace.atmosphere.AtmosphereHandler;
import com.ntmspace.tileentity.TileEntityAirPump;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.AbstractCollection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** Keep dock air out of the native dimension-wide topology list. */
@EventBusSubscriber(modid = "sableorbits")
public final class DockAtmosphere {
    private static final Map<ServerLevel, DockAtmosphere> LEVELS = new IdentityHashMap<>();
    private static final Direction[] SIDES = Direction.values();
    private static final int CELLS_PER_TICK = 2048;
    private static final int CELLS_PER_SLICE = 128;
    // NTM Space uses a 256-block pump radius. The margin includes the full door mouth.
    private static final int PUMP_SEARCH = 260;
    private static final int PUMP_BUCKET_SHIFT = 8;

    private final ServerLevel level;
    private final Map<TileEntityAirPump, Pump> pumps = new IdentityHashMap<>();
    private final Long2ObjectOpenHashMap<List<Pump>> pumpBuckets = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<LinkedHashSet<Fill>> watchedChunks = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<AtmosphereBlob> apertures = new Long2ObjectOpenHashMap<>();
    private final LinkedHashSet<AtmosphereBlob> active = new LinkedHashSet<>();
    private final ArrayDeque<Fill> pending = new ArrayDeque<>();
    private final ArrayDeque<PressureLoss> losses = new ArrayDeque<>();
    private long pumpOrder, tick = Long.MIN_VALUE;
    private int remaining;
    private boolean applyingEffects;

    private record Pump(TileEntityAirPump tile, AtmosphereBlob blob, long order) {}

    private DockAtmosphere(ServerLevel level) { this.level = level; }

    static DockAtmosphere of(ServerLevel level) { return LEVELS.computeIfAbsent(level, DockAtmosphere::new); }

    public static void pumpRegistered(ServerLevel level, TileEntityAirPump tile, AtmosphereBlob blob) {
        var index = of(level);
        if (index.pumps.containsKey(tile)) return;
        var entry = new Pump(tile, blob, index.pumpOrder++);
        index.pumps.put(tile, entry);
        index.pumpBuckets.computeIfAbsent(pumpBucket(blob.getRootPosition()), unused -> new ArrayList<>()).add(entry);
    }

    public static void pumpRemoved(ServerLevel level, TileEntityAirPump tile) {
        var index = LEVELS.get(level);
        if (index == null) return;
        var entry = index.pumps.remove(tile);
        if (entry == null) return;
        long key = pumpBucket(entry.blob.getRootPosition());
        var bucket = index.pumpBuckets.get(key);
        bucket.remove(entry);
        if (bucket.isEmpty()) index.pumpBuckets.remove(key);
    }

    private static long pumpBucket(BlockPos pos) {
        return SectionPos.asLong(pos.getX() >> PUMP_BUCKET_SHIFT, pos.getY() >> PUMP_BUCKET_SHIFT,
            pos.getZ() >> PUMP_BUCKET_SHIFT);
    }

    AtmosphereBlob source(List<BlockPos> mouth, DockAir.SharedVent own) {
        var anchor = mouth.getFirst();
        Pump first = null;
        for (int x = (anchor.getX() - PUMP_SEARCH) >> PUMP_BUCKET_SHIFT; x <= (anchor.getX() + PUMP_SEARCH) >> PUMP_BUCKET_SHIFT; x++) {
            for (int y = (anchor.getY() - PUMP_SEARCH) >> PUMP_BUCKET_SHIFT; y <= (anchor.getY() + PUMP_SEARCH) >> PUMP_BUCKET_SHIFT; y++) {
                for (int z = (anchor.getZ() - PUMP_SEARCH) >> PUMP_BUCKET_SHIFT; z <= (anchor.getZ() + PUMP_SEARCH) >> PUMP_BUCKET_SHIFT; z++) {
                    var bucket = pumpBuckets.get(SectionPos.asLong(x, y, z));
                    if (bucket == null) continue;
                    for (var entry : bucket) {
                        if ((first != null && first.order < entry.order) || entry.tile.isRemoved()
                                || entry.tile.getLevel() != level || entry.tile.getFluidType() != Fluids.OXYGEN) continue;
                        int radius = entry.tile.getMaxBlobRadius() + 4;
                        if (anchor.distSqr(entry.blob.getRootPosition()) > radius * radius || entry.blob.getBlobSize() == 0) continue;
                        for (var cell : mouth) if (entry.blob.contains(cell)) {
                            first = entry;
                            break;
                        }
                    }
                }
            }
        }
        if (first != null) return first.blob;
        for (var cell : mouth) {
            var local = watchedChunks.get(chunk(cell));
            if (local == null) continue;
            for (var fill : local) if (fill.vent != own && fill.vent.published && fill.vent.hasPump() && fill.contains(cell)) return fill.vent.blob;
        }
        return null;
    }

    public static Collection<AtmosphereBlob> includeRooms(Level level, Collection<AtmosphereBlob> nativeRooms) {
        var index = LEVELS.get(level);
        if (index == null || index.active.isEmpty()) return nativeRooms;
        return new AbstractCollection<>() {
            @Override public Iterator<AtmosphereBlob> iterator() {
                return Iterators.unmodifiableIterator(Iterators.concat(nativeRooms.iterator(), index.active.iterator()));
            }

            @Override public int size() { return nativeRooms.size() + index.active.size(); }
        };
    }

    public static List<AtmosphereBlob> at(Level level, BlockPos pos) {
        var index = LEVELS.get(level);
        if (index == null) return List.of();
        var aperture = index.apertures.get(pos.asLong());
        var fills = index.watchedChunks.get(chunk(pos));
        if (fills == null) return aperture == null ? List.of() : List.of(aperture);
        ArrayList<AtmosphereBlob> rooms = null;
        for (var fill : fills) if (fill.vent.published && fill.contains(pos)) {
            if (rooms == null) rooms = new ArrayList<>(2);
            rooms.add(fill.vent.blob);
        }
        if (rooms == null) return aperture == null ? List.of() : List.of(aperture);
        if (aperture != null) rooms.add(aperture);
        return rooms;
    }

    void activate(DockAir.SharedVent vent) {
        active.add(vent.blob);
        for (var pos : vent.passage()) apertures.put(pos.asLong(), vent.blob);
    }

    void deactivate(DockAir.SharedVent vent) {
        active.remove(vent.blob);
        for (var pos : vent.passage()) apertures.remove(pos.asLong(), vent.blob);
    }

    public static boolean observes(ServerLevel level, int x, int z) {
        var index = LEVELS.get(level);
        return index != null && index.watchedChunks.containsKey(ChunkPos.asLong(x, z));
    }

    public static void topologyChanged(ServerLevel level, BlockPos pos) {
        var index = LEVELS.get(level);
        if (index == null) return;
        var fills = index.watchedChunks.get(chunk(pos));
        if (fills == null) return;
        for (var fill : List.copyOf(fills)) if (fill.dependsOn(pos)) fill.invalidate(pos);
        index.applyEffects();
    }

    @SubscribeEvent public static void tick(LevelTickEvent.Post event) {
        var index = LEVELS.get(event.getLevel());
        if (index != null) index.tick();
    }

    @SubscribeEvent public static void unload(LevelEvent.Unload event) { LEVELS.remove(event.getLevel()); }

    @SubscribeEvent public static void chunkLoaded(ChunkEvent.Load event) { chunkChanged(event); }
    @SubscribeEvent public static void chunkUnloaded(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof Level level) VentSeals.unloadChunk(level, event.getChunk().getPos().toLong());
        chunkChanged(event);
    }

    private static void chunkChanged(ChunkEvent event) {
        var index = LEVELS.get(event.getLevel());
        if (index == null) return;
        var fills = index.watchedChunks.get(event.getChunk().getPos().toLong());
        if (fills != null) for (var fill : List.copyOf(fills)) fill.invalidate(null);
    }

    private void resetBudget() {
        if (tick == level.getGameTime()) return;
        tick = level.getGameTime();
        remaining = CELLS_PER_TICK;
    }

    private void tick() {
        resetBudget();
        while (remaining > 0 && (!pending.isEmpty() || !losses.isEmpty())) {
            if (!pending.isEmpty()) {
                var fill = pending.removeFirst();
                fill.queued = false;
                advance(fill);
            }
            applyEffects();
        }
        if (tick % 20 == 0) for (var blob : active) blob.checkGrowth();
    }

    private void advance(Fill fill) {
        if (!fill.filling()) return;
        int budget = Math.min(remaining, CELLS_PER_SLICE);
        remaining -= budget;
        remaining += budget - fill.advance(budget);
        if (fill.filling() && !fill.queued) {
            pending.addLast(fill);
            fill.queued = true;
        }
    }

    private void applyEffects() {
        if (applyingEffects || losses.isEmpty() || remaining <= 0) return;
        applyingEffects = true;
        try {
            var loss = losses.removeFirst();
            int budget = Math.min(remaining, CELLS_PER_SLICE);
            remaining -= budget;
            remaining += budget - loss.advance(budget);
            if (loss.cells.hasNext()) losses.addLast(loss);
        } finally {
            applyingEffects = false;
        }
    }

    private final class PressureLoss {
        private final Iterator<Long2ByteMap.Entry> cells;
        private final Fill replacement;
        private final BlockPos changed;

        PressureLoss(Fill previous, Fill replacement, BlockPos changed) {
            cells = previous.checked.long2ByteEntrySet().fastIterator();
            this.replacement = replacement;
            this.changed = changed;
        }

        int advance(int budget) {
            int spent = 0;
            while (spent < budget && cells.hasNext()) {
                var cell = cells.next();
                spent++;
                if (cell.getByteValue() != Fill.INTERIOR) continue;
                var pos = BlockPos.of(cell.getLongKey());
                if (pos.equals(changed) || replacement != null && replacement.contains(pos) || !level.hasChunkAt(pos)) continue;
                // Native eligibility and current pressure also protect cells that were repaired or supplied since the loss.
                AtmosphereHandler.runEffectsOnBlock(level, level.getBlockState(pos), pos);
            }
            return spent;
        }
    }

    private static long chunk(BlockPos pos) { return ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4); }
    private static long column(BlockPos pos) { return ChunkPos.asLong(pos.getX(), pos.getZ()); }

    final class Fill {
        private static final byte SEALED = 1, OPEN = 2, INTERIOR = 3;
        final DockAir.SharedVent vent;
        private final LongOpenHashSet chunks = new LongOpenHashSet();
        private final LongLinkedOpenHashSet frontier = new LongLinkedOpenHashSet();
        private final Long2ByteOpenHashMap checked = new Long2ByteOpenHashMap();
        private final Long2IntOpenHashMap roof = new Long2IntOpenHashMap();
        private final List<BlockPos> mouth;
        private final int radius;
        private final BlockPos changed;
        private Fill previous;
        private BlockPos skyLeak;
        private int size;
        private boolean verified, dirty, queued;

        Fill(DockAir.SharedVent vent, List<BlockPos> mouth, Fill previous, BlockPos changed) {
            this.vent = vent;
            this.mouth = mouth;
            this.previous = previous;
            this.changed = changed;
            radius = vent.getMaxBlobRadius();
            roof.defaultReturnValue(Integer.MIN_VALUE);
            for (var pos : mouth) testSeal(pos);
            var root = vent.getRootPosition();
            checked.put(root.asLong(), INTERIOR);
            frontier.add(root.asLong());
        }

        void start() {
            resetBudget();
            if (pending.isEmpty()) DockAtmosphere.this.advance(this);
            else {
                pending.addLast(this);
                queued = true;
            }
        }

        boolean filling() { return !dirty && !frontier.isEmpty(); }
        boolean dirty() { return dirty; }
        Fill previousProof() { return previous; }
        BlockPos changedCell() { return changed; }
        int size() { return verified ? size : 0; }
        boolean contains(BlockPos pos) { return verified && checked.get(pos.asLong()) == INTERIOR; }

        Collection<BlockPos> cells() {
            if (!verified) return List.of();
            var result = new ArrayList<BlockPos>(size);
            for (var entry : checked.long2ByteEntrySet()) if (entry.getByteValue() == INTERIOR) result.add(BlockPos.of(entry.getLongKey()));
            return result;
        }

        private void watch(BlockPos pos) {
            int x = pos.getX(), z = pos.getZ();
            int chunkX = x >> 4, chunkZ = z >> 4;
            watch(ChunkPos.asLong(chunkX, chunkZ));
            if ((x & 15) == 0) watch(ChunkPos.asLong(chunkX - 1, chunkZ));
            if ((x & 15) == 15) watch(ChunkPos.asLong(chunkX + 1, chunkZ));
            if ((z & 15) == 0) watch(ChunkPos.asLong(chunkX, chunkZ - 1));
            if ((z & 15) == 15) watch(ChunkPos.asLong(chunkX, chunkZ + 1));
        }

        private void watch(long key) {
            if (chunks.add(key)) watchedChunks.computeIfAbsent(key, unused -> new LinkedHashSet<>()).add(this);
        }

        private boolean testSeal(BlockPos pos) {
            long packed = pos.asLong();
            byte old = checked.get(packed);
            if (old != 0) return old == SEALED;
            watch(pos);
            boolean sealed = AtmosphereBlob.isBlockSealed(level, pos);
            checked.put(packed, sealed ? SEALED : OPEN);
            return sealed;
        }

        private int advance(int budget) {
            int spent = 0;
            while (spent < budget && !frontier.isEmpty()) {
                var pos = BlockPos.of(frontier.removeFirstLong());
                spent++;
                size++;
                vent.blob.include(pos);
                if (level.getBlockState(pos).getBlock() instanceof BonemealableBlock) vent.blob.addPlant(level, pos);
                for (var side : SIDES) {
                    var neighbor = pos.relative(side);
                    long packed = neighbor.asLong();
                    if (checked.get(packed) == INTERIOR) continue;
                    if (testSeal(neighbor)) continue;
                    if (neighbor.distSqr(vent.getRootPosition()) > radius * radius || level.isOutsideBuildHeight(neighbor)) {
                        frontier.clear();
                        vent.leaked();
                        finish(false);
                        return spent;
                    }
                    int y = neighbor.getY();
                    if (y >= level.getHeight(Heightmap.Types.WORLD_SURFACE, neighbor.getX(), neighbor.getZ())) {
                        skyLeak = neighbor;
                        frontier.clear();
                        vent.leaked();
                        finish(false);
                        return spent;
                    }
                    long column = column(neighbor);
                    if (y > roof.get(column)) roof.put(column, y);
                    checked.put(packed, INTERIOR);
                    frontier.add(packed);
                }
            }
            if (frontier.isEmpty()) {
                for (var cell : mouth) if (!level.hasChunkAt(cell) || checked.get(cell.asLong()) == OPEN) {
                    finish(false);
                    return spent;
                }
                finish(true);
            }
            return spent;
        }

        private void finish(boolean sealed) {
            verified = sealed;
            if (sealed) vent.onBlobCreated(vent.blob);
            if (previous == null) return;
            losses.addLast(new PressureLoss(previous, sealed ? this : null, changed));
            previous = null;
        }

        void pressureLost(BlockPos changed) {
            losses.addLast(new PressureLoss(this, null, changed));
        }

        private boolean dependsOn(BlockPos pos) {
            byte tested = checked.get(pos.asLong());
            if (tested != 0 && (tested == SEALED) != AtmosphereBlob.isBlockSealed(level, pos)) return true;
            int highest = roof.get(column(pos));
            if (highest != Integer.MIN_VALUE && pos.getY() >= highest
                    && level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) <= highest) return true;
            return skyLeak != null && skyLeak.getX() == pos.getX() && skyLeak.getZ() == pos.getZ()
                && level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) > skyLeak.getY();
        }

        private void invalidate(BlockPos changed) {
            if (dirty) return;
            boolean wasVerified = verified && vent.published;
            Direction incoming = null;
            if (wasVerified && changed != null && checked.get(changed.asLong()) == SEALED
                    && !AtmosphereBlob.isBlockSealed(level, changed)) {
                for (var side : SIDES) if (contains(changed.relative(side))) {
                    incoming = side;
                    break;
                }
            }
            dirty = true;
            verified = false;
            if (wasVerified && changed != null && vent.revalidate(mouth, changed, incoming)) return;
            vent.invalidate();
        }

        void close() {
            dirty = true;
            verified = false;
            for (var key : chunks) {
                var fills = watchedChunks.get(key.longValue());
                fills.remove(this);
                if (fills.isEmpty()) watchedChunks.remove(key.longValue());
            }
        }
    }
}
