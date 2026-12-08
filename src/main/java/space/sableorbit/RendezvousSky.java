package space.sableorbit;

import com.ntmspace.orbit.OrbitalStation;
import com.ntmspace.orbit.StationData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class RendezvousSky {
    private static final int MAX_MARKERS = 16_384;
    private static final Map<ServerPlayer, Layout> sent = new WeakHashMap<>();
    private static Map<Long, Marker> client = Map.of();

    private record Address(OrbitalStation station, String dimension, CompoundTag state) {}
    public record Marker(int x, int z, int hostX, int hostZ, int index) {}

    static List<Marker> markers(MinecraftServer server) {
        var saved = OrbitSpaces.data(server).addresses;
        var addresses = new TreeMap<UUID, Address>();
        for (var station : StationData.get(server).getStations()) {
            if (!station.hasStation) continue;
            var entry = saved.getCompound(station.dX + "," + station.dZ);
            if (!entry.hasUUID("id") || entry.getBoolean("landed") || EmergencyLandingQueue.recorded(entry)) continue;
            addresses.put(entry.getUUID("id"),
                new Address(station, entry.getString("dimension"), entry.getCompound("rootState")));
        }

        var indexByHost = new HashMap<UUID, Integer>();
        var groups = new ArrayList<Marker>();
        for (var entry : addresses.entrySet()) {
            var guest = entry.getValue();
            if (!guest.state().hasUUID("host")) continue;
            var hostId = guest.state().getUUID("host");
            var host = addresses.get(hostId);
            if (host == null || host == guest || !host.dimension().equals(guest.dimension())
                    || host.station().orbiting != guest.station().orbiting
                    || !host.state().getCompound("guests").getBoolean(entry.getKey().toString())) continue;
            int index = indexByHost.merge(hostId, 1, Integer::sum);
            groups.add(new Marker(guest.station().dX, guest.station().dZ, host.station().dX, host.station().dZ, index));
            if (groups.size() == MAX_MARKERS) break;
        }
        return List.copyOf(groups);
    }

    static void tick(MinecraftServer server) {
        var players = server.getPlayerList().getPlayers();
        if (players.isEmpty() || server.getTickCount() % 20 != 0) return;
        var layout = new Layout(markers(server));
        for (var player : players) {
            if (!layout.equals(sent.get(player))) {
                PacketDistributor.sendToPlayer(player, layout);
                sent.put(player, layout);
            }
        }
    }

    public static Marker clientMarker(int x, int z) {
        return client.get(ChunkPos.asLong(x, z));
    }

    static void clear() { client = Map.of(); }

    private static void receive(Layout layout) {
        var markers = new HashMap<Long, Marker>();
        for (var marker : layout.markers()) markers.put(ChunkPos.asLong(marker.x(), marker.z()), marker);
        client = Map.copyOf(markers);
    }

    private record Layout(List<Marker> markers) implements CustomPacketPayload {
        private static final Type<Layout> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("sableorbits", "rendezvous_sky"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Layout> CODEC = StreamCodec.of(
            (buffer, layout) -> {
                buffer.writeVarInt(layout.markers.size());
                for (var marker : layout.markers) {
                    buffer.writeVarInt(marker.x());
                    buffer.writeVarInt(marker.z());
                    buffer.writeVarInt(marker.hostX());
                    buffer.writeVarInt(marker.hostZ());
                    buffer.writeVarInt(marker.index());
                }
            }, buffer -> {
                int count = buffer.readVarInt();
                if (count < 0 || count > MAX_MARKERS) throw new IllegalArgumentException("Invalid rendezvous marker count");
                var markers = new ArrayList<Marker>(count);
                for (int i = 0; i < count; i++) {
                    markers.add(new Marker(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                        buffer.readVarInt(), buffer.readVarInt()));
                }
                return new Layout(List.copyOf(markers));
            });

        @Override public Type<Layout> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("3").playToClient(Layout.TYPE, Layout.CODEC, (layout, context) -> receive(layout));
    }
}
