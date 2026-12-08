package space.sableorbit.mixin;

import dev.ryanhcode.sable.sublevel.storage.holding.SubLevelHoldingChunk;
import dev.ryanhcode.sable.sublevel.storage.holding.SubLevelHoldingChunkMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = SubLevelHoldingChunkMap.class, remap = false)
public interface AssemblyHoldingAccess {
    @Accessor("loadedHoldingChunks")
    Long2ObjectMap<SubLevelHoldingChunk> sableorbits$holdingChunks();

    @Invoker("getOrLoadHoldingChunk")
    SubLevelHoldingChunk sableorbits$readHoldingChunk(ChunkPos chunk, boolean create);
}
