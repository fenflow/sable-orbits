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
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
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

    record Strand(UUID id, List<Vec3> points, Anchor start, Anchor end) {}

    /** Shared by all viewers during one broadcast. Read the solver once and only copy selected strands. */
    static final class Candidate {
        private final UUID id;
        private final SteelRopeStrand rope;
        private final AABB bounds;
        private final Anchor start, end;
        private boolean sampled;
        private Strand snapshot;

        Candidate(UUID id, SteelRopeStrand rope, double length, Anchor start, Anchor end) {
            this.id = id;
            this.rope = rope;
            this.bounds = rope.visibilityBounds(length);
            this.start = start;
            this.end = end;
        }

        double distanceSquared(Vec3 camera) {
            if (bounds.distanceToSqr(camera) > 128 * 128) return Double.POSITIVE_INFINITY;
            if (!sampled) {
                rope.updatePose();
                sampled = true;
            }
            double best = Double.POSITIVE_INFINITY;
            var points = rope.getPoints();
            for (int i = 1; i < points.size(); i++) {
                var a = points.get(i - 1);
                var b = points.get(i);
                double dx = b.x - a.x, dy = b.y - a.y, dz = b.z - a.z;
                double x = camera.x - a.x, y = camera.y - a.y, z = camera.z - a.z;
                double lengthSquared = dx * dx + dy * dy + dz * dz;
                double t = lengthSquared == 0 ? 0 : Math.clamp((x * dx + y * dy + z * dz) / lengthSquared, 0, 1);
                x -= t * dx;
                y -= t * dy;
                z -= t * dz;
                best = Math.min(best, x * x + y * y + z * z);
            }
            return best;
        }

        Strand snapshot() {
            if (snapshot == null) {
                var points = rope.getPoints().stream().map(p -> new Vec3(p.x, p.y, p.z)).toList();
                snapshot = new Strand(id, points, start, end);
            }
            return snapshot;
        }
    }

    private record Visible(Candidate strand, double distanceSquared) {}

    static void broadcast(ServerLevel level, List<Candidate> strands) {
        for (var player : level.players()) {
            if (strands.isEmpty() && ACTIVE.get(player) != level) continue;
            var position = Sable.HELPER.projectOutOfSubLevel(level, player.position());
            var nearby = new ArrayList<Visible>();
            for (var strand : strands) {
                double distanceSquared = strand.distanceSquared(position);
                if (distanceSquared <= 128 * 128) nearby.add(new Visible(strand, distanceSquared));
            }
            var visible = nearby.stream().sorted(Comparator.comparingDouble(Visible::distanceSquared))
                .limit(MAX_VISIBLE).map(entry -> entry.strand().snapshot()).toList();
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
                        RegistryFriendlyByteBuf.limitValue(java.util.ArrayList::new, (int)SteelTethers.MAX_LENGTH + 2),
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
