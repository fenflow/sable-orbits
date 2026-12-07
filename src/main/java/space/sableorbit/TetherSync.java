package space.sableorbit;

import dev.ryanhcode.sable.Sable;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;

final class TetherSync {
    static final int INTERVAL = 4;
    private static final int MAX_VISIBLE = 24;
    private static final WeakHashMap<ServerPlayer, ServerLevel> ACTIVE = new WeakHashMap<>();

    record Anchor(UUID plot, Vec3 local) {
        void write(FriendlyByteBuf out) {
            out.writeBoolean(plot != null);
            if (plot != null) out.writeUUID(plot);
            out.writeDouble(local.x).writeDouble(local.y).writeDouble(local.z);
        }

        static Anchor read(FriendlyByteBuf in) {
            var plot = in.readBoolean() ? in.readUUID() : null;
            return new Anchor(plot, new Vec3(in.readDouble(), in.readDouble(), in.readDouble()));
        }
    }

    record Strand(UUID id, List<Vec3> points, Anchor start, Anchor end) {
        double distanceToSqr(Vec3 camera) {
            return camera.distanceToSqr(points.get(points.size() / 2));
        }
    }

    static void broadcast(ServerLevel level, List<Strand> strands) {
        for (var player : level.players()) {
            if (strands.isEmpty() && ACTIVE.get(player) != level) continue;
            var position = Sable.HELPER.projectOutOfSubLevel(level, player.position());
            var visible = strands.stream().filter(strand -> strand.distanceToSqr(position) <= 128 * 128)
                .sorted(Comparator.comparingDouble(strand -> strand.distanceToSqr(position))).limit(MAX_VISIBLE).toList();
            if (visible.isEmpty() && ACTIVE.get(player) != level) continue;
            PacketDistributor.sendToPlayer(player, new Snapshot(level.dimension().location(), visible));
            if (visible.isEmpty()) ACTIVE.remove(player);
            else ACTIVE.put(player, level);
        }
    }

    record Snapshot(ResourceLocation dimension, List<Strand> strands) implements CustomPacketPayload {
        private static final Type<Snapshot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("sableorbits", "steel_tethers"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC = StreamCodec.of(
            (buffer, snapshot) -> {
                buffer.writeResourceLocation(snapshot.dimension);
                buffer.writeCollection(snapshot.strands, (out, strand) -> {
                    out.writeUUID(strand.id);
                    strand.start.write(out);
                    strand.end.write(out);
                    var origin = strand.points.getFirst();
                    out.writeDouble(origin.x).writeDouble(origin.y).writeDouble(origin.z);
                    out.writeCollection(strand.points, (body, point) ->
                        body.writeFloat((float)(point.x - origin.x)).writeFloat((float)(point.y - origin.y))
                            .writeFloat((float)(point.z - origin.z)));
                });
            },
            buffer -> {
                var dimension = buffer.readResourceLocation();
                var strands = buffer.readCollection(RegistryFriendlyByteBuf.limitValue(java.util.ArrayList::new, MAX_VISIBLE), input -> {
                    var id = input.readUUID();
                    var first = Anchor.read(input);
                    var second = Anchor.read(input);
                    var origin = new Vec3(input.readDouble(), input.readDouble(), input.readDouble());
                    List<Vec3> points = input.readCollection(
                        RegistryFriendlyByteBuf.limitValue(java.util.ArrayList::new, (int)SteelTethers.MAX_LENGTH + 1),
                        body -> origin.add(body.readFloat(), body.readFloat(), body.readFloat()));
                    if (points.size() < 2) throw new DecoderException("Steel tether has no end point");
                    return new Strand(id, points, first, second);
                });
                return new Snapshot(dimension, strands);
            });

        @Override public Type<Snapshot> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("3").playToClient(Snapshot.TYPE, Snapshot.CODEC, (snapshot, context) -> TetherRenderer.receive(snapshot));
    }
}
