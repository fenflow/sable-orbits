package space.sableorbit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.FileUtil;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.level.storage.LevelResource;

final class StationWorkshopDatapack {
    static final String NAME = "sableorbits-workshop";
    private static final String ID = "file/" + NAME;
    private static final String MANAGED = "sableorbits_workshop";
    private static final PackType TYPE = PackType.SERVER_DATA;
    private static final FileToIdConverter STRUCTURES = new FileToIdConverter("structure", ".nbt");
    private static final FileToIdConverter ASSEMBLIES = new FileToIdConverter("station_assembly", ".nbt");
    private static final FileToIdConverter LOOT_TABLES = FileToIdConverter.json("loot_table");
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();

    private StationWorkshopDatapack() {}

    static Path root(MinecraftServer server) {
        return server.getWorldPath(LevelResource.DATAPACK_DIR).resolve(NAME);
    }

    static Path structurePath(Path pack, ResourceLocation id) {
        return resourcePath(pack, id, STRUCTURES);
    }

    static Path assemblyPath(Path pack, ResourceLocation id) {
        return resourcePath(pack, id, ASSEMBLIES);
    }

    static Path lootPath(Path pack, ResourceLocation id) {
        if (ResourceLocation.withDefaultNamespace("empty").equals(id)) {
            throw new IllegalArgumentException("Choose a different ID. Minecraft reserves " + id + ".");
        }
        return resourcePath(pack, id, LOOT_TABLES);
    }

    private static Path resourcePath(Path pack, ResourceLocation id, FileToIdConverter files) {
        FileUtil.validatePath(id.getNamespace());
        FileUtil.decomposePath(id.getPath()).getOrThrow(IllegalArgumentException::new);
        var relative = Path.of(id.getNamespace()).resolve(files.idToFile(id).getPath());
        if (!FileUtil.isPathPortable(relative)) throw new IllegalArgumentException("Invalid resource ID " + id + ".");
        return pack.resolve(TYPE.getDirectory()).resolve(relative);
    }

    static void saveLoot(MinecraftServer server, ResourceLocation id, JsonObject table) throws IOException {
        var pack = root(server);
        var path = lootPath(pack, id);
        rejectSymlinks(pack, path);
        if (!Files.isRegularFile(path)) checkAvailable(server, LOOT_TABLES.idToFile(id), id);
        ensurePack(pack);
        writeJson(path, table);
    }

    static void saveAssembly(MinecraftServer server, ResourceLocation id, CompoundTag assembly) throws IOException {
        var pack = root(server);
        var path = assemblyPath(pack, id);
        rejectSymlinks(pack, path);
        if (!Files.isRegularFile(path)) checkAvailable(server, ASSEMBLIES.idToFile(id), id);
        ensurePack(pack);
        writeStructure(path, assembly);
        StationBuilder.invalidateCatalogs();
    }

    static void saveStructure(MinecraftServer server, ResourceLocation id, CompoundTag data, Path legacy)
            throws IOException {
        var pack = root(server);
        var path = structurePath(pack, id);
        rejectSymlinks(pack, path);
        if (!Files.isRegularFile(path)) checkAvailable(server, STRUCTURES.idToFile(id), id);
        ensurePack(pack);
        if (Files.isRegularFile(legacy)) {
            // The native template manager reads generated structures ahead of datapack structures.
            // Keep the original as a backup outside its recognized .nbt names.
            var backup = legacy.resolveSibling(legacy.getFileName() + ".workshop-backup");
            Files.move(legacy, backup);
            try {
                writeStructure(path, data);
            } catch (IOException | RuntimeException error) {
                try {
                    Files.move(backup, legacy);
                } catch (IOException restoreError) {
                    error.addSuppressed(restoreError);
                }
                throw error;
            }
        } else {
            writeStructure(path, data);
        }
        StationBuilder.invalidateCatalogs();
    }

    private static void checkAvailable(MinecraftServer server, ResourceLocation file, ResourceLocation id) {
        if (server.getResourceManager().getResourceStack(file).stream().anyMatch(resource -> !ID.equals(resource.sourcePackId()))) {
            throw new IllegalArgumentException(id + " belongs to an installed datapack. Choose an unused ID.");
        }
    }

