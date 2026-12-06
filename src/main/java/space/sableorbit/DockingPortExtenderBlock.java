package space.sableorbit;

import com.hbm.api.energymk2.IEnergyConnectorBlock;
import com.hbm.api.fluidmk2.IFluidConnectorBlockMK2;
import com.hbm.capability.ICapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.lib.ForgeDirection;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

final class DockingPortExtenderBlock extends BaseEntityBlock implements ICapabilityBlock, IEnergyConnectorBlock, IFluidConnectorBlockMK2 {
    private static final MapCodec<DockingPortExtenderBlock> CODEC = simpleCodec(DockingPortExtenderBlock::new);
    private static final MachineCaps CAPS = MachineCaps.blockKeyed().powerIn().powerOut().fluidIn().fluidOut()
        .faces(DockingPortExtenderTile.class, DockingPortExtenderTile::externalFace).fluidContacts(DockingPortExtenderTile.class);

    DockingPortExtenderBlock() {
        this(Properties.of().strength(2.5F, 6).requiresCorrectToolForDrops().sound(SoundType.METAL).pushReaction(PushReaction.BLOCK));
    }

    private DockingPortExtenderBlock(Properties properties) { super(properties); }

    @Override protected MapCodec<DockingPortExtenderBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new DockingPortExtenderTile(pos, state); }
    @Override public MachineCaps caps() { return CAPS; }

    @Override public boolean canConnect(BlockGetter level, BlockPos pos, ForgeDirection side) {
        return level.getBlockEntity(pos) instanceof DockingPortExtenderTile extender && extender.canConnect(side);
    }

    @Override public boolean canConnect(FluidType fluid, BlockGetter level, int x, int y, int z, ForgeDirection side) {
        return level.getBlockEntity(new BlockPos(x, y, z)) instanceof DockingPortExtenderTile extender && extender.canConnect(fluid, side);
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof DockingPortExtenderTile extender) extender.refreshContacts(level);
    }

    @Override protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!(level instanceof ServerLevel server) || !server.hasChunkAt(from)) return;
        var placed = server.getBlockState(from).getBlock();
        if (neighbor == this || placed == this || neighbor instanceof DockingPortBlock || placed instanceof DockingPortBlock) {
            server.scheduleTick(pos, this, 1);
        }
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !moving && !next.is(this) && level.getBlockEntity(pos) instanceof DockingPortExtenderTile extender) {
            extender.dropItems();
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
