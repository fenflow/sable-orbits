package space.sableorbit;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class TriggerDisguise {
    static final BooleanProperty ACTIVE = BooleanProperty.create("disguised");
    static final EnumProperty<Profile> COLLISION = EnumProperty.create("disguise_collision", Profile.class);

    // Rigid-body shapes are cached by block state in Sable. Picking and living collisions use the actual disguise shape.
    enum Profile implements StringRepresentable {
        EMPTY("empty", Shapes.empty()), FULL("full", Shapes.block()),
        LOWER("lower", Block.box(0, 0, 0, 16, 8, 16)), UPPER("upper", Block.box(0, 8, 0, 16, 16, 16));

        private final String name;
        private final VoxelShape shape;

        Profile(String name, VoxelShape shape) { this.name = name; this.shape = shape; }

        static Profile of(VoxelShape shape) {
            if (shape.isEmpty()) return EMPTY;
            if (!Shapes.joinIsNotEmpty(shape, LOWER.shape, BooleanOp.NOT_SAME)) return LOWER;
            if (!Shapes.joinIsNotEmpty(shape, UPPER.shape, BooleanOp.NOT_SAME)) return UPPER;
            return FULL;
        }

        @Override public String getSerializedName() { return name; }
    }

    private BlockState stored;

    static boolean supports(BlockState state) {
        return !state.isAir() && !(state.getBlock() instanceof StationTrigger) && !state.hasBlockEntity()
            && state.getRenderShape() == RenderShape.MODEL && state.getFluidState().isEmpty();
    }

    static VoxelShape collision(BlockState state) { return state.getValue(COLLISION).shape; }

    @Nullable public static BlockState at(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getBlock() instanceof StationTrigger && state.getValue(ACTIVE)
            && level.getBlockEntity(pos) instanceof StationTrigger.Tile tile ? tile.disguise(state) : null;
    }

    @Nullable BlockState get(BlockState triggerState) {
        if (stored == null) return null;
        var oriented = triggerState.getValue(StationTrigger.MIRRORED) ? stored.mirror(Mirror.LEFT_RIGHT) : stored;
        return oriented.rotate(triggerState.getValue(StationTrigger.TURN));
    }

    boolean configure(StationTrigger.Tile tile, ServerLevel level, @Nullable BlockState copied, StationTrigger.Visibility visibility) {
        if (copied != null && (visibility != StationTrigger.Visibility.MARKER || !supports(copied))) return false;
        var state = tile.getBlockState();
        if (get(state) == copied && state.getValue(ACTIVE) == (copied != null) && state.getValue(StationTrigger.VISIBILITY) == visibility) return true;
        var previous = stored;
        stored = copied == null ? null : copied.rotate(inverse(state.getValue(StationTrigger.TURN)));
        if (stored != null && state.getValue(StationTrigger.MIRRORED)) stored = stored.mirror(Mirror.LEFT_RIGHT);
        var pos = tile.getBlockPos();
        var profile = copied == null ? Profile.EMPTY : Profile.of(copied.getCollisionShape(level, pos));
        var updated = state.setValue(ACTIVE, copied != null).setValue(COLLISION, profile).setValue(StationTrigger.VISIBILITY, visibility);
        if (updated != state) {
            if (!level.setBlock(pos, updated, Block.UPDATE_ALL)) {
                stored = previous;
                return false;
            }
        } else level.sendBlockUpdated(pos, state, updated, Block.UPDATE_ALL);
        level.getChunkSource().getLightEngine().checkBlock(pos);
        tile.setChanged();
        return true;
    }

    private static Rotation inverse(Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
            case CLOCKWISE_180 -> Rotation.CLOCKWISE_180;
            case NONE -> Rotation.NONE;
        };
    }

    void save(CompoundTag tag) {
        if (stored != null) tag.put("Disguise", NbtUtils.writeBlockState(stored));
    }

    void load(CompoundTag tag, HolderLookup.Provider registries) {
        if (!tag.contains("Disguise", Tag.TAG_COMPOUND)) {
            stored = null;
            return;
        }
        var state = NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound("Disguise"));
        stored = supports(state) ? state : null;
    }
}
