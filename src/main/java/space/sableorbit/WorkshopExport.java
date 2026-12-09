package space.sableorbit;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

/** Publishes one complete generation of a player's exported datapack. */
final class WorkshopExport {
    private static final String MARKER = "sableorbits-export-v1";

    @FunctionalInterface
    interface Writer { void write(Path stagedProject) throws IOException; }

    private WorkshopExport() {}

    static void recoverAll(MinecraftServer server) {
        var authors = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().resolve("station_workshop");
        if (!Files.isDirectory(authors, LinkOption.NOFOLLOW_LINKS)) return;
        try (var directories = Files.newDirectoryStream(authors)) {
            for (var author : directories) {
                if (!Files.isDirectory(author, LinkOption.NOFOLLOW_LINKS)) continue;
                try {
                    if (!UUID.fromString(author.getFileName().toString()).toString().equals(author.getFileName().toString())) continue;
                    recover(author.resolve("sableorbits-stations"));
                } catch (IllegalArgumentException unrelated) { /* Other directories may share this folder. */ }
                catch (IOException error) { LogUtils.getLogger().warn("Could not recover station workshop export in {}", author, error); }
            }
        } catch (IOException error) { LogUtils.getLogger().warn("Could not inspect workshop exports in {}", authors, error); }
    }

    static void recover(Path project) throws IOException {
        var transaction = transaction(project);
        if (Files.notExists(transaction, LinkOption.NOFOLLOW_LINKS)) return;
        if (!project.getParent().toRealPath().equals(project.getParent()) || Files.isSymbolicLink(project)
                || !Files.isDirectory(transaction, LinkOption.NOFOLLOW_LINKS))
            throw new IOException("Unexpected workshop export path " + project);
        var marker = transaction.resolve(MARKER);
        if (Files.notExists(marker, LinkOption.NOFOLLOW_LINKS)) {
            try (var entries = Files.newDirectoryStream(transaction)) {
                if (entries.iterator().hasNext()) throw new IOException("Unrecognized workshop transaction directory " + transaction);
            }
            Files.delete(transaction);
            return;
        }
        if (!Files.isRegularFile(marker, LinkOption.NOFOLLOW_LINKS)
                || !Files.readString(marker).equals(project.getFileName().toString()))
            throw new IOException("Unrecognized workshop transaction directory " + transaction);
        var previous = transaction.resolve("previous");
        if (Files.exists(previous, LinkOption.NOFOLLOW_LINKS) && Files.notExists(project, LinkOption.NOFOLLOW_LINKS))
            Files.move(previous, project);
        discard(transaction);
    }

    static void publish(Path project, Writer writer) throws IOException {
        Files.createDirectories(project.getParent());
        if (!project.getParent().toRealPath().equals(project.getParent()) || Files.isSymbolicLink(project))
            throw new IOException("Unexpected workshop export path " + project);
        recover(project);
        var transaction = Files.createDirectory(transaction(project));
        var marker = transaction.resolve(MARKER);
        try {
            Files.writeString(marker, project.getFileName().toString(), java.nio.file.StandardOpenOption.CREATE_NEW);
        } catch (IOException error) {
            Files.deleteIfExists(marker);
            Files.delete(transaction);
            throw error;
        }
        var previous = transaction.resolve("previous");
        try {
            var staged = Files.createDirectory(transaction.resolve("next"));
            if (Files.exists(project, LinkOption.NOFOLLOW_LINKS)) cloneProject(project, staged);
            writer.write(staged);
            if (Files.exists(project, LinkOption.NOFOLLOW_LINKS)) Files.move(project, previous);
            Files.move(staged, project);
        } catch (IOException | RuntimeException error) {
            try { recover(project); }
            catch (IOException recovery) { error.addSuppressed(recovery); }
            throw error;
        }
        try { recover(project); }
        catch (IOException error) { LogUtils.getLogger().warn("Could not reclaim the previous workshop export {}", transaction, error); }
    }

    private static Path transaction(Path project) {
        return project.resolveSibling("." + project.getFileName() + ".transaction");
    }

    private static void cloneProject(Path project, Path staged) throws IOException {
        if (!Files.isDirectory(project, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Expected export directory " + project);
        Files.walkFileTree(project, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) throws IOException {
                if (!project.equals(directory)) Files.createDirectory(staged.resolve(project.relativize(directory)));
                return FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                if (!attributes.isRegularFile()) throw new IOException("Unexpected file in workshop export " + file);
                var destination = staged.resolve(project.relativize(file));
                // Workshop writers always replace a temporary file, so unchanged files can share storage.
                try { Files.createLink(destination, file); }
                catch (IOException | UnsupportedOperationException unsupported) {
                    Files.copy(file, destination, StandardCopyOption.COPY_ATTRIBUTES);
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static void discard(Path transaction) throws IOException {
        // Keep the ownership marker until cleanup finishes, including across process restarts.
        for (String name : new String[]{"next", "previous"}) {
            var generation = transaction.resolve(name);
            if (Files.notExists(generation, LinkOption.NOFOLLOW_LINKS)) continue;
            Files.walkFileTree(generation, new SimpleFileVisitor<>() {
                @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }
                @Override public FileVisitResult postVisitDirectory(Path directory, IOException error) throws IOException {
                    if (error != null) throw error;
                    Files.delete(directory);
                    return FileVisitResult.CONTINUE;
                }
            });
        }
        Files.delete(transaction.resolve(MARKER));
        Files.delete(transaction);
    }
}
