package space.sableorbit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

final class StationSalvageRenderer implements BlockEntityRenderer<StationSalvage.Tile> {
    private record Preview(BlockState state, BlockEntity entity) {}
    private record PileSlot(double x, double z, float angle) {}

    private static final List<PileSlot> PILE_SLOTS = List.of(
        new PileSlot(.33, .37, -16), new PileSlot(.66, .44, 22), new PileSlot(.47, .67, 7));

    private final BlockEntityRendererProvider.Context context;
    private final WeakHashMap<StationSalvage.Tile, Preview> previews = new WeakHashMap<>();
    private final Set<Block> failedRenderers = new HashSet<>();

    private StationSalvageRenderer(BlockEntityRendererProvider.Context context) { this.context = context; }

    static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(StationSalvage.TYPE.get(), StationSalvageRenderer::new);
    }

    @Override public AABB getRenderBoundingBox(StationSalvage.Tile tile) { return tile.renderBounds(); }
    @Override public int getViewDistance() { return 96; }

    @Override public void render(StationSalvage.Tile tile, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (tile.spent()) return;
        if (tile.getBlockState().is(StationSalvage.lootPile())) {
            renderPile(tile, pose, buffers, light, overlay);
            return;
        }
        var state = tile.visual();
        if (state == null) {
            renderItem(tile, tile.display(), partialTick, pose, buffers, light, overlay);
            return;
        }
        var renderShape = state.getRenderShape();
        if (renderShape == RenderShape.MODEL) {
            context.getBlockRenderDispatcher().renderSingleBlock(state, pose, buffers, light, overlay);
        }
        if (renderShape == RenderShape.INVISIBLE || !(state.getBlock() instanceof EntityBlock owner) || !state.hasBlockEntity()) return;
        if (renderNative(tile, state, owner, partialTick, pose, buffers, light, overlay)) return;
        if (renderShape == RenderShape.ENTITYBLOCK_ANIMATED) renderItem(tile, new ItemStack(state.getBlock()), partialTick, pose, buffers, light, overlay);
    }

    private void renderPile(StationSalvage.Tile tile, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var display = tile.display();
        if (display.isEmpty()) return;
        var companions = tile.pileCompanions();
        var renderer = context.getItemRenderer();
        for (int index = 0; index < PILE_SLOTS.size(); index++) {
            var stack = index > 0 && index <= companions.size() ? companions.get(index - 1) : display;
            var slot = PILE_SLOTS.get(index);
            var model = renderer.getModel(stack, tile.getLevel(), null, index);
            boolean solidModel = model.isGui3d();
            float scale = solidModel ? .33F : .44F;
            double height = solidModel ? scale / 2 : .022;
            pose.pushPose();
            pose.translate(slot.x(), height + index * .009, slot.z());
            pose.mulPose(Axis.YP.rotationDegrees(slot.angle()));
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.scale(scale, scale, scale);
            renderer.render(stack, ItemDisplayContext.NONE, false, pose, buffers, light, overlay, model);
            pose.popPose();
        }
    }

    private boolean renderNative(StationSalvage.Tile tile, BlockState state, EntityBlock owner, float partialTick,
                                 PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (failedRenderers.contains(state.getBlock())) return false;
        var checkpoint = new PoseStack();
        checkpoint.last().pose().set(pose.last().pose());
        checkpoint.last().normal().set(pose.last().normal());
        try {
            var preview = previews.get(tile);
            if (preview == null || preview.state() != state) {
                // Only the renderer sees this fresh client-side tile. It never enters the world or ticks.
                var entity = owner.newBlockEntity(tile.getBlockPos(), state);
                if (entity != null && tile.getLevel() != null) entity.setLevel(tile.getLevel());
                preview = new Preview(state, entity);
                previews.put(tile, preview);
            }
            if (preview.entity() == null) return false;
            var renderer = context.getBlockEntityRenderDispatcher().getRenderer(preview.entity());
            if (renderer == null) return false;
            renderer.render(preview.entity(), partialTick, checkpoint, buffers, light, overlay);
            return true;
        } catch (RuntimeException exception) {
            failedRenderers.add(state.getBlock());
            LogUtils.getLogger().warn("Could not render captured salvage block {}", state.getBlock(), exception);
            return false;
        }
    }

    private void renderItem(StationSalvage.Tile tile, ItemStack display, float partialTick, PoseStack pose,
                            MultiBufferSource buffers, int light, int overlay) {
        if (display.isEmpty()) return;
        var level = tile.getLevel();
        float time = (level == null ? 0 : level.getGameTime() % 3600) + partialTick;
        int offset = Math.floorMod(tile.getBlockPos().hashCode(), 360);
        double bob = Math.sin((time + offset) * Math.PI / 20) * .035;
        pose.pushPose();
        pose.translate(.5, .18 + bob, .5);
        pose.mulPose(Axis.YP.rotationDegrees(time * 3 + offset));
        context.getItemRenderer().renderStatic(display, ItemDisplayContext.GROUND, light, overlay, pose, buffers, level, 0);
        pose.popPose();
    }
}
