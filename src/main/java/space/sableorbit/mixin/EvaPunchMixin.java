package space.sableorbit.mixin;

import dev.ryanhcode.sable.network.packets.tcp.ServerboundPunchSubLevelPacket;
import foundry.veil.api.network.handler.PacketContext;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.EvaPunch;

@Mixin(value = ServerboundPunchSubLevelPacket.class, remap = false)
abstract class EvaPunchMixin {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void sableorbits$freePunch(PacketContext context, CallbackInfo callback) {
        if (context.player() instanceof ServerPlayer player && EvaPunch.active(player)) {
            // Replace Sable's grounded push, including the two-deck reaction impulse.
            callback.cancel();
            EvaPunch.punch(player, ((ServerboundPunchSubLevelPacket)(Object)this).punchedBlock());
        }
    }
}
