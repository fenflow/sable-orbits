package space.sableorbit.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.ntmspace.tileentity.TileEntityAirPump;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import space.sableorbit.DockAir;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = TileEntityAirPump.class, remap = false)
abstract class VentVolumeMixin implements DockAir.Supply {
    @Unique private List<DockAir.SharedVent> sableorbits$extensions;
    @Unique private int sableorbits$passageVolume;

    @Override public void sableorbits$share(DockAir.SharedVent vent, boolean connected) {
        // Each door contributes a fixed aperture. Sum it once, since every air
        // query in a long passage reads the supplying pump's pressure.
        if (!vent.passage().isEmpty()) {
            sableorbits$passageVolume += connected ? vent.passage().size() : -vent.passage().size();
            return;
        }
        if (connected) {
            if (sableorbits$extensions == null) sableorbits$extensions = new ArrayList<>(3);
            sableorbits$extensions.add(vent);
        } else if (sableorbits$extensions != null) {
            sableorbits$extensions.remove(vent);
            if (sableorbits$extensions.isEmpty()) sableorbits$extensions = null;
        }
    }

    // Keep native fill speed, recycling, pressure and tank debit in agreement.
    @ModifyExpressionValue(method = {"updateServer", "getFluidPressure"}, at = @At(value = "INVOKE",
        target = "Lcom/ntmspace/atmosphere/AtmosphereBlob;getBlobSize()I"))
    private int sharedVolume(int size) {
        if (size <= 0) return size;
        if (sableorbits$extensions != null) {
            for (var vent : sableorbits$extensions) size += vent.volume();
        }
        return size + sableorbits$passageVolume;
    }
}
