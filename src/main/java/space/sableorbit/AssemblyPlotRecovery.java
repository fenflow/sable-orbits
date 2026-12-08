package space.sableorbit;

import com.mojang.logging.LogUtils;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.sublevel.storage.HoldingSubLevel;
import dev.ryanhcode.sable.sublevel.storage.holding.GlobalSavedSubLevelPointer;
import dev.ryanhcode.sable.sublevel.storage.region.SubLevelRegionFile;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import space.sableorbit.mixin.AssemblyHoldingAccess;

final class AssemblyPlotRecovery {
    private static final Pattern REGION_NAME = Pattern.compile("r\\.(-?\\d+)\\.(-?\\d+)"
        + Pattern.quote(SubLevelRegionFile.FILE_EXTENSION));

    private AssemblyPlotRecovery() {}

    // An occupied plot slot does not record the location of its saved hull. Read the holding
    // indexes on demand in the private editor, then let Sable restore the hulls and dependencies.
    static boolean restore(ServerSubLevelContainer plots) {
        var holdingMap = plots.getHoldingChunkMap();
        var access = (AssemblyHoldingAccess)holdingMap;
        var locations = new LinkedHashSet<ChunkPos>();
        access.sableorbits$holdingChunks().values().forEach(chunk -> {
            if (!chunk.isEmpty()) locations.add(chunk.getChunkPos());
        });
        try {
            addIndexedChunks(holdingMap.getStorage().getFolder(), locations);
            boolean loaded = true;
            for (var location : locations) {
                var chunk = access.sableorbits$readHoldingChunk(location, false);
                if (chunk == null) {
                    loaded = false;
                    continue;
                }
                var hulls = new ArrayList<HoldingSubLevel>();
                chunk.getLoadedHoldingSubLevels().forEach(hulls::add);
                var slots = new BitSet();
                if (!hulls.stream().allMatch(hull -> canRestore(plots, hull, slots))) {
                    loaded = false;
                    continue;
                }
                for (var hull : hulls) {
                    var id = hull.data().uuid();
                    if (plots.getSubLevel(id) != null) continue;
                    // In-memory hulls can still have a pointer to an earlier holding chunk.
                    // Sable locates the group by world chunk and UUID and retains each real pointer.
                    var address = new GlobalSavedSubLevelPointer(location, (short)0, (short)0);
                    holdingMap.snatchAndLoad(address, id);
                    loaded &= plots.getSubLevel(id) != null;
                }
            }
            return loaded;
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().warn("Could not recover workshop hulls in {}", plots.getLevel().dimension().location(), error);
            return false;
        }
    }

    private static void addIndexedChunks(Path folder, Set<ChunkPos> locations) throws IOException {
        if (Files.notExists(folder)) return;
        int side = SubLevelRegionFile.SIDE_LENGTH;
        try (var files = Files.newDirectoryStream(folder, "*" + SubLevelRegionFile.FILE_EXTENSION)) {
            for (var file : files) {
                var name = REGION_NAME.matcher(file.getFileName().toString());
                if (!name.matches() || Files.size(file) == 0) continue;
                int x = Math.multiplyExact(Integer.parseInt(name.group(1)), side);
                int z = Math.multiplyExact(Integer.parseInt(name.group(2)), side);
                try (var header = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
                    // Sable's region header stores one big-endian sector span per world chunk.
                    for (int index = 0; index < side * side; index++) {
                        if (header.readInt() != 0) locations.add(new ChunkPos(x + index % side, z + index / side));
                    }
                }
            }
        }
    }

    private static boolean canRestore(ServerSubLevelContainer plots, HoldingSubLevel hull, BitSet slots) {
        var plot = hull.data().fullTag().getCompound("plot");
        int version = plot.getInt("data_version");
        if (!plot.contains("plot_x", Tag.TAG_INT) || !plot.contains("plot_z", Tag.TAG_INT)
                || plot.getInt("log_size") != plots.getLogPlotSize() || version < 0 || version > 1
                || plot.getCompound("chunks").isEmpty()) return false;
        int x = plot.getInt("plot_x");
        int z = plot.getInt("plot_z");
        int side = 1 << plots.getLogSideLength();
        if (x < 0 || x >= side || z < 0 || z >= side) return false;
        int slot = plots.getIndex(x, z);
        var pose = hull.data().pose();
        if (!plots.getOccupancy().get(slot) || slots.get(slot) || plots.getSubLevel(x, z) != null
                || plots.getSubLevel(hull.data().uuid()) != null
                || plots.getHoldingChunkMap().getHoldingSubLevel(hull.data().uuid()) != hull
                || !pose.position().isFinite() || !pose.rotationPoint().isFinite() || !pose.orientation().isFinite()) return false;
        slots.set(slot);
        return true;
    }
}
