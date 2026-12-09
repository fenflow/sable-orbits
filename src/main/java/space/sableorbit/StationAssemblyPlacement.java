package space.sableorbit;

import com.mojang.logging.LogUtils;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import space.sableorbit.mixin.TemplatePaletteAccess;

final class StationAssemblyPlacement {
    record Placed(ServerSubLevel root, List<ServerSubLevel> parts) {}
    private record StagedPart(ServerSubLevel hull, BlockPos origin) {}
    private record ReleasedSlots(BitSet indices, int untilTick) {}

    private static final int PLOT_CLEANUP_TICKS = 5;
    private static final Map<ServerLevel, ReleasedSlots> recentlyReleased = new WeakHashMap<>();

    private StationAssemblyPlacement() {}

    @Nullable
    static Placed place(ServerLevel level, StationAssembly assembly, Vec3 arrival, boolean draft) {
        var container = SubLevelContainer.getContainer(level);
        if (container == null || !Double.isFinite(arrival.x) || !Double.isFinite(arrival.y) || !Double.isFinite(arrival.z))
            return null;
        var occupied = occupied(level);
        int side = 1 << container.getLogSideLength();
        int cursor = side * side - 1;
        var slots = new ArrayList<Integer>();
        for (int part = 0; part < assembly.parts().size(); part++) {
            cursor = occupied.previousClearBit(cursor);
            if (cursor < 0) return null;
            slots.add(cursor--);
        }
        var staged = new ArrayList<ServerSubLevel>();
        var endpoints = new ArrayList<StagedPart>();
        boolean placed = false;
        try {
            for (int index = 0; index < assembly.parts().size(); index++) {
                var part = assembly.parts().get(index);
                var pose = new Pose3d();
                pose.orientation().set(assembly.orientation()).mul(part.rotation());
                assembly.orientation().transform(part.offset(), pose.position()).add(arrival.x, arrival.y, arrival.z);
                int slot = slots.get(index);
                var hull = (ServerSubLevel)container.allocateSubLevel(UUID.randomUUID(), slot % side, slot / side, pose);
                staged.add(hull);
                var origin = placePart(container, level, hull, part, pose, draft);
                endpoints.add(new StagedPart(hull, origin));
            }
            StationMachines.restore(staged);
            for (var link : assembly.links()) {
                var first = address(endpoints, link.first());
                var second = address(endpoints, link.second());
                boolean connected = switch (link.kind()) {
                    case DOCK -> level.getBlockEntity(first) instanceof DockingPortTile port
                        && level.getBlockEntity(second) instanceof DockingPortTile peer && port.restoreWorkshopLatch(peer, link.first().rear(), link.second().rear());
                    case STEEL_TETHER -> SteelTethers.restore(level, first, second, link.length());
                    case SIMULATED_ROPE -> ModList.get().isLoaded("simulated")
                        && SimulatedAssemblyRope.restore(level, first, second, link.details(), assembly.orientation(), arrival);
                };
                if (!connected)
                    throw new IllegalArgumentException("Could not restore " + link.kind() + " between "
                        + endpoints.get(link.first().part()).hull().getName() + " and " + endpoints.get(link.second().part()).hull().getName());
            }
            placed = true;
            return new Placed(staged.getFirst(), List.copyOf(staged));
        } catch (RuntimeException error) {
            LogUtils.getLogger().warn("Could not place the station assembly in {}", level.dimension().location(), error);
            return null;
        } finally {
            if (!placed) staged.reversed().forEach(StationAssemblyPlacement::discard);
        }
    }

