package space.sableorbit;

import com.ntmspace.orbit.OrbitalStation;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
import java.util.*;

final class Rendezvous {
    static final double ARRIVAL_CLEARANCE = 150;

    static List<ServerSubLevel> stations(MinecraftServer server) {
        return stations(server, false);
    }

    static List<ServerSubLevel> trackedStations(MinecraftServer server) {
        return stations(server, true);
    }

    private static List<ServerSubLevel> stations(MinecraftServer server, boolean includePending) {
        var result = new ArrayList<ServerSubLevel>();
        for (var level : server.getAllLevels()) if (OrbitSpaces.isolated(level))
            for (var part : Stations.loaded(level))
                if (Stations.root(part) == part && (includePending || !EmergencyLandingQueue.pending(part))
                        && Stations.nativeStation(part) != null && StationLife.intact(part)) result.add(part);
        return result;
    }
    static boolean linked(CompoundTag tag) { return tag.hasUUID("host") || !tag.getCompound("guests").isEmpty(); }
    static void saveRoot(ServerSubLevel root) { StationLife.remember(root, Stations.info(root)); }
    private static boolean current(ServerSubLevel root) { return !root.isRemoved() && Stations.root(root) == root; }
    static boolean owner(ServerPlayer player, ServerSubLevel root) {
        var tag = Stations.info(root);
        return tag.hasUUID("owner") && tag.getUUID("owner").equals(player.getUUID());
    }
    private static boolean operates(ServerPlayer player, ServerSubLevel station) {
        return owner(player,station) || (player.containerMenu instanceof Console console && console.controls(Set.of(station)))
            || player.containerMenu instanceof PinMenu menu && menu.controls(player, station);
    }
    static boolean available(ServerSubLevel guest, ServerSubLevel host) {
        var a = Stations.nativeStation(guest);
        var b = Stations.nativeStation(host);
        return guest != host && current(guest) && current(host) && !StationWorkshop.isPreviewOrbit(host.getLevel())
            && !EmergencyLandingQueue.pending(guest) && !EmergencyLandingQueue.pending(host)
            && !Stations.info(guest).contains(LooseStations.EXPIRES)
            && !linked(Stations.info(guest)) && !Stations.info(host).hasUUID("host")
            && !DockedTravel.active(guest) && !DockedTravel.active(host)
            && a != null && b != null && a.orbiting == b.orbiting && a.state == OrbitalStation.StationState.ORBIT && b.state == a.state;
    }
    static CompoundTag entries(CompoundTag tag, String key) {
        if (!tag.contains(key)) tag.put(key, new CompoundTag());
        return tag.getCompound(key);
    }
    enum RequestResult { JOINED, PIN_REJECTED, UNAVAILABLE }

    static boolean request(ServerPlayer player, ServerSubLevel guest, ServerSubLevel host) {
        var result = requestResult(player, guest, host, "");
        if (result == RequestResult.PIN_REJECTED)
            player.displayClientMessage(Component.literal("This station requires a rendezvous PIN."), false);
        return result == RequestResult.JOINED;
    }

    static boolean request(ServerPlayer player, ServerSubLevel guest, ServerSubLevel host, String pin) {
        return requestResult(player, guest, host, pin) == RequestResult.JOINED;
    }

    static RequestResult requestResult(ServerPlayer player, ServerSubLevel guest, ServerSubLevel host, String pin) {
        if (!operates(player, guest) || !available(guest, host)) {
            player.displayClientMessage(Component.literal("Rendezvous unavailable. Check the stations' orbits and access."), false);
            return RequestResult.UNAVAILABLE;
        }
        var target = Stations.info(host);
        // A loaded legacy hull or a newly separated cabin can appear in the directory before its first maintenance tick.
        if (!target.contains(StationAccess.KEY)) {
            var topology = new FlightTopology(host.getLevel());
            var parts = Flight.group(host, false, topology);
            if (parts.stream().anyMatch(part -> topology.equipment(part).computer())) StationAccess.adoptComputer(host, parts);
        }
        if (!StationAccess.admits(target, player.getUUID()) && !StationAccess.verifyPin(host.getLevel().getServer(), target, pin))
            return RequestResult.PIN_REJECTED;

        var guestTopology = new FlightTopology(guest.getLevel());
        var guestParts = Flight.group(guest, false, guestTopology);
        var propulsion = TripFuel.rendezvousPreview(guestParts, guestTopology);
        if (!propulsion.ready()) {
            var quote = propulsion.quote();
            if (quote.note() != null) player.displayClientMessage(quote.note(), false);
            for (var row : quote.rows()) {
                if (row.missing() <= 0) continue;
                player.displayClientMessage(Component.literal("Rendezvous needs " + row.missing() + " more " + row.unit() + " of ")
                    .append(row.name()).append("."), false);
            }
            return RequestResult.UNAVAILABLE;
        }
        if (join(guestParts, host, StationAccess.publicRendezvous(target))) return RequestResult.JOINED;
        player.displayClientMessage(Component.literal("Rendezvous could not place the visiting station."), false);
        return RequestResult.UNAVAILABLE;
    }
    static AABB bounds(ServerSubLevel root) {
        return bounds(spatialParts(root));
    }

