package space.sableorbit.mixin;

import com.hbm.entity.logic.EntityBalefire;
import com.hbm.util.Owners;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.BlastPressure;

@Mixin(value = EntityBalefire.class, remap = false)
abstract class HbmBalefireBlastMixin {
    @Unique private static final ResourceLocation sableorbits$antimatter =
        ResourceLocation.fromNamespaceAndPath("ntmspace", "antimatter");

    // Continuum 1.0.9 defers the crater to an exclusive server tick task.
    @Inject(method = {"tick", "lambda$tick$0"}, at = @At(value = "INVOKE",
        target = "Lcom/hbm/explosion/SubLevelBlasts;crater(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;D)V"), allow = 1)
    private void applyPressure(CallbackInfo ci) {
        var blast = (EntityBalefire)(Object)this;
        var source = Owners.sourceOf(blast);
        if (sableorbits$antimatter.equals(blast.variant))
            BlastPressure.antimatter(blast.level(), blast.position(), blast.destructionRange, source);
        else BlastPressure.nuclear(blast.level(), blast.position(), blast.destructionRange, source);
    }
}
