package space.sableorbit.mixin;

import dev.simulated_team.simulated.index.SimDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import space.sableorbit.SteelTethers;

@Pseudo
@Mixin(targets = "dev.simulated_team.simulated.content.items.rope.RopeItem.RopeItem", remap = false)
abstract class SimulatedRopeItemMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void sableorbits$checkAnchorPermissions(UseOnContext context, CallbackInfoReturnable<InteractionResult> callback) {
        if (!(context.getLevel() instanceof ServerLevel server) || context.getPlayer() == null || context.getPlayer().isShiftKeyDown()) return;
        var start = context.getItemInHand().get(SimDataComponents.ROPE_FIRST_CONNECTION);
        var end = context.getClickedPos();
        if ((SteelTethers.isSteelAnchor(server, end) || start != null && SteelTethers.isSteelAnchor(server, start))
                && (!SteelTethers.mayChangeAnchor(server, context.getPlayer(), end)
                    || start != null && !SteelTethers.mayChangeAnchor(server, context.getPlayer(), start))) {
            callback.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Inject(method = "isValidRopeAttachment", at = @At("RETURN"), cancellable = true)
    private static void sableorbits$checkSteelTether(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
        if (callback.getReturnValueZ() && level instanceof ServerLevel server && SteelTethers.occupied(server, pos)) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "attachRope", at = @At("HEAD"), cancellable = true)
    private void sableorbits$avoidSharedEndpoints(Level level, BlockPos start, BlockPos end, boolean consumesItem,
                                                 CallbackInfoReturnable<Boolean> callback) {
        if (level instanceof ServerLevel server && (SteelTethers.occupied(server, start) || SteelTethers.occupied(server, end))) {
            callback.setReturnValue(false);
        }
    }

}