    private static void ensurePack(Path pack) throws IOException {
        var metadata = pack.resolve("pack.mcmeta");
        rejectSymlinks(pack, metadata);
        if (Files.exists(metadata)) {
            if (!isManaged(pack)) throw new IOException("The " + NAME + " datapack folder is already in use.");
            return;
        }
        var data = metadata("Sable Orbits workshop drafts");
        data.addProperty(MANAGED, true);
        writeJson(metadata, data);
    }

    private static boolean isManaged(Path pack) {
        var path = pack.resolve("pack.mcmeta");
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) return false;
        try (var reader = Files.newBufferedReader(path)) {
            var metadata = JsonParser.parseReader(reader).getAsJsonObject();
            var marker = metadata.get(MANAGED);
            return marker != null && marker.isJsonPrimitive() && marker.getAsJsonPrimitive().isBoolean()
                && marker.getAsBoolean();
        } catch (IOException | RuntimeException error) {
            return false;
        }
    }

    private static void rejectSymlinks(Path pack, Path path) throws IOException {
        for (var entry = path; !entry.equals(pack.getParent()); entry = entry.getParent()) {
            if (Files.isSymbolicLink(entry)) throw new IOException("Unexpected symbolic link in workshop datapack: " + entry);
        }
    }

    static Optional<CompoundTag> readStructure(MinecraftServer server, ResourceLocation id) {
        return readDraft(server, id, STRUCTURES, Long.MAX_VALUE);
    }

    static Optional<CompoundTag> readAssembly(MinecraftServer server, ResourceLocation id) {
        return readDraft(server, id, ASSEMBLIES, 64 * 1024 * 1024L);
    }

    private static Optional<CompoundTag> readDraft(MinecraftServer server, ResourceLocation id, FileToIdConverter files,
                                                   long byteLimit) {
        var pack = root(server);
        if (!isManaged(pack)) return Optional.empty();
        try {
            var path = resourcePath(pack, id, files);
            rejectSymlinks(pack, path);
            if (Files.isRegularFile(path)) return Optional.of(NbtIo.readCompressed(path, NbtAccounter.create(byteLimit)));
        } catch (IllegalArgumentException invalid) {
            return Optional.empty();
        } catch (IOException error) {
            LogUtils.getLogger().warn("Could not read workshop draft structure {}", id, error);
        }
        return Optional.empty();
    }

    static List<ResourceLocation> listStructures(MinecraftServer server) {
        return listDrafts(server, STRUCTURES, "structure");
    }

    static List<ResourceLocation> listAssemblies(MinecraftServer server) {
        return listDrafts(server, ASSEMBLIES, "station_assembly");
    }

    private static List<ResourceLocation> listDrafts(MinecraftServer server, FileToIdConverter files, String directory) {
        var pack = root(server);
        if (!isManaged(pack)) return List.of();
        var location = new PackLocationInfo(ID, Component.literal(NAME), PackSource.WORLD, Optional.empty());
        try (var resources = new PathPackResources(location, pack)) {
            var ids = new ArrayList<ResourceLocation>();
            for (var namespace : resources.getNamespaces(TYPE)) {
                resources.listResources(TYPE, namespace, directory, (file, stream) -> {
                    if (file.getPath().endsWith(".nbt")) ids.add(files.fileToId(file));
                });
            }
            return ids;
        }
    }

    static JsonObject metadata(String description) {
        var info = new JsonObject();
        info.addProperty("description", description);
        info.addProperty("pack_format", SharedConstants.getCurrentVersion().getPackVersion(TYPE));
        var metadata = new JsonObject();
        metadata.add("pack", info);
        return metadata;
    }

    static void writeJson(Path path, JsonElement data) throws IOException {
        writeFile(path, temp -> Files.writeString(temp, JSON.toJson(data)));
    }

    static void writeStructure(Path path, CompoundTag data) throws IOException {
        writeFile(path, temp -> NbtIo.writeCompressed(data, temp));
    }

    @FunctionalInterface
    private interface FileWriter {
        void write(Path temp) throws IOException;
    }

    private static void writeFile(Path path, FileWriter writer) throws IOException {
        Files.createDirectories(path.getParent());
        var temp = Files.createTempFile(path.getParent(), ".workshop", ".tmp");
        try {
            writer.write(temp);
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
