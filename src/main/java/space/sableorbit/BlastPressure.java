package space.sableorbit;

import dev.golem.core.world.Protection;
import dev.golem.core.world.SubLevels;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BlastPressure {
    private static final double NUCLEAR_IMPULSE_MULTIPLIER = 10;
    private static final int MAX_WAVES_PER_LEVEL = 32;
    private static final Map<ServerLevel, List<Wave>> wavesByLevel = new WeakHashMap<>();

    private BlastPressure() {}

    public static void conventional(Level level, Vec3 center, double size, Protection.Source source) {
        if (!(level instanceof ServerLevel server) || !valid(size, center)) return;
        immediate(server, SubLevels.toWorld(level, center), Math.min(96, size * 3), Math.min(24, size * 2), source);
    }

    public static void antimatter(Level level, Vec3 center, double size, Protection.Source source) {
        if (!(level instanceof ServerLevel server) || !valid(size, center)) return;
        immediate(server, SubLevels.toWorld(level, center), Math.min(768, size * 2.5), Math.min(100, 9 * Math.sqrt(size)), source);
    }

    public static void nuclear(Level level, Vec3 center, double size, Protection.Source source) {
        if (!(level instanceof ServerLevel server) || !valid(size, center)) return;
        var wave = new Wave(SubLevels.toWorld(level, center), Math.min(1536, size * 3.5),
            NUCLEAR_IMPULSE_MULTIPLIER * Math.min(156, 12 + 3 * Math.sqrt(size)), source, server.getGameTime());
        var waves = wavesByLevel.computeIfAbsent(server, ignored -> new ArrayList<>());
        if (waves.size() == MAX_WAVES_PER_LEVEL) waves.removeFirst();
        waves.add(wave);
    }

    private static boolean valid(double size, Vec3 point) {
        return size > 0 && Double.isFinite(size)
            && Double.isFinite(point.x) && Double.isFinite(point.y) && Double.isFinite(point.z);
    }

    private static void immediate(ServerLevel level, Vec3 center, double range, double strength, Protection.Source source) {
        var blast = new Wave(center, range, strength, source, level.getGameTime());
        blast.reach(level, range, 0);
    }

    static void tick(ServerLevel level) {
        var waves = wavesByLevel.get(level);
        if (waves == null) return;
        waves.removeIf(wave -> wave.tick(level));
        if (waves.isEmpty()) wavesByLevel.remove(level);
    }

    static void clear(ServerLevel level) {
        wavesByLevel.remove(level);
    }

    private static Vec3 nearestPoint(Vec3 center, Pose3dc pose, BoundingBox3ic bounds) {
        var local = pose.transformPositionInverse(center);
        return new Vec3(Math.clamp(local.x, bounds.minX(), bounds.maxX() + 1.0),
            Math.clamp(local.y, bounds.minY(), bounds.maxY() + 1.0),
            Math.clamp(local.z, bounds.minZ(), bounds.maxZ() + 1.0));
    }

    private static final class Wave {
        private final Vec3 center;
        private final double range;
        private final double strength;
        private final Protection.Source source;
        private final long started;
        private final Set<UUID> reached = new HashSet<>();
        private double previousFront;

        private Wave(Vec3 center, double range, double strength, Protection.Source source, long started) {
            this.center = center;
            this.range = range;
            this.strength = strength;
            this.source = source;
            this.started = started;
        }

        private boolean tick(ServerLevel level) {
            // HBM's TorexClientEffects plays the report at this distance from the detonation.
            double front = Math.min(range, (1.5 * (level.getGameTime() - started) + 1) * 1.5);
            if (front > previousFront) {
                reach(level, front, previousFront);
                previousFront = front;
            }
            return front >= range;
        }

        private void reach(ServerLevel level, double front, double oldFront) {
            var container = SubLevelContainer.getContainer(level);
            if (container == null || container.getLoadedCount() == 0) return;
            var nearby = new BoundingBox3d(new AABB(center, center).inflate(front));
            for (var candidate : container.queryIntersecting(nearby)) {
                if (!(candidate instanceof ServerSubLevel hull) || hull.isRemoved() || reached.contains(hull.getUniqueId())) continue;
                var bounds = hull.getPlot().getBoundingBox();
                if (bounds == null || bounds.minX() > bounds.maxX() || bounds.minY() > bounds.maxY()
                        || bounds.minZ() > bounds.maxZ()) continue;
                var pose = hull.logicalPose();
                var contact = pose.transformPosition(nearestPoint(center, pose, bounds));
                double distance = contact.distanceTo(center);
                if (distance >= front) continue;
                if (oldFront > 0) {
                    var previousPose = hull.lastPose();
                    var previousContact = previousPose.transformPosition(nearestPoint(center, previousPose, bounds));
                    if (previousContact.distanceToSqr(center) < oldFront * oldFront) continue;
                }
                reached.add(hull.getUniqueId());
                if (Protection.mayAlter(level, BlockPos.containing(contact), source, Protection.Cause.EXPLOSION))
                    push(hull, distance);
            }
        }

        private void push(ServerSubLevel hull, double distance) {
            var mass = hull.getMassTracker();
            var body = RigidBodyHandle.of(hull);
            if (mass == null || mass.isInvalid() || body == null || !body.isValid()) return;
            var localCenter = mass.getCenterOfMass();
            var centerOfMass = new Vec3(localCenter.x(), localCenter.y(), localCenter.z());
            var pose = hull.logicalPose();
            var away = pose.transformPosition(centerOfMass).subtract(center).normalize();
            double falloff = 1 - distance / range;
            // Scale the intercepted force roughly by hull area, so heavier ships pick up less speed.
            double impulse = strength * falloff * falloff * Math.pow(mass.getMass(), 2.0 / 3.0);
            if (Double.isFinite(impulse) && impulse > 0)
                body.applyImpulseAtPoint(centerOfMass, pose.transformNormalInverse(away.scale(impulse)));
        }
    }
}
