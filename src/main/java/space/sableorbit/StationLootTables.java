package space.sableorbit;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.FileUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

final class StationLootTables {
    static final int MAX_POOLS = 16;
    static final int MAX_ENTRIES = 32;
    static final int MAX_ROLLS = 64;
    static final int MAX_COUNT = 256;
    static final int MAX_WEIGHT = 10000;
    static final int MAX_SAMPLES = 1000;
    private static final int MAX_TOTAL_ROLLS = 256;
    private static final ResourceLocation SAMPLE_ID = ResourceLocation.fromNamespaceAndPath("sableorbits", "workshop_sample");

    enum Mode { WEIGHTED, INDEPENDENT }
    enum Condition { ALWAYS, DAY, NIGHT, RAINING, THUNDERING, DRY }
    enum Scenario {
        CURRENT, CLEAR_DAY, CLEAR_NIGHT, RAIN_DAY, RAIN_NIGHT, THUNDER_DAY, THUNDER_NIGHT;

        boolean matches(Condition condition) {
            return switch (condition) {
                case ALWAYS -> true;
                case DAY -> this == CLEAR_DAY || this == RAIN_DAY || this == THUNDER_DAY;
                case NIGHT -> this == CLEAR_NIGHT || this == RAIN_NIGHT || this == THUNDER_NIGHT;
                case RAINING -> this == RAIN_DAY || this == RAIN_NIGHT || this == THUNDER_DAY || this == THUNDER_NIGHT;
                case THUNDERING -> this == THUNDER_DAY || this == THUNDER_NIGHT;
                case DRY -> this == CLEAR_DAY || this == CLEAR_NIGHT;
            };
        }

        Set<Condition> snapshot(ServerLevel level) {
            var active = EnumSet.of(Condition.ALWAYS);
            if (this == CURRENT) {
                // These are the same inputs used by vanilla time_check and weather_check.
                long time = level.getDayTime() % 24000;
                if (time >= 0) active.add(time < 12000 ? Condition.DAY : Condition.NIGHT);
                active.add(level.isRaining() ? Condition.RAINING : Condition.DRY);
                if (level.isThundering()) active.add(Condition.THUNDERING);
            } else {
                for (var condition : Condition.values()) if (matches(condition)) active.add(condition);
            }
            return active;
        }
    }

    record Entry(ItemStack stack, int weight, int minCount, int maxCount, double chance, Condition condition) {
        Entry {
            stack = stack.copyWithCount(1);
        }

        static Entry read(CompoundTag tag, HolderLookup.Provider registries) {
            return new Entry(ItemStack.parseOptional(registries, tag.getCompound("Stack")),
                number(tag, "Weight", 1), number(tag, "MinCount", 1), number(tag, "MaxCount", 1),
                tag.contains("Chance", Tag.TAG_ANY_NUMERIC) ? tag.getDouble("Chance") : 100,
                readEnum(Condition.class, tag.getString("Condition"), Condition.ALWAYS));
        }

        CompoundTag write(HolderLookup.Provider registries) {
            var tag = new CompoundTag();
            if (!stack.isEmpty()) tag.put("Stack", stack.save(registries));
            tag.putInt("Weight", weight);
            tag.putInt("MinCount", minCount);
            tag.putInt("MaxCount", maxCount);
            tag.putDouble("Chance", chance);
            tag.putString("Condition", condition.name());
            return tag;
        }
    }

    record Pool(Mode mode, int minRolls, int maxRolls, Condition condition, List<Entry> entries) {
        Pool {
            entries = List.copyOf(entries);
        }

        static Pool read(CompoundTag tag, HolderLookup.Provider registries) {
            var entries = new ArrayList<Entry>();
            var encoded = tag.getList("Entries", Tag.TAG_COMPOUND);
            for (int index = 0; index < Math.min(encoded.size(), MAX_ENTRIES + 1); index++) {
                entries.add(Entry.read(encoded.getCompound(index), registries));
            }
            return new Pool(readEnum(Mode.class, tag.getString("Mode"), Mode.WEIGHTED),
                number(tag, "MinRolls", 1), number(tag, "MaxRolls", 1),
                readEnum(Condition.class, tag.getString("Condition"), Condition.ALWAYS), entries);
        }

