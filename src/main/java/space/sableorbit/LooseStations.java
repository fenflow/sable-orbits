package space.sableorbit;

import com.ntmspace.orbit.Orbit;
import com.ntmspace.orbit.OrbitalStation;
import com.ntmspace.orbit.SpaceTeleporter;
import com.ntmspace.orbit.StationData;
import com.ntmspace.world.SolarSystem;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import space.sableorbit.mixin.TemplatePaletteAccess;

final class LooseStations {
    static final String EXPIRES = "looseStationExpires";
    private static final String DERELICT_PREFIX = "station_derelict_";
    private static final String RETURN = "sableorbits_derelict_return";
    private static final int MINUTE = 20 * 60;
    private static final Vec3 ARRIVAL = new Vec3(512.5, 128.5, 512.5);
    private static final List<Block> SKIP = List.of(Blocks.AIR, Blocks.CAVE_AIR, Blocks.VOID_AIR, Blocks.STRUCTURE_VOID, Blocks.STRUCTURE_BLOCK);

    static void tick(MinecraftServer server) {
        var world = server.overworld();
        if (server.getTickCount() % MINUTE != 0 || server.getPlayerList().getPlayerCount() == 0) return;
        var observers = server.getPlayerList().getPlayers().stream().filter(player -> Orbit.inOrbit(player.level())).toList();
        if (observers.isEmpty()) return;
        var bodies = new LinkedHashSet<SolarSystem.Body>();
        for (var player : observers) {
            var body = orbitingBody(player);
            if (body != null) bodies.add(body);
        }
        for (var body : bodies) {
            if (world.random.nextInt(30) != 0) continue;
            StationStructures.pickOrbital(world, body.name)
                .ifPresent(template -> discover(world, body, template));
        }
    }

    static SolarSystem.Body orbitingBody(ServerPlayer player) {
        var station = stationAt(player);
        return station != null && station.state == OrbitalStation.StationState.ORBIT ? station.orbiting : null;
    }

    static ServerSubLevel discover(ServerLevel source, SolarSystem.Body body, ResourceLocation template) {
        return discover(source, body, new StationStructures.OrbitalEntry(template, false));
    }

    static ServerSubLevel discover(ServerLevel source, SolarSystem.Body body, StationStructures.OrbitalEntry entry) {
        var hull = entry.assembly()
            ? StationStructures.assembly(source, entry.id()).map(assembly -> spawnAssembly(source, body, assembly, entry.id().toString(), false)).orElse(null)
            : spawn(source, body, entry.id());
        if (hull != null) {
            var message = Component.literal("Old space station detected around " + body.name + ": " + hull.getName()
                + ". Its orbit is decaying.");
            for (var player : source.getServer().getPlayerList().getPlayers()) {
                if (Orbit.inOrbit(player.level())) player.sendSystemMessage(message);
            }
        }
        return hull;
    }

    private static OrbitalStation stationAt(ServerPlayer player) {
        var level = player.serverLevel();
        if (level.dimension().equals(Orbit.ORBIT))
            return StationData.get(level.getServer()).getStationFromPosition(player.getBlockX(), player.getBlockZ());
        // Rendezvous participants in the same dimension always orbit the same body.
        for (var part : Stations.loaded(level))
            if (Stations.root(part) == part && Stations.nativeStation(part) != null) return Stations.nativeStation(part);
        return null;
    }

    static ServerSubLevel spawn(ServerLevel source, SolarSystem.Body body, ResourceLocation structure) {
        var template = source.getStructureManager().get(structure);
        return template.isEmpty() ? null : spawnTemplate(source, body, template.get(), structure.toString(), false);
    }

    static ServerSubLevel spawnPreview(ServerLevel source, SolarSystem.Body body, StructureTemplate template, String nameForLog) {
        return spawnTemplate(source, body, template, nameForLog, true);
    }

    static ServerSubLevel spawnPreview(ServerLevel source, SolarSystem.Body body, StationAssembly assembly, String nameForLog) {
        return spawnAssembly(source, body, assembly, nameForLog, true);
    }

