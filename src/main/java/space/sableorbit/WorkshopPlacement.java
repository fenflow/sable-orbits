package space.sableorbit;

import com.hbm.api.energymk2.PowerGraph;
import com.hbm.api.energymk2.PowerGraphProvider;
import com.hbm.blocks.multiblock.BlockMultiblockCore;
import com.hbm.blocks.multiblock.MultiblockCoreIndex;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.blocks.network.BlockCable;
import com.hbm.blocks.network.BlockCablePaintable;
import com.hbm.blocks.network.WireCoated;
import com.hbm.tileentity.GraphResident;
import com.hbm.tileentity.network.TileEntityPylonBase;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.mojang.logging.LogUtils;
import dev.golem.core.world.Protection;
import dev.ryanhcode.sable.Sable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import space.sableorbit.mixin.TemplatePaletteAccess;

final class WorkshopPlacement {
    private static final String PYLON_LINKS = "sableorbits_workshop_pylon_links";
    private static final int STAGING_FLAGS = Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_INVISIBLE | Block.UPDATE_SUPPRESS_DROPS;

    private WorkshopPlacement() {}

    private record Cell(BlockPos position, BlockState state, @Nullable CompoundTag data) {}

    // HBM stores world addresses in pylon NBT. Save a separate layout-relative copy for workshop stamps.
    static void captureLinks(ServerLevel level, BlockPos origin, BlockPos offset, CompoundTag tag,
                             Map<BlockPos, StructureTemplate.StructureBlockInfo> blocks) {
        if (!(level.getBlockEntity(origin.offset(offset)) instanceof TileEntityPylonBase pylon)) return;
        tag.putLongArray(PYLON_LINKS, pylon.getConnected().stream().map(pos -> pos.subtract(origin))
            .filter(blocks::containsKey).mapToLong(BlockPos::asLong).toArray());
    }

    @Nullable static String place(ServerPlayer player, StructureTemplate template, BlockPos origin, BlockPos end) {
        var level = player.serverLevel();
        var palettes = ((TemplatePaletteAccess)template).sableorbits$palettes();
        if (palettes.isEmpty()) return "The structure has no blocks.";
        var bounds = BoundingBox.fromCorners(origin, end);
        var cells = new LinkedHashMap<BlockPos, Cell>();
        for (var block : new StructurePlaceSettings().getRandomPalette(palettes, origin).blocks()) {
            var state = block.state();
            if (state.isAir() || state.is(Blocks.STRUCTURE_VOID) || state.is(Blocks.STRUCTURE_BLOCK)) continue;
            var pos = origin.offset(block.pos());
            if (!bounds.isInside(pos)) return "The template contains a block outside its size.";
            if (state.getBlock() instanceof StationTrigger) state = state.setValue(BlockStateProperties.POWERED, false);
            if (cells.putIfAbsent(pos, new Cell(pos, state, block.nbt())) != null) return "The template contains duplicate blocks.";
        }
        if (cells.isEmpty()) return "The structure has no blocks.";

        var hull = Sable.HELPER.getContaining(level, origin);
        var author = Protection.Source.of(player);
        for (var pos : BlockPos.betweenClosed(origin, end)) {
            if (!level.isEmptyBlock(pos) || !level.getFluidState(pos).isEmpty()) {
                return "Clear the editing area at " + pos.toShortString() + " before loading the draft.";
            }
            if (Sable.HELPER.getContaining(level, pos) != hull) return "The editing area must stay on one hull or in the terrain.";
            if (!cells.containsKey(pos)) continue;
            var world = hull == null ? pos : BlockPos.containing(hull.logicalPose().transformPosition(pos.getCenter()));
            if (!level.getWorldBorder().isWithinBounds(world) || !level.mayInteract(player, world)
                    || !Protection.mayAlter(level, world, author, Protection.Cause.PLACEMENT)) {
                return "Placement is blocked at " + pos.toShortString() + ".";
            }
        }

        var snapshots = new ArrayList<BlockSnapshot>(cells.size());
        var stagedOwners = new LinkedHashMap<BlockPos, Long>();
        var cableNodes = new LinkedHashSet<BlockPos>();
        try {
            for (var cell : cells.values()) {
                var pos = cell.position();
                snapshots.add(BlockSnapshot.create(level.dimension(), level, pos, STAGING_FLAGS));
                if (!level.setBlock(pos, cell.state(), STAGING_FLAGS)) {
                    return rollback(level, snapshots, stagedOwners, cableNodes, "Could not place the block at " + pos.toShortString() + ".");
                }
            }
            // Load the complete geometry before applying machine data or sending any neighbor updates.
            for (var cell : cells.values()) {
                if (!loadTile(level, cell)) {
                    return rollback(level, snapshots, stagedOwners, cableNodes,
                        "Could not load the block data at " + cell.position().toShortString() + ".");
                }
            }
            var owners = foldedOwners(level, cells);
            for (var cell : cells.values()) {
                if (MultiblockSurface.isFoldedCell(cell.state()) && !owners.containsKey(cell.position())) {
                    return rollback(level, snapshots, stagedOwners, cableNodes,
                        "The HBM multiblock part at " + cell.position().toShortString() + " has no machine in this template.");
                }
            }
            boolean denied = snapshots.size() == 1 ? EventHooks.onBlockPlace(player, snapshots.getFirst(), Direction.UP)
                : EventHooks.onMultiBlockPlace(player, snapshots, Direction.UP);
            if (denied || cells.values().stream().anyMatch(cell -> level.getBlockState(cell.position()) != cell.state())) {
                return rollback(level, snapshots, stagedOwners, cableNodes, "The world rejected placement of this draft.");
            }

            // The ownership index lives outside the structure NBT. Install it before notifying neighbors.
            owners.forEach((cell, owner) -> {
                long existing = MultiblockCoreIndex.lookup(level, cell);
                var existingPos = BlockPos.of(existing);
                if (existing != Long.MIN_VALUE && !cells.containsKey(existingPos) && level.hasChunkAt(existingPos)
                        && MultiblockSurface.coreClaims(level, existingPos, cell)) {
                    throw new IllegalStateException("Outside machine claims " + cell.toShortString());
                }
                stagedOwners.put(cell, existing);
                MultiblockCoreIndex.put(level, cell, owner);
            });
            restoreNetworks(level, origin, cells, cableNodes);
            for (var snapshot : snapshots) {
                var pos = snapshot.getPos();
                level.markAndNotifyBlock(pos, level.getChunkAt(pos), snapshot.getState(), level.getBlockState(pos),
                    Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE, Block.UPDATE_LIMIT);
            }
        } catch (RuntimeException failure) {
            LogUtils.getLogger().warn("Could not place a workshop draft at {}", origin, failure);
            return rollback(level, snapshots, stagedOwners, cableNodes, "The draft could not be placed. Check the server log.");
        }
        return null;
    }

