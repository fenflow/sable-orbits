package space.sableorbit.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.ntmspace.satellite.SatelliteSky;
import dev.golem.core.render.Sky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import space.sableorbit.RendezvousSky;

@Mixin(targets = "com.ntmspace.client.CelestialSkyObjects", remap = false)
abstract class RendezvousSkyMixin {
    @WrapOperation(method = "station", at = @At(value = "INVOKE",
        target = "Lcom/ntmspace/satellite/SatelliteSky$Station;x()I"))
    private static int parentX(SatelliteSky.Station station, Operation<Integer> original) {
        var marker = RendezvousSky.clientMarker(station.x(), station.z());
        return marker == null ? original.call(station) : marker.hostX();
    }

    @WrapOperation(method = "station", at = @At(value = "INVOKE",
        target = "Lcom/ntmspace/satellite/SatelliteSky$Station;z()I"))
    private static int parentZ(SatelliteSky.Station station, Operation<Integer> original) {
        var marker = RendezvousSky.clientMarker(station.x(), station.z());
        return marker == null ? original.call(station) : marker.hostZ();
    }

    @WrapOperation(method = "station", at = @At(value = "INVOKE",
        target = "Ldev/golem/core/render/Sky;texturedQuads(Ldev/golem/core/render/Sky$Texture;Ldev/golem/core/render/Sky$Blend;FFFF[F)V"))
    private static void cluster(Sky sky, Sky.Texture texture, Sky.Blend blend, float red, float green, float blue,
            float alpha, float[] vertices, Operation<Void> original, @Local(argsOnly = true) SatelliteSky.Station station) {
        var marker = RendezvousSky.clientMarker(station.x(), station.z());
        if (marker != null) {
            // Separate the native quads within the parent's sky angle so each station remains visible.
            double angle = marker.index() * Math.PI * (3 - Math.sqrt(5));
            double radius = Math.min(4, 1.1 * Math.sqrt(marker.index()));
            float x = (float)(radius * Math.cos(angle));
            float z = (float)(radius * Math.sin(angle));
            for (int i = 0; i < vertices.length; i += 5) {
                vertices[i] += x;
                vertices[i + 2] += z;
            }
        }
        original.call(sky, texture, blend, red, green, blue, alpha, vertices);
    }
}