    // A template-local center is fixed by the authored pose. Sable's body origin is its current center of mass.
    private static BlockPos placePart(ServerSubLevelContainer container, ServerLevel level, ServerSubLevel hull,
                                      StationAssembly.Part part, Pose3d target, boolean draft) {
        var anchor = BlockPos.containing(target.position().x, target.position().y, target.position().z);
        if (!level.getWorldBorder().isWithinBounds(anchor) || level.isOutsideBuildHeight(anchor))
            throw new IllegalArgumentException("Part " + part.name() + " is outside the editable world bounds.");
        level.getChunkAt(anchor);
        var plot = hull.getPlot();
        var origin = plot.getCenterBlock().subtract(part.pivot());
        var size = part.template().getSize();
        var end = origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
        if (!plot.contains(new ChunkPos(origin)) || !plot.contains(new ChunkPos(end))
                || level.isOutsideBuildHeight(origin) || level.isOutsideBuildHeight(end))
            throw new IllegalArgumentException("Part " + part.name() + " does not fit in a Sable plot.");
        var palettes = ((TemplatePaletteAccess)part.template()).sableorbits$palettes();
        if (palettes.isEmpty()) throw new IllegalArgumentException("Part " + part.name() + " has no block palette.");
        var blocks = new StructurePlaceSettings().getRandomPalette(palettes, origin).blocks().stream()
            .filter(block -> !block.state().isAir() && !block.state().is(Blocks.STRUCTURE_BLOCK)
                && !block.state().is(Blocks.STRUCTURE_VOID)).toList();
        var chunks = new LinkedHashSet<ChunkPos>();
        for (var block : blocks) {
            var pos = block.pos();
            if (pos.getX() < 0 || pos.getY() < 0 || pos.getZ() < 0 || pos.getX() >= size.getX()
                    || pos.getY() >= size.getY() || pos.getZ() >= size.getZ())
                throw new IllegalArgumentException("A block in " + part.name() + " is outside its part template.");
            chunks.add(new ChunkPos(origin.offset(pos)));
        }
        if (chunks.isEmpty()) throw new IllegalArgumentException("Part " + part.name() + " is empty.");
        for (var chunk : chunks) plot.newEmptyChunk(chunk);
        WorkshopPlacement.placeOnFreshPlot(level, origin, blocks, draft);
        plot.updateBoundingBox();
        var mass = hull.getMassTracker().getCenterOfMass();
        if (mass == null || !StationLife.intact(hull)) throw new IllegalArgumentException("Part " + part.name() + " has no usable mass.");
        var pivot = origin.offset(part.pivot()).getCenter();
        var centerOffset = new Quaterniond(target.orientation()).transform(new Vector3d(mass.x() - pivot.x, mass.y() - pivot.y, mass.z() - pivot.z));
        var pose = hull.logicalPose();
        pose.rotationPoint().set(mass);
        pose.orientation().set(target.orientation());
        pose.position().set(target.position()).add(centerOffset);
        container.physicsSystem().getPipeline().teleport(hull, pose.position(), pose.orientation());
        hull.updateBoundingBox();
        hull.forceUpdateGlobalBounds();
        hull.updateLastPose();
        hull.setName(part.name());
        return origin;
    }

    private static BlockPos address(List<StagedPart> staged, StationAssembly.Endpoint endpoint) {
        return staged.get(endpoint.part()).origin().offset(endpoint.block());
    }

    static void remove(Placed placed) {
        placed.parts().reversed().forEach(StationAssemblyPlacement::discard);
    }

    static BitSet occupied(ServerLevel level) {
        var occupied = new BitSet();
        for (var otherLevel : level.getServer().getAllLevels()) {
            var other = SubLevelContainer.getContainer(otherLevel);
            if (other != null) occupied.or(other.getOccupancy());
        }
        var released = stillCleaning(level);
        if (released != null) occupied.or(released.indices());
        return occupied;
    }

    static void discard(ServerSubLevel part) {
        if (part.isRemoved()) return;
        var level = part.getLevel();
        var container = SubLevelContainer.getContainer(level);
        if (container == null) return;
        var released = stillCleaning(level);
        var indices = released == null ? new BitSet() : released.indices();
        var origin = container.getOrigin();
        var plot = part.getPlot().plotPos;
        // Removal frees the occupancy bit before Sable finishes deleting the plot's backing chunks.
        indices.set(container.getIndex(plot.x - origin.x, plot.z - origin.y));
        recentlyReleased.put(level, new ReleasedSlots(indices, level.getServer().getTickCount() + PLOT_CLEANUP_TICKS));
        WorkshopPlacement.removeFreshPlotLinks(part);
        StationMachines.depart(part);
        container.removeSubLevel(part, SubLevelRemovalReason.REMOVED);
    }

    private static @Nullable ReleasedSlots stillCleaning(ServerLevel level) {
        var released = recentlyReleased.get(level);
        if (released != null && level.getServer().getTickCount() - released.untilTick() >= 0) {
            recentlyReleased.remove(level);
            return null;
        }
        return released;
    }
}
