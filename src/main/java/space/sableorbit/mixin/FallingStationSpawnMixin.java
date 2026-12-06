package space.sableorbit.mixin;

import com.hbm.entity.projectile.EntityMeteor;
import com.hbm.handler.BossSpawnHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import space.sableorbit.FallingStations;

@Mixin(value = BossSpawnHandler.class, remap = false)
abstract class FallingStationSpawnMixin {
    @WrapOperation(method = "spawnMeteorAtPlayer", at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/Level;)Lcom/hbm/entity/projectile/EntityMeteor;"))
    private static EntityMeteor chooseHull(Level level, Operation<EntityMeteor> original) {
        var station = FallingStations.takePendingHull(level);
        return station != null ? station : original.call(level);
    }
}
