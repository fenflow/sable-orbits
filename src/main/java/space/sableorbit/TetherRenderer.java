package space.sableorbit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT)
public final class TetherRenderer {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("hbm", "textures/blocks/block_steel.png");
    private static final RenderType MATERIAL = RenderType.entityCutoutNoCull(TEXTURE);
    private static final double HALF_WIDTH = 3d / 32;
    private static final double COLLAR_HALF_WIDTH = 7d / 64;
    private static final double COLLAR_HALF_LENGTH = 1d / 16;
    private static TetherSync.Snapshot snapshot;
    private static long received;
    private record Section(int first, int last, AABB bounds) {}
    private record Geometry(TetherSync.Strand strand, TetherSync.Strand old, List<Section> sections, int[] coarseEnd) {}
    private static List<Geometry> geometry = List.of();

    static void receive(TetherSync.Snapshot update) {
        var level = Minecraft.getInstance().level;
        if (level == null || !level.dimension().location().equals(update.dimension())) return;
        var old = new HashMap<UUID, TetherSync.Strand>();
        if (snapshot != null && snapshot.dimension().equals(update.dimension())) {
            for (var strand : snapshot.strands()) old.put(strand.id(), strand);
        }
        var next = new ArrayList<Geometry>(update.strands().size());
        for (var strand : update.strands()) next.add(prepare(strand, old.get(strand.id())));
        geometry = next;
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
        geometry = List.of();
        if (SteelTethers.simulatedLoaded()) SimulatedTetherClient.clear();
    }

