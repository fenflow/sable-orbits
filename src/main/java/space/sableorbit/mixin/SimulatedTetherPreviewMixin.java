package space.sableorbit.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import space.sableorbit.TetherRenderer;

@Pseudo
@Mixin(targets = "dev.simulated_team.simulated.content.items.rope.RopeItem.ClientRopeItemHandler", remap = false)
abstract class SimulatedTetherPreviewMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Ldev/simulated_team/simulated/content/items/rope/RopeItem/RopeItem;isValidRopeAttachment(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean previewFreeAttachment(Level level, BlockPos pos, Operation<Boolean> original) {
        return original.call(level, pos) && !TetherRenderer.attached(level, pos);
    }
}
