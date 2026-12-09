package space.sableorbit;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.SableConfig;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.index.SableAttributes;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The player is a free body in EVA, even during a brief contact with a deck. */
public final class EvaPunch {
    // Two iron blocks in Sable's mass scale. Keep pushes on small station modules
    // above Rapier's substep precision at the normal orbital spawn coordinates.
    static final double PLAYER_MASS = 8;

    public static boolean active(Player player) {
        return player.getMainHandItem().isEmpty() && Attitude.free(player);
    }

    public static void punch(ServerPlayer player, BlockPos target) {
        var level = player.serverLevel();
        if (!active(player) || !player.isAlive() || !level.hasChunkAt(target)
                || player.blockActionRestricted(level, target, player.gameMode.getGameModeForPlayer())
                || player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())
                || !(Sable.HELPER.getContaining(level, target) instanceof ServerSubLevel plot) || plot.isRemoved()) return;
        // Reconstruct the contact from the server's accepted orientation. Sable's clip
        // resolves occlusion across decks and returns the struck plot's storage coordinates.
        var eye = player.getEyePosition();
        var direction = Attitude.forward(Attitude.freeLook(player)).normalize();
        var hit = level.clip(new ClipContext(eye, eye.add(direction.scale(player.blockInteractionRange())),
            ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(target)) return;
        var mass = plot.getMassTracker();
        if (mass == null || mass.isInvalid() || !Double.isFinite(mass.getMass()) || mass.getMass() <= 0) return;
        var body = RigidBodyHandle.of(plot);
        var physics = SubLevelPhysicsSystem.get(level);
        if (body == null || !body.isValid() || physics == null) return;
        var strength = player.getAttribute(SableAttributes.PUNCH_STRENGTH);
        if (strength == null) return;
        double speed = strength.getValue() * SableConfig.SUB_LEVEL_PUNCH_STRENGTH_MULTIPLIER.getAsDouble();
        if (!Double.isFinite(speed) || speed <= 0) return;
        int cooldown = SableAttributes.getPushCooldownTicks(player);
        if (!physics.tryPunch(player.getUUID(), cooldown)) return;
        if (cooldown > 0) player.getCooldowns().addCooldown(player.getMainHandItem().getItem(), cooldown);
        // Split the separation speed by reduced mass. Both receive the same momentum
        // and the recoil approaches the configured speed as hull mass increases.
        double impulse = speed / (1 / PLAYER_MASS + 1 / mass.getMass());
        physics.getPipeline().wakeUp(plot);
        body.applyImpulseAtPoint(hit.getLocation(), plot.logicalPose().transformNormalInverse(direction).scale(impulse));
        var recoil = direction.scale(-impulse / PLAYER_MASS / 20);
        player.addDeltaMovement(recoil);
        PacketDistributor.sendToPlayer(player, new Recoil(level.dimension().location(), recoil));
    }

    // A vanilla absolute velocity packet would overwrite the pilot's local steering.
    private record Recoil(ResourceLocation dimension, Vec3 delta) implements CustomPacketPayload {
        static final Type<Recoil> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("sableorbits", "eva_recoil"));
        @Override public Type<Recoil> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        StreamCodec<RegistryFriendlyByteBuf, Recoil> codec = StreamCodec.of(
            (buf, recoil) -> { buf.writeResourceLocation(recoil.dimension); buf.writeVec3(recoil.delta); },
            buf -> new Recoil(buf.readResourceLocation(), buf.readVec3()));
        event.registrar("1").playToClient(Recoil.TYPE, codec, (packet, context) -> {
            var player = context.player();
            if (player.level().dimension().location().equals(packet.dimension) && Attitude.free(player))
                player.addDeltaMovement(packet.delta);
        });
    }
}
