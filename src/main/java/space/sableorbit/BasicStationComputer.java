package space.sableorbit;

import com.hbm.creativetabs.HbmTab;
import com.hbm.creativetabs.ModTabs;
import com.ntmspace.tileentity.station.TileEntityOrbitalStationComputer;
import com.ntmspace.world.SolarSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.Map;
import java.util.function.Supplier;

final class BasicStationComputer extends Block implements EntityBlock {
    private static final String ID = "basic_station_computer";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("sableorbits");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("sableorbits");
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "sableorbits");
    static final Supplier<BasicStationComputer> BLOCK = BLOCKS.register(ID, BasicStationComputer::new);
    private static final Supplier<BlockEntityType<Tile>> TILE = TYPES.register(ID,
        () -> BlockEntityType.Builder.of(Tile::new, BLOCK.get()).build(null));

    static void register(IEventBus bus) {
        ITEMS.registerSimpleBlockItem(ID, BLOCK);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTab() == ModTabs.get(HbmTab.MACHINES).get()) event.accept(BLOCK.get());
        });
    }

    private static final Map<Direction, VoxelShape> SHAPES = Map.of(
        Direction.NORTH, Shapes.or(box(0, 0, 1.5, 16, 8, 16), box(0, 8, 9, 16, 16, 16)),
        Direction.SOUTH, Shapes.or(box(0, 0, 0, 16, 8, 14.5), box(0, 8, 0, 16, 16, 7)),
        Direction.WEST, Shapes.or(box(1.5, 0, 0, 16, 8, 16), box(9, 8, 0, 16, 16, 16)),
        Direction.EAST, Shapes.or(box(0, 0, 0, 14.5, 8, 16), box(0, 8, 0, 7, 16, 16)));

    private BasicStationComputer() {
        super(Properties.of().strength(3.5F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK));
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Tile(pos, state);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return player instanceof ServerPlayer pilot && Hooks.computer(pilot, pos) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        Containers.dropContentsOnDestroy(state, next, level, pos);
        super.onRemove(state, level, pos, next, moving);
    }

    static final class Tile extends TileEntityOrbitalStationComputer {
        Tile(BlockPos pos, BlockState state) { super(pos, state); }

        // NeoForge uses this getter for state validation, serialization and renderer lookup.
        @Override public BlockEntityType<?> getType() { return TILE.get(); }

        // The Sable console's server action validates the pilot, destination and fuel.
        @Override public boolean travelTo(SolarSystem.Body body, ItemStack drive) { return false; }
    }
}
