package space.sableorbit;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import com.ntmspace.orbit.Orbit;
import com.ntmspace.world.SolarSystem;
import dev.golem.core.world.TimeOfDay;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import space.sableorbit.mixin.MapCelestialsAccess;
import space.sableorbit.mixin.MapSkyAccess;

final class StationMapPlanet {
    private SolarSystem.Body body;
    private List<SolarSystem.AstroMetric> metrics = List.of();
    private long sampledTick = Long.MIN_VALUE;
    private double skyPhase;

    void setBody(SolarSystem.Body body) {
        if (this.body != body) {
            this.body = body;
            sampledTick = Long.MIN_VALUE;
        }
    }

    void draw(GuiGraphics gui, double x, double y, double halfSize, double viewAngle, float partialTick) {
        var level = Minecraft.getInstance().level;
        if (level == null || body == null) return;
        if (sampledTick != level.getGameTime()) {
            sampledTick = level.getGameTime();
            // Keep a private ephemeris. Changing the map camera must never move a body in the actual sky.
            metrics = SolarSystem.calculateMetricsFromSatellite(sampledTick, body, Orbit.getOrbitalAltitude(body)).stream()
                .filter(metric -> metric.body == body).toList();
            if (metrics.isEmpty()) return;
            var metric = metrics.getFirst();
            skyPhase = metric.phase;
            metric.angle = 0;
            metric.inclination = 0;
        }
        if (metrics.isEmpty()) return;
        var metric = metrics.getFirst();
        metric.phase = Math.IEEEremainder(skyPhase + viewAngle / Math.PI, 2);
        metric.apparentSize = halfSize;
        // NTM wraps the surface once per 1024 ticks. Shift longitude as the camera circles the planet.
        double surfaceTime = TimeOfDay.get(level) + partialTick + 1024 * viewAngle / (2 * Math.PI);
        var pose = gui.pose();
        gui.flush();
        pose.pushPose();
        var sky = MapSkyAccess.sableorbits$create(level, pose, partialTick, level.getTimeOfDay(partialTick), level.getMoonPhase());
        try {
            // The skybox paints its billboard in X/Z at Y=100 and rotates the orbiting body 90° about Y.
            pose.translate(x, y, 100);
            pose.mulPose(Axis.XP.rotationDegrees(-90));
            pose.mulPose(Axis.YP.rotationDegrees(-90));
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            MapCelestialsAccess.sableorbits$render(sky, metrics, Vec3.ZERO, 1, 1, (float)halfSize, body, surfaceTime);
        } finally {
            ((MapSkyAccess)(Object)sky).sableorbits$end();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.enableCull();
            pose.popPose();
        }
    }
}
