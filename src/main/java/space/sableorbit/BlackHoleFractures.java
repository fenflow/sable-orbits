package space.sableorbit;

import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.entity.effect.EntityBlackHole;
import dev.golem.core.world.Protection;
import dev.golem.core.world.SubLevels;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class BlackHoleFractures {
    private static final String FRAGMENT_UNTIL = "sableorbits_black_hole_fragment_until";
    private static final int FRAGMENT_TICKS = 120;
    private static final int MAX_FRAGMENT_BLOCKS = 128;
    private static final int MAX_FRAGMENT_REACH = 6;
    private static final int MAX_NEARBY_FRAGMENTS = 24;
    private static final int SECTION_PROBES = 128;
    private static final int NONEMPTY_SECTIONS = 8;
    private static final int MAX_CORE_REMOVALS = 1024;
    private static final Comparator<Patch> NEAREST_FIRST = Comparator.comparingDouble(Patch::nearestSquared);
    private static final boolean BRIDGE_LOADED = ModList.get().isLoaded("hbm_sable");
    private static final Map<EntityBlackHole, ScanProgress> progress = new WeakHashMap<>();

    private static final class ScanProgress {
        int nextHull;
        final Map<UUID, Long> core = new HashMap<>();
        final Map<UUID, Long> tear = new HashMap<>();
    }

    private static final class SearchBudget {
        int probes = SECTION_PROBES;
        int nonempty = NONEMPTY_SECTIONS;
        boolean available() { return probes > 0 && nonempty > 0; }
    }

    private BlackHoleFractures() {}

    static boolean freshFragment(ServerSubLevel part) {
        var data = part.getUserDataTag();
        return BRIDGE_LOADED && data != null && data.getLong(FRAGMENT_UNTIL) > part.getLevel().getGameTime();
    }

    public static boolean preserveFragment(Level level, Vec3 plotAnchor) {
        return BRIDGE_LOADED && Sable.HELPER.getContaining(level, plotAnchor) instanceof ServerSubLevel plot
            && freshFragment(plot);
    }

    public static boolean canPull(Level level, Vec3 plotAnchor) {
        return !(Sable.HELPER.getContaining(level, plotAnchor) instanceof ServerSubLevel part) || activeBody(part) != null;
    }

    private static RigidBodyHandle activeBody(ServerSubLevel part) {
        if (part.isRemoved()) return null;
        var mass = part.getMassTracker();
        if (mass == null || mass.isInvalid() || !Double.isFinite(mass.getMass())) return null;
        var center = mass.getCenterOfMass();
        if (center == null || !center.isFinite()) return null;
        var body = RigidBodyHandle.of(part);
        return body != null && body.isValid() ? body : null;
    }

    public static void tick(EntityBlackHole hole, float size, double range) {
        if (!BRIDGE_LOADED || !SubLevels.present() || !(hole.level() instanceof ServerLevel level)
                || !Float.isFinite(size) || size <= 0 || !Double.isFinite(range) || range < size
                || OrbitSpaces.unoccupied(level) || StationAssemblyEditor.isEditor(level)) return;
        var container = SubLevelContainer.getContainer(level);
        if (container == null || container.physicsSystem().getPaused()) return;

        var center = SubLevels.toWorld(level, hole.position());
        // HBM renders its dark shadow at one size. The bright lensed field extends roughly six sizes.
        double core = size;
        double lens = Math.min(range, size * 6.0);
        double reach = tearReach(hole.tickCount + hole.getId(), size, lens, range);
        var extent = new Vec3(range, range, range);
        var nearby = new ArrayList<ServerSubLevel>();
        for (var part : container.queryIntersecting(new BoundingBox3d(center.subtract(extent), center.add(extent)))) {
            if (part instanceof ServerSubLevel plot && !plot.isRemoved() && !WorkshopOrbit.isPlatform(plot)) nearby.add(plot);
        }
        if (nearby.isEmpty()) {
            progress.remove(hole);
            return;
        }

        var gate = Protection.gate(level, Protection.Source.ofPlayer(hole.protectionOwner()), Protection.Cause.TERRAFORM);
        var cursor = progress.computeIfAbsent(hole, ignored -> new ScanProgress());
        var present = new HashSet<UUID>();
        for (var part : nearby) present.add(part.getUniqueId());
        cursor.core.keySet().retainAll(present);
        cursor.tear.keySet().retainAll(present);
        int first = Math.floorMod(cursor.nextHull++, nearby.size());
        var coreSearch = new SearchBudget();
        var tearable = new ArrayList<Scan>();
        int coreBudget = MAX_CORE_REMOVALS;
        int fragments = 0;
        for (int i = 0; i < nearby.size(); i++) {
            var part = nearby.get((first + i) % nearby.size());
            var bounds = part.getPlot().getBoundingBox();
            if (bounds == null || bounds.width() <= 0 || bounds.height() <= 0 || bounds.length() <= 0) continue;
            boolean fragment = freshFragment(part);
            if (fragment && enteredCore(part, center, core) && canConsume(part, gate)) {
                StationMachines.depart(part);
                container.removeSubLevel(part, SubLevelRemovalReason.REMOVED);
                continue;
            }
            var pose = part.logicalPose();
            var scale = pose.scale();
            if (!scale.isFinite() || scale.x() == 0 || scale.y() == 0 || scale.z() == 0) continue;
            var scan = new Scan(part, pose.transformPositionInverse(center), scale);
            if (coreBudget > 0 && coreSearch.available() && scan.nearestSquared(bounds) <= core * core)
                coreBudget -= eraseCore(scan, core, coreBudget, gate, coreSearch, cursor.core);
            if (fragment) {
                fragments++;
            } else if (scan.nearestSquared(bounds) <= reach * reach && activeBody(part) != null) {
                tearable.add(scan);
            }
        }
        if (fragments < MAX_NEARBY_FRAGMENTS) {
            var candidates = new ArrayList<Patch>();
            var search = new SearchBudget();
            for (var scan : tearable) {
                if (!search.available()) break;
                collectPatches(scan, reach, candidates, search, cursor.tear);
            }
            var contact = closestCell(candidates, gate, reach);
            if (contact != null)
                tear(container, contact, center, fragmentBlocks(size, lens, range, Math.sqrt(contact.distanceSquared())), gate);
        }
    }

    private static double tearReach(int phase, double size, double lens, double range) {
        int outerPeriod = Math.clamp(8 - (int)Math.round(size * .5), 4, 8);
        if (phase % outerPeriod == 0) return range;
        if (phase % 3 == 0) return lens;
        return Math.min(lens, size * 2.5);
    }

    private static int fragmentBlocks(double size, double lens, double range, double distance) {
        double atLens = 6 + Math.min(16, size * 2);
        if (distance <= lens) {
            double fraction = Math.clamp((distance - size) / (lens - size), 0, 1);
            return (int)Math.round(2 + (atLens - 2) * fraction);
        }
        double fraction = Math.clamp((distance - lens) / (range - lens), 0, 1);
        double outerSize = Math.min(MAX_FRAGMENT_BLOCKS, 16 + size * 24);
        return (int)Math.round(atLens + (outerSize - atLens) * Math.sqrt(fraction));
    }

    private record Scan(ServerSubLevel part, Vec3 center, Vector3dc scale) {
        double distanceSquared(double x, double y, double z) {
            double dx = (x - center.x) * scale.x(), dy = (y - center.y) * scale.y(), dz = (z - center.z) * scale.z();
            return dx * dx + dy * dy + dz * dz;
        }

        double nearestSquared(BoundingBox3ic bounds) {
            return nearestSquared(bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ());
        }

        double nearestSquared(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
            return distanceSquared(Math.clamp(center.x, minX + .5, maxX + .5),
                Math.clamp(center.y, minY + .5, maxY + .5), Math.clamp(center.z, minZ + .5, maxZ + .5));
        }
    }

    private record Patch(Scan scan, LevelChunkSection section, BlockPos min, BlockPos max, double nearestSquared) {
        BlockState state(BlockPos cell) {
            return section.getBlockState(cell.getX() & 15, cell.getY() & 15, cell.getZ() & 15);
        }
    }

    private record Contact(ServerSubLevel part, BlockPos block, double distanceSquared) {}

    private static void collectPatches(Scan scan, double radius, List<Patch> output, SearchBudget budget,
                                       Map<UUID, Long> cursors) {
        var part = scan.part();
        var bounds = part.getPlot().getBoundingBox();
        if (bounds == null || bounds.width() <= 0 || bounds.height() <= 0 || bounds.length() <= 0) return;
        var center = scan.center();
        var scale = scan.scale();
        var extent = new Vec3(radius / Math.abs(scale.x()), radius / Math.abs(scale.y()), radius / Math.abs(scale.z()));
        var lower = BlockPos.containing(center.subtract(extent));
        var upper = BlockPos.containing(center.add(extent));
        int minX = Math.max(lower.getX(), bounds.minX()), maxX = Math.min(upper.getX(), bounds.maxX());
        int minZ = Math.max(lower.getZ(), bounds.minZ()), maxZ = Math.min(upper.getZ(), bounds.maxZ());
        var level = part.getLevel();
        int minY = Math.max(level.getMinBuildHeight(), Math.max(lower.getY(), bounds.minY()));
        int maxY = Math.min(level.getMaxBuildHeight() - 1, Math.min(upper.getY(), bounds.maxY()));
        if (minX > maxX || minY > maxY || minZ > maxZ) return;

        double limit = radius * radius;
        int chunksX = (maxX >> 4) - (minX >> 4) + 1;
        int chunksZ = (maxZ >> 4) - (minZ >> 4) + 1;
        int sectionsY = (maxY >> 4) - (minY >> 4) + 1;
        long total = (long)chunksX * chunksZ * sectionsY;
        var id = part.getUniqueId();
        long next = Math.floorMod(cursors.getOrDefault(id, 0L), total);
        for (long checked = 0; checked < total && budget.available(); checked++) {
            long index = next;
            next = (next + 1) % total;
            budget.probes--;
            int sectionY = (minY >> 4) + (int)(index % sectionsY);
            long column = index / sectionsY;
            var pos = new ChunkPos((minX >> 4) + (int)(column % chunksX), (minZ >> 4) + (int)(column / chunksX));
            var plot = part.getPlot();
            var chunk = plot.getChunk(plot.toLocal(pos));
            if (chunk == null) continue;
            int fromX = Math.max(pos.getMinBlockX(), minX), toX = Math.min(pos.getMaxBlockX(), maxX);
            int fromZ = Math.max(pos.getMinBlockZ(), minZ), toZ = Math.min(pos.getMaxBlockZ(), maxZ);
            if (fromX > toX || fromZ > toZ || scan.nearestSquared(fromX, minY, fromZ, toX, maxY, toZ) > limit) continue;
            var section = chunk.getSection(chunk.getSectionIndexFromSectionY(sectionY));
            if (section.hasOnlyAir()) continue;
            int fromY = Math.max(sectionY << 4, minY), toY = Math.min((sectionY << 4) + 15, maxY);
            double nearest = scan.nearestSquared(fromX, fromY, fromZ, toX, toY, toZ);
            if (nearest > limit) continue;
            budget.nonempty--;
            output.add(new Patch(scan, section, new BlockPos(fromX, fromY, fromZ), new BlockPos(toX, toY, toZ), nearest));
        }
        cursors.put(id, next);
    }

    private static Contact closestCell(List<Patch> candidates, Protection.Gate gate, double reach) {
        candidates.sort(NEAREST_FIRST);
        Contact closest = null;
        double limit = reach * reach;
        for (var patch : candidates) {
            if (patch.nearestSquared() > limit) break;
            var scan = patch.scan();
            var part = scan.part();
            for (var cell : BlockPos.betweenClosed(patch.min(), patch.max())) {
                double distance = scan.distanceSquared(cell.getX() + .5, cell.getY() + .5, cell.getZ() + .5);
                if (distance > limit || !canTear(part.getLevel(), cell, patch.state(cell)) || !allowed(part, cell, gate)) continue;
                limit = distance;
                closest = new Contact(part, cell.immutable(), distance);
            }
        }
        return closest;
    }

    private static int eraseCore(Scan scan, double radius, int budget, Protection.Gate gate,
                                 SearchBudget search, Map<UUID, Long> cursors) {
        var patches = new ArrayList<Patch>();
        collectPatches(scan, radius, patches, search, cursors);
        if (patches.isEmpty()) return 0;
        var part = scan.part();
        var level = part.getLevel();
        var removed = new ArrayList<BlockPos>();
        double limit = radius * radius;
        for (var patch : patches) {
            for (var cell : BlockPos.betweenClosed(patch.min(), patch.max())) {
                if (scan.distanceSquared(cell.getX() + .5, cell.getY() + .5, cell.getZ() + .5) <= limit
                        && !patch.state(cell).isAir() && allowed(part, cell, gate)
                        && (gate.isOpen() || SubLevels.structurePartsWith(level, cell).stream().allMatch(pos -> allowed(part, pos, gate)))) {
                    removed.add(cell.immutable());
                    if (removed.size() == budget) break;
                }
            }
            if (removed.size() == budget) break;
        }
        // Finish collecting before mutating chunks. A folded core can remove several of its neighboring cells.
        for (var cell : removed) level.setBlockAndUpdate(cell, Blocks.AIR.defaultBlockState());
        return removed.size();
    }

    private static void tear(SubLevelContainer container, Contact contact, Vec3 center, int blockLimit,
                             Protection.Gate gate) {
        var part = contact.part();
        var seed = contact.block();
        var level = part.getLevel();
        int fragmentReach = Math.min(MAX_FRAGMENT_REACH, (int)Math.ceil(Math.cbrt(blockLimit)));
        var cells = new LinkedHashSet<BlockPos>();
        var seen = new HashSet<BlockPos>();
        var pending = new ArrayDeque<BlockPos>();
        pending.add(seed);
        seen.add(seed);
        var plot = part.getPlot();
        while (!pending.isEmpty() && cells.size() < blockLimit) {
            var cell = pending.removeFirst();
            if (Math.abs(cell.getX() - seed.getX()) > fragmentReach || Math.abs(cell.getY() - seed.getY()) > fragmentReach
                    || Math.abs(cell.getZ() - seed.getZ()) > fragmentReach || level.isOutsideBuildHeight(cell)) continue;
            var chunkPos = new ChunkPos(cell);
            var chunk = plot.getChunk(plot.toLocal(chunkPos));
            if (chunk == null || !canTear(level, cell, chunk.getBlockState(cell)) || !allowed(part, cell, gate)) continue;
            cells.add(cell);
            for (var side : Direction.values()) {
                var next = cell.relative(side);
                if (seen.add(next)) pending.addLast(next);
            }
        }
        // Sable's assembly listeners can expand a selection to keep multiblocks whole.
        // Stay within the cells whose reach and permissions were just checked.
        if (cells.isEmpty() || cells.stream().anyMatch(cell -> !cells.containsAll(SubLevels.structurePartsWith(level, cell)))) return;
        int slots = 1 << (2 * container.getLogSideLength());
        var occupancy = container.getOccupancy();
        int slot = occupancy.nextClearBit(0);
        while (slot < slots && Hooks.occupiedElsewhere(level, slot)) slot = occupancy.nextClearBit(slot + 1);
        if (slot >= slots) return;

        var debris = SubLevelAssemblyHelper.assembleBlocks(level, seed, cells, BoundingBox3i.from(cells));
        var data = debris.getUserDataTag();
        if (data == null) data = new CompoundTag();
        data.putLong(FRAGMENT_UNTIL, level.getGameTime() + FRAGMENT_TICKS);
        debris.setUserDataTag(data);
        debris.updateBoundingBox();
        debris.forceUpdateGlobalBounds();
        var body = activeBody(debris);
        if (body != null) {
            // Let the torn piece clear the cut even when both bodies are already falling together.
            var release = new Vector3d(center.x, center.y, center.z).sub(debris.logicalPose().position());
            if (release.lengthSquared() > 1e-6)
                body.addLinearAndAngularVelocity(release.normalize(3 + Math.cbrt(cells.size())), new Vector3d());
        }
    }

    private static boolean enteredCore(ServerSubLevel part, Vec3 center, double radius) {
        var before = part.lastPose().position();
        var now = part.logicalPose().position();
        var offset = new Vector3d(center.x - before.x(), center.y - before.y(), center.z - before.z());
        var travel = new Vector3d(now).sub(before);
        double lengthSquared = travel.lengthSquared();
        if (lengthSquared > 1e-6) offset.fma(-Math.clamp(offset.dot(travel) / lengthSquared, 0, 1), travel);
        return offset.lengthSquared() <= radius * radius;
    }

    private static boolean canTear(ServerLevel level, BlockPos pos, BlockState state) {
        return !state.isAir() && state.getDestroySpeed(level, pos) >= 0 && !MultiblockSurface.isFoldedCell(state)
            && MultiblockSurface.foldedCore(state) == null;
    }

    private static boolean allowed(ServerSubLevel part, BlockPos cell, Protection.Gate gate) {
        return gate.isOpen() || gate.mayAlter(cell)
            && gate.mayAlter(BlockPos.containing(part.logicalPose().transformPosition(cell.getCenter())));
    }

    private static boolean canConsume(ServerSubLevel part, Protection.Gate gate) {
        var bounds = part.getPlot().getBoundingBox();
        int diameter = 2 * MAX_FRAGMENT_REACH + 1;
        if (bounds.width() > diameter || bounds.height() > diameter || bounds.length() > diameter) return false;
        var min = new BlockPos(bounds.minX(), bounds.minY(), bounds.minZ());
        var max = new BlockPos(bounds.maxX(), bounds.maxY(), bounds.maxZ());
        var level = part.getLevel();
        for (var cell : BlockPos.betweenClosed(min, max)) {
            var state = level.getBlockState(cell);
            if (!state.isAir() && (state.getDestroySpeed(level, cell) < 0 || !allowed(part, cell, gate))) return false;
        }
        return true;
    }
}
