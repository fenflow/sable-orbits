package space.sableorbit;

import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.util.SubLevelInclusiveLevelEntityGetter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

/** Supplements Minecraft's spatial index for entities whose contact or berth survives a pose change. */
public final class FlightOccupants {
    private static final Map<ServerSubLevel, Set<UUID>> tracked = new WeakHashMap<>();
    private static final Map<ServerLevel, Berths> berths = new WeakHashMap<>();

    private static final class Berths {
        final Map<UUID, UUID> byEntity = new HashMap<>();
        final Map<UUID, Set<UUID>> byPlot = new HashMap<>();

        void remove(UUID entity) {
            var previous = byEntity.remove(entity);
            if (previous == null) return;
            var occupants = byPlot.get(previous);
            occupants.remove(entity);
            if (occupants.isEmpty()) byPlot.remove(previous);
        }
    }

    public interface Member {
        UUID sableorbits$berth();
        void sableorbits$refreshFlightContact();
        void sableorbits$clearFlightContact();
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener((EntityLeaveLevelEvent event) -> {
            if (!(event.getLevel() instanceof ServerLevel level)) return;
            var entity = event.getEntity();
            ((Member) entity).sableorbits$clearFlightContact();
            removeBerth(level, entity);
        });
    }

    static void removeBerth(ServerLevel level, Entity entity) {
        var index = berths.get(level);
        if (index != null) index.remove(entity.getUUID());
    }

    public static void berth(ServerLevel level, Entity entity, UUID plot) {
        var index = berths.computeIfAbsent(level, ignored -> new Berths());
        var id = entity.getUUID();
        if (plot.equals(index.byEntity.get(id))) return;
        index.remove(id);
        index.byEntity.put(id, plot);
        index.byPlot.computeIfAbsent(plot, ignored -> new HashSet<>()).add(id);
    }

    public static void contact(Entity entity, ServerSubLevel previous, ServerSubLevel current) {
        if (previous != null) {
            var occupants = tracked.get(previous);
            if (occupants != null) occupants.remove(entity.getUUID());
        }
        if (current != null) tracked.computeIfAbsent(current, ignored -> new HashSet<>()).add(entity.getUUID());
    }

    static Set<Entity> candidates(ServerLevel level, List<ServerSubLevel> parts) {
        var candidates = new LinkedHashSet<Entity>(level.players());
        var entities = level.getEntities();
        var docks = berths.get(level);
        for (var part : parts) {
            // getContaining(entity) uses the storage chunk alone, even outside the occupied block bounds.
            var min = part.getPlot().getChunkMin();
            var max = part.getPlot().getChunkMax();
            var bounds = new AABB(min.getMinBlockX() - 1.0, -30_000_000, min.getMinBlockZ() - 1.0,
                max.getMaxBlockX() + 2.0, 30_000_000, max.getMaxBlockZ() + 2.0);
            if (entities instanceof SubLevelInclusiveLevelEntityGetter<Entity> inclusive)
                inclusive.getIgnoringSubLevels(bounds, candidates::add);
            else entities.get(bounds, candidates::add);
            var onDeck = tracked.get(part);
            if (onDeck != null) for (var id : onDeck) {
                var entity = level.getEntity(id);
                if (entity != null) candidates.add(entity);
            }
            if (docks != null) for (var id : docks.byPlot.getOrDefault(part.getUniqueId(), Set.of())) {
                var entity = level.getEntity(id);
                if (entity != null) candidates.add(entity);
            }
        }
        return candidates;
    }
}
