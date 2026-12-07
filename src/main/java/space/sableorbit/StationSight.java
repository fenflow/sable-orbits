package space.sableorbit;

import com.hbm.blocks.ModGlassBlocks;
import com.hbm.blocks.generic.BlockNTMGlass;
import com.hbm.blocks.machine.BlockCMGlass;
import com.ntmspace.orbit.Orbit;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.ClipContextExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.neoforged.neoforge.common.Tags;

public final class StationSight extends EntityCollisionContext {
    private StationSight(ServerPlayer player) {
        super(player);
    }

    static boolean clear(ServerLevel level, BlockPos trigger, ServerPlayer player, Vec3 center) {
        var ray = new ClipContext(player.getEyePosition(), center, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE,
            new StationSight(player));
        // Vanilla level clipping can synchronously load the chunks between a distant player and the trigger.
        var terrainHit = new LoadedTerrain(level).clip(ray);
        if (terrainHit.getType() == HitResult.Type.BLOCK && !terrainHit.getBlockPos().equals(trigger)) return false;

        // Let Sable project the ray onto its plots. Its plot reads already return empty chunks for missing sections.
        ((ClipContextExtension)ray).sable$setIgnoreMainLevel(true);
        var plotHit = level.clip(ray);
        return plotHit.getType() == HitResult.Type.MISS || plotHit.getBlockPos().equals(trigger);
    }

    public boolean seesThrough(BlockState state, BlockGetter level, BlockPos pos) {
        var disguise = TriggerDisguise.at(state, level, pos);
        var visibleState = disguise == null ? state : disguise;
        return visibleState.is(Tags.Blocks.GLASS_BLOCKS) || visibleState.is(Tags.Blocks.GLASS_PANES)
            || visibleState.getBlock() instanceof BlockNTMGlass || visibleState.getBlock() instanceof BlockCMGlass
            || visibleState.is(ModGlassBlocks.glass_boron.get()) || visibleState.is(ModGlassBlocks.glass_lead.get());
    }

    private static final class LoadedTerrain implements BlockGetter {
        private final ServerLevel level;
        private final BlockState unloaded;
        private int chunkX = Integer.MIN_VALUE;
        private int chunkZ = Integer.MIN_VALUE;
        private LevelChunk chunk;

        LoadedTerrain(ServerLevel level) {
            this.level = level;
            // Treat unobserved planetary terrain as occluded. The default terrain in orbit is void.
            unloaded = OrbitSpaces.voidSpace(level) || level.dimension() == Orbit.ORBIT
                ? Blocks.VOID_AIR.defaultBlockState() : Blocks.STONE.defaultBlockState();
        }

        private LevelChunk chunkAt(BlockPos pos) {
            int x = pos.getX() >> 4;
            int z = pos.getZ() >> 4;
            if (x != chunkX || z != chunkZ) {
                chunkX = x;
                chunkZ = z;
                chunk = level.getChunkSource().getChunkNow(x, z);
            }
            return chunk;
        }

        @Override public BlockState getBlockState(BlockPos pos) {
            if (isOutsideBuildHeight(pos)) return Blocks.VOID_AIR.defaultBlockState();
            var loaded = chunkAt(pos);
            return loaded == null ? unloaded : loaded.getBlockState(pos);
        }

        @Override public BlockEntity getBlockEntity(BlockPos pos) {
            var loaded = chunkAt(pos);
            return loaded == null ? null : loaded.getBlockEntity(pos);
        }

        @Override public FluidState getFluidState(BlockPos pos) { return Fluids.EMPTY.defaultFluidState(); }
        @Override public int getHeight() { return level.getHeight(); }
        @Override public int getMinBuildHeight() { return level.getMinBuildHeight(); }
    }
}
