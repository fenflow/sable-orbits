package space.sableorbit.mixin;

import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.SteelTethers;

@Mixin(value = SubLevelPhysicsSystem.class, remap = false)
abstract class SteelTetherPlotMixin {
    @Inject(method = "onSubLevelRemoved", at = @At("HEAD"))
    private void sableorbits$removeTethers(SubLevel part, SubLevelRemovalReason reason, CallbackInfo callback) {
        if (part instanceof ServerSubLevel plot && reason == SubLevelRemovalReason.REMOVED) SteelTethers.removeFromPlot(plot);
    }
}
