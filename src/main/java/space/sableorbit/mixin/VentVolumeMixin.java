package space.sableorbit.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.ntmspace.tileentity.TileEntityAirPump;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import space.sableorbit.DockAir;

@Mixin(value = TileEntityAirPump.class, remap = false)
abstract class VentVolumeMixin implements DockAir.Supply {
    @Unique private int sableorbits$sharedVolume;

    @Override public void sableorbits$adjustVolume(int delta) {
        sableorbits$sharedVolume += delta;
    }

    // Keep native fill speed, recycling, pressure and tank debit in agreement.
    @ModifyExpressionValue(method = {"updateServer", "getFluidPressure"}, at = @At(value = "INVOKE",
        target = "Lcom/ntmspace/atmosphere/AtmosphereBlob;getBlobSize()I"))
    private int sharedVolume(int size) {
        return size <= 0 ? size : size + sableorbits$sharedVolume;
    }
}
