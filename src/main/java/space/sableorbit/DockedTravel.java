package space.sableorbit;

import com.ntmspace.orbit.OrbitalStation;
import com.ntmspace.orbit.StationData;
import com.ntmspace.world.SolarSystem;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/** An interplanetary burn belongs to one station even when several stations share its orbit. */
public final class DockedTravel {
    static final String KEY = "dockedTravel";
    private static final String LEADER = "leader";
    private static final String FROM = "from";
    private static final String PLOTS = "plots";
    private static final String RETURNING = "returning";
    private static final int RESTORE_GRACE = 40;
    private static final int RETURN_RETRY = 20;
    private static final Map<ServerSubLevel, Long> restoringUntil = new WeakHashMap<>();
    private static final Map<ServerSubLevel, Long> retryReturnAt = new WeakHashMap<>();
    private static final Map<ServerSubLevel, LatchGraph> lastLatches = new WeakHashMap<>();

    public record Plan(ServerSubLevel leader, List<ServerSubLevel> party, Set<UUID> attached, SolarSystem.Body departure) {}

    public static boolean active(ServerSubLevel root) {
        return root != null && voyage(root).hasUUID(LEADER);
    }

    public static boolean passenger(ServerSubLevel part) {
        var root = Stations.root(part);
        return active(root) && !root.getUniqueId().equals(voyage(root).getUUID(LEADER));
    }

    static boolean returning(ServerSubLevel root) {
        return voyage(root).getBoolean(RETURNING);
    }

    private static CompoundTag voyage(ServerSubLevel root) {
        return Stations.info(root).getCompound(KEY);
    }

    public static Plan plan(ServerSubLevel root) {
        if (root == null || root.isRemoved() || Stations.root(root) != root || active(root) || EmergencyLandingQueue.pending(root)
                || Stations.info(root).contains(LooseStations.EXPIRES)) return null;
        var station = Stations.nativeStation(root);
        if (station == null || station.orbiting == null || station.state != OrbitalStation.StationState.ORBIT) return null;
        var tag = Stations.info(root);
        if (!Rendezvous.linked(tag)) return new Plan(root, List.of(), Set.of(), station.orbiting);

        var level = root.getLevel();
        var container = SubLevelContainer.getContainer(level);
        UUID hostId = tag.hasUUID("host") ? tag.getUUID("host") : root.getUniqueId();
        if (!(container.getSubLevel(hostId) instanceof ServerSubLevel host) || host.isRemoved()
                || Stations.root(host) != host || Stations.info(host).hasUUID("host")) return null;
        var guests = Stations.info(host).getCompound("guests");
        var plots = Stations.loaded(level);
        var party = new ArrayList<ServerSubLevel>();
        var roots = new HashSet<UUID>();
        for (var candidate : plots) {
            var id = candidate.getUniqueId();
            if (candidate != host && !guests.contains(id.toString())) continue;
            var visit = Stations.info(candidate);
            var nativeStation = Stations.nativeStation(candidate);
            if (candidate.isRemoved() || Stations.root(candidate) != candidate || active(candidate)
                    || visit.contains(LooseStations.EXPIRES) || nativeStation == null
                    || nativeStation.orbiting != station.orbiting || nativeStation.state != OrbitalStation.StationState.ORBIT
                    || candidate != host && (!visit.hasUUID("host") || !visit.getUUID("host").equals(hostId))) return null;
            roots.add(id);
            party.add(candidate);
        }
        UUID leader = root.getUniqueId();
        if (!roots.contains(leader) || roots.size() != guests.size() + 1) return null;
        var attached = connections(plots, roots, root).latched();
        return attached.size() > 1 ? new Plan(root, List.copyOf(party), attached, station.orbiting) : null;
    }

    public static void departed(Plan plan) {
        if (plan.party().isEmpty()) return;
        var leader = plan.leader();
        var station = Stations.nativeStation(leader);
        var checks = new Rendezvous.DistanceChecks(leader.getLevel());
        for (var member : plan.party()) {
            if (member.isRemoved()) continue;
            var flight = new CompoundTag();
            flight.putUUID(LEADER, leader.getUniqueId());
            flight.putString(FROM, plan.departure().name);
            var plots = new CompoundTag();
            for (var plot : checks.parts(member)) plots.putBoolean(plot.getUniqueId().toString(), true);
            flight.put(PLOTS, plots);
            Stations.info(member).put(KEY, flight);
            if (!plan.attached().contains(member.getUniqueId())) {
                startReturn(member);
            } else {
                Rendezvous.saveRoot(member);
                if (member != leader) follow(Stations.nativeStation(member), station);
            }
        }
        StationData.get(leader.getLevel().getServer()).setDirty();
    }

