package space.sableorbit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.golem.core.client.Frames;
import dev.golem.core.render.CameraInfo;
import dev.golem.core.render.LineRenderTypes;
import dev.golem.core.render.SubLevelPoses;
import dev.golem.core.render.WorldEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
final class StationBuilderOverlay {
    private static final int[][] RADIUS_COLORS = {
        {50, 205, 255}, {255, 176, 62}, {157, 129, 255}, {77, 232, 142},
        {255, 110, 146}, {231, 232, 106}, {105, 166, 255}, {236, 160, 236}
    };
    private static StationBuilder.Overlay state;

    private StationBuilderOverlay() {}

    @SubscribeEvent static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> WorldEffects.onBegin(StationBuilderOverlay::submit));
    }

    @SubscribeEvent static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        StationSalvageRenderer.register(event);
    }

    static void receive(StationBuilder.Overlay packet) { state = packet; }

    private static void submit(CameraInfo camera) {
        var client = Minecraft.getInstance();
        if (state == null || client.level == null || client.player == null || client.options.hideGui
            || !client.level.dimension().location().equals(state.dimension())
            || (!client.player.getMainHandItem().is(StationBuilder.WAND.get())
                && !client.player.getOffhandItem().is(StationBuilder.WAND.get()))) return;
        var data = state.data();
        var assembly = data.getList("AssemblyParts", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < assembly.size(); i++) {
            var part = assembly.getCompound(i);
            var first = BlockPos.of(part.getLong("Min"));
            var relative = BlockPos.of(part.getLong("Max")).subtract(first);
            if (relative.getX() < 0 || relative.getY() < 0 || relative.getZ() < 0) continue;
            boolean focused = part.getBoolean("Focus");
            box(camera, first, new AABB(0, 0, 0, relative.getX() + 1, relative.getY() + 1, relative.getZ() + 1),
                focused ? .25f : .55f, focused ? 1 : .68f, .82f);
        }
        for (long endpoint : data.getLongArray("Endpoints")) {
            box(camera, BlockPos.of(endpoint), unitBox(), 1, .88f, .28f);
        }
        var ghost = data.getList("Ghost", net.minecraft.nbt.Tag.TAG_DOUBLE);
        if (ghost.size() == 24) {
            var points = new Vec3[8];
            for (int i = 0; i < points.length; i++)
                points[i] = new Vec3(ghost.getDouble(i * 3), ghost.getDouble(i * 3 + 1), ghost.getDouble(i * 3 + 2)).subtract(camera.pos);
            WorldEffects.submit(new PoseStack(), LineRenderTypes.lines(2), 2, (matrix, lines) -> {
                for (int i = 0; i < 8; i++) for (int axis = 1; axis <= 4; axis <<= 1)
                    if ((i & axis) == 0) line(matrix, lines, points[i], points[i | axis], 120, 252, 177, 240);
            });
        }
        if (data.contains("First")) {
            var first = BlockPos.of(data.getLong("First"));
            var second = data.contains("Second") ? BlockPos.of(data.getLong("Second")) : first;
            var relative = second.subtract(first);
            box(camera, first, new AABB(Math.min(0, relative.getX()), Math.min(0, relative.getY()), Math.min(0, relative.getZ()),
                Math.max(0, relative.getX()) + 1, Math.max(0, relative.getY()) + 1, Math.max(0, relative.getZ()) + 1), .25f, .8f, 1);
        }
        if (data.contains("Mark")) box(camera, BlockPos.of(data.getLong("Mark")), unitBox(), 1, .73f, .16f);
        if (!data.contains("Trigger")) return;
        var trigger = BlockPos.of(data.getLong("Trigger"));
        var radii = data.getIntArray("Radii");
        var links = new ArrayList<Vec3>();
        var center = new Vec3(.5, .5, .5);
        for (long location : data.getLongArray("Targets")) {
            var target = BlockPos.of(location);
            links.add(Vec3.atLowerCornerOf(target.subtract(trigger)).add(center));
            box(camera, target, unitBox(), .4f, .95f, .53f);
        }
        var pose = pose(camera, trigger);
        WorldEffects.submit(pose, LineRenderTypes.lines(2), 2, (matrix, lines) -> {
            for (int i = 0; i < radii.length; i++) drawRadius(matrix, lines, center, radii[i], RADIUS_COLORS[i % RADIUS_COLORS.length]);
            for (var end : links) line(matrix, lines, center, end, 108, 239, 139, 230);
        });
    }

    private static void drawRadius(PoseStack.Pose pose, VertexConsumer lines, Vec3 center, float radius, int[] color) {
        int sections = 36;
        for (int i = 0; i < sections; i++) {
            double a = 2 * Math.PI * i / sections;
            double b = 2 * Math.PI * (i + 1) / sections;
            double x = radius * Math.cos(a);
            double y = radius * Math.sin(a);
            double nextX = radius * Math.cos(b);
            double nextY = radius * Math.sin(b);
            line(pose, lines, center.add(x, 0, y), center.add(nextX, 0, nextY), color[0], color[1], color[2], 205);
            line(pose, lines, center.add(x, y, 0), center.add(nextX, nextY, 0), color[0], color[1], color[2], 155);
            line(pose, lines, center.add(0, x, y), center.add(0, nextX, nextY), color[0], color[1], color[2], 155);
        }
    }

    private static void line(PoseStack.Pose pose, VertexConsumer lines, Vec3 from, Vec3 to, int r, int g, int b, int alpha) {
        var direction = to.subtract(from).normalize();
        if (direction.equals(Vec3.ZERO)) return;
        for (var point : List.of(from, to)) {
            lines.addVertex(pose, (float)point.x, (float)point.y, (float)point.z).setColor(r, g, b, alpha)
                .setNormal(pose, (float)direction.x, (float)direction.y, (float)direction.z);
        }
    }

    private static AABB unitBox() { return new AABB(0, 0, 0, 1, 1, 1).inflate(.015); }

    private static void box(CameraInfo camera, BlockPos anchor, AABB box, float red, float green, float blue) {
        var pose = pose(camera, anchor);
        WorldEffects.submit(pose, LineRenderTypes.lines(2), 2, (matrix, lines) ->
            LevelRenderer.renderLineBox(pose, lines, box, red, green, blue, .95f));
    }

    private static PoseStack pose(CameraInfo camera, BlockPos anchor) {
        var pose = new PoseStack();
        SubLevelPoses.around(pose, Minecraft.getInstance().level, anchor, camera.pos, Frames.partialTick());
        return pose;
    }
}
