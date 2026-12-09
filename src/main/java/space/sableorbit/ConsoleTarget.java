package space.sableorbit;

import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

record ConsoleTarget(int menu, UUID station, boolean leave) implements CustomPacketPayload {
    private static final Type<ConsoleTarget> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("sableorbits", "console_target"));
    private static final StreamCodec<RegistryFriendlyByteBuf, ConsoleTarget> CODEC = StreamCodec.of(
        (buf, value) -> { buf.writeVarInt(value.menu); buf.writeUUID(value.station); buf.writeBoolean(value.leave); },
        buf -> new ConsoleTarget(buf.readVarInt(), buf.readUUID(), buf.readBoolean()));
    public Type<ConsoleTarget> type() { return TYPE; }

    static void send(int menu, UUID id, boolean leave) { PacketDistributor.sendToServer(new ConsoleTarget(menu, id, leave)); }

    static void register(RegisterPayloadHandlersEvent event) {
        // This menu revision synchronizes the selected tab in a vanilla data slot.
        event.registrar("4").playToServer(TYPE, CODEC, (value, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player && player.containerMenu instanceof Console console
                    && console.containerId == value.menu) console.selectStation(player, value.station, value.leave);
        });
    }
}
