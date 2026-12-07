package space.sableorbit.mixin;

import com.ntmspace.world.NukeShocks;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.StationWorkshop;

@Mixin(value = NukeShocks.class, remap = false)
abstract class WorkshopNukeShockMixin {
    @Inject(method = "trigger(Lnet/minecraft/server/level/ServerLevel;DDF)V", at = @At("HEAD"), cancellable = true)
    private static void keepPreviewBlastsLocal(ServerLevel level, double x, double z, float radius, CallbackInfo ci) {
        // NTM Space's HBM hook attributes unknown dimensions to Kerbin.
        if (StationWorkshop.isPreview(level)) ci.cancel();
    }
}
