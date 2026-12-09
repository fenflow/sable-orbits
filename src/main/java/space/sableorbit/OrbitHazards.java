package space.sableorbit;

import com.hbm.entity.effect.EntityBlackHole;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.hbm.entity.effect.EntityCloudSolinium;
import com.hbm.entity.effect.EntityCloudTom;
import com.hbm.entity.effect.EntityEMPBlast;
import com.hbm.entity.effect.EntityFalloutRain;
import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.effect.EntityMist;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityDeathBlast;
import com.hbm.entity.logic.EntityEMP;
import com.hbm.entity.logic.EntityExplosionChunkloading;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.entity.logic.EntityOrbitalLaser;
import com.hbm.entity.logic.EntityTomBlast;
import com.hbm.entity.projectile.EntityFallingNuke;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.entity.projectile.EntityRubble;
import com.hbm.entity.projectile.EntityZirnoxDebris;
import com.hbm.handler.pollution.PollutionSavedData;
import com.hbm.handler.radiation.RadiationSavedData;
import com.hbm.handler.radiation.RadiationSystemNT;
import dev.ryanhcode.sable.Sable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;
import net.minecraft.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

final class OrbitHazards {
    private static final String EFFECT_EPOCH = "sableorbits_hazard_epoch";
    private static final String TEMPORARY_GENERATION = "sableorbits_wreck_generation";
    private static final Pattern REGION = Pattern.compile("r\\.-?\\d+\\.-?\\d+\\.mca");
    private static final Map<ServerLevel, Boolean> vacancy = new WeakHashMap<>();
    private static final Map<ServerLevel, CleanupRetry> retries = new WeakHashMap<>();
    private record CleanupRetry(long after, UUID epoch, UUID generation) {}
    private static final Set<Path> sweeping = new HashSet<>();
    private static final Set<Path> resweep = new HashSet<>();
    private static final String RETIRED = ".sableorbits-radiation-";

