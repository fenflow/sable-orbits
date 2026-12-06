package space.sableorbit;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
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
}
