package space.sableorbit.mixin;

import com.google.common.collect.Iterators;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.ntmspace.atmosphere.AtmosphereBlob;
import com.ntmspace.atmosphere.AtmosphereHandler;
import com.ntmspace.atmosphere.AtmosphereProvider;
import com.ntmspace.tileentity.TileEntityAirPump;
import com.ntmspace.trait.CBT_Atmosphere;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import space.sableorbit.DockAtmosphere;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;

@Mixin(value = AtmosphereHandler.class, remap = false)
abstract class AtmosphereHandlerMixin {
    @Shadow private static LinkedHashMap<AtmosphereProvider, AtmosphereBlob> blobs(Level level) { throw new AssertionError(); }

    @Inject(method = "registerAtmosphere", at = @At("RETURN"))
    private static void indexPump(AtmosphereProvider provider, CallbackInfo ci) {
        if (provider instanceof TileEntityAirPump pump && provider.atmosphereLevel() instanceof ServerLevel level) {
            DockAtmosphere.pumpRegistered(level, pump, blobs(level).get(pump));
        }
    }

    @Inject(method = "unregisterAtmosphere", at = @At("RETURN"))
    private static void unindexPump(AtmosphereProvider provider, CallbackInfo ci) {
        if (provider instanceof TileEntityAirPump pump && provider.atmosphereLevel() instanceof ServerLevel level) {
            DockAtmosphere.pumpRemoved(level, pump);
        }
    }

    @Inject(method = "blobsOf", at = @At("RETURN"), cancellable = true)
    private static void listDockRooms(Level level, CallbackInfoReturnable<Collection<AtmosphereBlob>> result) {
        result.setReturnValue(DockAtmosphere.includeRooms(level, result.getReturnValue()));
    }

    @Inject(method = "hasTopologyInChunk", at = @At("HEAD"), cancellable = true)
    private static void observeDockRooms(ServerLevel level, int x, int z, CallbackInfoReturnable<Boolean> result) {
        if (DockAtmosphere.observes(level, x, z)) result.setReturnValue(true);
    }

    @Inject(method = "topologyChanged", at = @At("HEAD"))
    private static void invalidateDockRooms(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        DockAtmosphere.topologyChanged(level, pos);
    }

    @Inject(method = {"notifyPlaced", "notifyRemoved"}, at = @At("HEAD"))
    private static void invalidateExplicitChanges(Level level, BlockPos pos, CallbackInfo ci) {
        if (level instanceof ServerLevel server) DockAtmosphere.topologyChanged(server, pos);
    }

    @WrapOperation(method = "combine", at = @At(value = "INVOKE", target = "Ljava/util/Collection;iterator()Ljava/util/Iterator;"))
    private static Iterator<AtmosphereBlob> includeDockPressure(Collection<AtmosphereBlob> blobs,
            Operation<Iterator<AtmosphereBlob>> original, CBT_Atmosphere atmosphere, Level level, BlockPos pos, AtmosphereBlob ignored) {
        var nativeRooms = original.call(blobs);
        var nearby = DockAtmosphere.at(level, pos);
        return nearby.isEmpty() ? nativeRooms : Iterators.concat(nativeRooms, nearby.iterator());
    }

    @Inject(method = "getBlobs", at = @At("RETURN"))
    private static void includeDockBreathing(Level level, BlockPos pos, CallbackInfoReturnable<List<AtmosphereBlob>> result) {
        var nearby = DockAtmosphere.at(level, pos);
        if (!nearby.isEmpty()) result.getReturnValue().addAll(nearby);
    }

    @Inject(method = "hasAtmosphere", at = @At("HEAD"), cancellable = true)
    private static void includeDockPresence(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> result) {
        if (!DockAtmosphere.at(level, pos).isEmpty()) result.setReturnValue(true);
    }

    @WrapOperation(method = {"trackPlant", "treeGrown"}, at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
    private static Iterator<AtmosphereBlob> includeDockPlants(List<AtmosphereBlob> blobs,
            Operation<Iterator<AtmosphereBlob>> original, Level level, BlockPos pos) {
        var nativeRooms = original.call(blobs);
        var nearby = DockAtmosphere.at(level, pos);
        return nearby.isEmpty() ? nativeRooms : Iterators.concat(nativeRooms, nearby.iterator());
    }
}
