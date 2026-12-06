package space.sableorbit.mixin;

import com.hbm.entity.projectile.EntityMeteor;
import com.hbm.world.feature.Meteorite;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import space.sableorbit.FallingStation;

@Mixin(value = EntityMeteor.class, remap = false)
abstract class FallingStationImpactMixin {
    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target =
        "Lcom/hbm/world/feature/Meteorite;generate(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;ZZZ)V"))
    private boolean useImpactStructure(Meteorite meteor, WorldGenLevel level, RandomSource random, BlockPos pos,
                                        boolean safe, boolean placeCore, boolean placeShell) {
        if ((Object)this instanceof FallingStation station) {
            station.markImpact();
            return false;
        }
        return true;
    }
}
