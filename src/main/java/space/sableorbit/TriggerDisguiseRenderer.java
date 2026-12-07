package space.sableorbit;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT)
public final class TriggerDisguiseRenderer implements BlockEntityRenderer<StationTrigger.Tile> {
    private final BlockEntityRendererProvider.Context context;
    private final RandomSource random = RandomSource.create();

    private TriggerDisguiseRenderer(BlockEntityRendererProvider.Context context) { this.context = context; }

    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(StationBuilder.TRIGGER_TILE.get(), TriggerDisguiseRenderer::new);
    }

    @Override public int getViewDistance() { return 256; }

    @Override public void render(StationTrigger.Tile tile, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var level = tile.getLevel();
        var state = tile.disguise();
        if (level == null || state == null) return;
        var pos = tile.getBlockPos();
        var view = new DisguiseView(level);
        var dispatcher = context.getBlockRenderDispatcher();
        var model = dispatcher.getBlockModel(state);
        var modelData = model.getModelData(view, pos, state, ModelData.EMPTY);
        long seed = state.getSeed(pos);
        random.setSeed(seed);
        for (var layer : model.getRenderTypes(state, random, modelData)) {
            var target = buffers.getBuffer(RenderTypeHelper.getEntityRenderType(layer, false));
            dispatcher.getModelRenderer().tesselateBlock(view, model, state, pos, pose, target, true,
                random, seed, overlay, modelData, layer);
        }
    }

    private record DisguiseView(Level level) implements BlockAndTintGetter {
        @Override public BlockState getBlockState(BlockPos pos) {
            var state = level.getBlockState(pos);
            var disguise = TriggerDisguise.at(state, level, pos);
            return disguise == null ? state : disguise;
        }

        @Override public BlockEntity getBlockEntity(BlockPos pos) {
            var tile = level.getBlockEntity(pos);
            return tile instanceof StationTrigger.Tile trigger && trigger.disguise() != null ? null : tile;
        }

        @Override public FluidState getFluidState(BlockPos pos) { return level.getFluidState(pos); }
        @Override public int getHeight() { return level.getHeight(); }
        @Override public int getMinBuildHeight() { return level.getMinBuildHeight(); }
        @Override public float getShade(Direction face, boolean shade) { return level.getShade(face, shade); }
        @Override public LevelLightEngine getLightEngine() { return level.getLightEngine(); }
        @Override public int getBlockTint(BlockPos pos, ColorResolver color) { return level.getBlockTint(pos, color); }
    }
}