    static List<ServerSubLevel> spatialParts(ServerSubLevel root) {
        return LooseStations.isDerelict(root) ? LooseStations.members(root) : Flight.group(root);
    }

    private static AABB bounds(List<ServerSubLevel> parts) {
        AABB box = null;
        for (var part : parts) {
            var b = part.boundingBox();
            var next = new AABB(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ());
            box = box == null ? next : box.minmax(next);
        }
        return box;
    }

    static Vec3 withArrivalClearance(HullDistance.Hull host, HullDistance.Hull guest, Vec3 offset) {
        var gap = HullDistance.closest(host, guest, offset, Double.POSITIVE_INFINITY);
        if (gap == null || gap.lengthSqr() == 0) return null;
        return offset.subtract(gap.normalize().scale(gap.length() - ARRIVAL_CLEARANCE));
    }

    private static boolean join(List<ServerSubLevel> guestParts, ServerSubLevel host, boolean publicVisit) {
        var hostTopology = new FlightTopology(host.getLevel());
        var hostParts = LooseStations.isDerelict(host) ? LooseStations.members(host) : Flight.group(host, false, hostTopology);
        var a = bounds(hostParts);
        var b = bounds(guestParts);
        if (a == null || b == null) return false;
        var obstacles = Stations.loaded(host.getLevel()).stream().filter(s -> Stations.root(s) == s && s != host)
            .map(part -> bounds(LooseStations.isDerelict(part) ? LooseStations.members(part) : Flight.group(part, false, hostTopology)))
            .filter(Objects::nonNull).map(box -> box.inflate(1)).toList();
        var hostHull = HullDistance.hull(hostParts);
        var guestHull = HullDistance.hull(guestParts);
        double width = (a.getXsize() + b.getXsize()) / 2, depth = (a.getZsize() + b.getZsize()) / 2;
        var hostCenter = a.getCenter();
        var guestCenter = b.getCenter();
        for (int i = 0; i < 72; i++) {
            double theta = 2 * Math.PI * i / 72;
            double x = Math.cos(theta), z = Math.sin(theta);
            double low = 0, high = width + depth + 300;
            for (int j = 0; j < 40; j++) {
                double r = (low + high) / 2;
                if (Math.hypot(Math.max(0, Math.abs(x*r)-width), Math.max(0, Math.abs(z*r)-depth)) < ARRIVAL_CLEARANCE) low = r;
                else high = r;
            }
            var offset = hostCenter.add(x*high, 0, z*high).subtract(guestCenter);
            var physicalOffset = withArrivalClearance(hostHull, guestHull, offset);
            if (physicalOffset == null) return false;
            var movedBounds = b.move(physicalOffset);
            if (obstacles.stream().anyMatch(box -> box.intersects(movedBounds))) continue;
            var copies = Flight.transferRendezvous(guestParts, host.getLevel(), physicalOffset);
            if (copies.isEmpty()) return false;
            var hostVelocity = dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle.of(host).getLinearVelocity(new org.joml.Vector3d());
            for (var copy : copies) {
                var body = dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle.of(copy);
                body.addLinearAndAngularVelocity(new org.joml.Vector3d(hostVelocity).sub(body.getLinearVelocity()),new org.joml.Vector3d());
            }
            var tag = Stations.info(copies.getFirst());
            tag.putUUID("host", host.getUniqueId());
            tag.putBoolean("publicVisit", publicVisit);
            entries(Stations.info(host), "guests").putBoolean(copies.getFirst().getUniqueId().toString(), true);
            saveRoot(copies.getFirst());
            saveRoot(host);
            return true;
        }
        return false;
    }
    private record Departure(ServerSubLevel guest, ServerSubLevel host) {}

