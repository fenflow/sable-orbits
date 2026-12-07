package space.sableorbit;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

final class StationStructures implements ResourceManagerReloadListener {
    enum Kind { ORBITAL, FALLING }

    private record Pool(List<ResourceLocation> orbital, List<ResourceLocation> falling) {
        static final Codec<Pool> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.listOf().optionalFieldOf("orbital", List.of()).forGetter(Pool::orbital),
            ResourceLocation.CODEC.listOf().optionalFieldOf("falling", List.of()).forGetter(Pool::falling)
        ).apply(instance, Pool::new));
    }

    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath("sableorbits", "station_events/pools.json");
    private static final Codec<Map<String, Pool>> CODEC = Codec.unboundedMap(Codec.STRING, Pool.CODEC);
    private static Map<String, Pool> pools = Map.of();
    private static final Set<ResourceLocation> missing = new HashSet<>();

    static void register(AddReloadListenerEvent event) { event.addListener(new StationStructures()); }

    @Override public void onResourceManagerReload(ResourceManager resources) {
        try (var reader = resources.openAsReader(FILE)) {
            pools = CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
        } catch (Exception ex) {
            pools = Map.of();
            LogUtils.getLogger().error("Could not read {}. Station events are disabled until the next datapack reload.", FILE, ex);
        }
        missing.clear();
    }

    static Optional<ResourceLocation> pick(ServerLevel level, String body, Kind kind) {
        var pool = pools.get(body);
        if (pool == null) return Optional.empty();
        var candidates = kind == Kind.ORBITAL ? pool.orbital : pool.falling;
        if (candidates.isEmpty()) return Optional.empty();
        // Check templates lazily after the structure manager has applied the datapack reload.
        int first = level.random.nextInt(candidates.size());
        for (int offset = 0; offset < candidates.size(); offset++) {
            var id = candidates.get((first + offset) % candidates.size());
            if (missing.contains(id)) continue;
            if (level.getStructureManager().get(id).isPresent()) return Optional.of(id);
            if (missing.add(id)) LogUtils.getLogger().warn("Station event template {} is missing", id);
        }
        return Optional.empty();
    }

    static JsonElement exportPool(JsonElement previous, Predicate<ResourceLocation> inExport,
                                  String body, Kind kind, ResourceLocation addition) {
        var merged = new LinkedHashMap<>(pools);
        if (previous != null) {
            CODEC.parse(JsonOps.INSTANCE, previous).getOrThrow().forEach((name, pool) -> {
                var existing = merged.getOrDefault(name, new Pool(List.of(), List.of()));
                merged.put(name, new Pool(append(existing.orbital(), pool.orbital().stream().filter(inExport).toList()),
                    append(existing.falling(), pool.falling().stream().filter(inExport).toList())));
            });
        }
        var existing = merged.getOrDefault(body, new Pool(List.of(), List.of()));
        var selected = List.of(addition);
        merged.put(body, kind == Kind.ORBITAL
            ? new Pool(append(existing.orbital(), selected), existing.falling())
            : new Pool(existing.orbital(), append(existing.falling(), selected)));
        return CODEC.encodeStart(JsonOps.INSTANCE, merged).getOrThrow();
    }

    private static List<ResourceLocation> append(List<ResourceLocation> first, List<ResourceLocation> second) {
        var combined = new LinkedHashSet<>(first);
        combined.addAll(second);
        return List.copyOf(combined);
    }
}
