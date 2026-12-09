package space.sableorbit;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hbm.blocks.bomb.NukeCustom;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import com.ntmspace.orbit.Orbit;
import com.ntmspace.rocket.DriveBody;
import com.ntmspace.world.SolarSystem;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.WeakHashMap;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import space.sableorbit.mixin.TemplatePaletteAccess;

public final class StationWorkshop {
    static final String ORBIT_PREFIX = "station_workshop_";
    private static final String SELECTION = "sableorbits_workshop_selection";
    private static final String RETURN = "sableorbits_workshop_return";
    private static final int MAX_SPAN = 128;
    private static final int MAX_VOLUME = 262144;
    private static final ResourceKey<Level> RANGE = ResourceKey.create(Registries.DIMENSION,
        ResourceLocation.fromNamespaceAndPath("sableorbits_workshop", "falling_range"));
    private static final SavedData.Factory<RangeCells> RANGE_CELLS = new SavedData.Factory<>(RangeCells::new, RangeCells::load);
    private static final String RANGE_STORAGE = "sableorbits_workshop_range";
    private static final Map<ServerPlayer, Preview> previews = new WeakHashMap<>();
    private record Draft(StructureTemplate template, CompoundTag data) {}
    private record Preview(Draft draft, StationAssembly assembly, StationStructures.Kind kind, SolarSystem.Body body, String name) {}

    private StationWorkshop() {}

