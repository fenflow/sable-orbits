package space.sableorbit.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.VentSeals;

@Mixin(targets = "com.ntmspace.atmosphere.AtmosphereHandler$1", remap = false)
abstract class AtmosphereTopologyMixin {
    @Inject(method = "onChange", at = @At("HEAD"), cancellable = true)
    private void frameChanged(ServerLevel level, BlockPos pos, BlockState previous, BlockState state, CallbackInfo ci) {
        if (VentSeals.unchangedDoorSeal(previous, state)) ci.cancel();
        else VentSeals.queueFrameChanges(level, pos);
    }
}
