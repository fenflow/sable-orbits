package space.sableorbit.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.ntmspace.atmosphere.AtmosphereBlob;
import com.ntmspace.atmosphere.AtmosphereProvider;
import com.ntmspace.tileentity.TileEntityAirPump;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import space.sableorbit.DockAir;
import space.sableorbit.GravityFrame;
import space.sableorbit.VentSeals;

@Mixin(value = AtmosphereBlob.class, remap = false)
abstract class VentRoomBoundsMixin implements GravityFrame.RoomBounds {
    @Shadow @Final protected AtmosphereProvider handler;
    @Shadow private void addSingleBlock(BlockPos cell) { throw new AssertionError(); }
    @Unique private BoundingBox3i sableorbits$bounds;

    // Preserve NTM's explicit seals, folded HBM doors and unsealable tag. Replace
    // only the fallback that tested a block's default collision in an empty world.
    @Inject(method = "isBlockSealed", at = @At(value = "FIELD",
        target = "Lcom/ntmspace/atmosphere/AtmosphereBlob;FULL_BOUNDS:Ljava/util/Map;"), cancellable = true)
    private static void testSheet(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> result,
                                  @Local BlockState state) {
        result.setReturnValue(VentSeals.closed(level, pos, state));
    }

    // Thin ceilings and open mating planes can be above the motion-blocking
    // heightmap. Sky exposure is only proven above *all* blocks in the column.
    @Inject(method = "openToSky", at = @At("RETURN"), cancellable = true)
    private static void checkRoof(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() && !level.isOutsideBuildHeight(pos)
            && pos.getY() < level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ())) {
            result.setReturnValue(false);
        }
    }

    // Aperture air is bounded by the mating plane. Never start a native flood
    // through the exterior of either plot when a block changes outside the ship.
    @Inject(method = "addBlock", at = @At("HEAD"), cancellable = true)
    private void fillPassage(BlockPos cell, CallbackInfo ci) {
        if (handler instanceof DockAir.SharedVent vent && !vent.passage().isEmpty()) {
            if (cell.equals(vent.getRootPosition())) {
                for (var pos : vent.passage()) addSingleBlock(pos);
                vent.onBlobCreated((AtmosphereBlob)(Object)this);
            }
            ci.cancel();
        }
    }

    @Inject(method = "removeBlock", at = @At("HEAD"), cancellable = true)
    private void retainPassage(BlockPos cell, CallbackInfo ci) {
        if (handler instanceof DockAir.SharedVent vent && !vent.passage().isEmpty()) ci.cancel();
    }

    // Index native room growth. Removed cells may leave a larger box until the next
    // rebuild, so the live graph still owns membership and pressure checks.
    @Inject(method = "addSingleBlock", at = @At("HEAD"))
    private void growRoomBounds(BlockPos cell, CallbackInfo ci) {
        if (!(handler instanceof TileEntityAirPump || handler instanceof DockAir.SharedVent)) return;
        if (sableorbits$bounds == null) sableorbits$bounds = new BoundingBox3i(cell, cell);
        else sableorbits$bounds.expandTo(cell.getX(), cell.getY(), cell.getZ());
    }

    @Inject(method = "removeBlock", at = @At("RETURN"))
    private void shrinkRoom(BlockPos cell, CallbackInfo ci) {
        if (handler instanceof DockAir.SharedVent vent) vent.refreshVolume();
    }

    @Inject(method = "clearBlob", at = @At("RETURN"))
    private void clearRoomBounds(CallbackInfo ci) {
        sableorbits$bounds = null;
        if (handler instanceof DockAir.SharedVent vent) vent.refreshVolume();
    }

    @Override public boolean sableorbits$intersectsRoomBounds(BlockPos min, BlockPos max) {
        var bounds = sableorbits$bounds;
        return bounds == null || bounds.intersects(min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
    }
}
