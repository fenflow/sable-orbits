package space.sableorbit.mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.ntmspace.world.SolarSystem.Body;
import space.sableorbit.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.ntmspace.orbit.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
@Mixin(value=OrbitalStation.class, remap=false)
abstract class StationMixin implements OrbitSunlight.EclipseClock {
    @Shadow private double eclipseAmount;
    @Unique private long sableorbits$lastEclipseTick = Long.MIN_VALUE;

    @Override public double sableorbits$eclipseAt(long gameTime) {
        if (gameTime != sableorbits$lastEclipseTick) {
            // Native update clears this cache only when the station ticks its travel state.
            eclipseAmount = -1;
            sableorbits$lastEclipseTick = gameTime;
        }
        return ((OrbitalStation)(Object)this).getEclipseAmount(gameTime);
    }

    @Inject(method="getStationFromPosition", at=@At("HEAD"), cancellable=true)
    private static void locate(MinecraftServer server, int x, int z, CallbackInfoReturnable<OrbitalStation> cir) {
        var station = Hooks.lookup(server,x,z);
        if (station != null) cir.setReturnValue(station);
    }
    @Inject(method="recallPod",at=@At("HEAD"),cancellable=true)
    private void confirmRecall(com.ntmspace.world.SolarSystem.Body body,int x,int z,CallbackInfoReturnable<Boolean> result) {
        var self=(OrbitalStation)(Object)this;
        var server=net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if(server==null || Docking.addressed(server,self.dX*1024,self.dZ*1024)==null) return;
        for(var dock:((EquipmentAccess)(Object)this).sableorbits$ports().values()) {
            var pod=dock.getDocked();
            if(pod==null || !pod.isReusable() || !pod.canRecall() || pod.hasRider()) continue;
            pod.recall(Orbit.levelOf(body),x,z);
            if(pod.entity() instanceof com.ntmspace.entity.rocket.EntityRideableRocket rocket && rocket.isUndocking()) {
                result.setReturnValue(true);return;
            }
        }
        result.setReturnValue(false);
    }
    @Shadow private float getTotalThrust() { throw new AssertionError(); }

    @Inject(method="getTransferTime", at=@At("HEAD"), cancellable=true)
    private void mobileTransferTime(Level level, CallbackInfoReturnable<Integer> result) {
        if (!(level instanceof ServerLevel server) || !OrbitSpaces.isolated(level)) return;
        var station = (OrbitalStation)(Object)this;
        int duration = Hooks.mobileCruiseTime(server,station,getTotalThrust(),false);
        if (duration > 0) result.setReturnValue(duration);
    }

    @Inject(method="travelTo", at=@At("TAIL"))
    private void recordBurn(Level level, Body body, CallbackInfo ci,
                            @Share("departure") LocalRef<DockedTravel.Plan> departure) {
        var station = (OrbitalStation)(Object)this;
        if (level instanceof ServerLevel server && OrbitSpaces.isolated(server)
                && station.state == OrbitalStation.StationState.LEAVING && station.stateTimer == 0 && station.target == body) {
            Hooks.mobileCruiseTime(server,station,getTotalThrust(),true);
            var plan = departure.get();
            if (plan != null) DockedTravel.departed(plan);
        }
    }
    @Inject(method="travelTo", at=@At("HEAD"), cancellable=true)
    private void lock(Level level, Body body, CallbackInfo ci,
                      @Share("departure") LocalRef<DockedTravel.Plan> departure) {
        if (!(level instanceof ServerLevel server)) return;
        var station = (OrbitalStation)(Object)this;
        if (EmergencyLandingQueue.reservesAddress(server.getServer(), station.dX, station.dZ)) {
            ci.cancel();
            return;
        }
        if (!OrbitSpaces.isolated(server)) {
            if (Docking.addressed(server.getServer(), station.dX * 1024, station.dZ * 1024) != null) ci.cancel();
            return;
        }
        var root = Hooks.travelRoot(server, station);
        var plan = root == null || body == null || body == station.orbiting ? null : DockedTravel.plan(root);
        if (plan == null) ci.cancel();
        else departure.set(plan);
    }
    @WrapOperation(method = "travelTo", at = @At(value = "INVOKE", target =
        "Lcom/ntmspace/orbit/OrbitalStation;canTravel(Lcom/ntmspace/world/SolarSystem$Body;Lcom/ntmspace/world/SolarSystem$Body;)Z"))
    private boolean validateAlignment(OrbitalStation station, Body from, Body to, Operation<Boolean> canTravel,
                                      @Local(argsOnly = true) Level level) {
        if (!(level instanceof ServerLevel server)) return canTravel.call(station, from, to);
        var excludedBurns = Hooks.refreshTravelEquipment(server, station);
        boolean allowed = canTravel.call(station, from, to);
        if (allowed && !MissileFuel.payForDeparture(server, station)) return false;
        // The compatibility mod yields the burn flags during travel, including ones left on by redstone.
        if (allowed) excludedBurns.forEach(Propulsion::endBurn);
        return allowed;
    }
    @Inject(method="addStation", at=@At("HEAD"), cancellable=true)
    private static void preserveQueuedStation(MinecraftServer server, int x, int z, Body body, CallbackInfo ci) {
        if (EmergencyLandingQueue.reservesAddress(server, x, z)) ci.cancel();
    }
    @Inject(method="addStation", at=@At("RETURN"))
    private static void deploy(MinecraftServer server,int x,int z,com.ntmspace.world.SolarSystem.Body body,CallbackInfo ci) {
        var orbit = server.getLevel(Orbit.ORBIT);
        if (orbit != null) OrbitalStation.spawn(orbit,x*1024+512,z*1024+512);
    }
    @Inject(method="spawn", at=@At("HEAD"), cancellable=true)
    private static void existing(ServerLevel level,int x,int z,CallbackInfo ci) {
        if (EmergencyLandingQueue.reservesAddress(level.getServer(), OrbitalStation.gridOf(x), OrbitalStation.gridOf(z))
                || Docking.addressed(level.getServer(),x,z) != null || Hooks.waitForLegacySpawn(level,x,z)) ci.cancel();
    }
    @Inject(method="spawn", at=@At("RETURN"))
    private static void assemble(ServerLevel level, int x, int z, CallbackInfo ci) { Hooks.regular(level,x,z); }
}