    static boolean isTemporaryOrbit(ServerLevel level) {
        return StationWorkshop.isPreviewOrbit(level) || OrbitSpaces.isolated(level)
            && level.dimension().location().getPath().startsWith(DERELICT_PREFIX);
    }

    private static ServerSubLevel spawnTemplate(ServerLevel source, SolarSystem.Body body, StructureTemplate template,
                                               String nameForLog, boolean preview) {
        return spawn(source, body, nameForLog, preview, orbit -> {
            var hull = placeHull(orbit, template);
            return hull == null ? null : new StationAssemblyPlacement.Placed(hull, List.of(hull));
        });
    }

    private static ServerSubLevel spawnAssembly(ServerLevel source, SolarSystem.Body body, StationAssembly assembly,
                                               String nameForLog, boolean preview) {
        return spawn(source, body, nameForLog, preview, orbit -> StationAssemblyPlacement.place(orbit, assembly, ARRIVAL, false));
    }

    private static ServerSubLevel spawn(ServerLevel source, SolarSystem.Body body, String nameForLog, boolean preview,
                                       java.util.function.Function<ServerLevel, StationAssemblyPlacement.Placed> placer) {
        var server = source.getServer();
        var data = StationData.get(server);
        var address = StationLife.freeAddress(data);
        if (address == null) return null;
        // Reuse vacant event orbits. A surviving rendezvous group can keep its dimension indefinitely.
        ServerLevel orbit;
        for (int slot = 0; ; slot++) {
            String name = (preview ? StationWorkshop.ORBIT_PREFIX : DERELICT_PREFIX) + body.name + "_" + slot;
            orbit = OrbitSpaces.open(server, name);
            if (SubLevelContainer.getContainer(orbit) == null) return null;
            if (OrbitSpaces.noPlots(orbit) && orbit.players().isEmpty()) break;
        }
        if (!OrbitHazards.clearRetiredCopy(orbit)) {
            OrbitSpaces.retire(orbit);
            return null;
        }
        var placed = placer.apply(orbit);
        if (placed == null) {
            Sable.LOGGER.warn("Could not place orbital station structure {}", nameForLog);
            OrbitSpaces.retire(orbit);
            return null;
        }
        var hull = placed.root();
        var spaces = OrbitSpaces.data(server);
        OrbitalStation station = null;
        try {
            station = data.addStation(address[0], address[1], body);
            station.hasStation = true;
            station.name = (preview ? "Workshop derelict " : "Derelict ") + address[0] + ", " + address[1];
            hull.setName(station.name);
            var tag = new CompoundTag();
            tag.putUUID("root", hull.getUniqueId());
            tag.putInt("x", address[0]);
            tag.putInt("z", address[1]);
            tag.putLong(EXPIRES, server.overworld().getGameTime() + source.random.nextIntBetweenInclusive(5 * MINUTE, 15 * MINUTE));
            Stations.set(hull, tag);
            var member = tag.copy();
            member.remove(EXPIRES);
            for (var part : placed.parts()) {
                if (part != hull) Stations.set(part, member.copy());
            }
            var generation = new CompoundTag();
            generation.putUUID("id", hull.getUniqueId());
            generation.putString("body", body.name);
            generation.putBoolean("TrackEntities", true);
            spaces.derelictOrbits.put(orbit.dimension().location().getPath(), generation);
            spaces.setDirty();
            data.setDirty();
            return hull;
        } catch (RuntimeException failure) {
            Sable.LOGGER.error("Could not register orbital station structure {}", nameForLog, failure);
            StationAssemblyPlacement.remove(placed);
            if (station != null) StationLife.deregister(data, station);
            spaces.addresses.remove(address[0] + "," + address[1]);
            spaces.setDirty();
            OrbitSpaces.retire(orbit);
            return null;
        }
    }

    static List<ServerSubLevel> members(ServerSubLevel root) {
        return Stations.loaded(root.getLevel()).stream().filter(part -> !part.isRemoved() && Stations.root(part) == root).toList();
    }

    static boolean isDerelict(ServerSubLevel root) {
        return Stations.info(root).contains(EXPIRES);
    }