        CompoundTag write(HolderLookup.Provider registries) {
            var tag = new CompoundTag();
            tag.putString("Mode", mode.name());
            tag.putInt("MinRolls", minRolls);
            tag.putInt("MaxRolls", maxRolls);
            tag.putString("Condition", condition.name());
            var encoded = new ListTag();
            for (var entry : entries) encoded.add(entry.write(registries));
            tag.put("Entries", encoded);
            return tag;
        }
    }

    record Draft(List<Pool> pools) {
        Draft {
            pools = List.copyOf(pools);
        }

        static Draft read(CompoundTag tag, HolderLookup.Provider registries) {
            var pools = new ArrayList<Pool>();
            var encoded = tag.getList("Pools", Tag.TAG_COMPOUND);
            for (int index = 0; index < Math.min(encoded.size(), MAX_POOLS + 1); index++) {
                pools.add(Pool.read(encoded.getCompound(index), registries));
            }
            return new Draft(pools);
        }

        CompoundTag write(HolderLookup.Provider registries) {
            var tag = new CompoundTag();
            var encoded = new ListTag();
            for (var pool : pools) encoded.add(pool.write(registries));
            tag.put("Pools", encoded);
            return tag;
        }
    }

    record Sample(List<String> errors, List<SampleRow> rows, int rolls, int emptyRolls) {}
    record SampleRow(ItemStack stack, int hits, long total) {}
    private record Compiled(JsonObject json, LootTable table) {}

    private StationLootTables() {}

    static List<ResourceLocation> ids(ServerLevel level) {
        return storage(level).drafts.keySet().stream().sorted().toList();
    }

    static Draft get(ServerLevel level, ResourceLocation id) {
        var encoded = storage(level).drafts.get(id);
        return encoded == null ? null : Draft.read(encoded, level.registryAccess());
    }

    static boolean hasDraft(ServerLevel level, ResourceLocation id) {
        return storage(level).drafts.containsKey(id);
    }

    static List<String> save(ServerLevel level, ResourceLocation id, Draft draft) {
        if (id == null || id.getNamespace().equals(".") || id.getNamespace().equals("..")
                || FileUtil.decomposePath(id.getPath()).result().isEmpty()) {
            return List.of("Enter a valid namespaced loot table path.");
        }
        var errors = validate(draft);
        if (!errors.isEmpty()) return errors;
        try {
            var compiled = compile(level, id, draft, null);
            var encoded = draft.write(level.registryAccess());
            StationWorkshopDatapack.saveLoot(level.getServer(), id, compiled.json);
            var storage = storage(level);
            storage.drafts.put(id, encoded);
            storage.compiled.put(id, compiled);
            storage.invalid.remove(id);
            storage.setDirty();
            return List.of();
        } catch (IllegalArgumentException invalid) {
            return List.of("This loot table could not be saved. " + invalid.getMessage());
        } catch (IOException error) {
            LogUtils.getLogger().warn("Could not write workshop loot table {}", id, error);
            return List.of("Could not save the loot table to the world datapack. Check the server log.");
        }
    }

    static void migrateDrafts(MinecraftServer server) {
        var level = server.overworld();
        var pack = StationWorkshopDatapack.root(server);
        for (var id : ids(level)) {
            try {
                if (Files.isRegularFile(StationWorkshopDatapack.lootPath(pack, id))) continue;
                var compiled = prepared(level, id);
                if (compiled != null) StationWorkshopDatapack.saveLoot(server, id, compiled.json);
            } catch (IOException | IllegalArgumentException error) {
                LogUtils.getLogger().warn("Could not copy existing workshop loot table {} into the world datapack: {}",
                    id, error.getMessage());
            }
        }
    }

    static JsonObject draftJson(ServerLevel level, ResourceLocation id) {
        var compiled = prepared(level, id);
        return compiled == null ? null : compiled.json.deepCopy();
    }

