package space.sableorbit.mixin;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IBlockAllocator;
import com.hbm.explosion.vanillant.interfaces.IBlockProcessor;
import com.hbm.explosion.vanillant.interfaces.IEntityProcessor;
import com.hbm.explosion.vanillant.interfaces.IPlayerProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.BlastPressure;

@Mixin(value = ExplosionVNT.class, remap = false)
abstract class HbmVntImpulseMixin {
    @Shadow private IBlockAllocator blockAllocator;
    @Shadow private IBlockProcessor blockProcessor;
    @Shadow private IEntityProcessor entityProcessor;
    @Shadow private IPlayerProcessor playerProcessor;

    @Inject(method = "explode", at = @At("HEAD"))
    private void applyPressure(CallbackInfo ci) {
        if ((blockAllocator == null || blockProcessor == null) && (entityProcessor == null || playerProcessor == null)) return;
        var blast = (ExplosionVNT)(Object)this;
        BlastPressure.conventional(blast.world, blast.center(), blast.size, blast.source);
    }
}