    private static ServerSubLevel placeHull(ServerLevel orbit, StructureTemplate template) {
        var size = template.getSize();
        if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0 || size.getY() > orbit.getHeight()) return null;
        var plots = SubLevelContainer.getContainer(orbit);
        // Transfers retain plot addresses. Use a high vacant slot so ordinary player ships, which
        // assemble from the low end of the same grid, can actually rendezvous with this station.
        var occupied = StationAssemblyPlacement.occupied(orbit);
        int side = 1 << plots.getLogSideLength();
        int index = occupied.previousClearBit(side * side - 1);
        if (index < 0) return null;
        var pose = new Pose3d();
        pose.position().set(512.5, 128.5, 512.5);
        var hull = (ServerSubLevel)plots.allocateSubLevel(UUID.randomUUID(), index % side, index / side, pose);
        boolean placed = false;
        try {
            var plot = hull.getPlot();
            var center = plot.getCenterBlock();
            var origin = center.offset(-size.getX() / 2, -size.getY() / 2, -size.getZ() / 2);
            var end = origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
            var first = new ChunkPos(origin);
            var last = new ChunkPos(end);
            if (!plot.contains(first) || !plot.contains(last) || orbit.isOutsideBuildHeight(origin)
                    || orbit.isOutsideBuildHeight(end)) return null;
            var footprint = BoundingBox.fromCorners(origin, end);
            var settings = new StructurePlaceSettings().setIgnoreEntities(true).setBoundingBox(footprint)
                .setKnownShape(true).addProcessor(new BlockIgnoreProcessor(SKIP));
            var palettes = ((TemplatePaletteAccess)template).sableorbits$palettes();
            if (palettes.isEmpty()) return null;
            // getRandomPalette is deterministic for this origin. Allocate only occupied chunks,
            // including when an NBT template describes a sparse hull spanning many chunks.
            var chunks = new HashSet<ChunkPos>();
            for (var block : settings.getRandomPalette(palettes, origin).blocks()) {
                var pos = origin.offset(block.pos());
                if (footprint.isInside(pos) && !SKIP.contains(block.state().getBlock())) chunks.add(new ChunkPos(pos));
            }
            if (chunks.isEmpty()) return null;
            orbit.getChunk(32, 32);
            for (var chunk : chunks) plot.newEmptyChunk(chunk);
            if (!template.placeInWorld(orbit, origin, origin, settings, orbit.random, Block.UPDATE_CLIENTS)
                    || !StationLife.intact(hull)) return null;
            var mass = hull.getMassTracker().getCenterOfMass();
            if (mass == null) return null;
            var actual = hull.logicalPose();
            actual.rotationPoint().set(mass);
            actual.position().set(512.5, 128.5, 512.5);
            plots.physicsSystem().getPipeline().teleport(hull, actual.position(), actual.orientation());
            plot.updateBoundingBox();
            hull.forceUpdateGlobalBounds();
            hull.updateLastPose();
            StationMachines.restore(hull);
            placed = true;
            return hull;
        } catch (RuntimeException error) {
            Sable.LOGGER.error("Could not stage a derelict station in {}", orbit.dimension().location(), error);
            return null;
        } finally {
            if (!placed) StationAssemblyPlacement.discard(hull);
        }
    }

    static void expire(ServerSubLevel root) {
        var orbit = root.getLevel();
        var server = orbit.getServer();
        var station = Stations.nativeStation(root);
        if (station == null) return;
        // Restore the complete saved guest/fragment set before making a destruction decision on startup.
        if (!ready(orbit)) return;
        var members = members(root);
        var visitors = Stations.loaded(orbit).stream().filter(part -> !part.isRemoved() && !members.contains(part)
            && Stations.root(part) != null && Stations.nativeStation(part) != null && StationLife.intact(part)).toList();
        for (var player : List.copyOf(orbit.players()))
            if (!finishVisit(player, station.orbiting, visitors)) remember(player);
        members.forEach(StationAssemblyPlacement::discard);
        if (StationWorkshop.isPreviewOrbit(orbit)) WorkshopOrbit.removePlatforms(orbit);
        if (OrbitSpaces.noPlots(orbit) && orbit.players().isEmpty()) {
            OrbitHazards.clearRetiredCopy(orbit);
        } else {
            OrbitHazards.clear(orbit);
        }
        StationLife.deregister(StationData.get(server), station);
        var store = OrbitSpaces.data(server);
        store.addresses.remove(station.dX + "," + station.dZ);
        store.setDirty();
        StationLife.repairVisits(orbit);
        OrbitSpaces.retire(orbit);
    }

    private static boolean ready(ServerLevel orbit) {
        var plots = SubLevelContainer.getContainer(orbit);
        if (plots == null) return false;
        for (var id : plots.getAllTickets().keySet()) {
            var part = plots.getSubLevel(id);
            if (part == null || part.getPlot().getLoadedChunks().isEmpty()) return false;
        }
        return true;
    }

    static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) remember(player);
    }

    static void remember(ServerPlayer player) {
        var orbit = player.serverLevel();
        if (!OrbitSpaces.isolated(orbit)) return;
        var name = orbit.dimension().location().getPath();
        var generation = OrbitSpaces.data(orbit.getServer()).derelictOrbits.getCompound(name);
        if (!generation.hasUUID("id")) return;
        var mark = player.getPersistentData().getCompound(RETURN);
        if (name.equals(mark.getString("dimension"))) return;
        mark = generation.copy();
        mark.putString("dimension", name);
        player.getPersistentData().put(RETURN, mark);
    }

    // A logged-out player is absent when the host burns up. An event dimension can subsequently
    // be reused after the last visitor leaves, so its name alone cannot identify a return visit.
    static boolean recover(ServerPlayer player) {
        if (!(player.getPersistentData().get(RETURN) instanceof CompoundTag mark)) return false;
        var orbit = player.serverLevel();
        var name = orbit.dimension().location().getPath();
        if (!OrbitSpaces.isolated(orbit) || !name.equals(mark.getString("dimension")) || !mark.hasUUID("id")) {
            player.getPersistentData().remove(RETURN);
            return false;
        }
        var generation = OrbitSpaces.data(orbit.getServer()).derelictOrbits.getCompound(name);
        var sameEvent = generation.hasUUID("id") && generation.getUUID("id").equals(mark.getUUID("id"));
        if (sameEvent && !ready(orbit)) return true;
        var remaining = sameEvent ? Stations.loaded(orbit).stream().filter(part -> !part.isRemoved()
            && Stations.root(part) != null && Stations.nativeStation(part) != null && StationLife.intact(part)).toList()
            : List.<ServerSubLevel>of();
        var host = remaining.stream().filter(part -> Stations.info(part).contains(EXPIRES)).findFirst();
        if (host.isPresent()) {
            if (orbit.getServer().overworld().getGameTime() >= Stations.info(host.get()).getLong(EXPIRES)) return true;
            player.getPersistentData().remove(RETURN);
            return false;
        }
        if (finishVisit(player, SolarSystem.body(mark.getString("body")), remaining)) forget(player);
        return true;
    }

    static void forget(ServerPlayer player) { player.getPersistentData().remove(RETURN); }

    // An abrupt stop can leave only an earlier player autosave, without its logout marker.
    static boolean reenterVacant(ServerPlayer player) {
        var orbit = player.serverLevel();
        var generation = OrbitSpaces.data(orbit.getServer()).derelictOrbits.getCompound(orbit.dimension().location().getPath());
        if (!generation.hasUUID("id")) return false;
        if (ready(orbit)) finishVisit(player, SolarSystem.body(generation.getString("body")), List.of());
        return true;
    }

    private static boolean finishVisit(ServerPlayer player, SolarSystem.Body body, List<ServerSubLevel> visitors) {
        if (visitors.isEmpty()) {
            var orbit = player.serverLevel();
            if (body != null) player.getPersistentData().putString("sableorbits_body", body.name);
            SpaceTeleporter.teleport(player, Orbit.levelOf(body), player.getX(), 800, player.getZ(), false);
            return player.serverLevel() != orbit;
        }
        var nearest = visitors.stream().min(Comparator.comparingDouble(part ->
            part.boundingBox().toMojang().distanceToSqr(player.position()))).orElseThrow();
        return nearest.boundingBox().toMojang().distanceToSqr(player.position()) <= 256 * 256
            || StationCommand.board(player, Stations.root(nearest));
    }
}
