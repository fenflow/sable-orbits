package space.sableorbit;

import com.hbm.blocks.ModGlassBlocks;
import com.hbm.blocks.generic.BlockNTMGlass;
import com.hbm.blocks.machine.BlockCMGlass;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.neoforged.neoforge.common.Tags;

public final class StationSight extends EntityCollisionContext {
    StationSight(ServerPlayer player) {
        super(player);
    }

    public boolean seesThrough(BlockState state, BlockGetter level, BlockPos pos) {
        var disguise = TriggerDisguise.at(state, level, pos);
        var visibleState = disguise == null ? state : disguise;
        return visibleState.is(Tags.Blocks.GLASS_BLOCKS) || visibleState.is(Tags.Blocks.GLASS_PANES)
            || visibleState.getBlock() instanceof BlockNTMGlass || visibleState.getBlock() instanceof BlockCMGlass
            || visibleState.is(ModGlassBlocks.glass_boron.get()) || visibleState.is(ModGlassBlocks.glass_lead.get());
    }
}
