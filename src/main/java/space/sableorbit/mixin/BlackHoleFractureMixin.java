package space.sableorbit.mixin;

import com.hbm.entity.effect.EntityBlackHole;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import dev.golem.core.world.SubLevels;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.BlackHoleFractures;

@Mixin(value = EntityBlackHole.class, remap = false)
abstract class BlackHoleFractureMixin {
    @Shadow protected boolean breaksBlocks;

    @Inject(method = "pullSubLevels(FD)V", at = @At("HEAD"))
    private void sableorbits$fractureHull(float size, double range, CallbackInfo ci) {
        if (breaksBlocks) BlackHoleFractures.tick((EntityBlackHole)(Object)this, size, range);
    }

    @WrapWithCondition(method = "pullSubLevels(FD)V", at = @At(value = "INVOKE",
        target = "Lcom/hbm/entity/effect/EntityBlackHole;pullBlocks(FDDD)V"))
    private boolean sableorbits$keepFragmentsIntact(EntityBlackHole hole, float size, double x, double y, double z,
                                                  @Local SubLevels.Local plot) {
        return !BlackHoleFractures.preserveFragment(hole.level(), plot.anchor());
    }

    @WrapWithCondition(method = "pullSubLevels(FD)V", at = @At(value = "INVOKE",
        target = "Ldev/golem/core/world/SubLevels;accelerate(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)V"))
    private boolean sableorbits$pullLiveBody(Level level, Vec3 plotAnchor, Vec3 acceleration) {
        // The native block pull just ran and may have removed the body's last mass.
        return BlackHoleFractures.canPull(level, plotAnchor);
    }
}
