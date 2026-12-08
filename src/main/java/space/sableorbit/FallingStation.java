package space.sableorbit;

import com.hbm.blocks.multiblock.BlockMultiblockCore;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.entity.projectile.EntityMeteor;
import dev.golem.core.data.DataIn;
import dev.golem.core.data.DataOut;
import dev.golem.core.world.Protection;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import space.sableorbit.mixin.TemplatePaletteAccess;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public final class FallingStation extends EntityMeteor implements IEntityWithComplexSpawn {
    private static final int MAX_RENDER_CELLS = 4096;
    private static final List<Block> SKIP = List.of(Blocks.AIR, Blocks.CAVE_AIR, Blocks.VOID_AIR, Blocks.STRUCTURE_VOID, Blocks.STRUCTURE_BLOCK);
    record Cell(BlockPos offset, BlockState state) {}

    List<Cell> appearance = List.of();
    private ResourceLocation templateId;
    private StructureTemplate template;
    private boolean impacted;

    FallingStation(EntityType<FallingStation> type, Level level) {
        super(type, level);
    }

    void setTemplate(ResourceLocation id) {
        templateId = id;
        if (!(level() instanceof ServerLevel world) || id == null) return;
        template = world.getStructureManager().get(id).orElse(null);
        if (template == null) return;
        var palettes = ((TemplatePaletteAccess)template).sableorbits$palettes();
        if (palettes.isEmpty()) return;
        var blocks = settings().getRandomPalette(palettes, BlockPos.ZERO).blocks().stream()
            .filter(cell -> !SKIP.contains(cell.state().getBlock())).toList();
        var center = new BlockPos(template.getSize().getX() / 2, 0, template.getSize().getZ() / 2);
        var visible = new ArrayList<Cell>(Math.min(blocks.size(), MAX_RENDER_CELLS));
        // Very large custom wrecks retain full resolution on impact. Bound their spawn packet and draw cost.
        int count = Math.min(MAX_RENDER_CELLS, blocks.size());
        for (int index = 0; index < count; index++) {
            var cell = blocks.get((int)((long)index * blocks.size() / count));
            visible.add(new Cell(cell.pos().subtract(center), cell.state()));
        }
        appearance = List.copyOf(visible);
    }

    private StructurePlaceSettings settings() {
        // Recreate the RNG for the same palette both in flight and at impact, including after reload.
        return settings(getUUID().getLeastSignificantBits());
    }

    private static StructurePlaceSettings settings(long seed) {
        return new StructurePlaceSettings().setRandom(RandomSource.create(seed))
            .addProcessor(new BlockIgnoreProcessor(SKIP));
    }

    public void markImpact() {
        impacted = true;
    }

    @Override public void tick() {
        super.tick();
        // Let NTM finish the crater and impact effects before placing the wreck.
        if (impacted && level() instanceof ServerLevel world) {
            impacted = false;
            placeWreck(world);
        }
    }

    private void placeWreck(ServerLevel world) {
        if (template == null || appearance.isEmpty()) return;
        placeWreck(world, template, blockPosition(), safe, getUUID().getLeastSignificantBits(), random);
    }

    static boolean placePreview(ServerLevel world, StructureTemplate template, BlockPos impact) {
        return placeWreck(world, template, impact, true, world.random.nextLong(), world.random);
    }

    private static boolean placeWreck(ServerLevel world, StructureTemplate template, BlockPos impact,
                                      boolean safe, long seed, RandomSource random) {
        var size = template.getSize();
        if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0) return false;
        var corner = impact.offset(-size.getX() / 2, 0, -size.getZ() / 2);
        var far = corner.offset(size.getX() - 1, 0, size.getZ() - 1);
        if (!world.hasChunksAt(corner, far) || !world.getWorldBorder().isWithinBounds(corner)
            || !world.getWorldBorder().isWithinBounds(far)) return false;
        int floor = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, impact.getX(), impact.getZ());
        if (floor <= world.getMinBuildHeight()) return false;
        if (safe) {
            for (int x = corner.getX(); x <= far.getX(); x++) {
                for (int z = corner.getZ(); z <= far.getZ(); z++) {
                    floor = Math.max(floor, world.getHeight(Heightmap.Types.WORLD_SURFACE, x, z));
                }
            }
        }
        var origin = new BlockPos(corner.getX(), floor, corner.getZ());
        if (world.isOutsideBuildHeight(origin.above(size.getY() - 1))) return false;
        var palettes = ((TemplatePaletteAccess)template).sableorbits$palettes();
        if (palettes.isEmpty()) return false;
        var blocks = settings(seed).getRandomPalette(palettes, origin).blocks();
        var foldedCells = new HashSet<BlockPos>();
        var corePositions = new ArrayList<BlockPos>();
        for (var cell : blocks) {
            if (SKIP.contains(cell.state().getBlock())) continue;
            var pos = origin.offset(cell.pos());
            if (!Protection.mayAlter(world, pos, Protection.Source.NONE, Protection.Cause.EXPLOSION)
                || (safe && !world.isEmptyBlock(pos)) || world.getBlockState(pos).getDestroySpeed(world, pos) < 0) return false;
            if (MultiblockSurface.isFoldedCell(cell.state())) foldedCells.add(pos);
            else if (MultiblockSurface.foldedCore(cell.state()) != null) corePositions.add(pos);
        }
        if (!template.placeInWorld(world, origin, origin, settings(seed), random, Block.UPDATE_ALL)) return false;
        for (var pos : corePositions) {
            var state = world.getBlockState(pos);
            var core = MultiblockSurface.foldedCore(state);
            if (core != null) StationMachines.updateMultiblock(world, pos, core, state.getValue(BlockMultiblockCore.FACING),
                foldedCells::contains, true);
        }
        return true;
    }

    @Override public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(appearance.size());
        for (var cell : appearance) {
            buffer.writeBlockPos(cell.offset());
            buffer.writeVarInt(Block.getId(cell.state()));
        }
    }

    @Override public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count < 0 || count > MAX_RENDER_CELLS) throw new IllegalArgumentException("Invalid falling station geometry");
        var cells = new ArrayList<Cell>(count);
        for (int i = 0; i < count; i++) cells.add(new Cell(buffer.readBlockPos(), Block.stateById(buffer.readVarInt())));
        appearance = cells;
    }

    @Override protected void saveData(DataOut tag) {
        super.saveData(tag);
        if (templateId != null) tag.putString("stationTemplate", templateId.toString());
    }

    @Override protected void loadData(DataIn tag) {
        super.loadData(tag);
        setTemplate(ResourceLocation.tryParse(tag.getStringOr("stationTemplate", "")));
    }
}
