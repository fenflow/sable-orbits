package space.sableorbit;

import com.ntmspace.atmosphere.AtmosphereHandler;
import com.ntmspace.atmosphere.Sealing;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** The vent graph has one node per block. Only a continuous, framed sheet can seal a partial cell. */
public final class VentSeals {
    private static final TagKey<Block> AIRTIGHT = TagKey.create(Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath("sableorbits", "airtight"));
    private static final Direction[] SIDES = Direction.values();
    private static final Map<VoxelShape, List<Sheet>> SHEETS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Level, Long2ObjectOpenHashMap<LongOpenHashSet>> FRAMES = new WeakHashMap<>();
    private static final ThreadLocal<Long2ByteOpenHashMap> FILL_CACHE = new ThreadLocal<>();

    private VentSeals() {}

    public static boolean closed(Level level, BlockPos pos, BlockState state) {
        // Each plot ends at the mating plane. DockAir connects the two interior volumes explicitly.
        if ((state.getBlock() instanceof DockingPortBlock port && port.door()) || state.is(AIRTIGHT)) return true;
        var shape = state.getCollisionShape(level, pos);
        if (shape.isEmpty()) return false;
        if (Block.isShapeFullBlock(shape)) return true;
        var sheets = SHEETS.computeIfAbsent(shape, VentSeals::sheets);
        if (sheets.isEmpty()) return false;
        var cache = FILL_CACHE.get();
        long key = pos.asLong();
        if (cache != null && cache.containsKey(key)) return cache.get(key) == 1;
        if (level instanceof ServerLevel) {
            FRAMES.computeIfAbsent(level, unused -> new Long2ObjectOpenHashMap<>())
                .computeIfAbsent(chunk(pos), unused -> new LongOpenHashSet()).add(key);
        }
        boolean sealed = false;
        for (var sheet : sheets) if (sheet.framed(level, pos)) {
            sealed = true;
            break;
        }
        if (cache != null) cache.put(key, sealed ? (byte)1 : (byte)2);
        return sealed;
    }

    public static void withFillCache(Runnable fill) {
        var previous = FILL_CACHE.get();
        FILL_CACHE.set(new Long2ByteOpenHashMap());
        try {
            fill.run();
        } finally {
            if (previous == null) FILL_CACHE.remove();
            else FILL_CACHE.set(previous);
        }
    }

    public static boolean unchangedDoorSeal(BlockState previous, BlockState state) {
        return previous.getBlock() instanceof DockingDoorBlock && state.is(previous.getBlock());
    }

    public static void queueFrameChanges(ServerLevel level, BlockPos changed) {
        var chunks = FRAMES.get(level);
        if (chunks == null || chunks.isEmpty()) return;
        for (var side : SIDES) {
            var neighbor = changed.relative(side);
            var seals = chunks.get(chunk(neighbor));
            if (seals != null && seals.contains(neighbor.asLong())) AtmosphereHandler.topologyChanged(level, neighbor);
        }
    }

    public static void unloadChunk(Level level, long chunk) {
        var frames = FRAMES.get(level);
        if (frames != null) frames.remove(chunk);
    }

    private static long chunk(BlockPos pos) { return ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4); }

    // Inspired by Ad Astra's FloodFill3D. Test actual covered slices, so a hollow frame
    // or several disconnected pieces with a full bounding box cannot seal a room.
    private static List<Sheet> sheets(VoxelShape shape) {
        var boxes = shape.toAabbs();
        var result = new ArrayList<Sheet>();
        for (var axis : Direction.Axis.values()) {
            for (var box : boxes) {
                double low = Math.max(0, box.min(axis));
                double high = Math.min(1, box.max(axis));
                if (low >= high) continue;
                for (var other : boxes) {
                    double edge = other.max(axis);
                    if (edge > low && edge < high) high = edge;
                }
                var sheet = new Sheet(axis, low, high);
                if (!Shapes.joinIsNotEmpty(sheet.slice(), shape, BooleanOp.ONLY_FIRST)) {
                    result.add(sheet);
                    break;
                }
            }
        }
        return List.copyOf(result);
    }

    private record Sheet(Direction.Axis normal, double low, double high) {
        VoxelShape slice() {
            return switch (normal) {
                case X -> Shapes.box(low, 0, 0, high, 1, 1);
                case Y -> Shapes.box(0, low, 0, 1, high, 1);
                case Z -> Shapes.box(0, 0, low, 1, 1, high);
            };
        }

        boolean framed(Level level, BlockPos pos) {
            for (var side : SIDES) {
                if (side.getAxis() == normal) continue;
                var neighbor = pos.relative(side);
                if (!level.hasChunkAt(neighbor)) return false;
                var state = level.getBlockState(neighbor);
                if (state.isAir() || state.is(Sealing.UNSEALABLE)) return false;
                if (state.is(AIRTIGHT) || state.getBlock() instanceof DockingPortBlock port && port.door()) continue;
                var shape = state.getCollisionShape(level, neighbor);
                if (Block.isShapeFullBlock(shape)) continue;
                // A neighboring pane or slab must actually meet this edge at the same depth.
                var edge = shape.getFaceShape(side.getOpposite());
                if (edge.isEmpty() || !meets(edge)) return false;
            }
            return true;
        }

        private boolean meets(VoxelShape edge) {
            // A thin hatch sitting flush with a thicker slab still closes the seam.
            for (var other : SHEETS.computeIfAbsent(edge, VentSeals::sheets)) {
                if (other.normal == normal && other.high > low && other.low < high) return true;
            }
            return false;
        }
    }
}
