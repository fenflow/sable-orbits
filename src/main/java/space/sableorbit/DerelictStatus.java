package space.sableorbit;

import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

final class DerelictStatus {
    private static final Map<ServerPlayer, Notice> sent = new WeakHashMap<>();

    static int remaining(ServerSubLevel root) {
        if (root == null || root.isRemoved()) return -1;
        var tag = Stations.info(root);
        if (!tag.contains(LooseStations.EXPIRES)) return -1;
        long expiry = tag.getLong(LooseStations.EXPIRES);
        long now = root.getLevel().getServer().overworld().getGameTime();
        long ticks = Math.clamp(expiry - now, 0, Short.MAX_VALUE * 20L);
        return (int)((ticks + 19) / 20);
    }

    static String formatTime(int seconds) {
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;
        var byLevel = new IdentityHashMap<ServerLevel, Notice>();
        for (var player : server.getPlayerList().getPlayers()) {
            var notice = byLevel.computeIfAbsent(player.serverLevel(), DerelictStatus::notice);
            if ((notice.seconds() >= 0 || sent.containsKey(player)) && !notice.equals(sent.get(player))) {
                PacketDistributor.sendToPlayer(player, notice);
                if (notice.seconds() < 0) sent.remove(player);
                else sent.put(player, notice);
            }
        }
    }

    private static Notice notice(ServerLevel level) {
        return new Notice(level.dimension().location(), remaining(level));
    }

    static int remaining(ServerLevel level) {
        var dimension = level.dimension().location();
        if (OrbitSpaces.isolated(level) && dimension.getPath().startsWith("station_derelict_")) {
            for (var part : Stations.loaded(level)) {
                if (Stations.root(part) != part) continue;
                int seconds = remaining(part);
                if (seconds >= 0) return seconds;
            }
        }
        return -1;
    }

    record Notice(ResourceLocation dimension, int seconds) implements CustomPacketPayload {
        private static final Type<Notice> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("sableorbits", "derelict_countdown"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Notice> CODEC = StreamCodec.of(
            (buffer, notice) -> { buffer.writeResourceLocation(notice.dimension); buffer.writeVarInt(notice.seconds); },
            buffer -> new Notice(buffer.readResourceLocation(), buffer.readVarInt()));

        @Override public Type<Notice> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("3").playToClient(Notice.TYPE, Notice.CODEC, (notice, context) -> DerelictHud.receive(notice));
    }
}