    private static boolean loadTile(ServerLevel level, Cell cell) {
        var source = cell.data();
        // Continuum folded cells implement the entity-block API but have no tile of their own.
        if (source == null) return true;
        var tile = level.getBlockEntity(cell.position());
        if (tile == null && MultiblockSurface.isFoldedCell(cell.state())) return true;
        if (tile == null) return false;
        var data = source.copy();
        if (tile instanceof StationTrigger.Tile) {
            data.putBoolean("Draft", true);
            data.remove("Runtime");
        } else if (tile instanceof StationSalvage.Tile) {
            data.remove("spent");
        } else if (tile instanceof DockingPortTile) {
            data.remove("dockedPeer");
        } else if (tile instanceof TileEntityPylonBase) {
            // Old templates have only absolute links. Never attach a copy to that original location.
            data.putInt("conCount", 0);
        }
        if (tile instanceof RandomizableContainerBlockEntity) StationLootContainers.restoreDraftBinding(level, data);
        tile.loadWithComponents(data, level.registryAccess());
        tile.setChanged();
        return true;
    }

    private static Map<BlockPos, BlockPos> foldedOwners(ServerLevel level, Map<BlockPos, Cell> cells) {
        var owners = new LinkedHashMap<BlockPos, BlockPos>();
        for (var cell : cells.values()) {
            var core = MultiblockSurface.foldedCore(cell.state());
            if (core == null) continue;
            var owner = cell.position();
            core.visitPlacedCells(level, owner, cell.state().getValue(BlockMultiblockCore.FACING), (part, mask) -> {
                var placed = cells.get(part);
                if (placed == null || !core.isCellOf(placed.state())) return;
                var previous = owners.putIfAbsent(part.immutable(), owner);
                if (previous != null && !previous.equals(owner)) {
                    throw new IllegalStateException("Overlapping HBM multiblocks at " + part.toShortString());
                }
            });
        }
        return owners;
    }

    private static void restoreNetworks(ServerLevel level, BlockPos origin, Map<BlockPos, Cell> cells, Set<BlockPos> cableNodes) {
        var chunks = new LinkedHashSet<LevelChunk>();
        for (var cell : cells.values()) {
            var pos = cell.position();
            var tile = level.getBlockEntity(pos);
            if (tile instanceof TileEntityPylonBase pylon && cell.data() != null) {
                for (long relative : cell.data().getLongArray(PYLON_LINKS)) {
                    var endpoint = origin.offset(BlockPos.of(relative));
                    if (cells.containsKey(endpoint) && level.getBlockEntity(endpoint) instanceof TileEntityPylonBase) {
                        pylon.addConnection(endpoint);
                    }
                }
            }
            var block = cell.state().getBlock();
            if (block instanceof BlockCable || block instanceof BlockCablePaintable || block instanceof WireCoated) {
                cableNodes.add(pos);
                PowerGraph.get(level).addNode(pos.asLong(), PowerGraphProvider.INSTANCE.createData(cell.state()), 63);
            }
            if (tile instanceof GraphResident || MultiblockSurface.isFoldedCell(cell.state())) {
                level.invalidateCapabilities(pos);
                LevelNodeGraph.invalidateEndpointsAround(level, pos);
                chunks.add(level.getChunkAt(pos));
            }
        }
        for (var chunk : chunks) LevelNodeGraph.onChunkFull(level, chunk);
    }

    private static String rollback(ServerLevel level, List<BlockSnapshot> snapshots, Map<BlockPos, Long> originalOwners,
                                   Set<BlockPos> cableNodes, String error) {
        // Remove copied ownership and drop no inventory if a veto leaves staged storage in the world.
        BlockMultiblockCore.withoutTeardown(() -> {
            for (var snapshot : snapshots.reversed()) {
                level.removeBlockEntity(snapshot.getPos());
                snapshot.restore(Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
        });
        originalOwners.forEach((cell, owner) -> {
            if (owner == Long.MIN_VALUE) MultiblockCoreIndex.remove(level, cell);
            else MultiblockCoreIndex.put(level, cell, BlockPos.of(owner));
        });
        for (var pos : cableNodes) PowerGraph.get(level).removeNode(pos.asLong());
        return error;
    }
}
