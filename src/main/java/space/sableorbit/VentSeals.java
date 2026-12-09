package space.sableorbit;

import com.ntmspace.atmosphere.Sealing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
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

    private VentSeals() {}

    public static boolean closed(Level level, BlockPos pos, BlockState state) {
        // Each plot ends at the mating plane. DockAir connects the two interior volumes explicitly.
        if ((state.getBlock() instanceof DockingPortBlock port && port.door()) || state.is(AIRTIGHT)) return true;
        var shape = state.getCollisionShape(level, pos);
        if (shape.isEmpty()) return false;
        if (Block.isShapeFullBlock(shape)) return true;
        for (var sheet : SHEETS.computeIfAbsent(shape, VentSeals::sheets)) {
            if (sheet.framed(level, pos)) return true;
        }
        return false;
    }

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