    static void tick(ServerLevel level, List<ServerSubLevel> plots) {
        var flights = new HashMap<UUID, List<ServerSubLevel>>();
        for (var plot : plots) {
            var tag = Stations.info(plot);
            if (plot.isRemoved() || !tag.contains(KEY) || !tag.hasUUID("root") || !tag.getUUID("root").equals(plot.getUniqueId())) continue;
            var flight = tag.getCompound(KEY);
            if (flight.hasUUID(LEADER)) flights.computeIfAbsent(flight.getUUID(LEADER), unused -> new ArrayList<>()).add(plot);
        }
        if (flights.isEmpty()) return;
        var container = SubLevelContainer.getContainer(level);
        var loading = container.getAllTickets().keySet().stream().filter(id -> container.getSubLevel(id) == null).toList();
        for (var entry : flights.entrySet()) {
            var root = container.getSubLevel(entry.getKey());
            var leader = root instanceof ServerSubLevel candidate && !candidate.isRemoved() && active(candidate)
                && voyage(candidate).getUUID(LEADER).equals(entry.getKey()) ? candidate : null;
            var station = leader == null ? null : Stations.nativeStation(leader);
            boolean arrived = station != null && station.state == OrbitalStation.StationState.ORBIT;
            var members = entry.getValue();
            boolean ready = !loading.contains(entry.getKey()) && members.stream().noneMatch(member -> waiting(member, loading));
            if (ready) {
                var roots = new HashSet<UUID>();
                for (var member : members) if (!returning(member)) roots.add(member.getUniqueId());
                var connected = leader == null ? new Routes(Set.of(), Set.of()) : connections(plots, roots, leader);
                for (var member : members) {
                    if (member == leader || returning(member)) continue;
                    var id = member.getUniqueId();
                    if (connected.latched().contains(id)) restoringUntil.remove(member);
                    else if (station == null || connected.saved().contains(id)) {
                        if (!graceElapsed(member)) continue;
                        startReturn(member);
                    } else {
                        startReturn(member);
                    }
                }
            }
            boolean pending = !ready;
            for (var member : members) {
                if (member == leader || member.isRemoved()) continue;
                if (returning(member)) {
                    pending |= !ready || !returnToDeparture(member, leader, plots);
                } else if (station != null) {
                    follow(Stations.nativeStation(member), station);
                    if (arrived && ready && !restoringUntil.containsKey(member)) {
                        // The leader may already be in orbit when this passenger finishes loading.
                        StationData.get(level.getServer()).setDirty();
                        clear(member);
                    } else pending = true;
                }
            }
            if (arrived && !pending) clear(leader);
        }
    }

    private static boolean waiting(ServerSubLevel member, List<UUID> loading) {
        if (loading.isEmpty()) return false;
        var tag = Stations.info(member);
        var expected = voyage(member).getCompound(PLOTS);
        var guests = tag.getCompound("guests");
        UUID host = tag.hasUUID("host") ? tag.getUUID("host") : null;
        return loading.stream().anyMatch(id -> id.equals(host) || expected.contains(id.toString()) || guests.contains(id.toString()));
    }

    private static boolean graceElapsed(ServerSubLevel root) {
        long now = root.getLevel().getGameTime();
        return now >= restoringUntil.computeIfAbsent(root, ignored -> now + RESTORE_GRACE);
    }

    private static void startReturn(ServerSubLevel root) {
        restoringUntil.remove(root);
        var flight = voyage(root);
        flight.putBoolean(RETURNING, true);
        var station = Stations.nativeStation(root);
        var from = SolarSystem.body(flight.getString(FROM));
        if (station != null && from != null) {
            // The committed undock already has a departure ephemeris, even if
            // a rider or a chunk blocks moving it to its own orbit this tick.
            orbit(station, from);
            StationData.get(root.getLevel().getServer()).setDirty();
        }
        Rendezvous.saveRoot(root);
    }

