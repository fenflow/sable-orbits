package space.sableorbit;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.joml.Vector3d;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** World-space candidate buckets for the moving docks in one server level. */
final class DockingSearch {
    private static final DeferredRegister<AttachmentType<?>> TYPES =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "sableorbits");
    private static final Supplier<AttachmentType<DockingSearch>> INDEX = TYPES.register("docking_search", () ->
        AttachmentType.builder(DockingSearch::new).build());
    // A 5x5 door's mating planes can be up to 2.5 blocks from its master in either horizontal axis.
    private static final int TERRAIN_MASTER_MARGIN = 3;

    private final Map<DockingPortTile, MovingDock> docks = new IdentityHashMap<>();
    private final Long2ObjectOpenHashMap<List<MovingDock>> buckets = new Long2ObjectOpenHashMap<>();
    private long snapshotTick = Long.MIN_VALUE;
    private long visitId;

    static void register(IEventBus bus) { TYPES.register(bus); }

    static void loaded(ServerLevel level, DockingPortTile tile) {
        var state = tile.getBlockState();
        if (tile.isRemoved() || !(state.getBlock() instanceof DockingPortBlock block)
                || state.getValue(block.sectionProperty()) != 0) return;
        var container = SubLevelContainer.getContainer(level);
        if (container == null || !container.inBounds(new ChunkPos(tile.getBlockPos()))) return;
        var index = level.getData(INDEX);
        if (index.docks.putIfAbsent(tile, new MovingDock(tile)) == null) index.snapshotTick = Long.MIN_VALUE;
    }

    static void removed(ServerLevel level, DockingPortTile tile) {
        var index = level.getExistingDataOrNull(INDEX);
        if (index != null && index.docks.remove(tile) != null) {
            index.buckets.clear();
            index.snapshotTick = Long.MIN_VALUE;
        }
    }

    private void refresh(ServerLevel level) {
        long now = level.getGameTime();
        if (snapshotTick == now) return;
        snapshotTick = now;
        buckets.clear();
        for (var dock : docks.values()) {
            dock.plot = dock.tile.plot();
            if (dock.plot == null || dock.tile.isRemoved() || !dock.pose.set(dock.tile, dock.plot)) continue;
            long front = cell(dock.pose.front);
            buckets.computeIfAbsent(front, unused -> new ArrayList<>()).add(dock);
            if (dock.tile.door()) {
                long rear = cell(dock.pose.rear);
                if (rear != front) buckets.computeIfAbsent(rear, unused -> new ArrayList<>()).add(dock);
            }
        }
    }

    private static long cell(Vector3d center) {
        return SectionPos.asLong(SectionPos.posToSectionCoord(center.x), SectionPos.posToSectionCoord(center.y),
            SectionPos.posToSectionCoord(center.z));
    }

    @FunctionalInterface
    interface Candidate {
        void consider(DockingPortTile tile, @Nullable ServerSubLevel plot, MatingPose pose);
    }

    static void nearby(ServerLevel level, ServerSubLevel source, DockingPortTile seeker, BoundingBox3d bounds, Candidate visitor) {
        var container = SubLevelContainer.getContainer(level);
        if (container == null) return;
        var index = level.getData(INDEX);
        index.refresh(level);
        index.moving(source, seeker, bounds, visitor);

        var chunkSource = level.getChunkSource();
        var pose = new MatingPose();
        int minX = SectionPos.posToSectionCoord(bounds.minX - TERRAIN_MASTER_MARGIN);
        int maxX = SectionPos.posToSectionCoord(bounds.maxX + TERRAIN_MASTER_MARGIN);
        int minZ = SectionPos.posToSectionCoord(bounds.minZ - TERRAIN_MASTER_MARGIN);
        int maxZ = SectionPos.posToSectionCoord(bounds.maxZ + TERRAIN_MASTER_MARGIN);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                var chunk = chunkSource.getChunkNow(x, z);
                if (chunk == null || container.inBounds(chunk.getPos())) continue;
                for (var tile : ChunkEquipment.of(chunk).docks()) {
                    if (tile instanceof DockingPortTile dock && seeker.canSearch(dock) && pose.set(dock, null)) {
                        visitor.consider(dock, null, pose);
                    }
                }
            }
        }
    }

    private void moving(ServerSubLevel source, DockingPortTile seeker, BoundingBox3d bounds, Candidate visitor) {
        long currentVisit = ++visitId;
        int minX = SectionPos.posToSectionCoord(bounds.minX), maxX = SectionPos.posToSectionCoord(bounds.maxX);
        int minY = SectionPos.posToSectionCoord(bounds.minY), maxY = SectionPos.posToSectionCoord(bounds.maxY);
        int minZ = SectionPos.posToSectionCoord(bounds.minZ), maxZ = SectionPos.posToSectionCoord(bounds.maxZ);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    var bucket = buckets.get(SectionPos.asLong(x, y, z));
                    if (bucket == null) continue;
                    for (var dock : bucket) {
                        if (dock.lastVisit == currentVisit || dock.plot == source || dock.plot.isRemoved()
                                || !seeker.canSearch(dock.tile)) continue;
                        dock.lastVisit = currentVisit;
                        visitor.consider(dock.tile, dock.plot, dock.pose);
                    }
                }
            }
        }
    }

    private static final class MovingDock {
        final DockingPortTile tile;
        final MatingPose pose = new MatingPose();
        ServerSubLevel plot;
        long lastVisit;

        MovingDock(DockingPortTile tile) { this.tile = tile; }
    }

    static final class MatingPose {
        final Vector3d front = new Vector3d();
        final Vector3d rear = new Vector3d();
        final Vector3d normal = new Vector3d();

        boolean set(DockingPortTile tile, @Nullable ServerSubLevel plot) {
            var center = tile.matingCenter(false);
            var facing = tile.facing();
            boolean twoSided = tile.door();
            front.set(center.x, center.y, center.z);
            normal.set(facing.getStepX(), facing.getStepY(), facing.getStepZ());
            if (twoSided) rear.set(front).sub(normal);
            if (plot != null) {
                var logicalPose = plot.logicalPose();
                logicalPose.transformPosition(front);
                if (twoSided) logicalPose.transformPosition(rear);
                logicalPose.transformNormal(normal);
            }
            return front.isFinite() && normal.isFinite() && (!twoSided || rear.isFinite());
        }
    }
}
