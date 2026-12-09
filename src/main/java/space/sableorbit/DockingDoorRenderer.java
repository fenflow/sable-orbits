package space.sableorbit;

import com.hbm.client.model.WavefrontObj;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.golem.core.render.gem.Geometry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

final class DockingDoorRenderer implements BlockEntityRenderer<DockingDoorTile> {
    private record Mesh(WavefrontObj model, RenderType rim, RenderType panel, Geometry moving) {
        static Mesh load(int size) {
            var obj = WavefrontObj.load(id("models/block/docking_door_" + size + ".obj"));
            return new Mesh(obj, RenderType.entityCutout(id("textures/block/door_" + size + ".png")),
                RenderType.entityCutout(id("textures/block/door_moving_" + size + ".png")), obj.material("Panel"));
        }

        private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("sableorbits", path); }
    }

    private final Map<Integer, Mesh> meshes = new HashMap<>();
    private final float[][] clipped = new float[4][Geometry.FLOATS_PER_VERTEX];

    @Override public AABB getRenderBoundingBox(DockingDoorTile tile) {
        var state = tile.getBlockState();
        int width = ((DockingDoorBlock)state.getBlock()).width();
        var last = DockingPortBlock.sectionOffset(state, width * width - 1);
        return new AABB(tile.getBlockPos()).minmax(new AABB(tile.getBlockPos().offset(last)));
    }

    @Override public void render(DockingDoorTile tile, float partial, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
        var state = tile.getBlockState();
        var block = (DockingDoorBlock)state.getBlock();
        var mesh = meshes.computeIfAbsent(block.size(), Mesh::load);
        var center = getRenderBoundingBox(tile).getCenter().subtract(Vec3.atLowerCornerOf(tile.getBlockPos()));
        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        var face = tile.facing();
        if (face.getAxis().isVertical()) {
            pose.mulPose(Axis.YP.rotationDegrees(-90 * state.getValue(DockingPortBlock.FOOTPRINT_ROTATION).ordinal()));
            pose.mulPose(Axis.XP.rotationDegrees(face == Direction.UP ? -90 : 90));
        } else pose.mulPose(Axis.YP.rotationDegrees(-face.toYRot()));
        mesh.model.renderMaterial("Rim", pose.last(), buffers.getBuffer(mesh.rim), light, overlay);
        float progress = tile.progress(partial);
        if (progress <= 0) mesh.model.renderMaterial("Panel", pose.last(), buffers.getBuffer(mesh.panel), light, overlay);
        else if (progress < 1) {
            float rise = (block.width() - 1) * progress;
            pose.translate(0, rise, 0);
            drawSliding(mesh.moving, (block.width() - 2) * .5f - rise, pose.last(), buffers.getBuffer(mesh.panel), light, overlay);
        }
        pose.popPose();
    }

    // Clip against the header so the panel retracts into the rim without showing through the roof.
    private void drawSliding(Geometry mesh, float top, PoseStack.Pose pose, VertexConsumer out, int light, int overlay) {
        var vertices = mesh.vertices();
        var indices = mesh.indices();
        int stride = Geometry.FLOATS_PER_VERTEX;
        for (int i = 0; i < indices.length; i += 3) {
            int count = 0;
            int a = indices[i + 2] * stride;
            for (int j = 0; j < 3; j++) {
                int b = indices[i + j] * stride;
                float y0 = vertices[a + 1], y1 = vertices[b + 1];
                if ((y0 <= top) != (y1 <= top)) {
                    float t = (top - y0) / (y1 - y0);
                    var cut = clipped[count++];
                    for (int k = 0; k < stride; k++) cut[k] = vertices[a + k] + t * (vertices[b + k] - vertices[a + k]);
                }
                if (y1 <= top) System.arraycopy(vertices, b, clipped[count++], 0, stride);
                a = b;
            }
            if (count < 3) continue;
            for (int j = 0; j < 4; j++) {
                var v = clipped[Math.min(j, count - 1)];
                out.addVertex(pose, v[0], v[1], v[2]).setColor(-1).setUv(v[3], v[4])
                    .setOverlay(overlay).setLight(light).setNormal(pose, v[5], v[6], v[7]);
            }
        }
    }
}