    static void register() {
        NeoForge.EVENT_BUS.addListener(OrbitHazards::join);
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Pre event) -> {
            if (event.getLevel() instanceof ServerLevel level) updateVacancy(level);
        });
    }

    static boolean manages(ServerLevel level) {
        return StationWorkshop.isPreview(level)
            || OrbitSpaces.isolated(level) && level.dimension().location().getPath().startsWith("station_");
    }

    static boolean transientEffect(Entity entity) {
        // Antimatter blasts also inherit HBM's chunk-loading explosion class.
        return entity instanceof EntityBlackHole || entity instanceof EntityExplosionChunkloading
            || entity instanceof EntityNukeExplosionMK5 || entity instanceof EntityNukeTorex
            || entity instanceof EntityCloudFleija || entity instanceof EntityCloudFleijaRainbow
            || entity instanceof EntityCloudSolinium || entity instanceof EntityCloudTom
            || entity instanceof EntityFalloutRain || entity instanceof EntityMist || entity instanceof EntityFireLingering
            || entity instanceof EntityEMP || entity instanceof EntityEMPBlast || entity instanceof EntityOrbitalLaser
            || entity instanceof EntityDeathBlast || entity instanceof EntityTomBlast || entity instanceof EntityFallingNuke
            || entity instanceof EntityRBMKDebris || entity instanceof EntityRubble || entity instanceof EntityZirnoxDebris;
    }

    static void join(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !manages(level) || event.getEntity() instanceof Player) return;
        var entity = event.getEntity();
        var marker = entity.getPersistentData();
        if (LooseStations.isTemporaryOrbit(level)) {
            var generation = OrbitSpaces.data(level.getServer()).derelictOrbits.getCompound(level.dimension().location().getPath());
            if (generation.getBoolean("TrackEntities") && generation.hasUUID("id")) {
                var id = generation.getUUID("id");
                if (event.loadedFromDisk() && (!marker.hasUUID(TEMPORARY_GENERATION)
                        || !marker.getUUID(TEMPORARY_GENERATION).equals(id))) {
                    discard(event, entity);
                    return;
                }
                marker.putUUID(TEMPORARY_GENERATION, id);
            }
        }
        if (!transientEffect(entity)) return;
        var epoch = epoch(level);
        if (level.players().isEmpty() || (event.loadedFromDisk() || marker.hasUUID(EFFECT_EPOCH))
            && (epoch == null || !marker.hasUUID(EFFECT_EPOCH) || !marker.getUUID(EFFECT_EPOCH).equals(epoch))) {
            discard(event, entity);
            return;
        }
        if (epoch == null) epoch = advanceEpoch(level);
        marker.putUUID(EFFECT_EPOCH, epoch);
    }

    private static void discard(EntityJoinLevelEvent event, Entity entity) {
        event.setCanceled(true);
        entity.discard();
    }

    static void updateVacancy(ServerLevel level) {
        if (!manages(level)) return;
        boolean empty = level.players().isEmpty();
        var previous = vacancy.get(level);
        if (previous != null && previous == empty) {
            var retry = retries.get(level);
            if (retry != null && empty && level.getGameTime() >= retry.after()) {
                if (Objects.equals(retry.epoch(), epoch(level)) && Objects.equals(retry.generation(), generation(level)))
                    clearContamination(level);
                else retries.remove(level);
            }
            return;
        }
        if (empty) clear(level);
        else {
            vacancy.put(level, false);
            clearContamination(level);
        }
    }

    static boolean clearRetiredCopy(ServerLevel level) {
        return LooseStations.isTemporaryOrbit(level) && level.players().isEmpty() && OrbitSpaces.noPlots(level)
            && clear(level, true);
    }

    static boolean clear(ServerLevel level) {
        return clear(level, false);
    }

    private static boolean clear(ServerLevel level, boolean discardEverything) {
        if (!manages(level)) return false;
        vacancy.put(level, level.players().isEmpty());
        advanceEpoch(level);
        BlastPressure.clear(level);
        var effects = new ArrayList<Entity>();
        for (var entity : level.getAllEntities()) {
            if (transientEffect(entity) || discardEverything && !(entity instanceof Player)) effects.add(entity);
        }
        effects.forEach(Entity::discard);
        return clearContamination(level);
    }

    private static boolean clearContamination(ServerLevel level) {
        var pollution = PollutionSavedData.getExisting(level);
        if (pollution != null && !pollution.pollution.isEmpty()) {
            pollution.pollution.clear();
            pollution.setDirty();
        }
        // The native clear removes live sections and pending reads. Close their worker before
        // touching cold region files, which the native command cannot see when chunks are unloaded.
        try {
            var world = level.getServer().getWorldPath(LevelResource.ROOT).toRealPath();
            var dimension = DimensionType.getStorageFolder(level.dimension(), world);
            if (Files.isRegularFile(dimension.resolve("data").resolve("hbm_hbm_radiation.dat"), LinkOption.NOFOLLOW_LINKS)) {
                RadiationSavedData.get(level).drainTo((x, z, radiation) -> {});
            }
            RadiationSystemNT.clearWorld(level);
            RadiationSystemNT.closeWorld(level);
            retireRadiation(dimension);
            retries.remove(level);
            return true;
        } catch (IOException | UncheckedIOException error) {
            // A busy level may have new radiation by the time a locked directory becomes writable.
            // Its next normal reset can try again. Retired copies cannot be reused on failure.
            retries.put(level, new CleanupRetry(level.getGameTime() + 100, epoch(level), generation(level)));
            Sable.LOGGER.error("Could not clear saved radiation in {}", level.dimension().location(), error);
            return false;
        }
    }

    static void retireRadiation(Path dimension) throws IOException {
        var storage = dimension.resolve("hbm_radiation");
        if (!Files.notExists(storage, LinkOption.NOFOLLOW_LINKS)) {
            if (!Files.isDirectory(storage, LinkOption.NOFOLLOW_LINKS) || !storage.toRealPath().equals(storage))
                throw new IOException("Unexpected radiation storage path " + storage);
            // A same-filesystem rename separates every old region from newly opened sidecars.
            Files.move(storage, dimension.resolve(RETIRED + UUID.randomUUID()));
        }
        // A previous server may have stopped after the rename. Only detached generations are swept.
        synchronized (sweeping) {
            if (!sweeping.add(dimension)) {
                resweep.add(dimension);
                return;
            }
        }
        Util.ioPool().execute(() -> sweep(dimension));
    }

    private static void sweep(Path dimension) {
        boolean again;
        do {
            try {
                if (Files.isDirectory(dimension, LinkOption.NOFOLLOW_LINKS) && dimension.toRealPath().equals(dimension)) {
                    try (var generations = Files.newDirectoryStream(dimension, RETIRED + "*")) {
                        for (var generation : generations) {
                            if (!Files.isDirectory(generation, LinkOption.NOFOLLOW_LINKS)) continue;
                            String suffix = generation.getFileName().toString().substring(RETIRED.length());
                            if (suffix.length() != 36) continue;
                            try {
                                if (!UUID.fromString(suffix).toString().equals(suffix)) continue;
                            } catch (IllegalArgumentException invalid) { continue; }
                            try {
                                clearRadiationFiles(generation);
                                Files.deleteIfExists(generation);
                            } catch (DirectoryNotEmptyException keepOtherFiles) {
                                // Preserve unrecognized files in their detached generation.
                            } catch (IOException error) {
                                Sable.LOGGER.warn("Could not reclaim retired radiation directory {}", generation, error);
                            }
                        }
                    }
                }
            } catch (IOException | UncheckedIOException error) {
                Sable.LOGGER.warn("Could not reclaim retired radiation in {}", dimension, error);
            } finally {
                synchronized (sweeping) {
                    again = resweep.remove(dimension);
                    if (!again) sweeping.remove(dimension);
                }
            }
        } while (again);
    }

    private static void clearRadiationFiles(Path storage) throws IOException {
        if (Files.notExists(storage, LinkOption.NOFOLLOW_LINKS)) return;
        if (!Files.isDirectory(storage, LinkOption.NOFOLLOW_LINKS) || !storage.toRealPath().equals(storage)) {
            throw new IOException("Unexpected radiation storage path " + storage);
        }
        try (var regions = Files.newDirectoryStream(storage, file -> REGION.matcher(file.getFileName().toString()).matches())) {
            for (var region : regions) if (Files.isRegularFile(region, LinkOption.NOFOLLOW_LINKS)) Files.deleteIfExists(region);
        }
    }

    private static UUID epoch(ServerLevel level) {
        var epochs = OrbitSpaces.data(level.getServer()).hazardEpochs;
        var path = level.dimension().location().getPath();
        return epochs.hasUUID(path) ? epochs.getUUID(path) : null;
    }

    private static UUID generation(ServerLevel level) {
        var data = OrbitSpaces.data(level.getServer()).derelictOrbits.getCompound(level.dimension().location().getPath());
        return data.hasUUID("id") ? data.getUUID("id") : null;
    }

    private static UUID advanceEpoch(ServerLevel level) {
        var data = OrbitSpaces.data(level.getServer());
        var epoch = UUID.randomUUID();
        data.hazardEpochs.putUUID(level.dimension().location().getPath(), epoch);
        data.setDirty();
        return epoch;
    }
}
