package space.sableorbit.mixin;

import com.simibubi.create.AllTags;
import foundry.veil.api.network.handler.ServerPacketContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.SteelTethers;

import java.util.UUID;

@Pseudo
@Mixin(targets = "dev.simulated_team.simulated.network.packets.RopeRidingPacket", remap = false)
abstract class SimulatedTetherRideMixin {
    @Shadow @Final private UUID uuid;
    @Shadow @Final private boolean stop;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void sableorbits$checkSteelRide(ServerPacketContext context, CallbackInfo callback) {
        if (stop) return;
        var player = context.player();
        if (!SteelTethers.allowsSimulatedRide(player, uuid, AllTags.AllItemTags.CHAIN_RIDEABLE.matches(player.getMainHandItem()))) {
            callback.cancel();
        }
    }
}
