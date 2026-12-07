package space.sableorbit.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import space.sableorbit.SteelTethers;

@Mixin(value = SubLevelAssemblyHelper.class, remap = false)
abstract class SteelTetherAssemblyMixin {
    @WrapOperation(method = "moveBlocks", at = @At(value = "INVOKE", target =
        "Ldev/ryanhcode/sable/api/block/BlockSubLevelAssemblyListener;afterMove(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)V"))
    private static void sableorbits$moveMixedAnchor(BlockSubLevelAssemblyListener listener, ServerLevel source,
                                                    ServerLevel destination, BlockState state, BlockPos previous,
                                                    BlockPos next, Operation<Void> original) {
        original.call(listener, source, destination, state, previous, next);
        SteelTethers.moveSimulatedAnchor(source, destination, state, previous, next);
    }
}