    private static boolean returnToDeparture(ServerSubLevel root, ServerSubLevel leader, List<ServerSubLevel> plots) {
        var level = root.getLevel();
        long now = level.getGameTime();
        if (retryReturnAt.getOrDefault(root, Long.MIN_VALUE) > now) return false;
        var station = Stations.nativeStation(root);
        var from = SolarSystem.body(voyage(root).getString(FROM));
        if (station == null || from == null) return false;
        var p = root.logicalPose().position();
        var copies = OrbitSpaces.separate(Flight.group(root), OrbitSpaces.homeName(level, root.getUniqueId()),
            new Vec3(512 - p.x, 128 - p.y, 512 - p.z));
        if (copies.isEmpty()) {
            retryReturnAt.put(root, now + RETURN_RETRY);
            return false;
        }
        retryReturnAt.remove(root);
        orbit(station, from);
        Rendezvous.finishDockedReturn(root, copies, leader, plots);
        for (var copy : copies) clear(copy);
        StationData.get(level.getServer()).setDirty();
        return true;
    }

    private static void orbit(OrbitalStation station, SolarSystem.Body body) {
        station.orbiting = body;
        station.target = body;
        station.state = OrbitalStation.StationState.ORBIT;
        station.stateTimer = 0;
        station.maxStateTimer = 0;
    }

    private static void follow(OrbitalStation passenger, OrbitalStation leader) {
        if (passenger == null || leader == null) return;
        // Copy the ephemeris. Calling the native phase transition would start or debit the passenger's engines.
        passenger.orbiting = leader.orbiting;
        passenger.target = leader.target;
        passenger.state = leader.state;
        passenger.stateTimer = leader.stateTimer;
        passenger.maxStateTimer = leader.maxStateTimer;
    }

    private static void clear(ServerSubLevel root) {
        Stations.info(root).remove(KEY);
        lastLatches.remove(root);
        restoringUntil.remove(root);
        Rendezvous.saveRoot(root);
    }

    static void promoteLeader(ServerSubLevel root, Map<UUID, UUID> promoted) {
        var flight = voyage(root);
        if (flight.hasUUID(LEADER)) {
            var replacement = promoted.get(flight.getUUID(LEADER));
            if (replacement != null) flight.putUUID(LEADER, replacement);
        }
    }

    private record Routes(Set<UUID> latched, Set<UUID> saved) {}
    private record Edge(UUID a, UUID b) {
        static Edge between(UUID a, UUID b) { return a.compareTo(b) < 0 ? new Edge(a, b) : new Edge(b, a); }
    }
    private record LatchGraph(Map<Edge, Boolean> edges, Routes routes) {}

    private static Routes connections(List<ServerSubLevel> plots, Set<UUID> roots, ServerSubLevel leader) {
        var edges = new HashMap<Edge, Boolean>();
        for (var plot : plots) {
            var info = Stations.info(plot);
            if (plot.isRemoved() || !info.hasUUID("root")) continue;
            UUID root = info.getUUID("root");
            if (!roots.contains(root)) continue;
            for (var holder : plot.getPlot().getLoadedChunks()) for (var actor : ChunkEquipment.of(holder.getChunk()).docks()) {
                var connection = DockLatches.connection(plot, actor);
                if (connection == null) continue;
                var peerInfo = Stations.info(connection.peer());
                if (!peerInfo.hasUUID("root")) continue;
                var peer = peerInfo.getUUID("root");
                if (peer.equals(root) || !roots.contains(peer)) continue;
                edges.merge(Edge.between(root, peer), connection.latched(), Boolean::logicalOr);
            }
        }
        var previous = lastLatches.get(leader);
        if (previous != null && previous.edges().equals(edges)) return previous.routes();
        var latched = new HashMap<UUID, Set<UUID>>();
        var saved = new HashMap<UUID, Set<UUID>>();
        edges.forEach((edge, locked) -> {
            link(saved, edge.a(), edge.b());
            if (locked) link(latched, edge.a(), edge.b());
        });
        var routes = new Routes(reachable(latched, leader.getUniqueId()), reachable(saved, leader.getUniqueId()));
        lastLatches.put(leader, new LatchGraph(edges, routes));
        return routes;
    }

    private static void link(Map<UUID, Set<UUID>> graph, UUID a, UUID b) {
        graph.computeIfAbsent(a, unused -> new HashSet<>()).add(b);
        graph.computeIfAbsent(b, unused -> new HashSet<>()).add(a);
    }

    private static Set<UUID> reachable(Map<UUID, Set<UUID>> graph, UUID root) {
        var reached = new HashSet<UUID>();
        var queue = new ArrayDeque<UUID>();
        reached.add(root);
        queue.add(root);
        while (!queue.isEmpty()) {
            for (var next : graph.getOrDefault(queue.removeFirst(), Set.of())) {
                if (reached.add(next)) queue.add(next);
            }
        }
        return reached;
    }
}
