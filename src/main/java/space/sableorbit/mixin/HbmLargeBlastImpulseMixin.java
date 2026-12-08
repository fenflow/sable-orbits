package space.sableorbit.mixin;

import com.hbm.explosion.ExplosionLarge;
import dev.golem.core.world.Protection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.BlastPressure;

@Mixin(value = ExplosionLarge.class, remap = false)
abstract class HbmLargeBlastImpulseMixin {
    @Inject(method = "explode(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Ldev/golem/core/world/Protection$Source;DDDFZZZZ)V",
        at = @At("HEAD"))
    private static void applyPressure(Level level, Entity exploder, Protection.Source source, double x, double y, double z,
                                      float size, boolean fire, boolean smoke, boolean rubble, boolean shrapnel, CallbackInfo ci) {
        BlastPressure.conventional(level, new Vec3(x, y, z), size, source);
    }
}
