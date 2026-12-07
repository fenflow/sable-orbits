package space.sableorbit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT)
final class TetherRenderer {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("hbm", "textures/blocks/block_steel.png");
    private static final RenderType MATERIAL = RenderType.entityCutoutNoCull(TEXTURE);
    static final RenderType ORDINARY = RenderType.entityCutoutNoCull(
        ResourceLocation.withDefaultNamespace("textures/block/brown_wool.png"));
    private static final double HALF_WIDTH = .034;
    private static TetherSync.Snapshot snapshot;
    private static long received;
    private static Map<UUID, TetherSync.Strand> previous = Map.of();

    static void receive(TetherSync.Snapshot update) {
        var level = Minecraft.getInstance().level;
        if (level == null || !level.dimension().location().equals(update.dimension())) return;
        var old = new HashMap<UUID, TetherSync.Strand>();
        if (snapshot != null && snapshot.dimension().equals(update.dimension())) {
            for (var strand : snapshot.strands()) old.put(strand.id(), strand);
        }
        previous = old;
        snapshot = update;
        received = level.getGameTime();
        if (SteelTethers.simulatedLoaded()) SimulatedTetherClient.update(level, update.strands());
    }

    @EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Registration {
        @SubscribeEvent static void register(EntityRenderersEvent.RegisterRenderers event) {
            if (SteelTethers.simulatedLoaded()) {
                event.registerBlockEntityRenderer(SteelTethers.ANCHOR_TYPE.get(), context -> SimulatedTetherClient.ordinaryRopes());
            }
        }
    }

    @SubscribeEvent
    static void clearStale(ClientTickEvent.Post event) {
        if (snapshot == null) return;
        var level = Minecraft.getInstance().level;
        if (level != null && level.dimension().location().equals(snapshot.dimension()) && level.getGameTime() - received <= 16) return;
        snapshot = null;
        previous = Map.of();
        if (SteelTethers.simulatedLoaded()) SimulatedTetherClient.clear();
    }

    @SubscribeEvent
    static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || snapshot == null || snapshot.strands().isEmpty()) return;
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null || !level.dimension().location().equals(snapshot.dimension()) || level.getGameTime() - received > 16) return;
        var camera = event.getCamera().getPosition();
        var buffers = client.renderBuffers().bufferSource();
        var vertices = buffers.getBuffer(MATERIAL);
        var pose = event.getPoseStack().last();
        double fraction = Math.clamp((level.getGameTime() - received
            + event.getPartialTick().getGameTimeDeltaPartialTick(true)) / TetherSync.INTERVAL, 0, 1);
        var plots = SubLevelContainer.getContainer(level);
        for (var strand : snapshot.strands()) {
            double width = SteelTethers.simulatedLoaded() && SimulatedTetherClient.hovered(strand.id()) ? HALF_WIDTH * 1.5 : HALF_WIDTH;
            var old = previous.get(strand.id());
            if (old != null && old.points().size() != strand.points().size()) old = null;
            for (int i = 1; i < strand.points().size(); i++) {
                var a = strand.points().get(i - 1);
                var b = strand.points().get(i);
                if (old != null) {
                    a = old.points().get(i - 1).lerp(a, fraction);
                    b = old.points().get(i).lerp(b, fraction);
                }
                if (i == 1) a = anchor(plots, strand.start(), a);
                if (i == strand.points().size() - 1) b = anchor(plots, strand.end(), b);
                int light = LevelRenderer.getLightColor(level, BlockPos.containing(a));
                drawSegment(pose, vertices, a.subtract(camera), b.subtract(camera), width, light);
            }
        }
        buffers.endBatch(MATERIAL);
    }

    private static Vec3 anchor(SubLevelContainer plots, TetherSync.Anchor anchor, Vec3 fallback) {
        if (anchor.plot() == null) return anchor.local();
        return plots != null && plots.getSubLevel(anchor.plot()) instanceof ClientSubLevel plot
            ? plot.renderPose().transformPosition(anchor.local()) : fallback;
    }

    static void drawSegment(PoseStack.Pose pose, VertexConsumer vertices, Vec3 a, Vec3 b, double width, int light) {
        if (a.distanceToSqr(b) < 1e-8) return;
        var along = b.subtract(a).normalize();
        var reference = Math.abs(along.y) > .9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        var side = along.cross(reference).normalize();
        var up = side.cross(along).normalize();
        strip(pose, vertices, a, b, side.scale(width), up, light);
        strip(pose, vertices, a, b, up.scale(width), side, light);
    }

    private static void strip(PoseStack.Pose pose, VertexConsumer out, Vec3 start, Vec3 end, Vec3 edge, Vec3 normal, int light) {
        vertex(pose, out, start.add(edge), normal, 0, 0, light);
        vertex(pose, out, start.subtract(edge), normal, .125f, 0, light);
        vertex(pose, out, end.subtract(edge), normal, .125f, 1, light);
        vertex(pose, out, end.add(edge), normal, 0, 1, light);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Vec3 position, Vec3 normal, float u, float v, int light) {
        out.addVertex(pose.pose(), (float)position.x, (float)position.y, (float)position.z).setColor(-1).setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
    }
}