    static LootTable resolve(ServerLevel level, ResourceLocation id, boolean preview) {
        if (id == null) return LootTable.EMPTY;
        if (preview) {
            var compiled = prepared(level, id);
            if (compiled != null) return compiled.table;
        }
        return level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
    }

    private static Compiled prepared(ServerLevel level, ResourceLocation id) {
        var data = storage(level);
        var compiled = data.compiled.get(id);
        if (compiled != null) return compiled;
        if (!data.drafts.containsKey(id) || data.invalid.contains(id)) return null;
        var draft = get(level, id);
        try {
            var errors = validate(draft);
            if (!errors.isEmpty()) throw new IllegalArgumentException(String.join(" ", errors));
            compiled = compile(level, id, draft, null);
            data.compiled.put(id, compiled);
            return compiled;
        } catch (IllegalArgumentException invalid) {
            data.invalid.add(id);
            LogUtils.getLogger().warn("Could not load workshop loot table {}: {}", id, invalid.getMessage());
            return null;
        }
    }

    static List<String> validate(Draft draft) {
        if (draft == null || draft.pools.isEmpty() || draft.pools.size() > MAX_POOLS) {
            return List.of("Add 1 to " + MAX_POOLS + " pools.");
        }
        var errors = new ArrayList<String>();
        long totalRolls = 0;
        for (int i = 0; i < draft.pools.size(); i++) {
            var pool = draft.pools.get(i);
            String name = "Pool " + (i + 1);
            if (pool.minRolls < 0 || pool.maxRolls < pool.minRolls || pool.maxRolls > MAX_ROLLS) {
                errors.add(name + " needs an ordered roll range from 0 to " + MAX_ROLLS + ".");
            }
            if (pool.entries.isEmpty() || pool.entries.size() > MAX_ENTRIES) {
                errors.add(name + " needs 1 to " + MAX_ENTRIES + " entries.");
            }
            totalRolls += (long)pool.maxRolls * (pool.mode == Mode.WEIGHTED ? 1 : pool.entries.size());
            for (int j = 0; j < pool.entries.size(); j++) {
                var entry = pool.entries.get(j);
                String row = name + ", entry " + (j + 1);
                if (entry.stack.isEmpty()) errors.add(row + " needs an item.");
                if (pool.mode == Mode.WEIGHTED && (entry.weight < 1 || entry.weight > MAX_WEIGHT)) {
                    errors.add(row + " needs a weight from 1 to " + MAX_WEIGHT + ".");
                }
                if (entry.minCount < 0 || entry.maxCount < entry.minCount || entry.maxCount > MAX_COUNT) {
                    errors.add(row + " needs an ordered count range from 0 to " + MAX_COUNT + ".");
                }
                if (!Double.isFinite(entry.chance) || entry.chance < 0 || entry.chance > 100) {
                    errors.add(row + " needs a chance from 0% to 100%.");
                }
            }
        }
        if (totalRolls > MAX_TOTAL_ROLLS) errors.add("One opening can roll up to " + MAX_TOTAL_ROLLS + " entries.");
        return List.copyOf(errors);
    }

    private static Compiled compile(ServerLevel level, ResourceLocation id, Draft draft, Set<Condition> sampleConditions) {
        var ops = RegistryOps.create(JsonOps.INSTANCE, level.registryAccess());
        var json = new JsonObject();
        json.addProperty("type", "minecraft:chest");
        var pools = new JsonArray();
        for (var pool : draft.pools) {
            if (pool.mode == Mode.WEIGHTED) pools.add(poolJson(ops, pool, pool.entries, sampleConditions));
            else for (var entry : pool.entries) pools.add(poolJson(ops, pool, List.of(entry), sampleConditions));
        }
        json.add("pools", pools);
        var table = LootTable.DIRECT_CODEC.parse(ops, json).getOrThrow(IllegalArgumentException::new);
        var problems = new ProblemReporter.Collector();
        table.validate(new ValidationContext(problems, LootContextParamSets.CHEST));
        problems.getReport().ifPresent(report -> { throw new IllegalArgumentException(report); });
        table.setLootTableId(id);
        return new Compiled(json, table);
    }

