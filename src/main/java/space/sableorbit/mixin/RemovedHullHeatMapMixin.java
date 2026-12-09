package space.sableorbit.mixin;

import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.plot.heat.SubLevelHeatMapManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SubLevelHeatMapManager.class, remap = false)
abstract class RemovedHullHeatMapMixin {
    @Shadow @Final private ServerSubLevel subLevel;

    // Sable processes queued removals after ticking heat maps. A fracture can retire
    // the source while its queued split still has disconnected components to assemble.
    @Inject(method = "split", at = @At(value = "INVOKE", target =
        "Ldev/ryanhcode/sable/api/SubLevelAssemblyHelper;assembleBlocks(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Ljava/lang/Iterable;Ldev/ryanhcode/sable/companion/math/BoundingBox3ic;)Ldev/ryanhcode/sable/sublevel/ServerSubLevel;"),
        cancellable = true)
    private void sableorbits$stopRetiredSplit(CallbackInfo ci) {
        if (subLevel.isRemoved()) ci.cancel();
    }
}
