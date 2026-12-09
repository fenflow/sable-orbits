package space.sableorbit;

import dev.ryanhcode.sable.api.physics.constraint.ConstraintJointAxis;
import dev.ryanhcode.sable.api.physics.constraint.FreeConstraintConfiguration;
import dev.ryanhcode.sable.api.physics.constraint.PhysicsConstraintHandle;
import dev.ryanhcode.sable.api.physics.object.rope.RopeHandle.AttachmentPoint;
import dev.ryanhcode.sable.api.physics.object.rope.RopePhysicsObject;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.storage.holding.SubLevelHoldingChunkMap;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;

/** Steel's Sable integration, adapted from Simulated's MIT-licensed rope physics. */
final class SteelRopeStrand extends RopePhysicsObject {
    private static final double COLLISION_RADIUS = .125;
    private final End start;
    private final End end;
    private double extension;
    private PhysicsConstraintHandle damping;
    private Vec3 lastWorldStart;
    private Vec3 lastWorldEnd;

    record End(ServerSubLevel hull, Vec3 point, Vec3 blockCenter) {
        Vec3 world() { return hull == null ? point : hull.logicalPose().transformPosition(point); }
    }

    SteelRopeStrand(End start, End end, double length) {
        super(initialPoints(start.world(), end.world(), length), COLLISION_RADIUS);
        this.start = start;
        this.end = end;
        extension = length - Math.floor(length);
        lastWorldStart = start.world();
        lastWorldEnd = end.world();
    }

    private static List<Vector3d> initialPoints(Vec3 first, Vec3 last, double length) {
        double distance = first.distanceTo(last);
        var direction = last.subtract(first).normalize();
        var perpendicular = Math.abs(direction.y) < .95 ? new Vec3(0, -1, 0) : new Vec3(1, 0, 0);
        perpendicular = perpendicular.subtract(direction.scale(direction.dot(perpendicular))).normalize();
        double slack = Math.sqrt(Math.max(0, length * length - distance * distance)) * .5;
        var bend = first.lerp(last, .5).add(perpendicular.scale(slack));
        int whole = (int)Math.floor(length);
        double remainder = length - whole;
        var points = new ArrayList<Vector3d>(whole + 2);
        points.add(vector(first));
        for (int index = 0; index < whole; index++) {
            double t = (index + remainder) / length;
            points.add(vector(t < .5 ? first.lerp(bend, t * 2) : bend.lerp(last, t * 2 - 1)));
        }
        points.add(vector(last));
        return points;
    }

    @Override public void onAddition(SubLevelPhysicsSystem system) {
        super.onAddition(system);
        setAttachment(AttachmentPoint.START, vector(start.point), start.hull);
        setAttachment(AttachmentPoint.END, vector(end.point), end.hull);
        setFirstSegmentLength(extension);
        refreshDamping(system);
    }

    void maintainAttachments(SubLevelPhysicsSystem system) {
        var worldStart = start.world();
        var worldEnd = end.world();
        if (worldStart.distanceToSqr(lastWorldStart) > 1e-5 || worldEnd.distanceToSqr(lastWorldEnd) > 1e-5) {
            // Moving a sleeping hull with a pose tool can leave the rope island asleep.
            wakeUp();
            lastWorldStart = worldStart;
            lastWorldEnd = worldEnd;
        }
        if (system != null) refreshDamping(system);
    }

    AABB visibilityBounds(double length) {
        // Enclose the chord and slack on either side, including stretched or repositioned endpoints.
        var a = start.world();
        var b = end.world();
        return new AABB(a, b).inflate(Math.max(length, a.distanceTo(b)) + 1);
    }

    private void refreshDamping(SubLevelPhysicsSystem system) {
        if (start.hull == end.hull || damping != null && damping.isValid()) return;
        damping = system.getPipeline().addConstraint(start.hull, end.hull, new FreeConstraintConfiguration(
            vector(start.blockCenter), vector(end.blockCenter), new Quaterniond()));
        if (damping == null) return;
        for (var axis : ConstraintJointAxis.ANGULAR) damping.setMotor(axis, 0, 0, 1.3, false, 0);
        for (var axis : ConstraintJointAxis.LINEAR) damping.setMotor(axis, 0, 0, .25, false, 0);
    }

    double wind(double movement, double maxRange, double maxStretch) {
        updatePose();
        var points = getPoints();
        double actual = 0;
        for (int i = 1; i < points.size(); i++) actual += points.get(i).distance(points.get(i - 1));
        double length = points.size() - 2 + extension;
        if (actual > length * (1 + maxStretch)) movement = Math.max(0, movement);
        if (actual > maxRange) movement = Math.min(0, movement);
        if (movement == 0) return length;

        double previousExtension = extension;
        extension += movement;
        while (extension < 0 && points.size() > 2) {
            removeFirstPoint();
            extension += 1;
        }
        while (extension > 1 && points.size() - 2 < SteelTethers.MAX_LENGTH - 1) {
            addPoint(vector(start.world()));
            extension -= 1;
        }
        extension = points.size() == 2 ? 1 : Math.clamp(extension, 0, 1);
        if (extension != previousExtension || length != points.size() - 2 + extension) {
            setFirstSegmentLength(extension);
            wakeUp();
        }
        return points.size() - 2 + extension;
    }

    @Override public void onRemoved() {
        if (isActive()) super.onRemoved();
        removeDamping();
    }

    @Override public void onUnloaded(SubLevelHoldingChunkMap map, ChunkPos chunk) {
        if (isActive()) super.onUnloaded(map, chunk);
        removeDamping();
    }

    private void removeDamping() {
        if (damping != null && damping.isValid()) damping.remove();
        damping = null;
    }

    private static Vector3d vector(Vec3 point) { return new Vector3d(point.x, point.y, point.z); }
}
