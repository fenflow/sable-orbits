package space.sableorbit;

import com.hbm.client.model.WavefrontObj;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.golem.core.render.gem.Geometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;

final class DockingDoorRenderer implements BlockEntityRenderer<DockingDoorTile> {
    private record Mesh(float[] vertices, int[] indices, ResourceLocation sprite) {
        static Mesh load(int size) {
            var panel = WavefrontObj.load(id("models/block/docking_door_" + size + ".obj")).material("Panel");
            return new Mesh(panel.vertices(), panel.indices(), id("block/door_moving_" + size));
        }

        private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("sableorbits", path); }
    }

    // The renderer is recreated on resource reload. Build the panel before it is visible.
    private final Mesh small = Mesh.load(40), large = Mesh.load(50);
    private final float[][] clipped = new float[4][Geometry.FLOATS_PER_VERTEX];

    @Override public AABB getRenderBoundingBox(DockingDoorTile tile) {
        var state = tile.getBlockState();
        int width = ((DockingDoorBlock)state.getBlock()).width();
        var last = DockingPortBlock.sectionOffset(state, width * width - 1);
        return new AABB(tile.getBlockPos()).minmax(new AABB(tile.getBlockPos().offset(last)));
    }

    @Override public void render(DockingDoorTile tile, float partial, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
        float progress = tile.progress(partial);
        if (progress >= 1) return;
        var state = tile.getBlockState();
        var block = (DockingDoorBlock)state.getBlock();
        var mesh = block.size() == 40 ? small : large;
        var sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(mesh.sprite);
        var diagonal = DockingPortBlock.sectionOffset(state, block.width() * block.width() - 1);
        float rise = (block.width() - 1) * progress;
        pose.pushPose();
        pose.translate((1 + diagonal.getX()) * .5, (1 + diagonal.getY()) * .5, (1 + diagonal.getZ()) * .5);
        pose.mulPose(modelRotation(state));
        pose.translate(0, rise, 0);
        float top = progress <= 0 ? Float.POSITIVE_INFINITY : (block.width() - 2) * .5f - rise;
        drawPanel(mesh, top, pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), sprite, light, overlay);
        pose.popPose();
    }

    static Quaternionf modelRotation(BlockState state) {
        var face = state.getValue(DockingPortBlock.FACING);
        if (!face.getAxis().isVertical()) return new Quaternionf().rotationY(-face.toYRot() * Mth.DEG_TO_RAD);
        return new Quaternionf().rotationY(-Mth.HALF_PI * state.getValue(DockingPortBlock.FOOTPRINT_ROTATION).ordinal())
            .rotateX(face == Direction.UP ? -Mth.HALF_PI : Mth.HALF_PI);
    }

    // Clip against the header so the panel retracts into the rim without showing through the roof.
    private void drawPanel(Mesh mesh, float top, PoseStack.Pose pose, VertexConsumer out, TextureAtlasSprite sprite,
                           int light, int overlay) {
        var vertices = mesh.vertices;
        var indices = mesh.indices;
        int stride = Geometry.FLOATS_PER_VERTEX;
        for (int i = 0; i < indices.length; i += 3) {
            int first = indices[i] * stride, second = indices[i + 1] * stride, third = indices[i + 2] * stride;
            if (vertices[first + 1] <= top && vertices[second + 1] <= top && vertices[third + 1] <= top) {
                emit(vertices, first, pose, out, sprite, light, overlay);
                emit(vertices, second, pose, out, sprite, light, overlay);
                emit(vertices, third, pose, out, sprite, light, overlay);
                emit(vertices, third, pose, out, sprite, light, overlay);
                continue;
            }
            if (vertices[first + 1] > top && vertices[second + 1] > top && vertices[third + 1] > top) continue;
            int count = 0;
            int a = third;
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
            for (int j = 0; j < 4; j++) emit(clipped[Math.min(j, count - 1)], 0, pose, out, sprite, light, overlay);
        }
    }

    private static void emit(float[] v, int i, PoseStack.Pose pose, VertexConsumer out, TextureAtlasSprite sprite,
                             int light, int overlay) {
        out.addVertex(pose, v[i], v[i + 1], v[i + 2]).setColor(-1)
            .setUv(sprite.getU(v[i + 3]), sprite.getV(v[i + 4])).setOverlay(overlay).setLight(light)
            .setNormal(pose, v[i + 5], v[i + 6], v[i + 7]);
    }
}
