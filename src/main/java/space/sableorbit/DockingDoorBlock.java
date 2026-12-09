package space.sableorbit;

import com.hbm.interfaces.ILookOverlay;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;

final class DockingDoorBlock extends DockingPortBlock implements ILookOverlay {
    private static final IntegerProperty CELL = IntegerProperty.create("section", 0, 24);
    private static final MapCodec<DockingPortBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.intRange(4, 5).fieldOf("width").forGetter(DockingPortBlock::width), propertiesCodec()
    ).apply(instance, (width, properties) -> new DockingDoorBlock(width * 10, properties)));
    // Both faces can mate. Recess only Sable's hull collisions, leaving player collision intact.
    private static final VoxelShape[] PHYSICS = {
        box(1, 0, 0, 15, 16, 16), box(0, 1, 0, 16, 15, 16), box(0, 0, 1, 16, 16, 15)
    };

    DockingDoorBlock(int size) { super(size); registerDefaultState(defaultBlockState().setValue(OPEN, false)); }
    private DockingDoorBlock(int size, Properties properties) { super(size, properties); registerDefaultState(defaultBlockState().setValue(OPEN, false)); }
    @Override protected MapCodec<DockingPortBlock> codec() { return CODEC; }
    @Override IntegerProperty sectionProperty() { return CELL; }
    @Override boolean door() { return true; }
    @Override int width() { return size() / 10; }

    @Override boolean aperture(int section) {
        int width = width();
        int row = section / width, column = section % width;
        return row > 0 && row < width - 1 && column > 0 && column < width - 1;
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, CELL, FOOTPRINT_ROTATION, OPEN);
    }

    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return openDoor(state) ? Shapes.empty() : Shapes.block();
    }

    @Override public VoxelShape getSubLevelCollisionShape(BlockGetter level, BlockState state) {
        return openDoor(state) ? Shapes.empty() : PHYSICS[state.getValue(FACING).getAxis().ordinal()];
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(CELL) == 0 ? new DockingDoorTile(pos, state) : null;
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return state.getValue(CELL) != 0 || level.isClientSide ? null
            : createTickerHelper(type, DockingPorts.DOOR_ENTITY.get(), DockingDoorTile::tickDoor);
    }

    @Override public Data getLookOverlay(Level level, BlockPos pos, Player player) {
        if (!(tileAt(level, pos) instanceof DockingDoorTile door) || !door.blocked()) return null;
        return new Data(getName().getString(), 0xffff00, 0x404000, List.of(ChatFormatting.RED +
            Component.translatable("overlay.sableorbits.docking_door.unsealed").getString()));
    }
}
