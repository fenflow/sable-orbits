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
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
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
    private static final int STAGING_FLAGS = Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_INVISIBLE | Block.UPDATE_SUPPRESS_DROPS
        | Block.UPDATE_MOVE_BY_PISTON;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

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
            if (state.getBlock() instanceof StationTrigger) state = StationTrigger.editingState(state).setValue(BlockStateProperties.POWERED, false);
            if (cells.putIfAbsent(pos, new Cell(pos, state, block.nbt())) != null) return "The template contains duplicate blocks.";
        }
        if (cells.isEmpty()) return "The structure has no blocks.";

        var hull = Sable.HELPER.getContaining(level, origin);
        var author = Protection.Source.of(player);
        var replacements = new LinkedHashMap<>(cells);
        for (var pos : BlockPos.betweenClosed(origin, end)) {
            if (Sable.HELPER.getContaining(level, pos) != hull) return "The editing area must stay on one hull or in the terrain.";
            if (!cells.containsKey(pos)) {
                if (level.isEmptyBlock(pos) && level.getFluidState(pos).isEmpty()) continue;
                var location = pos.immutable();
                replacements.put(location, new Cell(location, AIR, null));
            }
            var world = hull == null ? pos : BlockPos.containing(hull.logicalPose().transformPosition(pos.getCenter()));
            if (!level.getWorldBorder().isWithinBounds(world) || !level.mayInteract(player, world)
                    || !Protection.mayAlter(level, world, author, Protection.Cause.PLACEMENT)) {
                return "Placement is blocked at " + pos.toShortString() + ".";
            }
        }

        var snapshots = new ArrayList<BlockSnapshot>(replacements.size());
        var stagedOwners = new LinkedHashMap<BlockPos, Long>();
        try {
            BlockMultiblockCore.withoutTeardown(() -> {
                for (var cell : replacements.values()) {
                    var pos = cell.position();
                    var original = BlockSnapshot.create(level.dimension(), level, pos, STAGING_FLAGS);
                    snapshots.add(original);
                    if (MultiblockSurface.isFoldedCell(original.getState()) || MultiblockSurface.isFoldedCell(cell.state())) {
                        stagedOwners.put(pos, MultiblockCoreIndex.lookup(level, pos));
                        MultiblockCoreIndex.remove(level, pos);
                    }
                    clearCell(level, pos);
                }
                for (var cell : cells.values()) setStaged(level, cell.position(), cell.state());
            });
            // Load the complete geometry before applying machine data or sending any neighbor updates.
            for (var cell : cells.values()) {
                if (!loadTile(level, cell, true)) {
                    return rollback(level, snapshots, stagedOwners,
                        "Could not load the block data at " + cell.position().toShortString() + ".");
                }
            }
            var owners = foldedOwners(level, cells);
            for (var cell : cells.values()) {
                if (MultiblockSurface.isFoldedCell(cell.state()) && !owners.containsKey(cell.position())) {
                    return rollback(level, snapshots, stagedOwners,
                        "The HBM multiblock part at " + cell.position().toShortString() + " has no machine in this template.");
                }
            }
            boolean denied = snapshots.size() == 1 ? EventHooks.onBlockPlace(player, snapshots.getFirst(), Direction.UP)
                : EventHooks.onMultiBlockPlace(player, snapshots, Direction.UP);
            if (denied || replacements.values().stream().anyMatch(cell -> level.getBlockState(cell.position()) != cell.state())) {
                return rollback(level, snapshots, stagedOwners, "The world rejected placement of this draft.");
            }

            // The ownership index lives outside the structure NBT. Install it before notifying neighbors.
            owners.forEach((cell, owner) -> MultiblockCoreIndex.put(level, cell, owner));
            restoreNetworks(level, origin, cells);
            for (var snapshot : snapshots) {
                var pos = snapshot.getPos();
                level.markAndNotifyBlock(pos, level.getChunkAt(pos), snapshot.getState(), level.getBlockState(pos),
                    Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE, Block.UPDATE_LIMIT);
            }
        } catch (RuntimeException failure) {
            LogUtils.getLogger().warn("Could not place a workshop draft at {}", origin, failure);
            return rollback(level, snapshots, stagedOwners, "The draft could not be placed. Check the server log.");
        }
        return null;
    }

    static void placeOnFreshPlot(ServerLevel level, BlockPos origin, List<StructureTemplate.StructureBlockInfo> blocks,
                                 boolean draft) {
        var cells = new LinkedHashMap<BlockPos, Cell>();
        for (var block : blocks) {
            var state = block.state();
            if (draft && state.getBlock() instanceof StationTrigger)
                state = StationTrigger.editingState(state).setValue(BlockStateProperties.POWERED, false);
            var pos = origin.offset(block.pos());
            if (cells.putIfAbsent(pos, new Cell(pos, state, block.nbt())) != null)
                throw new IllegalArgumentException("Duplicate structure cell at " + pos.toShortString() + ".");
        }
        BlockMultiblockCore.withoutTeardown(() -> {
            for (var cell : cells.values()) setStaged(level, cell.position(), cell.state());
        });
        for (var cell : cells.values()) {
            if (!loadTile(level, cell, draft))
                throw new IllegalArgumentException("Could not restore the block data at " + cell.position().toShortString() + ".");
        }
        var owners = foldedOwners(level, cells);
        for (var cell : cells.values()) {
            if (MultiblockSurface.isFoldedCell(cell.state()) && !owners.containsKey(cell.position()))
                throw new IllegalArgumentException("An HBM multiblock cell has no machine in this part.");
        }
        owners.forEach((cell, owner) -> MultiblockCoreIndex.put(level, cell, owner));
        // Both pylon graph nodes must exist before adding their saved remote link.
        for (var cell : cells.values()) {
            if (level.getBlockEntity(cell.position()) instanceof TileEntityPylonBase pylon) pylon.clearRemoved();
        }
        restoreNetworks(level, origin, cells);
        for (var cell : cells.values()) {
            level.markAndNotifyBlock(cell.position(), level.getChunkAt(cell.position()), AIR, cell.state(),
                Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE, Block.UPDATE_LIMIT);
        }
    }

    static void removeFreshPlotLinks(ServerSubLevel part) {
        var level = part.getLevel();
        for (var holder : part.getPlot().getLoadedChunks()) {
            for (var tile : holder.getChunk().getBlockEntities().values()) {
                if (!(tile instanceof TileEntityPylonBase pylon) || pylon.getConnected().isEmpty()) continue;
                var graph = PowerGraph.get(level);
                var source = pylon.getBlockPos().asLong();
                for (var peer : pylon.getConnected()) graph.removeRemoteLink(source, peer.asLong());
            }
        }
    }

    private static void clearCell(ServerLevel level, BlockPos pos) {
        var previous = level.getBlockState(pos);
        var tile = level.getBlockEntity(pos);
        // Detach storage before onRemove so overwriting a container cannot drop or duplicate its items.
        if (tile != null) level.removeBlockEntity(pos);
        if (isPowerCable(previous)) PowerGraph.get(level).removeNode(pos.asLong());
        setStaged(level, pos, AIR);
        if (tile instanceof GraphResident || MultiblockSurface.isFoldedCell(previous)) {
            LevelNodeGraph.invalidateEndpointsAround(level, pos);
        }
    }

    private static void setStaged(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos) != state && !level.setBlock(pos, state, STAGING_FLAGS)) {
            throw new IllegalStateException("Could not set " + state + " at " + pos.toShortString());
        }
    }

    private static boolean loadTile(ServerLevel level, Cell cell, boolean draft) {
        var source = cell.data();
        // Continuum folded cells implement the entity-block API but have no tile of their own.
        if (source == null) return true;
        var tile = level.getBlockEntity(cell.position());
        if (tile == null && MultiblockSurface.isFoldedCell(cell.state())) return true;
        if (tile == null) return false;
        var data = source.copy();
        if (tile instanceof StationTrigger.Tile) {
            if (draft) data.putBoolean("Draft", true);
            else data.remove("Draft");
            data.remove("Runtime");
        } else if (tile instanceof StationSalvage.Tile) {
            data.remove("spent");
        } else if (tile instanceof DockingPortTile) {
            data.remove("dockedPeer");
            data.remove("dockedRearPeer");
        } else if (tile instanceof TileEntityPylonBase) {
            // Old templates have only absolute links. Never attach a copy to that original location.
            data.putInt("conCount", 0);
        }
        if (draft && tile instanceof RandomizableContainerBlockEntity) StationLootContainers.restoreDraftBinding(level, data);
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

    private static boolean isPowerCable(BlockState state) {
        var block = state.getBlock();
        return block instanceof BlockCable || block instanceof BlockCablePaintable || block instanceof WireCoated;
    }

    private static void restoreNetworks(ServerLevel level, BlockPos origin, Map<BlockPos, Cell> cells) {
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
            if (isPowerCable(cell.state())) {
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

    private static String rollback(ServerLevel level, List<BlockSnapshot> snapshots, Map<BlockPos, Long> originalOwners, String error) {
        var restored = new LinkedHashMap<BlockPos, Cell>();
        BlockMultiblockCore.withoutTeardown(() -> {
            // Clear even matching block states so the snapshot can recreate its original block entity.
            for (var snapshot : snapshots.reversed()) clearCell(level, snapshot.getPos());
            for (var snapshot : snapshots.reversed()) {
                var pos = snapshot.getPos();
                var state = snapshot.getState();
                if (state != AIR) snapshot.restore(STAGING_FLAGS);
                if (!state.isAir()) restored.put(pos, new Cell(pos, state, null));
                level.sendBlockUpdated(pos, AIR, state, Block.UPDATE_CLIENTS);
            }
        });
        originalOwners.forEach((cell, owner) -> {
            if (owner == Long.MIN_VALUE) MultiblockCoreIndex.remove(level, cell);
            else MultiblockCoreIndex.put(level, cell, BlockPos.of(owner));
        });
        restoreNetworks(level, BlockPos.ZERO, restored);
        return error;
    }
}
