package space.sableorbit.mixin;

import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.util.Owners;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.BlastPressure;

@Mixin(value = EntityNukeExplosionMK5.class, remap = false)
abstract class HbmNuclearBlastMixin {
    @Unique private static final String sableorbits$waveEmitted = "sableorbits_nuclear_wave_emitted";

    // Continuum 1.0.9 defers the crater to an exclusive server tick task.
    @Inject(method = {"tick", "lambda$tick$3"}, at = @At(value = "INVOKE",
        target = "Lcom/hbm/explosion/SubLevelBlasts;crater(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;D)V"), allow = 1)
    private void emitPressureWave(CallbackInfo ci) {
        var blast = (EntityNukeExplosionMK5)(Object)this;
        var data = blast.getPersistentData();
        if (data.getBoolean(sableorbits$waveEmitted)) return;
        data.putBoolean(sableorbits$waveEmitted, true);
        BlastPressure.nuclear(blast.level(), blast.position(), blast.getRadius(), Owners.sourceOf(blast));
    }
}
