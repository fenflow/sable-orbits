package space.sableorbit;

import com.hbm.packet.PlayerInformPayload;
import com.ntmspace.orbit.*;
import com.ntmspace.tileentity.station.TileEntityOrbitalStation;
import dev.golem.core.net.GolemNetwork;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import java.util.*;

final class Stations {
    static final double REENTRY_DISTANCE_SQUARED = 256 * 256;
    private static final Map<ServerSubLevel, Long> ascentRetry = new WeakHashMap<>();
    static final dev.ryanhcode.sable.api.sublevel.ticket.SubLevelLoadingTicketType<String> TICKET =
        dev.ryanhcode.sable.api.sublevel.ticket.SubLevelLoadingTicketType.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("sableorbits","station"),com.mojang.serialization.Codec.STRING);
    static void initialize() { /* Register the ticket codec before the first level loads. */ }
    static void track(ServerSubLevel part) {
        if (OrbitSpaces.isolated(part.getLevel())) SubLevelContainer.getContainer(part.getLevel()).addForceLoadTicket(part,TICKET,"station");
    }
    static CompoundTag info(ServerSubLevel part) {
        var data = part.getUserDataTag();
        return data == null ? new CompoundTag() : data.getCompound("sableorbits");
    }
    static void set(ServerSubLevel part, CompoundTag info) {
        var data = part.getUserDataTag();
        if (data == null) data = new CompoundTag();
        data.put("sableorbits", info);
        part.setUserDataTag(data);
        StationLife.remember(part,info);
        track(part);
    }
    static OrbitalStation nativeStation(ServerSubLevel part) {
        var data = info(part);
        return data.hasUUID("root") && !data.contains("detachedBody") ? StationData.get(part.getLevel().getServer())
            .getStationFromPosition(data.getInt("x") * 1024, data.getInt("z") * 1024) : null;
    }
    static List<ServerSubLevel> loaded(ServerLevel level) {
        var container = SubLevelContainer.getContainer(level);
        return container == null ? List.of() : List.copyOf(container.getAllSubLevels());
    }
    static ServerSubLevel root(ServerSubLevel part) {
        var tag = info(part);
        return tag.hasUUID("root") ? (ServerSubLevel)SubLevelContainer.getContainer(part.getLevel()).getSubLevel(tag.getUUID("root")) : null;
    }
    static void tick(ServerLevel level) {
        Flight.settleArrivals(level);
        if (OrbitSpaces.isolated(level)) {
            for (var player : level.players()) {
                Boarding.follow(player);
                Spacewalk.tick(player);
                // The hull pose and the airborne player's accepted trajectory now
                // describe the same tick. Sampling before this can put a jumper
                // below the floor of a rising cabin for a single gravity check.
                GravityFrame.update(player);
            }
        }
        if (level.dimension().equals(Orbit.ORBIT)) Hooks.migrateLoaded(level);
        if (OrbitSpaces.isolated(level)) {
            var plots = loaded(level);
            OrbitalStation phaseChange = null;
            for (var part : plots) if (!part.isRemoved() && root(part) == part && !DockedTravel.passenger(part)) {
                var station = nativeStation(part);
                if (station != null && station.state != OrbitalStation.StationState.ORBIT) {
                    var phase = station.state;
                    boolean starting = station.stateTimer == 0;
                    station.update(level);
                    if (starting || phase != station.state) phaseChange = station;
                }
            }
            DockedTravel.tick(level, plots);
            if (phaseChange != null) {
                for (var player : level.players()) {
                    var current = stationForSky(player, closestPlot(player, plots).plot());
                    sendSky(player, current == null ? phaseChange : current);
                }
            }
            int phase = Math.floorMod(level.dimension().location().hashCode(), 20);
            if (Math.floorMod(level.getGameTime(), 20) != phase) return;
            for (var part : plots) if (!part.isRemoved()) StationMachines.restore(part);
            var checks = new Rendezvous.DistanceChecks(level);
            for (var part : plots) if (!part.isRemoved() && root(part) == part) tickStation(part, checks);
            for (var player : List.copyOf(level.players())) playerFall(player);
        } else if (Orbit.levelOf(Orbit.bodyOf(level)).equals(level.dimension())) {
            var visited = new HashSet<ServerSubLevel>();
            for (var part : loaded(level)) {
                if (part.isRemoved() || BlackHoleFractures.freshFragment(part)) continue;
                if (level.getGameTime() % 20 == 0 && part.getUserDataTag() != null && part.getUserDataTag().contains("sableorbits_landed"))
                    StationMachines.restore(part);
                if (EmergencyDescent.tick(part)) continue;
                if (part.logicalPose().position().y < 2000 || visited.contains(part)) continue;
                var parts = Flight.group(part);
                visited.addAll(parts);
                if (parts.stream().anyMatch(member -> ascentRetry.getOrDefault(member, Long.MIN_VALUE) > level.getGameTime())) continue;
                var crew = Flight.crew(parts);
                if (crew.isEmpty()) {
                    for (var member : parts) {
                        var handle = RigidBodyHandle.of(member);
                        if (handle != null && handle.isValid())
                            handle.addLinearAndAngularVelocity(new Vector3d(0, -Math.max(0, handle.getLinearVelocity().y() + 10), 0), new Vector3d());
                    }
                } else {
                    var returningRoot=parts.stream().filter(s -> {
                        var user=s.getUserDataTag();
                        if (user==null) return false;
                        var landed=user.getCompound("sableorbits_landed");
                        return landed.hasUUID("root") && landed.getUUID("root").equals(s.getUniqueId());
                    }).findFirst().orElse(part);
                    launch(returningRoot,parts,crew);
                }
            }
        }
    }
    static void launch(ServerSubLevel root, List<ServerSubLevel> parts, List<ServerPlayer> crew) {
        var origin = root.getLevel();
        var data = StationData.get(origin.getServer());
        var user = root.getUserDataTag();
        var old = user == null ? new CompoundTag() : user.getCompound("sableorbits_landed");
        boolean returning = old.hasUUID("root") && old.getUUID("root").equals(root.getUniqueId());
        var placeholder = data.getStationFromPosition(old.getInt("x")*1024,old.getInt("z")*1024);
        if (returning && placeholder!=null && !placeholder.hasStation && StationLife.reserved(origin.getServer(),old.getInt("x"),old.getInt("z"))) {
            StationLife.deregister(data,placeholder);
            placeholder=null;
        }
        var grid = returning && placeholder == null
            ? new int[]{old.getInt("x"),old.getInt("z")} : StationLife.freeAddress(data);
        if (grid == null) {
            ascentRetry.put(root, origin.getGameTime() + 20);
            return;
        }
        var p = root.logicalPose().position();
        var offset = new Vec3(512 - p.x, 128 - p.y, 512 - p.z);
        var moved = OrbitSpaces.transfer(parts, "station_" + root.getUniqueId(), offset);
        if (moved.isEmpty()) {
            ascentRetry.put(root, origin.getGameTime() + 20);
            return;
        }
        var station = data.addStation(grid[0], grid[1], Orbit.bodyOf(origin));
        station.hasStation = true;
        station.name = root.getName() == null || root.getName().isBlank() ? "Station " + grid[0] + ", " + grid[1] : root.getName();
        var tag = new CompoundTag();
        tag.putUUID("root", root.getUniqueId());
        tag.putUUID("owner", old.hasUUID("owner") ? old.getUUID("owner") : crew.getFirst().getUUID());
        var access = returning && old.contains(StationAccess.KEY) ? old.getCompound(StationAccess.KEY) : StationAccess.earliest(moved);
        if (access != null) {
            if (PinMenu.validName(access.getString("name"))) station.name = access.getString("name");
            tag.put(StationAccess.KEY, access.copy());
            StationAccess.claim(tag, tag.getUUID("owner"), origin.getGameTime());
        }
        tag.putInt("x", grid[0]);
        tag.putInt("z", grid[1]);
        tag.putDouble("launchX", p.x);
        tag.putDouble("launchZ", p.z);
        for (var part : moved) {
            set(part, tag.copy());
            StationAccess.clearPreflight(part);
        }
        data.setDirty();
    }
    static void tickStation(ServerSubLevel root) {
        tickStation(root, new Rendezvous.DistanceChecks(root.getLevel()));
    }

    private static void tickStation(ServerSubLevel root, Rendezvous.DistanceChecks checks) {
        var tag = info(root);
        var station = nativeStation(root);
        if (station == null) return;
        var parts = checks.parts(root);
        if (EmergencyLandingQueue.pending(root)) {
            if (land(root, parts, Flight.crew(parts), 0, 0, true)) checks.invalidateTopology();
            return;
        }
        for (var part : parts) {
            if (!info(part).hasUUID("root")) {
                set(part, tag.copy());
                checks.invalidateGroups();
            }
        }
        refreshEquipment(station, parts, checks.topology());
        var crew = Flight.crew(parts);
        if (!tag.hasUUID("owner") && !crew.isEmpty()) {
            tag.putUUID("owner",crew.getFirst().getUUID());
            Rendezvous.saveRoot(root);
        }
        boolean equipped = parts.stream().anyMatch(part -> checks.topology().equipment(part).computer());
        if (equipped && (!tag.contains(StationAccess.KEY) || !tag.getCompound(StationAccess.KEY).hasUUID("owner") && tag.hasUUID("owner")))
            StationAccess.adoptComputer(root, parts);
        if (equipped && StationAccess.configured(tag.getCompound(StationAccess.KEY))) {
            if (tag.contains("decay")) {
                tag.remove("decay");
                Rendezvous.saveRoot(root);
            }
        } else if (!tag.contains("expires") && !tag.contains(LooseStations.EXPIRES)) {
            int elapsed = tag.getInt("decay");
            if (elapsed < EmergencyDescent.COUNTDOWN) {
                tag.putInt("decay", ++elapsed);
                Rendezvous.saveRoot(root);
            }
            for (var player : crew) warnDecay(player, tag, equipped);
            if (elapsed >= EmergencyDescent.COUNTDOWN && station.state == OrbitalStation.StationState.ORBIT
                    && !DockedTravel.active(root)) {
                if (crew.isEmpty()) {
                    EmergencyLandingQueue.mark(root);
                    checks.invalidateTopology();
                }
                if (land(root, parts, crew, 0, 0, true)) checks.invalidateTopology();
            }
        }
        if (!root.isRemoved() && !EmergencyLandingQueue.pending(root)) Rendezvous.checkDistance(root, checks);
    }

    static void warnDecay(ServerPlayer player, CompoundTag tag, boolean equipped) {
        int seconds = Math.max(0, EmergencyDescent.COUNTDOWN - tag.getInt("decay"));
        String reason = equipped ? "Station computer has no PIN" : "No station computer";
        String message = seconds == 0 ? reason + ". Emergency descent triggered."
            : "%s. Emergency descent in %d:%02d.".formatted(reason, seconds / 60, seconds % 60);
        GolemNetwork.sendToPlayer(player, PlayerInformPayload.CODEC, PlayerInformPayload.of(7342, 1200, ChatFormatting.YELLOW, message));
    }

    static List<Propulsion> refreshEquipment(OrbitalStation station, List<ServerSubLevel> parts) {
        return refreshEquipment(station, parts, new FlightTopology(parts.getFirst().getLevel()));
    }

    private static List<Propulsion> refreshEquipment(OrbitalStation station, List<ServerSubLevel> parts, FlightTopology topology) {
        var equipment = (space.sableorbit.mixin.EquipmentAccess)(Object)station;
        var ports = new ArrayList<TileEntityOrbitalStation>();
        TileEntityOrbitalStation main = null;
        for (var part : parts) {
            for (var port : topology.equipment(part).ports()) {
                ports.add(port);
                if (port.isCore()) main = port;
                Docking.keepBerthLoaded(port);
            }
        }
        if (!com.google.common.collect.Iterables.elementsEqual(equipment.sableorbits$ports().values(), ports)) {
            equipment.sableorbits$ports().clear();
            ports.forEach(station::addPort);
        }
        equipment.sableorbits$mainPort(main);
        var excludedBurns = StationThrusters.refresh(station, StationThrusters.installed(parts, topology));
        station.hasEngines = !station.engines().isEmpty();
        return excludedBurns;
    }
    static boolean land(ServerSubLevel root, double x, double z) {
        return land(root, null, List.of(), x, z, false);
    }

    private static boolean land(ServerSubLevel root, List<ServerSubLevel> group, List<ServerPlayer> crew,
                                double x, double z, boolean emergency) {
        var station = nativeStation(root);
        if (station == null || root.isRemoved() || root(root) != root || info(root).contains(LooseStations.EXPIRES)
                || DockedTravel.active(root)
                || (!emergency && (EmergencyLandingQueue.pending(root) || Rendezvous.linked(info(root))))
                || station.state != OrbitalStation.StationState.ORBIT || !Orbit.isLandable(station.orbiting)) return false;
        var origin = root.getLevel();
        var container = SubLevelContainer.getContainer(origin);
        if (container.getAllTickets().keySet().stream().anyMatch(id -> container.getSubLevel(id) == null)) return false;
        var target = origin.getServer().getLevel(Orbit.levelOf(station.orbiting));
        if (target == null) return false;
        var p = root.logicalPose().position();
        if (group == null) group = Flight.group(root);
        var descent = emergency ? EmergencyDescent.plan(target, group, !crew.isEmpty()) : null;
        if (emergency && descent == null) return false;
        var offset = descent == null ? new Vec3(x - p.x, 800 - p.y, z - p.z) : descent.offset();
        var parts = Flight.transfer(group, target, offset, crew);
        if (parts.isEmpty()) return false;
        OrbitHazards.clear(origin);
        for (var part : parts) {
            var previous = info(part);
            var landed = previous.copy();
            for (var field : List.of("host", "guests", "publicVisit", "hostLeave", "guestLeave", "decay")) landed.remove(field);
            EmergencyLandingQueue.clearLandingTag(landed);
            part.getUserDataTag().put("sableorbits_landed",landed);
            part.getUserDataTag().remove("sableorbits");
        }
        if (descent != null) EmergencyDescent.begin(parts, descent.velocity(), crew);
        if (emergency) StationLife.repairVisits(root.getLevel());
        StationLife.reserve(target.getServer(),root.getUniqueId(),station);
        StationLife.deregister(StationData.get(target.getServer()),station);
        StationLife.detachAfterLanding(root,station,parts);
        return true;
    }
    private static final Map<ServerPlayer,OrbitalStation> lastSky = new WeakHashMap<>();
    private static void sendSky(ServerPlayer player, OrbitalStation station) {
        var codec = com.ntmspace.entity.rocket.RocketStationSync.CODEC;
        if (GolemNetwork.canSendToPlayer(player,codec)) {
            GolemNetwork.sendToPlayer(player,codec,new com.ntmspace.entity.rocket.RocketStationSync.Payload(station));
            lastSky.put(player,station);
        }
    }
    static void forgetSky(ServerPlayer player) { lastSky.remove(player); }

    private static OrbitalStation stationForSky(ServerPlayer player, ServerSubLevel nearest) {
        if (dev.ryanhcode.sable.Sable.HELPER.getTrackingOrVehicleSubLevel(player) instanceof ServerSubLevel deck && !deck.isRemoved()) {
            var tracked = nativeStation(deck);
            if (tracked != null) return tracked;
        }
        return nearest == null ? null : nativeStation(nearest);
    }

    record Neighbor(ServerSubLevel plot, double distanceSquared) {}

    static Neighbor closestPlot(ServerPlayer player, List<ServerSubLevel> plots) {
        ServerSubLevel nearest = null;
        double best = Double.POSITIVE_INFINITY;
        for (var part : plots) {
            if (part.isRemoved() || !info(part).hasUUID("root")) continue;
            var b = part.boundingBox();
            double dx = gap(player.getX(), b.minX(), b.maxX()), dy = gap(player.getY(), b.minY(), b.maxY()), dz = gap(player.getZ(), b.minZ(), b.maxZ());
            double distance = dx*dx + dy*dy + dz*dz;
            if (distance < best) { best = distance; nearest = part; }
        }
        return new Neighbor(nearest, best);
    }

    static void playerFall(ServerPlayer player) {
        if (LooseStations.recover(player)) return;
        if (StationLogin.deferReentry(player)) return;
        if (player.getVehicle() instanceof StationDock) return;
        var level = player.serverLevel();
        var plots = loaded(level);
        var neighbor = closestPlot(player, plots);
        var nearest = neighbor.plot();
        if (nearest != null) {
            var station = stationForSky(player, nearest);
            if (station != null) {
                player.getPersistentData().putString("sableorbits_body",station.orbiting.name);
                if (station.state == OrbitalStation.StationState.ORBIT || lastSky.get(player) != station) sendSky(player,station);
            }
        } else if (LooseStations.reenterVacant(player)) {
            return;
        }
        if (neighbor.distanceSquared() > REENTRY_DISTANCE_SQUARED && player.getPersistentData().contains("sableorbits_body")) {
            var body = com.ntmspace.world.SolarSystem.body(player.getPersistentData().getString("sableorbits_body"));
            if (body != null && Orbit.isLandable(body)) SpaceTeleporter.teleport(player, Orbit.levelOf(body), player.getX(), 800, player.getZ(), false);
        }
    }
    static double gap(double p, double min, double max) { return Math.max(0, Math.max(min - p, p - max)); }
}
