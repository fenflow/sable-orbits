package space.sableorbit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FallingStationRenderer extends EntityRenderer<FallingStation> {
    private final BlockRenderDispatcher blocks;
    private record Face(BakedQuad quad, float red, float green, float blue) {}
    private record Mesh(List<FallingStation.Cell> appearance, Map<RenderType, List<Face>> layers,
                        List<FallingStation.Cell> dynamic) {}
    // Resource reload recreates this renderer and its sprite-dependent meshes.
    private final WeakHashMap<FallingStation, Mesh> meshes = new WeakHashMap<>();

    private FallingStationRenderer(EntityRendererProvider.Context context) {
        super(context);
        blocks = context.getBlockRenderDispatcher();
    }

    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FallingStations.TYPE.get(), FallingStationRenderer::new);
    }

    @Override public void render(FallingStation station, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        var mesh = meshes.get(station);
        if (mesh == null || mesh.appearance != station.appearance) {
            mesh = bake(station.appearance);
            meshes.put(station, mesh);
        }
        for (var layer : mesh.layers.entrySet()) {
            var vertices = buffers.getBuffer(layer.getKey());
            for (var face : layer.getValue())
                vertices.putBulkData(pose.last(), face.quad, face.red, face.green, face.blue, 1, light, OverlayTexture.NO_OVERLAY);
        }
        for (var cell : mesh.dynamic) {
            pose.pushPose();
            pose.translate(cell.offset().getX() - .5, cell.offset().getY(), cell.offset().getZ() - .5);
            blocks.renderSingleBlock(cell.state(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        super.render(station, yaw, partialTick, pose, buffers, light);
    }

    private Mesh bake(List<FallingStation.Cell> appearance) {
        var opaque = new HashSet<BlockPos>();
        for (var cell : appearance) {
            var state = cell.state();
            if (state.getRenderShape() == RenderShape.MODEL && !state.getBlock().hasDynamicShape()
                    && state.isSolidRender(EmptyBlockGetter.INSTANCE, cell.offset())
                    && blocks.getBlockModel(state).getClass() == SimpleBakedModel.class) opaque.add(cell.offset());
        }
        var layers = new LinkedHashMap<RenderType, List<Face>>();
        var dynamic = new ArrayList<FallingStation.Cell>();
        var random = RandomSource.create(42);
        var colors = Minecraft.getInstance().getBlockColors();
        for (var cell : appearance) {
            var state = cell.state();
            if (state.getRenderShape() == RenderShape.INVISIBLE) continue;
            var model = blocks.getBlockModel(state);
            // Custom models can choose geometry at render time. Preserve the dispatcher's native path.
            if (state.getRenderShape() != RenderShape.MODEL || model.getClass() != SimpleBakedModel.class) {
                dynamic.add(cell);
                continue;
            }
            var pos = cell.offset();
            var translate = QuadTransformers.applying(new Transformation(new Matrix4f().translation(
                pos.getX() - .5f, pos.getY(), pos.getZ() - .5f)));
            var tint = colors.getColor(state, null, null, 0);
            random.setSeed(42);
            for (var layer : model.getRenderTypes(state, random, ModelData.EMPTY)) {
                var faces = layers.computeIfAbsent(RenderTypeHelper.getEntityRenderType(layer, false), key -> new ArrayList<>());
                for (var side : Direction.values()) {
                    if (opaque.contains(pos.relative(side))) continue;
                    random.setSeed(42);
                    for (var quad : model.getQuads(state, side, random, ModelData.EMPTY, layer))
                        faces.add(face(translate.process(quad), tint));
                }
                random.setSeed(42);
                for (var quad : model.getQuads(state, null, random, ModelData.EMPTY, layer))
                    faces.add(face(translate.process(quad), tint));
            }
        }
        return new Mesh(appearance, layers, dynamic);
    }

    private static Face face(BakedQuad quad, int tint) {
        if (!quad.isTinted()) return new Face(quad, 1, 1, 1);
        return new Face(quad, (tint >> 16 & 255) / 255f, (tint >> 8 & 255) / 255f, (tint & 255) / 255f);
    }

    @Override public ResourceLocation getTextureLocation(FallingStation station) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
