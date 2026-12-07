package space.sableorbit.mixin;

import com.simibubi.create.AllTags;
import dev.simulated_team.simulated.index.SimTags;
import foundry.veil.api.network.handler.ServerPacketContext;
import net.minecraft.server.level.ServerPlayer;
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
@Mixin(targets = "dev.simulated_team.simulated.network.packets.RopeBreakPacket", remap = false)
abstract class SimulatedTetherPacketsMixin {
    @Shadow @Final private UUID uuid;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void sableorbits$cutSteel(ServerPacketContext context, CallbackInfo callback) {
        ServerPlayer player = context.player();
        var held = player.getMainHandItem();
        boolean cutting = held.is(SimTags.Items.DESTROYS_ROPE)
            || player.isShiftKeyDown() && AllTags.AllItemTags.CHAIN_RIDEABLE.matches(held);
        if (SteelTethers.cutFromPlayer(player, uuid, cutting) || !SteelTethers.allowsSimulatedCut(player, uuid)) callback.cancel();
    }
}
