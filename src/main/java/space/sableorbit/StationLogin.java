package space.sableorbit;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.tracking_points.SubLevelTrackingPointSavedData;
import dev.ryanhcode.sable.sublevel.tracking_points.TrackingPoint;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class StationLogin {
    private static final String EVA_RETURN = "sableorbits_eva_return";
    private static final int HULL_LOAD_TICKS = 200;
    private static final Map<ServerPlayer, Pending> pending = new WeakHashMap<>();

    private record Anchor(UUID hull, UUID root, Vec3 feet) {}
    private record Pending(ServerLevel level, Anchor anchor, int expires, TrackingPoint deckPoint) {}

    private StationLogin() {}

    public static boolean hasEvaAnchor(CompoundTag tag) {
        return tag.contains(EVA_RETURN, Tag.TAG_COMPOUND);
    }

    public static void saveEvaAnchor(ServerPlayer player, CompoundTag tag) {
        tag.remove(EVA_RETURN);
        var level = player.serverLevel();
        if (!OrbitSpaces.isolated(level) || tag.hasUUID("LoginPoint") || !player.isAlive()
                || player.isPassenger() || player.isSpectator() || player.isSleeping()) return;

        var arrival = pending.get(player);
        if (arrival != null && arrival.level == level && player.tickCount < arrival.expires) {
            if (arrival.deckPoint != null) {
                SubLevelTrackingPointSavedData.getOrLoad(level).setTrackingPoint(player.getUUID(), arrival.deckPoint);
                tag.putUUID("LoginPoint", player.getUUID());
            } else writeAnchor(tag, arrival.anchor);
            return;
        }
        var closest = Stations.closestPlot(player, Stations.loaded(level).stream().filter(StationLogin::active).toList());
        var hull = closest.plot();
        if (hull == null || closest.distanceSquared() > Stations.REENTRY_DISTANCE_SQUARED) return;
        var feet = hull.logicalPose().transformPositionInverse(player.position());
        if (Double.isFinite(feet.lengthSqr())) writeAnchor(tag, new Anchor(hull.getUniqueId(), Stations.info(hull).getUUID("root"), feet));
    }

    private static void writeAnchor(CompoundTag tag, Anchor anchor) {
        var saved = new CompoundTag();
        saved.putUUID("hull", anchor.hull);
        saved.putUUID("root", anchor.root);
        saved.put("feet", Vec3.CODEC.encodeStart(NbtOps.INSTANCE, anchor.feet).getOrThrow());
        tag.put(EVA_RETURN, saved);
    }

    public static void restoreEvaAnchor(ServerPlayer player, ServerLevel level, CompoundTag tag) {
        var saved = tag.getCompound(EVA_RETURN);
        if (!saved.hasUUID("hull") || !saved.hasUUID("root") || !saved.contains("feet", Tag.TAG_LIST)) return;
        var feet = Vec3.CODEC.parse(NbtOps.INSTANCE, saved.get("feet")).result().orElse(null);
        if (feet == null || !Double.isFinite(feet.lengthSqr())) return;
        var anchor = new Anchor(saved.getUUID("hull"), saved.getUUID("root"), feet);
        if (waitingForHull(level, anchor)) {
            pending.put(player, new Pending(level, anchor, player.tickCount + HULL_LOAD_TICKS, null));
            return;
        }
        var hull = matchingHull(level, anchor);
        if (hull == null) return;
        var target = hull.logicalPose().transformPosition(anchor.feet);
        if (Double.isFinite(target.lengthSqr())) {
            player.setPos(target);
            player.setOnGround(false);
            player.fallDistance = 0;
        }
    }

    public static void awaitDeck(ServerPlayer player, ServerLevel level, TrackingPoint point) {
        if (point == null || !point.inSubLevel() || point.subLevelID() == null || !point.point().isFinite()) return;
        var feet = new Vec3(point.point().x(), point.point().y(), point.point().z());
        var anchor = new Anchor(point.subLevelID(), null, feet);
        if (waitingForHull(level, anchor)) pending.put(player, new Pending(level, anchor, player.tickCount + HULL_LOAD_TICKS, point));
    }

    static boolean deferReentry(ServerPlayer player) {
        var arrival = pending.get(player);
        if (arrival == null) return false;
        if (arrival.level != player.serverLevel() || player.tickCount >= arrival.expires || player.isPassenger() || !player.isAlive()) {
            forget(player);
            return false;
        }
        if (waitingForHull(arrival.level, arrival.anchor)) return true;
        forget(player);
        var hull = matchingHull(arrival.level, arrival.anchor);
        if (hull == null) return false;
        var target = hull.logicalPose().transformPosition(arrival.anchor.feet);
        if (!Double.isFinite(target.lengthSqr())) return false;
        if (arrival.deckPoint != null) return Boarding.arrive(player, hull, target, true);
        player.teleportTo(target.x, target.y, target.z);
        player.setOnGround(false);
        player.fallDistance = 0;
        return false;
    }

    static void forget(ServerPlayer player) { pending.remove(player); }

    private static boolean waitingForHull(ServerLevel level, Anchor anchor) {
        var plots = SubLevelContainer.getContainer(level);
        if (plots == null) return false;
        var tickets = plots.getAllTickets();
        return plots.getSubLevel(anchor.hull) == null && tickets.containsKey(anchor.hull)
            || anchor.root != null && plots.getSubLevel(anchor.root) == null && tickets.containsKey(anchor.root);
    }

    private static ServerSubLevel matchingHull(ServerLevel level, Anchor anchor) {
        var plots = SubLevelContainer.getContainer(level);
        if (plots == null || !(plots.getSubLevel(anchor.hull) instanceof ServerSubLevel hull) || hull.isRemoved()
                || !active(hull)) return null;
        var info = Stations.info(hull);
        return anchor.root == null || anchor.root.equals(info.getUUID("root")) ? hull : null;
    }

    private static boolean active(ServerSubLevel hull) {
        var root = Stations.root(hull);
        if (root == null || root.isRemoved()) return false;
        var info = Stations.info(root);
        var station = Stations.nativeStation(hull);
        return station != null && station.hasStation && (!info.contains(LooseStations.EXPIRES)
            || info.getLong(LooseStations.EXPIRES) > hull.getLevel().getServer().overworld().getGameTime());
    }
}
