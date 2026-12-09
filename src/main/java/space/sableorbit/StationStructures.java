package space.sableorbit;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Either;
import java.util.HashMap;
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

    record OrbitalEntry(ResourceLocation id, boolean assembly) {
        private static final Codec<ResourceLocation> ASSEMBLY = ResourceLocation.CODEC.fieldOf("assembly").codec();
        static final Codec<OrbitalEntry> CODEC = Codec.either(ResourceLocation.CODEC, ASSEMBLY).xmap(
            entry -> entry.map(id -> new OrbitalEntry(id, false), id -> new OrbitalEntry(id, true)),
            entry -> entry.assembly() ? Either.right(entry.id()) : Either.left(entry.id()));
    }

    private record Pool(List<OrbitalEntry> orbital, List<ResourceLocation> falling) {
        static final Codec<Pool> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            OrbitalEntry.CODEC.listOf().optionalFieldOf("orbital", List.of()).forGetter(Pool::orbital),
            ResourceLocation.CODEC.listOf().optionalFieldOf("falling", List.of()).forGetter(Pool::falling)
        ).apply(instance, Pool::new));
    }

    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath("sableorbits", "station_events/pools.json");
    private static final Codec<Map<String, Pool>> CODEC = Codec.unboundedMap(Codec.STRING, Pool.CODEC);
    private static Map<String, Pool> pools = Map.of();
    private static final Set<ResourceLocation> missing = new HashSet<>();
    private static final Map<ResourceLocation, Optional<StationAssembly>> assemblies = new HashMap<>();

    static void register(AddReloadListenerEvent event) { event.addListener(new StationStructures()); }

    @Override public void onResourceManagerReload(ResourceManager resources) {
        try (var reader = resources.openAsReader(FILE)) {
            pools = CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
        } catch (Exception ex) {
            pools = Map.of();
            LogUtils.getLogger().error("Could not read {}. Station events are disabled until the next datapack reload.", FILE, ex);
        }
        missing.clear();
        assemblies.clear();
        StationBuilder.invalidateCatalogs();
    }

    static Optional<ResourceLocation> pickFalling(ServerLevel level, String body) {
        var pool = pools.get(body);
        if (pool == null) return Optional.empty();
        var candidates = pool.falling;
        if (candidates.isEmpty()) return Optional.empty();
        // Check templates lazily after the structure manager has applied the datapack reload.
        int first = level.random.nextInt(candidates.size());
        for (int offset = 0; offset < candidates.size(); offset++) {
            var id = candidates.get((first + offset) % candidates.size());
            if (hasTemplate(level, id)) return Optional.of(id);
        }
        return Optional.empty();
    }

    static Optional<OrbitalEntry> pickOrbital(ServerLevel level, String body) {
        var pool = pools.get(body);
        if (pool == null || pool.orbital().isEmpty()) return Optional.empty();
        var candidates = pool.orbital();
        int first = level.random.nextInt(candidates.size());
        for (int offset = 0; offset < candidates.size(); offset++) {
            var candidate = candidates.get((first + offset) % candidates.size());
            if (candidate.assembly() ? assembly(level, candidate.id()).isPresent() : hasTemplate(level, candidate.id()))
                return Optional.of(candidate);
        }
        return Optional.empty();
    }

    static Optional<StationAssembly> assembly(ServerLevel level, ResourceLocation id) {
        return assemblies.computeIfAbsent(id, key -> {
            var loaded = StationAssembly.find(level, key);
            if (loaded.isEmpty()) LogUtils.getLogger().warn("Station event assembly {} is unavailable", key);
            return loaded;
        });
    }

    private static boolean hasTemplate(ServerLevel level, ResourceLocation id) {
        if (missing.contains(id)) return false;
        if (level.getStructureManager().get(id).isPresent()) return true;
        if (missing.add(id)) LogUtils.getLogger().warn("Station event template {} is missing", id);
        return false;
    }

    static JsonElement exportPool(JsonElement previous, Predicate<ResourceLocation> inExport, Predicate<ResourceLocation> assemblyInExport,
                                  List<String> bodies, Kind kind, ResourceLocation addition, boolean assembly) {
        if (assembly && kind == Kind.FALLING) throw new IllegalArgumentException("Assemblies are orbital events.");
        var merged = new LinkedHashMap<>(pools);
        if (previous != null) {
            CODEC.parse(JsonOps.INSTANCE, previous).getOrThrow().forEach((name, pool) -> {
                var existing = merged.getOrDefault(name, new Pool(List.of(), List.of()));
                merged.put(name, new Pool(append(existing.orbital(), pool.orbital().stream()
                    .filter(entry -> (entry.assembly() ? assemblyInExport : inExport).test(entry.id())).toList()),
                    append(existing.falling(), pool.falling().stream().filter(inExport).toList())));
            });
        }
        for (var body : bodies) {
            var existing = merged.getOrDefault(body, new Pool(List.of(), List.of()));
            merged.put(body, kind == Kind.ORBITAL
                ? new Pool(append(existing.orbital(), List.of(new OrbitalEntry(addition, assembly))), existing.falling())
                : new Pool(existing.orbital(), append(existing.falling(), List.of(addition))));
        }
        return CODEC.encodeStart(JsonOps.INSTANCE, merged).getOrThrow();
    }

    private static <T> List<T> append(List<T> first, List<T> second) {
        var combined = new LinkedHashSet<>(first);
        combined.addAll(second);
        return List.copyOf(combined);
    }
}