    private static Departure departure(ServerSubLevel actor, ServerSubLevel other, DistanceChecks checks) {
        if (actor == other || !current(actor) || !current(other) || actor.getLevel() != other.getLevel()
                || EmergencyLandingQueue.pending(actor) || EmergencyLandingQueue.pending(other)
                || DockedTravel.active(actor) || DockedTravel.active(other)) return null;
        var a = Stations.nativeStation(actor);
        var b = Stations.nativeStation(other);
        if (a == null || b == null || a.orbiting != b.orbiting || a.state != OrbitalStation.StationState.ORBIT
                || b.state != a.state) return null;
        boolean actorIsGuest = Stations.info(actor).hasUUID("host");
        var guest = actorIsGuest ? actor : other;
        var host = actorIsGuest ? other : actor;
        var visit = Stations.info(guest);
        var hostInfo = Stations.info(host);
        if (!visit.hasUUID("host") || !host.getUniqueId().equals(visit.getUUID("host")) || hostInfo.hasUUID("host")
                || !hostInfo.getCompound("guests").contains(guest.getUniqueId().toString())) return null;
        if (checks.latchedToAnotherStation(guest) || actor != guest && checks.latchedToAnotherStation(actor)) return null;
        return new Departure(guest, host);
    }

    static boolean canLeave(ServerSubLevel actor, ServerSubLevel other, DistanceChecks checks) {
        return departure(actor, other, checks) != null;
    }

    static boolean leave(ServerPlayer player, ServerSubLevel actor, ServerSubLevel other) {
        var checks = new DistanceChecks(actor.getLevel());
        var departure = departure(actor, other, checks);
        if (departure == null || !(actor == departure.guest() ? operates(player, actor) : owner(player, actor))) return false;
        return separate(departure.guest(), departure.host(), checks.parts(departure.guest()));
    }
    private static final Map<ServerSubLevel,net.minecraft.core.BlockPos> sampleBlocks=new WeakHashMap<>();
    private static net.minecraft.core.BlockPos sample(ServerSubLevel ship) {
        var cached=sampleBlocks.get(ship);
        if(cached!=null && !ship.getLevel().isEmptyBlock(cached)) return cached;
        for(var holder:ship.getPlot().getLoadedChunks()) {
            var chunk=holder.getChunk();
            for(int i=0;i<chunk.getSectionsCount();i++) {
                var section=chunk.getSection(i);
                if(section.hasOnlyAir()) continue;
                for(int y=0;y<16;y++) for(int z=0;z<16;z++) for(int x=0;x<16;x++) {
                    if(section.getBlockState(x,y,z).isAir()) continue;
                    var pos=new net.minecraft.core.BlockPos(chunk.getPos().getMinBlockX()+x,chunk.getSectionYFromSectionIndex(i)*16+y,chunk.getPos().getMinBlockZ()+z);
                    sampleBlocks.put(ship,pos);return pos;
                }
            }
        }
        return null;
    }
    static boolean withinRange(ServerSubLevel a,ServerSubLevel b) {
        var pa=sample(a);var pb=sample(b);
        return pa!=null && pb!=null && a.logicalPose().transformPosition(pa.getCenter()).distanceToSqr(b.logicalPose().transformPosition(pb.getCenter()))<=250*250;
    }
    // All guests of a host see the same plots and poses during a maintenance pass.
    static final class DistanceChecks {
        private final ServerLevel level;
        private FlightTopology topology;
        private final Map<ServerSubLevel, List<ServerSubLevel>> groups = new IdentityHashMap<>();
        private final Map<ServerSubLevel, HullDistance.Hull> hulls = new IdentityHashMap<>();
        private final Map<ServerSubLevel, Boolean> latched = new IdentityHashMap<>();

        DistanceChecks(ServerLevel level) {
            this.level = level;
            topology = new FlightTopology(level);
        }

        FlightTopology topology() { return topology; }

        List<ServerSubLevel> parts(ServerSubLevel root) {
            return groups.computeIfAbsent(root, part ->
                LooseStations.isDerelict(part) ? LooseStations.members(part) : Flight.group(part, false, topology));
        }

        HullDistance.Hull hull(ServerSubLevel root) {
            return hulls.computeIfAbsent(root, part -> HullDistance.hull(parts(part)));
        }

        boolean latchedToAnotherStation(ServerSubLevel root) {
            return latched.computeIfAbsent(root, part -> DockLatches.latchedToAnotherStation(part, parts(part)));
        }

        void invalidateGroups() {
            groups.clear();
            hulls.clear();
            latched.clear();
        }

        void invalidateTopology() {
            invalidateGroups();
            topology = new FlightTopology(level);
        }
    }

    private record Contact(UUID host, UUID hostPlot, BlockPos hostBlock, UUID guestPlot, BlockPos guestBlock) {
        boolean provesRange(ServerSubLevel currentHost, List<ServerSubLevel> hostParts,
                            List<ServerSubLevel> guestParts, SubLevelContainer container) {
            if (!host.equals(currentHost.getUniqueId())
                    || !(container.getSubLevel(hostPlot) instanceof ServerSubLevel a) || !hostParts.contains(a)
                    || !(container.getSubLevel(guestPlot) instanceof ServerSubLevel b) || !guestParts.contains(b)) return false;
            return occupied(a, hostBlock) && occupied(b, guestBlock)
                && HullDistance.distanceSquared(blockBounds(a, hostBlock), blockBounds(b, guestBlock)) <= 250*250;
        }

