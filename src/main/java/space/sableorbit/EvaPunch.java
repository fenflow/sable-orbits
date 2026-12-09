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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import space.sableorbit.mixin.EvaPunchCooldownAccess;

import java.util.function.Supplier;

/** The player is a free body in EVA, even during a brief contact with a deck. */
public final class EvaPunch {
    // Two iron blocks in Sable's mass scale. Keep pushes on small station modules
    // above Rapier's substep precision at the normal orbital spawn coordinates.
    static final double PLAYER_MASS = 8;
    private static final DeferredRegister<AttachmentType<?>> TYPES =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "sableorbits");
    private static final Supplier<AttachmentType<Attempt>> ATTEMPT = TYPES.register("eva_punch_attempt", () ->
        AttachmentType.builder(Attempt::new).build());

    private static final class Attempt {
        int lastTick = Integer.MIN_VALUE;
    }

    public static boolean active(Player player) {
        return player.getMainHandItem().isEmpty() && Attitude.free(player);
    }

    public static boolean handle(ServerPlayer player, BlockPos target) {
        if (!active(player)) return false;
        punch(player, target);
        return true;
    }

    private static void punch(ServerPlayer player, BlockPos target) {
        var level = player.serverLevel();
        var attempt = player.getData(ATTEMPT);
        int tick = level.getServer().getTickCount();
        if (attempt.lastTick == tick) return;
        var item = player.getMainHandItem().getItem();
        if (!player.isAlive() || player.getCooldowns().isOnCooldown(item) || !level.hasChunkAt(target)
                || player.blockActionRestricted(level, target, player.gameMode.getGameModeForPlayer())
                || !(Sable.HELPER.getContaining(level, target) instanceof ServerSubLevel plot) || plot.isRemoved()) return;

        var eye = player.getEyePosition();
        double range = player.blockInteractionRange();
        // Allow for the whole target and an overhanging outline. The clip below decides the hit.
        double reachBound = range + 2;
        if (eye.distanceToSqr(plot.logicalPose().transformPosition(target.getCenter())) > reachBound * reachBound) return;
        var strength = player.getAttribute(SableAttributes.PUNCH_STRENGTH);
        if (strength == null) return;
        double speed = strength.getValue() * SableConfig.SUB_LEVEL_PUNCH_STRENGTH_MULTIPLIER.getAsDouble();
        if (!Double.isFinite(speed) || speed <= 0) return;
        var physics = SubLevelPhysicsSystem.get(level);
        if (physics == null || ((EvaPunchCooldownAccess)physics).sableorbits$punchCooldowns().getInt(player.getUUID()) > 0) return;

        // Misses count toward the ray budget. Sable's cooldown still controls successful punches.
        attempt.lastTick = tick;
        // Reconstruct the contact from the server's accepted orientation. Sable's clip
        // resolves occlusion across decks and returns the struck plot's storage coordinates.
        var direction = Attitude.forward(Attitude.freeLook(player)).normalize();
        var hit = level.clip(new ClipContext(eye, eye.add(direction.scale(range)),
            ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(target)) return;
        var mass = plot.getMassTracker();
        if (mass == null || mass.isInvalid() || !Double.isFinite(mass.getMass()) || mass.getMass() <= 0) return;
        var body = RigidBodyHandle.of(plot);
        if (body == null || !body.isValid()) return;
        int cooldown = SableAttributes.getPushCooldownTicks(player);
        if (!physics.tryPunch(player.getUUID(), cooldown)) return;
        if (cooldown > 0) player.getCooldowns().addCooldown(item, cooldown);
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

    static void register(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener(EvaPunch::registerPayload);
    }

    private static void registerPayload(RegisterPayloadHandlersEvent event) {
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