    @SubscribeEvent
    static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null) return;
        drawPlacementPreview(event, client);
        if (!hasSnapshot(level) || snapshot.strands().isEmpty()) return;
        var camera = event.getCamera().getPosition();
        var buffers = client.renderBuffers().bufferSource();
        var vertices = buffers.getBuffer(MATERIAL);
        var pose = event.getPoseStack().last();
        double fraction = Math.clamp((level.getGameTime() - received
            + event.getPartialTick().getGameTimeDeltaPartialTick(true)) / TetherSync.INTERVAL, 0, 1);
        var plots = SubLevelContainer.getContainer(level);
        for (var rope : geometry) {
            var strand = rope.strand;
            boolean hovered = SteelTethers.simulatedLoaded() && SimulatedTetherClient.hovered(strand.id());
            int last = strand.points().size() - 1;
            var first = sample(rope, 0, fraction);
            var end = sample(rope, last, fraction);
            var startResidual = anchor(plots, strand.start(), first).subtract(first);
            var endResidual = anchor(plots, strand.end(), end).subtract(end);
            for (var section : rope.sections) {
                var from = startResidual.lerp(endResidual, (double)section.first / last);
                var to = startResidual.lerp(endResidual, (double)section.last / last);
                // Every corrected point lies between the two snapshots plus a linearly varying anchor residual.
                var bounds = section.bounds.move(from).minmax(section.bounds.move(to));
                if (!event.getFrustum().isVisible(bounds)) continue;
                boolean detailed = hovered || bounds.distanceToSqr(camera) <= 48 * 48;
                int i = section.first;
                var a = sample(rope, i, fraction).add(from);
                while (i < section.last) {
                    int next = detailed ? i + 1 : rope.coarseEnd[i];
                    var b = sample(rope, next, fraction).add(startResidual.lerp(endResidual, (double)next / last));
                    int light = LevelRenderer.getLightColor(level, BlockPos.containing(a.lerp(b, .5)));
                    drawSegment(pose, vertices, a.subtract(camera), b.subtract(camera), HALF_WIDTH,
                        i == 0 || next == last, hovered, light);
                    if (detailed && next < last) {
                        var following = sample(rope, next + 1, fraction).add(startResidual.lerp(endResidual, (double)(next + 1) / last));
                        var tangent = b.subtract(a).normalize().add(following.subtract(b).normalize()).normalize();
                        var center = b.subtract(camera);
                        var edge = tangent.scale(COLLAR_HALF_LENGTH);
                        drawSegment(pose, vertices, center.subtract(edge), center.add(edge), COLLAR_HALF_WIDTH, true, hovered, light);
                    }
                    i = next;
                    a = b;
                }
            }
        }
        buffers.endBatch(MATERIAL);
    }

    private static boolean hasSnapshot(Level level) {
        return snapshot != null && level.dimension().location().equals(snapshot.dimension()) && level.getGameTime() - received <= 16;
    }

    public static boolean attached(Level level, BlockPos pos) {
        return hasSnapshot(level) && snapshot.strands().stream().anyMatch(strand ->
            pos.equals(BlockPos.containing(strand.start().local())) || pos.equals(BlockPos.containing(strand.end().local())));
    }

    private static Geometry prepare(TetherSync.Strand strand, TetherSync.Strand old) {
        var points = strand.points();
        if (old != null && old.points().size() != points.size()) old = null;
        var sections = new ArrayList<Section>();
        int[] coarseEnd = new int[points.size() - 1];
        for (int first = 0; first < coarseEnd.length; first += 16) {
            int last = Math.min(first + 16, coarseEnd.length);
            var bounds = new AABB(points.get(first), points.get(last));
            for (int i = first; i <= last; i++) {
                var point = points.get(i);
                var previous = old == null ? point : old.points().get(i);
                bounds = bounds.minmax(new AABB(point, previous));
            }
            sections.add(new Section(first, last, bounds.inflate(.25)));
            for (int i = first; i < last;) {
                int next = Math.min(i + 4, last);
                if (!straight(points, i, next) || old != null && !straight(old.points(), i, next)) next = i + 1;
                coarseEnd[i] = next;
                i = next;
            }
        }
        return new Geometry(strand, old, sections, coarseEnd);
    }

    private static boolean straight(List<Vec3> points, int first, int last) {
        for (int i = first + 1; i < last; i++) {
            var chord = points.get(first).lerp(points.get(last), (double)(i - first) / (last - first));
            if (points.get(i).distanceToSqr(chord) > .125 * .125) return false;
        }
        return true;
    }

    private static Vec3 sample(Geometry geometry, int index, double fraction) {
        var current = geometry.strand.points().get(index);
        return geometry.old == null ? current : geometry.old.points().get(index).lerp(current, fraction);
    }

    private static Vec3 anchor(SubLevelContainer plots, TetherSync.Anchor anchor, Vec3 fallback) {
        if (anchor.plot() == null) return anchor.local();
        return plots != null && plots.getSubLevel(anchor.plot()) instanceof ClientSubLevel plot
            ? plot.renderPose().transformPosition(anchor.local()) : fallback;
    }

    private static void drawSegment(PoseStack.Pose pose, VertexConsumer vertices, Vec3 a, Vec3 b,
                                    double width, boolean cap, boolean hovered, int light) {
        if (a.distanceToSqr(b) < 1e-8) return;
        // UV direction and basis are functions of geometry, independent of which
        // end owns or was selected first.
        if (a.x > b.x || a.x == b.x && (a.y > b.y || a.y == b.y && a.z > b.z)) {
            var end = b;
            b = a;
            a = end;
        }
        var along = b.subtract(a).normalize();
        var reference = Math.abs(along.y) > .9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        var side = reference.cross(along).normalize();
        var up = along.cross(side);
        var topRight = side.add(up).scale(width);
        var topLeft = up.subtract(side).scale(width);
        var bottomLeft = topRight.reverse();
        var bottomRight = topLeft.reverse();
        int color = hovered ? 0xffebfaff : -1;
        face(pose, vertices, a, b, topRight, topLeft, up, color, light);
        face(pose, vertices, a, b, topLeft, bottomLeft, side.reverse(), color, light);
        face(pose, vertices, a, b, bottomLeft, bottomRight, up.reverse(), color, light);
        face(pose, vertices, a, b, bottomRight, topRight, side, color, light);
        if (cap) {
            cap(pose, vertices, a, topRight, topLeft, bottomLeft, bottomRight, along.reverse(), color, light);
            cap(pose, vertices, b, topLeft, topRight, bottomRight, bottomLeft, along, color, light);
        }
    }

    private static void face(PoseStack.Pose pose, VertexConsumer out, Vec3 start, Vec3 end,
                             Vec3 a, Vec3 b, Vec3 normal, int color, int light) {
        vertex(pose, out, start.add(a), normal, .375f, 0, color, light);
        vertex(pose, out, end.add(a), normal, .375f, 1, color, light);
        vertex(pose, out, end.add(b), normal, .625f, 1, color, light);
        vertex(pose, out, start.add(b), normal, .625f, 0, color, light);
    }

    private static void cap(PoseStack.Pose pose, VertexConsumer out, Vec3 center,
                            Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 normal, int color, int light) {
        vertex(pose, out, center.add(a), normal, .375f, .375f, color, light);
        vertex(pose, out, center.add(b), normal, .625f, .375f, color, light);
        vertex(pose, out, center.add(c), normal, .625f, .625f, color, light);
        vertex(pose, out, center.add(d), normal, .375f, .625f, color, light);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Vec3 position, Vec3 normal,
                               float u, float v, int color, int light) {
        out.addVertex(pose.pose(), (float)position.x, (float)position.y, (float)position.z).setColor(color).setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
    }

    record PlacementPreview(Vec3 first, Vec3 second, boolean inRange, boolean attachable) {}

    static PlacementPreview placementPreview(Level level, ItemStack held, BlockHitResult hit) {
        if (!SteelTethers.isSteelTether(held) || hit.getType() != HitResult.Type.BLOCK) return null;
        var start = SteelTethers.pendingStart(level, held);
        if (start == null) return null;
        var first = project(level, start, start.getCenter());
        var target = hit.getBlockPos();
        var hitWorld = project(level, target, hit.getLocation());
        double range = SteelTethers.placementRange();
        boolean inRange = first.distanceToSqr(hitWorld) < range * range;
        boolean attachable = inRange && !start.equals(target) && !attached(level, target)
            && (SteelTethers.simulatedLoaded() ? SimulatedTetherClient.canAttach(level, start, target)
                : level.getBlockState(target).getBlock() instanceof SteelTetherAnchor);
        if (attachable) return new PlacementPreview(first, project(level, target, target.getCenter()), true, true);
        var end = inRange ? null : first.add(hitWorld.subtract(first).normalize().scale(range - .5));
        return new PlacementPreview(first, end, inRange, false);
    }

    private static void drawPlacementPreview(RenderLevelStageEvent event, Minecraft client) {
        var player = client.player;
        var level = client.level;
        if (player == null || level == null || client.screen != null || !(client.hitResult instanceof BlockHitResult hit)) return;
        for (var hand : InteractionHand.values()) {
            var preview = placementPreview(level, player.getItemInHand(hand), hit);
            if (preview == null) continue;
            var camera = event.getCamera().getPosition();
            var buffers = client.renderBuffers().bufferSource();
            var boxes = buffers.getBuffer(RenderType.debugFilledBox());
            float red = preview.attachable() ? .55f : 1f;
            float green = preview.attachable() ? .85f : preview.inRange() ? .58f : .19f;
            float blue = preview.attachable() ? .22f : .12f;
            var first = preview.first().subtract(camera);
            var second = preview.second() == null ? null : preview.second().subtract(camera);
            marker(event.getPoseStack(), boxes, first, 1d / 6, red, green, blue);
            if (second != null) marker(event.getPoseStack(), boxes, second, 1d / 6, red, green, blue);
            if (preview.attachable() && second != null) {
                double distance = first.distanceTo(second);
                int stride = Math.max(1, (int)Math.ceil(distance / 96));
                var delta = first.subtract(second).normalize();
                for (int i = stride; i < (int) distance; i += stride) {
                    marker(event.getPoseStack(), boxes, second.add(delta.scale(i)),
                        1d / 16, red, green, blue);
                }
            }
            buffers.endBatch(RenderType.debugFilledBox());
            break;
        }
    }

    private static Vec3 project(Level level, BlockPos storage, Vec3 pos) {
        return Sable.HELPER.getContaining(level, storage) instanceof ClientSubLevel plot
            ? plot.renderPose().transformPosition(pos) : pos;
    }

    private static void marker(PoseStack poses, VertexConsumer boxes, Vec3 point, double radius,
                               float red, float green, float blue) {
        LevelRenderer.addChainedFilledBoxVertices(poses, boxes, point.x - radius, point.y - radius, point.z - radius,
            point.x + radius, point.y + radius, point.z + radius, red, green, blue, 1);
    }
}
