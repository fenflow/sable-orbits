package space.sableorbit.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import space.sableorbit.TriggerDisguise;

@Mixin(BlockRenderDispatcher.class)
public abstract class TriggerDisguiseBreakingMixin {
    @ModifyVariable(method = "renderBreakingTexture(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;"
        + "Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;"
        + "Lnet/neoforged/neoforge/client/model/data/ModelData;)V", at = @At("HEAD"), argsOnly = true)
    private BlockState sableorbits$shadowCrack(BlockState state, BlockState ignored, BlockPos pos, BlockAndTintGetter level,
                                              PoseStack pose, VertexConsumer vertices, ModelData data) {
        var disguise = TriggerDisguise.at(state, level, pos);
        return disguise == null ? state : disguise;
    }
}