    private static JsonObject poolJson(RegistryOps<JsonElement> ops, Pool pool, List<Entry> poolEntries,
                                       Set<Condition> sampleConditions) {
        var object = new JsonObject();
        object.add("rolls", amount(pool.minRolls, pool.maxRolls));
        var entries = new JsonArray();
        for (var entry : poolEntries) {
            var item = new JsonObject();
            item.addProperty("type", "minecraft:item");
            item.addProperty("name", BuiltInRegistries.ITEM.getKey(entry.stack.getItem()).toString());
            if (pool.mode == Mode.WEIGHTED) item.addProperty("weight", entry.weight);
            var conditions = new JsonArray();
            addCondition(conditions, entry.condition, sampleConditions);
            if (entry.chance < 100) conditions.add(chance(entry.chance / 100));
            if (!conditions.isEmpty()) item.add("conditions", conditions);
            var functions = new JsonArray();
            if (!entry.stack.getComponentsPatch().isEmpty()) {
                var components = new JsonObject();
                components.addProperty("function", "minecraft:set_components");
                components.add("components", DataComponentPatch.CODEC.encodeStart(ops, entry.stack.getComponentsPatch())
                    .getOrThrow(IllegalArgumentException::new));
                functions.add(components);
            }
            if (entry.minCount != 1 || entry.maxCount != 1) {
                var count = new JsonObject();
                count.addProperty("function", "minecraft:set_count");
                count.add("count", amount(entry.minCount, entry.maxCount));
                functions.add(count);
            }
            if (!functions.isEmpty()) item.add("functions", functions);
            entries.add(item);
        }
        object.add("entries", entries);
        var conditions = new JsonArray();
        addCondition(conditions, pool.condition, sampleConditions);
        if (!conditions.isEmpty()) object.add("conditions", conditions);
        return object;
    }

    private static JsonElement amount(int min, int max) {
        if (min == max) return new JsonPrimitive(min);
        var range = new JsonObject();
        range.addProperty("type", "minecraft:uniform");
        range.addProperty("min", min);
        range.addProperty("max", max);
        return range;
    }

    private static JsonObject chance(double ratio) {
        var chance = new JsonObject();
        chance.addProperty("condition", "minecraft:random_chance");
        chance.addProperty("chance", ratio);
        return chance;
    }

    private static void addCondition(JsonArray conditions, Condition condition, Set<Condition> sampleConditions) {
        if (condition == Condition.ALWAYS) return;
        if (sampleConditions != null) {
            if (!sampleConditions.contains(condition)) conditions.add(chance(0));
            return;
        }
        var object = new JsonObject();
        if (condition == Condition.DAY || condition == Condition.NIGHT) {
            object.addProperty("condition", "minecraft:time_check");
            object.addProperty("period", 24000);
            var range = new JsonObject();
            range.addProperty("min", condition == Condition.DAY ? 0 : 12000);
            range.addProperty("max", condition == Condition.DAY ? 11999 : 23999);
            object.add("value", range);
        } else {
            object.addProperty("condition", "minecraft:weather_check");
            if (condition == Condition.THUNDERING) object.addProperty("thundering", true);
            else object.addProperty("raining", condition == Condition.RAINING);
        }
        conditions.add(object);
    }

