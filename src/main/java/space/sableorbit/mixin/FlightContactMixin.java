package space.sableorbit.mixin;

import dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.EntityMovementExtension;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.FlightOccupants;

@Mixin(value = Entity.class, priority = 900)
abstract class FlightContactMixin implements FlightOccupants.Member {
    @Unique private ServerSubLevel sableorbits$flightDeck;
    @Shadow(remap = false) private CompoundTag persistentData;

    @Override public UUID sableorbits$berth() {
        return persistentData != null && persistentData.hasUUID("sableorbits_berth")
            ? persistentData.getUUID("sableorbits_berth") : null;
    }

    @Inject(method = "onAddedToLevel", at = @At("RETURN"), remap = false)
    private void sableorbits$restoreFlightMembership(CallbackInfo ci) {
        var entity = (Entity)(Object)this;
        if (!(entity.level() instanceof ServerLevel level)) return;
        sableorbits$refreshFlightContact();
        var berth = sableorbits$berth();
        if (berth != null) FlightOccupants.berth(level, entity, berth);
    }

    @Override public void sableorbits$clearFlightContact() {
        if (sableorbits$flightDeck == null) return;
        FlightOccupants.contact((Entity)(Object)this, sableorbits$flightDeck, null);
        sableorbits$flightDeck = null;
    }

    // Sable writes contact in move and inherits a vehicle's contact in tick. Explicit assignments
    // also occur between ticks, including boarding and transfer rollback.
    @Inject(method = {"move", "tick"}, at = @At("RETURN"))
    private void sableorbits$recordContact(CallbackInfo ci) { sableorbits$refreshFlightContact(); }

    @Inject(method = "sable$setTrackingSubLevel", at = @At("TAIL"), remap = false)
    private void sableorbits$recordAssignment(CallbackInfo ci) { sableorbits$refreshFlightContact(); }

    @Override public void sableorbits$refreshFlightContact() {
        var deck = ((EntityMovementExtension)this).sable$getTrackingSubLevel();
        var current = deck instanceof ServerSubLevel serverDeck ? serverDeck : null;
        if (current == sableorbits$flightDeck) return;
        FlightOccupants.contact((Entity)(Object)this, sableorbits$flightDeck, current);
        sableorbits$flightDeck = current;
    }
}