        private static boolean occupied(ServerSubLevel part, BlockPos pos) {
            var chunk = part.getLevel().getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            return chunk != null && !chunk.getBlockState(pos).isAir();
        }

        private static AABB blockBounds(ServerSubLevel part, BlockPos pos) {
            return new BoundingBox3d(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1)
                .transform(part.logicalPose()).toMojang();
        }
    }

    private static final Map<ServerSubLevel, Contact> contacts = new WeakHashMap<>();

    static void checkDistance(ServerSubLevel guest, DistanceChecks checks) {
        var tag = Stations.info(guest);
        if (!tag.hasUUID("host") || DockedTravel.active(guest)) return;
        var container = SubLevelContainer.getContainer(guest.getLevel());
        if (!(container.getSubLevel(tag.getUUID("host")) instanceof ServerSubLevel host)) return;
        if (withinRange(host, guest)) return;
        var hostParts = checks.parts(host);
        var guestParts = checks.parts(guest);
        var contact = contacts.get(guest);
        if (contact != null && contact.provesRange(host, hostParts, guestParts, container)) return;
        var a = bounds(hostParts);
        var b = bounds(guestParts);
        if (a == null || b == null) return;
        if (HullDistance.distanceSquared(a, b) <= 250*250) {
            var nearest = HullDistance.closeBlocks(checks.hull(host), checks.hull(guest), 250);
            if (nearest != null) {
                contacts.put(guest, new Contact(host.getUniqueId(), nearest.host().getUniqueId(), nearest.hostBlock(),
                    nearest.guest().getUniqueId(), nearest.guestBlock()));
                return;
            }
        }
        contacts.remove(guest);
        if (checks.latchedToAnotherStation(guest)) return;
        if (separate(guest, host, guestParts)) checks.invalidateTopology();
    }

    private static boolean separate(ServerSubLevel guest, ServerSubLevel host, List<ServerSubLevel> parts) {
        var p = guest.logicalPose().position();
        var copies = OrbitSpaces.separate(parts, OrbitSpaces.homeName(host.getLevel(), guest.getUniqueId()),
            new Vec3(512-p.x, 128-p.y, 512-p.z));
        if (copies.isEmpty()) return false;
        var tag = Stations.info(copies.getFirst());
        for (String key : List.of("host","hostLeave","guestLeave","publicVisit")) tag.remove(key);
        entries(Stations.info(host), "guests").remove(guest.getUniqueId().toString());
        saveRoot(copies.getFirst());
        saveRoot(host);
        contacts.remove(guest);
        return true;
    }

    static void finishDockedReturn(ServerSubLevel detached, List<ServerSubLevel> copies, ServerSubLevel leader,
                                   List<ServerSubLevel> sourcePlots) {
        var previous = Stations.info(detached);
        var detachedId = detached.getUniqueId();
        for (var copy : copies) clearVisit(Stations.info(copy));
        if (previous.hasUUID("host")) {
            var hostId = previous.getUUID("host");
            var host = sourcePlots.stream().filter(plot -> !plot.isRemoved() && plot.getUniqueId().equals(hostId)).findFirst().orElse(null);
            if (host != null) {
                entries(Stations.info(host), "guests").remove(detachedId.toString());
                saveRoot(host);
            }
        } else {
            // A visitor can initiate the burn. If the old host undocks, the travelling
            // station hosts the remaining visitors in the existing orbit dimension.
            boolean rehost = leader != null && leader != detached && !leader.isRemoved();
            for (var plot : sourcePlots) {
                var tag = Stations.info(plot);
                if (plot.isRemoved() || Stations.root(plot) != plot || !tag.hasUUID("host") || !tag.getUUID("host").equals(detachedId)) continue;
                clearVisit(tag);
                if (rehost && plot != leader && !DockedTravel.returning(plot)) {
                    tag.putUUID("host", leader.getUniqueId());
                    tag.putBoolean("publicVisit", StationAccess.publicRendezvous(Stations.info(leader)));
                    entries(Stations.info(leader), "guests").putBoolean(plot.getUniqueId().toString(), true);
                }
                saveRoot(plot);
            }
            if (rehost) saveRoot(leader);
        }
        contacts.remove(detached);
    }

    static void clearVisit(CompoundTag tag) {
        for (String key : List.of("host", "guests", "hostLeave", "guestLeave", "publicVisit")) tag.remove(key);
    }
}