    static Sampling beginSample(ServerLevel level, ResourceLocation id, Draft draft, ServerPlayer player, int trials, Scenario scenario) {
        if (draft == null && id != null) draft = get(level, id);
        LootTable table;
        var counts = new LinkedHashMap<StackKey, SampleCount>();
        if (draft == null) {
            if (scenario != Scenario.CURRENT) return new Sampling(List.of("Simulated conditions are available for workshop loot tables."));
            if (id == null) return new Sampling(List.of("Enter a loot table ID."));
            table = resolve(level, id, false);
            if (table == LootTable.EMPTY) return new Sampling(List.of("No loot table named " + id + "."));
            if (!LootContextParamSets.CHEST.getAllowed().containsAll(table.getParamSet().getRequired())) {
                return new Sampling(List.of("This table needs a loot context other than opening a container."));
            }
        } else {
            var errors = validate(draft);
            if (!errors.isEmpty()) return new Sampling(errors);
            try {
                table = compile(level, id == null ? SAMPLE_ID : id, draft, scenario.snapshot(level)).table;
            } catch (IllegalArgumentException invalid) {
                return new Sampling(List.of("This loot table could not be rolled. " + invalid.getMessage()));
            }
            for (var pool : draft.pools) for (var entry : pool.entries) counts.putIfAbsent(new StackKey(entry.stack), new SampleCount());
        }
        var params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, player == null ? Vec3.atCenterOf(level.getSharedSpawnPos()) : player.position())
            .withOptionalParameter(LootContextParams.THIS_ENTITY, player).withLuck(player == null ? 0 : player.getLuck())
            .create(LootContextParamSets.CHEST);
        return new Sampling(table, params, counts, Math.clamp(trials, 1, MAX_SAMPLES), List.of());
    }

    static final class Sampling {
        private final LootTable table;
        private final LootParams params;
        private final Map<StackKey, SampleCount> counts;
        private final int requested;
        private final List<String> errors;
        private final RandomSource random = RandomSource.create();
        private int rolls;
        private int empty;

        private Sampling(List<String> errors) { this(null, null, Map.of(), 0, errors); }

        private Sampling(LootTable table, LootParams params, Map<StackKey, SampleCount> counts, int requested, List<String> errors) {
            this.table = table;
            this.params = params;
            this.counts = counts;
            this.requested = requested;
            this.errors = errors;
        }

        boolean finished() { return rolls == requested; }

        void roll() {
            if (finished()) return;
            rolls++;
            var stacks = table.getRandomItems(params, random);
            boolean any = false;
            for (var stack : stacks) {
                if (stack.isEmpty()) continue;
                any = true;
                var count = counts.computeIfAbsent(new StackKey(stack), ignored -> new SampleCount());
                count.total += stack.getCount();
                if (count.lastRoll == rolls) continue;
                count.lastRoll = rolls;
                count.hits++;
            }
            if (!any) empty++;
        }
        Sample result() {
            var rows = new ArrayList<SampleRow>(counts.size());
            counts.forEach((key, count) -> rows.add(new SampleRow(key.stack.copyWithCount(1), count.hits, count.total)));
            return new Sample(errors, List.copyOf(rows), rolls, empty);
        }
    }

    private record StackKey(ItemStack stack) {
        @Override public int hashCode() { return ItemStack.hashItemAndComponents(stack); }
        @Override public boolean equals(Object other) {
            return other instanceof StackKey key && ItemStack.isSameItemSameComponents(stack, key.stack);
        }
    }

    private static final class SampleCount {
        int lastRoll;
        int hits;
        long total;
    }

    private static int number(CompoundTag tag, String key, int fallback) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getInt(key) : fallback;
    }

    private static <E extends Enum<E>> E readEnum(Class<E> type, String name, E fallback) {
        try {
            return name.isBlank() ? fallback : Enum.valueOf(type, name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException invalid) {
            return fallback;
        }
    }

    private static Storage storage(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(Storage::new, Storage::read), "sableorbits_workshop_loot");
    }

    private static final class Storage extends SavedData {
        final Map<ResourceLocation, CompoundTag> drafts = new HashMap<>();
        final Map<ResourceLocation, Compiled> compiled = new HashMap<>();
        final Set<ResourceLocation> invalid = new HashSet<>();

        static Storage read(CompoundTag tag, HolderLookup.Provider registries) {
            var storage = new Storage();
            for (String key : tag.getAllKeys()) {
                var id = ResourceLocation.tryParse(key);
                if (id != null && tag.contains(key, Tag.TAG_COMPOUND)) storage.drafts.put(id, tag.getCompound(key).copy());
            }
            return storage;
        }

        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            drafts.forEach((id, data) -> tag.put(id.toString(), data.copy()));
            return tag;
        }
    }
}