    static LiteralArgumentBuilder<CommandSourceStack> command() {
        var test = Commands.literal("test");
        for (var kind : StationStructures.Kind.values()) {
            test.then(Commands.literal(kindName(kind))
                .executes(ctx -> test(ctx.getSource().getPlayerOrException(), kind, null))
                .then(Commands.argument("template", ResourceLocationArgument.id())
                    .executes(ctx -> test(ctx.getSource().getPlayerOrException(), kind,
                        ResourceLocationArgument.getId(ctx, "template")))));
        }
        return Commands.literal("workshop")
            .then(Commands.literal("validate").executes(ctx -> validate(ctx.getSource().getPlayerOrException())))
            .then(Commands.literal("save").then(Commands.argument("template", ResourceLocationArgument.id())
                .executes(ctx -> save(ctx.getSource().getPlayerOrException(), ResourceLocationArgument.getId(ctx, "template")))))
            .then(test)
            .then(Commands.literal("reset").executes(ctx -> reset(ctx.getSource().getPlayerOrException())))
            .then(Commands.literal("leave").executes(ctx -> leave(ctx.getSource().getPlayerOrException())))
            .then(assemblyCommand())
            .then(exportCommand("preview_export", true))
            .then(exportCommand("export", false));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> assemblyCommand() {
        return Commands.literal("assembly")
            .then(Commands.literal("edit").executes(ctx -> StationAssemblyEditor.enter(ctx.getSource().getPlayerOrException(), null))
                .then(Commands.argument("assembly", ResourceLocationArgument.id()).executes(ctx ->
                    StationAssemblyEditor.enter(ctx.getSource().getPlayerOrException(), ResourceLocationArgument.getId(ctx, "assembly")))))
            .then(Commands.literal("leave").executes(ctx -> StationAssemblyEditor.leave(ctx.getSource().getPlayerOrException())))
            .then(Commands.literal("add_selection").executes(ctx -> {
                var player = ctx.getSource().getPlayerOrException();
                if (!StationAssemblyEditor.editing(player)) return fail(player, "Open your edit orbit to add a new part.");
                return captureAssemblySelection(player).map(assembly -> StationAssemblyEditor.add(player, assembly)).orElse(0);
            }))
            .then(Commands.literal("validate").executes(ctx -> {
                var player = ctx.getSource().getPlayerOrException();
                return StationAssemblyEditor.capture(player).map(assembly -> message(player, "Assembly is ready to save or test.")).orElse(0);
            }))
            .then(Commands.literal("save").then(Commands.argument("assembly", ResourceLocationArgument.id()).executes(ctx ->
                saveAssembly(ctx.getSource().getPlayerOrException(), ResourceLocationArgument.getId(ctx, "assembly")))))
            .then(Commands.literal("test").executes(ctx -> testAssembly(ctx.getSource().getPlayerOrException(), null))
                .then(Commands.argument("assembly", ResourceLocationArgument.id()).executes(ctx ->
                    testAssembly(ctx.getSource().getPlayerOrException(), ResourceLocationArgument.getId(ctx, "assembly")))))
            .then(assemblyExportCommand("preview_export", true))
            .then(assemblyExportCommand("export", false));
    }

    static Optional<StationAssembly> captureAssemblySelection(ServerPlayer player) {
        return capture(player).map(draft -> StationAssembly.single(player.serverLevel(), draft.data(), "Selection"));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> assemblyExportCommand(String command, boolean preview) {
        return Commands.literal(command).then(Commands.argument("assembly", ResourceLocationArgument.id())
            .then(Commands.argument("body", StringArgumentType.word()).executes(ctx ->
                export(ctx.getSource().getPlayerOrException(), ResourceLocationArgument.getId(ctx, "assembly"),
                    StringArgumentType.getString(ctx, "body"), StationStructures.Kind.ORBITAL, preview, true))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> exportCommand(String name, boolean preview) {
        var body = Commands.argument("body", StringArgumentType.word());
        for (var kind : StationStructures.Kind.values()) {
            body.then(Commands.literal(kindName(kind)).executes(ctx -> export(ctx.getSource().getPlayerOrException(),
                ResourceLocationArgument.getId(ctx, "template"), StringArgumentType.getString(ctx, "body"), kind, preview)));
        }
        return Commands.literal(name).then(Commands.argument("template", ResourceLocationArgument.id()).then(body));
    }

    static void setCorner(ServerPlayer player, BlockPos pos, boolean second) {
        if (!player.hasPermissions(2) || !player.isCreative()) return;
        var selection = selection(player);
        selection.putString("Dimension", player.level().dimension().location().toString());
        selection.putLong(cornerKey(second), pos.asLong());
        player.getPersistentData().put(SELECTION, selection);
        message(player, "Corner " + (second ? "2" : "1") + " set at " + pos.toShortString() + ".");
    }

    private static CompoundTag selection(ServerPlayer player) {
        var selection = player.getPersistentData().getCompound(SELECTION);
        return player.level().dimension().location().toString().equals(selection.getString("Dimension"))
            ? selection : new CompoundTag();
    }

    private static String cornerKey(boolean second) {
        return second ? "Second" : "First";
    }

    static Optional<BlockPos> corner(ServerPlayer player, boolean second) {
        var selection = selection(player);
        var key = cornerKey(second);
        return selection.contains(key, Tag.TAG_LONG) ? Optional.of(BlockPos.of(selection.getLong(key))) : Optional.empty();
    }

    static Optional<BoundingBox> bounds(ServerPlayer player) {
        return corner(player, false).flatMap(first -> corner(player, true)
            .map(second -> BoundingBox.fromCorners(first, second)));
    }

    static int validate(ServerPlayer player) {
        return validate(player, null);
    }

    static int validate(ServerPlayer player, ResourceLocation id) {
        if (id != null) return load(player, id).isPresent() ? message(player, id + " is ready to test or export.") : 0;
        return capture(player).isPresent() ? message(player, "Selection is ready to save or test.") : 0;
    }

    static int validateAssembly(ServerPlayer player) {
        return StationAssemblyEditor.captureDraft(player).isPresent() ? message(player, "Assembly is ready to save or test.") : 0;
    }

    static Stream<ResourceLocation> listTemplates(ServerLevel level) {
        return Stream.concat(StationWorkshopDatapack.listStructures(level.getServer()).stream(),
            level.getStructureManager().listTemplates());
    }

    static Stream<ResourceLocation> listAssemblies(ServerLevel level) {
        return Stream.concat(StationWorkshopDatapack.listAssemblies(level.getServer()).stream(), StationAssembly.list(level).stream());
    }

    static Optional<StationAssembly> findAssembly(ServerLevel level, ResourceLocation id) {
        try {
            return StationWorkshopDatapack.readAssembly(level.getServer(), id).map(data -> StationAssembly.read(level, data))
                .or(() -> StationAssembly.find(level, id));
        } catch (RuntimeException error) {
            LogUtils.getLogger().warn("Could not read workshop assembly {}", id, error);
            return Optional.empty();
        }
    }

    static Optional<StructureTemplate> findTemplate(ServerLevel level, ResourceLocation id) {
        var manager = level.getStructureManager();
        return StationWorkshopDatapack.readStructure(level.getServer(), id)
            .map(manager::readStructure).or(() -> manager.get(id));
    }

    static int placeDraft(ServerPlayer player, ResourceLocation id, BlockPos origin) {
        if (!StationBuilder.canBuild(player)) return 0;
        var template = findTemplate(player.serverLevel(), id);
        if (template.isEmpty()) return fail(player, "No structure named " + id + ".");
        return placeDraft(player, id, template.get(), origin);
    }

    static int placeDraft(ServerPlayer player, ResourceLocation id, StructureTemplate template, BlockPos origin) {
        if (!StationBuilder.canBuild(player)) return 0;
        var size = template.getSize();
        if (!validSize(size)) {
            return fail(player, "Choose a structure up to " + MAX_SPAN + " blocks per side and " + MAX_VOLUME + " cells.");
        }
        var level = player.serverLevel();
        var end = origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
        if (!level.isInWorldBounds(origin) || !level.isInWorldBounds(end) || !level.hasChunksAt(origin, end)) {
            return fail(player, "The entire editing area must be within build height and loaded.");
        }
        var error = WorkshopPlacement.place(player, template, origin, end);
        if (error != null) return fail(player, error);
        var selection = new CompoundTag();
        selection.putString("Dimension", level.dimension().location().toString());
        selection.putLong(cornerKey(false), origin.asLong());
        selection.putLong(cornerKey(true), end.asLong());
        player.getPersistentData().put(SELECTION, selection);
        return message(player, "Loaded " + id + " for editing with both corners selected. Triggers are inactive in this copy.");
    }

    private static boolean validSize(Vec3i size) {
        return size.getX() > 0 && size.getY() > 0 && size.getZ() > 0
            && size.getX() <= MAX_SPAN && size.getY() <= MAX_SPAN && size.getZ() <= MAX_SPAN
            && (long)size.getX() * size.getY() * size.getZ() <= MAX_VOLUME;
    }

    private static Optional<Draft> capture(ServerPlayer player) {
        var selected = bounds(player);
        if (selected.isEmpty()) {
            fail(player, "Select two structure corners with the Station Builder.");
            return Optional.empty();
        }
        var bounds = selected.get();
        var size = new Vec3i(bounds.getXSpan(), bounds.getYSpan(), bounds.getZSpan());
        var min = new BlockPos(bounds.minX(), bounds.minY(), bounds.minZ());
        var max = new BlockPos(bounds.maxX(), bounds.maxY(), bounds.maxZ());
        var level = player.serverLevel();
        if (!validSize(size)) {
            fail(player, "Choose a selection up to " + MAX_SPAN + " blocks per side and " + MAX_VOLUME + " cells.");
            return Optional.empty();
        }
        if (level.isOutsideBuildHeight(min) || level.isOutsideBuildHeight(max) || !level.hasChunksAt(min, max)) {
            fail(player, "The entire selection must be within build height and loaded.");
            return Optional.empty();
        }
        if (Sable.HELPER.getContaining(level, min) != Sable.HELPER.getContaining(level, max)) {
            fail(player, "Choose both corners on the same hull or both in the terrain.");
            return Optional.empty();
        }
        var template = new StructureTemplate();
        template.fillFromWorld(level, min, size, false, Blocks.AIR);
        template.setAuthor(player.getGameProfile().getName());
        return checked(player, template, min);
    }

    private static Optional<Draft> checked(ServerPlayer player, StructureTemplate template, BlockPos origin) {
        var errors = new ArrayList<String>();
        var level = player.serverLevel();
        var data = prepareTemplate(level, template, origin, errors);
        if (!errors.isEmpty()) {
            errors.stream().distinct().limit(20).forEach(error -> fail(player, error));
            if (errors.size() > 20) fail(player, errors.size() + " validation errors found.");
            return Optional.empty();
        }
        return Optional.of(new Draft(level.getStructureManager().readStructure(data.copy()), data));
    }

    static CompoundTag prepareTemplate(ServerLevel level, StructureTemplate template, BlockPos origin, List<String> errors) {
        var size = template.getSize();
        var palettes = ((TemplatePaletteAccess)template).sableorbits$palettes();
        boolean occupied = false;
        for (var palette : palettes) {
            var tiles = new HashMap<BlockPos, CompoundTag>();
            var blocks = new HashMap<BlockPos, StructureTemplate.StructureBlockInfo>();
            for (var cell : palette.blocks()) {
                if (!cell.state().isAir() && !cell.state().is(Blocks.STRUCTURE_VOID) && !cell.state().is(Blocks.STRUCTURE_BLOCK)) {
                    occupied = true;
                    blocks.put(cell.pos(), cell);
                }
                if (cell.nbt() != null) tiles.put(cell.pos(), cell.nbt());
            }
            tiles.forEach((pos, tag) -> {
                int first = errors.size();
                if (origin != null) WorkshopPlacement.captureLinks(level, origin, pos, tag, blocks);
                switch (tag.getString("id")) {
                    case "sableorbits:station_trigger" -> {
                        tag.remove("Draft");
                        tag.remove("Runtime");
                        var cell = blocks.get(pos);
                        StationTrigger.validateTemplate(tag, cell.state(), pos, size, errors);
                        for (var action : StationTrigger.actions(tag)) {
                            var target = pos.offset(StationTrigger.transform(cell.state(), action.offset()));
                            validateAction(level, action, target, blocks, errors);
                        }
                    }
                    case "sableorbits:station_salvage" -> {
                        tag.remove("spent");
                        StationSalvage.validateTemplateBlock(level, pos, tag, tiles, errors);
                    }
                    default -> {
                        if (!StationLootContainers.prepareTemplate(tag)) {
                            errors.add("Remove the items from this container before using its authored loot table.");
                        }
                        var loot = StationLootContainers.templateTable(tag);
                        if (loot != null && !loot.equals(ResourceLocation.withDefaultNamespace("empty"))
                            && StationLootTables.resolve(level, loot, true) == LootTable.EMPTY) {
                            errors.add("Container uses an unavailable loot table " + loot + ".");
                        }
                    }
                }
                if (origin != null) {
                    for (int index = first; index < errors.size(); index++) {
                        errors.set(index, "(" + origin.offset(pos).toShortString() + ") " + errors.get(index));
                    }
                }
            });
        }
        if (!occupied) errors.add("The structure has no placed blocks.");
        var data = template.save(new CompoundTag());
        clearPower(data.getList(StructureTemplate.PALETTE_TAG, Tag.TAG_COMPOUND));
        for (var palette : data.getList(StructureTemplate.PALETTE_LIST_TAG, Tag.TAG_LIST)) {
            if (palette instanceof ListTag entries) clearPower(entries);
        }
        return data;
    }

    private static void validateAction(ServerLevel level, StationAction action, BlockPos target,
                                       Map<BlockPos, StructureTemplate.StructureBlockInfo> blocks, List<String> errors) {
        switch (action.type()) {
            case OPEN, UNLOCK, ARM_CHARGE, WAIT_FOR_HE, ENABLE_TRIGGER -> {
                if (!blocks.containsKey(target)) {
                    errors.add(action.type().label() + " needs a placed target at " + target.toShortString() + ".");
                }
            }
            case DROP_ITEM -> {
                var field = StationAction.Field.ITEM;
                var item = ResourceLocation.tryParse(action.data().getString(field.key()));
                if (item == null || !BuiltInRegistries.ITEM.containsKey(item) || item.equals(ResourceLocation.withDefaultNamespace("air"))) {
                    errors.add("Choose an available item for " + action.type().label() + ".");
                }
            }
            case LOOT -> {
                var field = StationAction.Field.LOOT;
                var loot = ResourceLocation.tryParse(action.data().getString(field.key()));
                if (loot == null || StationLootTables.resolve(level, loot, true) == LootTable.EMPTY) {
                    errors.add("Choose an available loot table for " + action.type().label() + ".");
                }
            }
            case DESTRUCTIVE -> {
                if (!action.validDestruction()) {
                    errors.add("Choose an available effect and variant for the destructive event.");
                } else if (StationDestruction.needsConfiguredNuke(action.destructionKind(), action.destructionPreset())) {
                    var cell = blocks.get(target);
                    if (cell == null || !(cell.state().getBlock() instanceof NukeCustom)) {
                        errors.add("Mark a Custom Nuke block for the configured Custom Nuke variant.");
                    }
                }
            }
            default -> { }
        }
    }

    private static void clearPower(ListTag palette) {
        for (int index = 0; index < palette.size(); index++) {
            var entry = palette.getCompound(index);
            if (entry.getString("Name").equals("sableorbits:station_trigger") && entry.contains("Properties", Tag.TAG_COMPOUND)) {
                var properties = entry.getCompound("Properties");
                properties.putString("powered", "false");
                StationTrigger.publishVisibility(properties);
            }
        }
    }

    private static Optional<Draft> load(ServerPlayer player, ResourceLocation id) {
        var manager = player.serverLevel().getStructureManager();
        var template = findTemplate(player.serverLevel(), id);
        if (template.isEmpty()) {
            fail(player, "No structure named " + id + ".");
            return Optional.empty();
        }
        // A named template is cached by vanilla and can be in use by natural spawns.
        return checked(player, manager.readStructure(template.get().save(new CompoundTag()).copy()), null);
    }

    static int save(ServerPlayer player, ResourceLocation id) {
        var draft = capture(player);
        if (draft.isEmpty()) return 0;
        var manager = player.serverLevel().getStructureManager();
        try {
            var legacy = manager.createAndValidatePathToGeneratedStructure(id, ".nbt");
            StationWorkshopDatapack.saveStructure(player.getServer(), id, draft.get().data(), legacy);
            manager.remove(id);
            return message(player, "Saved draft " + id + " in the world datapack. Run /reload to apply changes in game.");
        } catch (IllegalArgumentException invalid) {
            return fail(player, invalid.getMessage());
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().warn("Could not save workshop structure {}", id, error);
            return fail(player, "Could not save " + id + ". Check the server log.");
        }
    }

    private static int saveAssembly(ServerPlayer player, ResourceLocation id) {
        var assembly = StationAssemblyEditor.capture(player);
        if (assembly.isEmpty()) return 0;
        return saveAssembly(player, id, assembly.get());
    }

    static int saveAssembly(ServerPlayer player, ResourceLocation id, StationAssembly assembly) {
        if (!StationBuilder.canBuild(player)) return 0;
        try {
            StationWorkshopDatapack.saveAssembly(player.getServer(), id, assembly.save());
            return message(player, "Saved assembly " + id + " in the workshop datapack.");
        } catch (IllegalArgumentException invalid) {
            return fail(player, invalid.getMessage());
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().warn("Could not save workshop assembly {}", id, error);
            return fail(player, "Could not save " + id + ". Check the server log.");
        }
    }

    static boolean hasPlaytest(ServerPlayer player) {
        return player.getPersistentData().getCompound(RETURN).contains("Dimension", Tag.TAG_STRING);
    }

    static boolean isAssemblyPlaytest(ServerPlayer player) {
        return player.getPersistentData().getCompound(RETURN).getBoolean("Assembly");
    }

    static int export(ServerPlayer player, ResourceLocation id, String body, StationStructures.Kind kind, boolean preview) {
        return export(player, id, body, kind, preview, false);
    }

    private static int export(ServerPlayer player, ResourceLocation id, String body, StationStructures.Kind kind, boolean preview,
                              boolean assemblyExport) {
        if (SolarSystem.body(body) == null) return fail(player, "Unknown NTM Space body " + body + ".");
        return export(player, id, List.of(body), kind, preview, assemblyExport, false);
    }

    static int export(ServerPlayer player, ResourceLocation id, List<String> bodies, StationStructures.Kind kind, boolean assembly) {
        if (!StationBuilder.canBuild(player)) return 0;
        if (bodies.isEmpty()) return fail(player, "Select at least one spawning planet or moon.");
        for (var name : bodies) {
            var body = SolarSystem.body(name);
            if (DriveBody.of(body) == null) return fail(player, "No NTM Space navigation disk is available for " + name + ".");
            if (kind == StationStructures.Kind.FALLING && !Orbit.isLandable(body)) {
                return fail(player, "Falling stations need a surface on " + name + ".");
            }
        }
        return export(player, id, bodies, kind, false, assembly, assembly && StationAssemblyEditor.hasDraft(player));
    }

    private static int export(ServerPlayer player, ResourceLocation id, List<String> bodies, StationStructures.Kind kind,
                              boolean preview, boolean assemblyExport, boolean liveAssembly) {
        if (!StationBuilder.canBuild(player)) return 0;
        if (assemblyExport && kind != StationStructures.Kind.ORBITAL) return fail(player, "Assembly exports can only be orbital.");
        var assembly = assemblyExport ? (liveAssembly ? StationAssemblyEditor.captureDraft(player)
            : findAssembly(player.serverLevel(), id)).orElse(null) : null;
        if (assemblyExport && assembly == null) return liveAssembly ? 0 : fail(player, "No assembly named " + id + ".");
        var draft = assemblyExport ? null : load(player, id).orElse(null);
        if (!assemblyExport && draft == null) return 0;
        var project = player.getServer().getWorldPath(LevelResource.ROOT).resolve("station_workshop")
            .resolve(player.getUUID().toString()).resolve("sableorbits-stations").toAbsolutePath().normalize();
        var poolFile = project.resolve("data/sableorbits/station_events/pools.json");
        try {
            WorkshopExport.recover(project);
            JsonElement previous = Files.isRegularFile(poolFile) ? JsonParser.parseString(Files.readString(poolFile)) : null;
            var pool = StationStructures.exportPool(previous,
                templateId -> Files.isRegularFile(StationWorkshopDatapack.structurePath(project, templateId)),
                assemblyId -> Files.isRegularFile(StationWorkshopDatapack.assemblyPath(project, assemblyId)),
                bodies, kind, id, assemblyExport);
            var lootDrafts = new TreeMap<ResourceLocation, JsonObject>();
            if (assembly != null) {
                for (var part : assembly.parts()) lootDrafts.putAll(referencedLoot(player.serverLevel(), part.data()));
            } else lootDrafts.putAll(referencedLoot(player.serverLevel(), draft.data()));
            if (preview) {
                var body = bodies.getFirst();
                var entry = pool.getAsJsonObject().getAsJsonObject(body);
                var field = kind == StationStructures.Kind.ORBITAL ? "orbital" : "falling";
                return message(player, "Export preview for " + body + " (" + field + ") " + entry.get(field)
                    + ". Authored loot tables to include " + lootDrafts.keySet() + ".");
            }
            WorkshopExport.publish(project, staged -> {
                if (assembly != null) {
                    StationWorkshopDatapack.writeStructure(StationWorkshopDatapack.assemblyPath(staged, id), assembly.save());
                } else StationWorkshopDatapack.writeStructure(StationWorkshopDatapack.structurePath(staged, id), draft.data());
                for (var entry : lootDrafts.entrySet()) {
                    StationWorkshopDatapack.writeJson(StationWorkshopDatapack.lootPath(staged, entry.getKey()), entry.getValue());
                }
                StationWorkshopDatapack.writeJson(staged.resolve("pack.mcmeta"),
                    StationWorkshopDatapack.metadata("Sable Orbits station workshop exports"));
                StationWorkshopDatapack.writeJson(staged.resolve(project.relativize(poolFile)), pool);
            });
            return message(player, "Exported " + id + " to " + project + ". Install that folder as a datapack.");
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().warn("Could not export workshop structure {}", id, error);
            return fail(player, "Could not export " + id + ". Check the server log.");
        }
    }

    private static Map<ResourceLocation, JsonObject> referencedLoot(ServerLevel level, CompoundTag template) {
        var drafts = new TreeMap<ResourceLocation, JsonObject>();
        var blocks = template.getList(StructureTemplate.BLOCKS_TAG, Tag.TAG_COMPOUND);
        for (int index = 0; index < blocks.size(); index++) {
            var tile = blocks.getCompound(index).getCompound(StructureTemplate.BLOCK_TAG_NBT);
            addLootDraft(level, drafts, StationLootContainers.templateTable(tile));
            if (tile.contains("lootTable", Tag.TAG_STRING)) {
                addLootDraft(level, drafts, ResourceLocation.tryParse(tile.getString("lootTable")));
            }
            if (tile.getString("id").equals("sableorbits:station_trigger")) {
                for (var action : StationTrigger.actions(tile)) {
                    if (action.type() == StationAction.Type.LOOT) {
                        var loot = action.data().getString(StationAction.Field.LOOT.key());
                        addLootDraft(level, drafts, ResourceLocation.tryParse(loot));
                    }
                }
            }
        }
        return drafts;
    }

    private static void addLootDraft(ServerLevel level, Map<ResourceLocation, JsonObject> drafts, ResourceLocation id) {
        if (id == null || drafts.containsKey(id)) return;
        var json = StationLootTables.draftJson(level, id);
        if (json != null) drafts.put(id, json);
    }

    static int test(ServerPlayer player, StationStructures.Kind kind, ResourceLocation id) {
        var draft = id == null ? capture(player) : load(player, id);
        if (draft.isEmpty()) return 0;
        var active = previews.get(player);
        var body = active != null ? active.body() : StationAssemblyEditor.body(player);
        if (body == null) return fail(player, "Start a playtest from a planet surface or stable orbit.");
        return play(player, new Preview(draft.get(), null, kind, body, id == null ? "current selection" : id.toString()));
    }

    private static int testAssembly(ServerPlayer player, ResourceLocation id) {
        if (!StationBuilder.canBuild(player)) return 0;
        var assembly = id == null ? StationAssemblyEditor.capture(player) : findAssembly(player.serverLevel(), id);
        if (assembly.isEmpty()) return id == null ? 0 : fail(player, "No assembly named " + id + ".");
        return testAssembly(player, assembly.get(), id == null ? "current assembly" : id.toString());
    }

    static int testAssembly(ServerPlayer player) {
        return StationAssemblyEditor.captureDraft(player).map(assembly -> testAssembly(player, assembly, "current assembly")).orElse(0);
    }

    private static int testAssembly(ServerPlayer player, StationAssembly assembly, String name) {
        var active = previews.get(player);
        var body = active == null ? StationAssemblyEditor.body(player) : active.body();
        if (body == null) return fail(player, "Start a playtest from an edit orbit, planet, or stable orbit.");
        return play(player, new Preview(null, assembly, StationStructures.Kind.ORBITAL, body, name));
    }

    static int reset(ServerPlayer player) {
        var previous = previews.get(player);
        return previous == null ? fail(player, "Start a playtest first.") : play(player, previous);
    }

    private static int play(ServerPlayer player, Preview preview) {
        if (player.getPersistentData().contains(RETURN) && !previews.containsKey(player)) {
            return fail(player, "Leave your previous playtest before starting another.");
        }
        var returnPoint = player.getPersistentData().getCompound(RETURN);
        if (!returnPoint.contains("Dimension")) {
            returnPoint.putString("Dimension", player.level().dimension().location().toString());
            returnPoint.putDouble("X", player.getX());
            returnPoint.putDouble("Y", player.getY());
            returnPoint.putDouble("Z", player.getZ());
            returnPoint.putFloat("Yaw", player.getYRot());
            returnPoint.putFloat("Pitch", player.getXRot());
            returnPoint.putBoolean("Flying", player.getAbilities().flying);
        }
        ServerSubLevel hull = null;
        boolean success;
        if (preview.kind() == StationStructures.Kind.ORBITAL) {
            hull = playOrbit(player, preview);
            success = hull != null;
        } else {
            success = playSurface(player, preview.draft().template());
        }
        if (!success) return fail(player, "Could not place or enter this playtest.");
        retire(player.getServer(), returnPoint.getCompound("OrbitCopy"));
        if (hull == null) returnPoint.remove("OrbitCopy");
        else {
            var copy = new CompoundTag();
            copy.putString("Dimension", hull.getLevel().dimension().location().toString());
            copy.putUUID("Generation", hull.getUniqueId());
            returnPoint.put("OrbitCopy", copy);
        }
        previews.put(player, preview);
        returnPoint.putBoolean("Assembly", preview.assembly() != null);
        player.getPersistentData().put(RETURN, returnPoint);
        player.sendSystemMessage(Component.literal("Testing " + preview.name() + ". ")
            .append(workshopLink("Reset copy", "reset")).append("  ").append(workshopLink("Return to build", "leave")));
        return 1;
    }

    private static Component workshopLink(String label, String command) {
        return Component.literal(label).withStyle(style -> style.withUnderlined(true).withClickEvent(
            new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/sableorbits station workshop " + command)));
    }

    private static ServerSubLevel playOrbit(ServerPlayer player, Preview preview) {
        var source = player.getServer().overworld();
        var hull = preview.assembly() == null
            ? LooseStations.spawnPreview(source, preview.body(), preview.draft().template(), "workshop " + preview.name())
            : LooseStations.spawnPreview(source, preview.body(), preview.assembly(), "workshop " + preview.name());
        if (hull == null) return null;
        if (!WorkshopOrbit.rendezvous(player, hull)) {
            LooseStations.expire(hull);
            return null;
        }
        return hull;
    }

    static ServerLevel openRange(MinecraftServer server) {
        var existing = server.forgeGetWorldMap().get(RANGE);
        if (existing != null) return existing;
        var biome = server.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.THE_VOID);
        var settings = new FlatLevelGeneratorSettings(Optional.of(HolderSet.direct()), biome, List.of());
        settings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
        settings.getLayersInfo().add(new FlatLayerInfo(63, Blocks.STONE));
        settings.updateLayers();
        var stem = new LevelStem(server.overworld().dimensionTypeRegistration(), new FlatLevelSource(settings));
        var level = OrbitSpaces.newLevel(server, RANGE, stem, false);
        server.forgeGetWorldMap().put(RANGE, level);
        server.markWorldsDirty();
        NeoForge.EVENT_BUS.post(new LevelEvent.Load(level));
        OrbitHazards.updateVacancy(level);
        return level;
    }

    static void restoreRange(MinecraftServer server) {
        var saved = server.overworld().getDataStorage().get(RANGE_CELLS, RANGE_STORAGE);
        // Only reopen the private range when a previous preview may have left a player there.
        if (saved != null) openRange(server);
    }

    private static boolean playSurface(ServerPlayer player, StructureTemplate template) {
        var range = openRange(player.getServer());
        var size = template.getSize();
        if (size.getX() > MAX_SPAN || size.getZ() > MAX_SPAN || size.getY() > range.getHeight()) {
            return false;
        }
        var cells = player.getServer().overworld().getDataStorage().computeIfAbsent(RANGE_CELLS, RANGE_STORAGE);
        var center = cells.allocate();
        if (center == null) return false;
        var corner = center.offset(-size.getX() / 2, 0, -size.getZ() / 2);
        var far = corner.offset(size.getX() - 1, 0, size.getZ() - 1);
        for (int x = corner.getX() >> 4; x <= far.getX() >> 4; x++) {
            for (int z = corner.getZ() >> 4; z <= far.getZ() >> 4; z++) range.getChunk(x, z);
        }
        if (!FallingStation.placePreview(range, template, center)) return false;
        var arrival = center.offset(size.getX() / 2 + 6, 0, 0);
        int y = range.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, arrival.getX(), arrival.getZ());
        player.teleportTo(range, arrival.getX() + .5, y, arrival.getZ() + .5, 90, 0);
        return player.serverLevel() == range && player.position().distanceToSqr(Vec3.atBottomCenterOf(arrival.atY(y))) < 1;
    }

    static int leave(ServerPlayer player) {
        var returnPoint = player.getPersistentData().getCompound(RETURN);
        if (!returnPoint.contains("Dimension")) return fail(player, "No saved workshop return location is available.");
        var id = ResourceLocation.tryParse(returnPoint.getString("Dimension"));
        var destination = id == null ? null : player.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
        boolean fallback = destination == null;
        var arrival = new Vec3(returnPoint.getDouble("X"), returnPoint.getDouble("Y"), returnPoint.getDouble("Z"));
        if (fallback) {
            destination = player.getServer().overworld();
            arrival = Vec3.atBottomCenterOf(destination.getSharedSpawnPos());
        }
        player.teleportTo(destination, arrival.x, arrival.y, arrival.z, returnPoint.getFloat("Yaw"), returnPoint.getFloat("Pitch"));
        if (player.serverLevel() != destination || player.position().distanceToSqr(arrival) >= 1)
            return fail(player, "Could not return from the playtest.");
        if (StationAssemblyEditor.isEditor(destination)) StationAssemblyEditor.fly(player, returnPoint.getBoolean("Flying"));
        retire(player.getServer(), returnPoint.getCompound("OrbitCopy"));
        previews.remove(player);
        player.getPersistentData().remove(RETURN);
        return message(player, fallback ? "The original dimension closed. Returned to the world spawn."
            : "Returned from the playtest.");
    }

    static SolarSystem.Body previewBody(ServerLevel world, ServerPlayer player) {
        var preview = player == null ? null : previews.get(player);
        return world.dimension().equals(RANGE) && preview != null ? preview.body() : null;
    }

    public static boolean isPreview(ServerLevel level) {
        return level.dimension().equals(RANGE) || isPreviewOrbit(level) || StationAssemblyEditor.isEditor(level);
    }

    static boolean isPreviewOrbit(ServerLevel level) {
        var id = level.dimension().location();
        return id.getNamespace().equals("sableorbits") && id.getPath().startsWith(ORBIT_PREFIX);
    }

    private static void retire(MinecraftServer server, CompoundTag copy) {
        if (!copy.hasUUID("Generation")) return;
        var id = ResourceLocation.tryParse(copy.getString("Dimension"));
        if (id == null) return;
        var orbit = server.forgeGetWorldMap().get(ResourceKey.create(Registries.DIMENSION, id));
        if (orbit == null || !isPreviewOrbit(orbit) || !orbit.players().isEmpty()) return;
        var generation = OrbitSpaces.data(server).derelictOrbits.getCompound(id.getPath());
        if (!generation.hasUUID("id") || !generation.getUUID("id").equals(copy.getUUID("Generation"))) return;
        Stations.loaded(orbit).stream().filter(part -> !part.isRemoved() && Stations.root(part) == part
            && Stations.info(part).contains(LooseStations.EXPIRES)).findFirst().ifPresent(LooseStations::expire);
    }

    private static final class RangeCells extends SavedData {
        private int next;

        private static RangeCells load(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
            var cells = new RangeCells();
            cells.next = tag.getInt("Next");
            return cells;
        }

        private BlockPos allocate() {
            if (next < 0 || next >= 1024 * 1024) return null;
            int index = next++;
            setDirty();
            return new BlockPos(256 + (index % 1024) * 4096, 0, 256 + (index / 1024) * 4096);
        }

        @Override
        public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
            tag.putInt("Next", next);
            return tag;
        }
    }

    private static String kindName(StationStructures.Kind kind) {
        return kind == StationStructures.Kind.ORBITAL ? "loose" : "falling";
    }

    private static int message(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal(text));
        return 1;
    }

    private static int fail(ServerPlayer player, String text) {
        player.createCommandSourceStack().sendFailure(Component.literal(text));
        return 0;
    }
}
