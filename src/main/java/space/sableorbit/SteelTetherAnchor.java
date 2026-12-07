package space.sableorbit;

import com.mojang.serialization.MapCodec;
import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import dev.ryanhcode.sable.api.block.BlockSubLevelCollisionShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

final class SteelTetherAnchor extends BaseEntityBlock implements BlockSubLevelAssemblyListener, BlockSubLevelCollisionShape {
    private static final MapCodec<SteelTetherAnchor> CODEC = simpleCodec(SteelTetherAnchor::new);
    private static final DirectionProperty FACING = BlockStateProperties.FACING;
    private static final VoxelShape[] SHAPES = {
        box(4, 8, 4, 12, 16, 12), box(4, 0, 4, 12, 8, 12),
        box(4, 4, 8, 12, 12, 16), box(4, 4, 0, 12, 12, 8),
        box(8, 4, 4, 16, 12, 12), box(0, 4, 4, 8, 12, 12)
    };
    // Match Simulated's thin physics plate so a rope can clear its own mount.
    private static final VoxelShape[] PHYSICS_SHAPES = {
        box(1, 15.75, 1, 15, 16, 15), box(1, 0, 1, 15, .25, 15),
        box(1, 1, 15.75, 15, 15, 16), box(1, 1, 0, 15, 15, .25),
        box(15.75, 1, 1, 16, 15, 15), box(0, 1, 1, .25, 15, 15)
    };

    SteelTetherAnchor() {
        this(Properties.of().strength(2.5F, 6).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.BLOCK));
    }

    private SteelTetherAnchor(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP));
    }

    static Vec3 point(BlockPos pos, BlockState state) {
        return pos.getCenter().add(Vec3.atLowerCornerOf(state.getValue(FACING).getNormal()).scale(-3d / 16));
    }

    static Vec3 visualPoint(BlockPos pos, BlockState state) {
        // The eye's crossbar spans pixels 6 to 8 along the facing axis.
        return pos.getCenter().add(Vec3.atLowerCornerOf(state.getValue(FACING).getNormal()).scale(-1d / 16));
    }

    @Override protected MapCodec<SteelTetherAnchor> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(FACING).ordinal()];
    }
    @Override public VoxelShape getSubLevelCollisionShape(BlockGetter level, BlockState state) {
        return PHYSICS_SHAPES[state.getValue(FACING).ordinal()];
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return SteelTethers.newAnchor(pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return SteelTethers.simulatedLoaded()
            ? createTickerHelper(type, SteelTethers.ANCHOR_TYPE.get(), (world, pos, block, tile) -> SimulatedTetherAnchor.tick(tile))
            : null;
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (level instanceof ServerLevel server && !next.is(this) && !moving) {
            SteelTethers.cut(server, pos, true);
            if (SteelTethers.simulatedLoaded()) SimulatedTetherAnchor.destroy(level.getBlockEntity(pos));
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override public void afterMove(ServerLevel source, ServerLevel destination, BlockState state, BlockPos start, BlockPos end) {
        if (source != destination || start.equals(end)) return;
        SteelTethers.moveAnchor(source, start, end);
        if (SteelTethers.simulatedLoaded()) SimulatedTetherAnchor.moveOrdinaryRope(source, start, end);
    }

    static final class Tile extends BlockEntity {
        Tile(BlockPos pos, BlockState state) { super(SteelTethers.ANCHOR_TYPE.get(), pos, state); }
    }
}
