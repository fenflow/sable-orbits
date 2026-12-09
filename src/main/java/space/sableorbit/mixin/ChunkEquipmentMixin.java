package space.sableorbit.mixin;

import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.ChunkEquipment;

@Mixin(LevelChunk.class)
abstract class ChunkEquipmentMixin implements ChunkEquipment.Access {
    @Unique private ChunkEquipment sableorbits$cachedEquipment;

    @Override public ChunkEquipment sableorbits$equipment() {
        if (sableorbits$cachedEquipment == null)
            sableorbits$cachedEquipment = ChunkEquipment.scan((LevelChunk)(Object)this);
        return sableorbits$cachedEquipment;
    }

    @Inject(method = {"setBlockEntity", "removeBlockEntity", "clearAllBlockEntities"}, at = @At("RETURN"), require = 3)
    private void sableorbits$invalidateEquipment(CallbackInfo ci) {
        sableorbits$cachedEquipment = null;
    }
}
