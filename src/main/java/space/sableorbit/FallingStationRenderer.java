package space.sableorbit;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FallingStationRenderer extends EntityRenderer<FallingStation> {
    private final BlockRenderDispatcher blocks;

    private FallingStationRenderer(EntityRendererProvider.Context context) {
        super(context);
        blocks = context.getBlockRenderDispatcher();
    }

    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FallingStations.TYPE.get(), FallingStationRenderer::new);
    }

    @Override public void render(FallingStation station, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        for (var cell : station.appearance) {
            pose.pushPose();
            pose.translate(cell.offset().getX() - .5, cell.offset().getY(), cell.offset().getZ() - .5);
            blocks.renderSingleBlock(cell.state(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        super.render(station, yaw, partialTick, pose, buffers, light);
    }

    @Override public ResourceLocation getTextureLocation(FallingStation station) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
