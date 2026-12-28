package space.sableorbit.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.tracking_points.SubLevelTrackingPointSavedData;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import space.sableorbit.StationLogin;

@Mixin(Entity.class)
abstract class StationLoginMixin {
    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void saveStationEvaAnchor(CompoundTag tag, CallbackInfoReturnable<CompoundTag> result) {
        if ((Object) this instanceof ServerPlayer player) StationLogin.saveEvaAnchor(player, tag);
    }

    @WrapMethod(method = "load")
    private void loadStationLoginPoint(CompoundTag tag, Operation<Void> load) {
        boolean deckContact = tag.hasUUID("LoginPoint");
        if (!((Object) this instanceof ServerPlayer player) || (!deckContact && !StationLogin.hasEvaAnchor(tag))
                || tag.contains("RootVehicle", Tag.TAG_COMPOUND)) {
            load.call(tag);
            return;
        }
        var dimension = ResourceLocation.tryParse(tag.getString("Dimension"));
        if (dimension == null || !dimension.getNamespace().equals("sableorbits")) {
            load.call(tag);
            return;
        }
        var previousLevel = player.serverLevel();
        var stationLevel = previousLevel.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, dimension));
        if (stationLevel == null) {
            load.call(tag);
            return;
        }
        if (!deckContact) {
            load.call(tag);
            StationLogin.restoreEvaAnchor(player, stationLevel, tag);
            return;
        }

        var points = SubLevelTrackingPointSavedData.getOrLoad(stationLevel);
        var loginPoint = tag.getUUID("LoginPoint");
        var point = points.getTrackingPoint(loginPoint);
        if (point != null && point.inSubLevel()) {
            // A different hull may have reused the saved plot's storage chunks.
            var plot = Sable.HELPER.getContaining(stationLevel, point.point());
            if (plot != null && !plot.getUniqueId().equals(point.subLevelID())) {
                points.removeTrackingPoint(loginPoint);
                point = null;
            }
        }

        // PlayerList chooses the saved level after loading NBT. Sable resolves its
        // login point during the load and needs that level for its native handoff.
        player.setServerLevel(stationLevel);
        try {
            load.call(tag);
            StationLogin.awaitDeck(player, stationLevel, point);
        } finally {
            player.setServerLevel(previousLevel);
        }
    }
}
