package space.sableorbit;

import dev.ryanhcode.sable.api.physics.constraint.FixedConstraintConfiguration;
import dev.ryanhcode.sable.api.physics.constraint.FixedConstraintHandle;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import javax.annotation.Nullable;

/** Pulls two mating planes together in world axes before engaging the fixed joint. */
final class PortCoupling {
    private static final double LOCK_DISTANCE = .18;
    private static final double LOCK_ANGLE = 2 * Math.sin(Math.toRadians(12) / 2);
    private static final double BREAK_CAPTURE_RANGE = 5;

    final DockingPortTile first;
    private final DockingPortTile second;
    private final ServerSubLevel firstPlot;
    private final ServerSubLevel secondPlot;
    private final Direction firstFacing;
    private final Direction secondFacing;
    private final Quaterniond mountedRotation;
    private final Vector3d firstAnchor;
    private final Vector3d secondAnchor;
    private FixedConstraintHandle joint;

    PortCoupling(DockingPortTile first, ServerSubLevel firstPlot, DockingPortTile second, @Nullable ServerSubLevel secondPlot) {
        this.first = first;
        this.second = second;
        this.firstPlot = firstPlot;
        this.secondPlot = secondPlot;
        firstFacing = first.facing();
        secondFacing = second.facing();
        firstAnchor = first.localCenter();
        secondAnchor = second.localCenter();
        mountedRotation = nearestOpposingRotation();
    }

    private Quaterniond nearestOpposingRotation() {
        var relative = new Quaterniond(firstPlot.logicalPose().orientation()).conjugate().mul(orientation(secondPlot));
        var firstMount = new Quaterniond(firstFacing.getRotation());
        var secondInverse = new Quaterniond(secondFacing.getRotation()).conjugate();
        var best = new Quaterniond();
        double closest = -1;
        for (int roll = 0; roll < 4; roll++) {
            // The port model has four mounting orientations about its outward axis.
            var target = new Quaterniond(firstMount).rotateX(Math.PI).rotateY(roll * Math.PI / 2).mul(secondInverse);
            double score = Math.abs(relative.dot(target));
            if (score > closest) {
                closest = score;
                best.set(target);
            }
        }
        return best.normalize();
    }

    private static Quaterniond orientation(@Nullable ServerSubLevel plot) {
        return plot == null ? new Quaterniond() : plot.logicalPose().orientation();
    }

    DockingPortTile other(DockingPortTile tile) { return tile == first ? second : first; }

    boolean valid() {
        return first.powered() && second.powered() && first.facing() == firstFacing && second.facing() == secondFacing
            && first.plot() == firstPlot && second.plot() == secondPlot;
    }

    boolean docked() { return joint != null && joint.isValid() && valid(); }

    boolean canRestore() { return displacement().isFinite() && turnError().lengthSquared() <= .5 * .5; }

    void maintain(ServerLevel level) {
        if (joint != null) {
            if (!joint.isValid()) suspend();
            return;
        }
        var error = displacement();
        if (!error.isFinite() || error.lengthSquared() > BREAK_CAPTURE_RANGE * BREAK_CAPTURE_RANGE) {
            release();
            return;
        }
        if (error.lengthSquared() > LOCK_DISTANCE * LOCK_DISTANCE || !(turnError().lengthSquared() <= LOCK_ANGLE * LOCK_ANGLE)) return;
        var firstBody = RigidBodyHandle.of(firstPlot);
        var secondBody = secondPlot == null ? null : RigidBodyHandle.of(secondPlot);
        if (!ready(firstPlot, firstBody) || !ready(secondPlot, secondBody)) return;
        var relativeVelocity = pointVelocity(secondPlot, secondBody, secondAnchor).sub(pointVelocity(firstPlot, firstBody, firstAnchor));
        if (!(relativeVelocity.lengthSquared() <= 1) || !(spin(secondBody).sub(spin(firstBody)).lengthSquared() <= 1)) return;
        if (lock(level)) {
            first.savePeer(second);
            second.savePeer(first);
        }
    }

    boolean lock(ServerLevel level) {
        var physics = SubLevelPhysicsSystem.get(level);
        if (physics == null || !ready(firstPlot, RigidBodyHandle.of(firstPlot))
                || secondPlot != null && !ready(secondPlot, RigidBodyHandle.of(secondPlot))) return false;
        joint = physics.getPipeline().addConstraint(firstPlot, secondPlot,
            new FixedConstraintConfiguration(firstAnchor, secondAnchor, mountedRotation));
        return joint != null && joint.isValid();
    }

    void release() {
        suspend();
        first.clearPeer();
        second.clearPeer();
    }

    void suspend() {
        if (joint != null && joint.isValid()) joint.remove();
        joint = null;
        first.forgetCoupling(this);
        second.forgetCoupling(this);
    }

    void pull(ServerSubLevel plot, RigidBodyHandle firstBody, double step) {
        if (joint != null || plot != firstPlot || !valid()) return;
        var secondBody = secondPlot == null ? null : RigidBodyHandle.of(secondPlot);
        if (!ready(firstPlot, firstBody) || !ready(secondPlot, secondBody)) return;
        var error = displacement();
        if (!error.isFinite() || error.lengthSquared() > BREAK_CAPTURE_RANGE * BREAK_CAPTURE_RANGE) return;

        // The impulse on the first hull closes the gap. The second-to-first relative
        // velocity is already negative while closing, so adding it damps the approach.
        var velocity = pointVelocity(secondPlot, secondBody, secondAnchor).sub(pointVelocity(firstPlot, firstBody, firstAnchor));
        var linear = limit(limit(error.mul(4), 3).add(velocity).mul(16), 24);
        if (linear.lengthSquared() > 1e-10) {
            double response = firstPlot.getMassTracker().getInverseMass()
                + (secondPlot == null ? 0 : secondPlot.getMassTracker().getInverseMass());
            if (response > 0 && Double.isFinite(response)) {
                // The angular controller also acts on these hulls. Applying the closing
                // force through their centers of mass keeps the controllers independent.
                linear.mul(step / response);
                firstBody.applyImpulseAtPoint(firstPlot.getMassTracker().getCenterOfMass(),
                    firstPlot.logicalPose().transformNormalInverse(linear, new Vector3d()));
                if (secondPlot != null) secondBody.applyImpulseAtPoint(secondPlot.getMassTracker().getCenterOfMass(),
                    secondPlot.logicalPose().transformNormalInverse(linear.negate()));
            }
        }

        var angular = limit(turnError().mul(4).add(spin(secondBody).sub(spin(firstBody))).mul(12), 28);
        if (angular.lengthSquared() > 1e-10) {
            var unit = angular.normalize(new Vector3d());
            double response = inverseInertia(firstPlot, unit) + inverseInertia(secondPlot, unit);
            if (response > 0 && Double.isFinite(response)) {
                angular.mul(step / response);
                firstBody.applyAngularImpulse(firstPlot.logicalPose().transformNormalInverse(angular, new Vector3d()));
                if (secondPlot != null) secondBody.applyAngularImpulse(secondPlot.logicalPose().transformNormalInverse(angular.negate()));
            }
        }
    }

    private Vector3d displacement() { return second.worldCenter(secondPlot).sub(first.worldCenter(firstPlot)); }

    private Vector3d turnError() {
        var target = new Quaterniond(firstPlot.logicalPose().orientation()).mul(mountedRotation);
        var error = new Quaterniond(orientation(secondPlot)).mul(target.conjugate());
        return new Vector3d(error.x, error.y, error.z).mul(Math.copySign(2, error.w));
    }

    private static boolean ready(@Nullable ServerSubLevel plot, @Nullable RigidBodyHandle body) {
        return plot == null || body != null && body.isValid() && plot.getMassTracker() != null && !plot.getMassTracker().isInvalid();
    }

    private static Vector3d pointVelocity(@Nullable ServerSubLevel plot, @Nullable RigidBodyHandle body, Vector3d anchor) {
        if (plot == null || body == null) return new Vector3d();
        var lever = anchor.sub(plot.getMassTracker().getCenterOfMass(), new Vector3d());
        plot.logicalPose().transformNormal(lever);
        return spin(body).cross(lever).add(body.getLinearVelocity(new Vector3d()));
    }

    private static Vector3d spin(@Nullable RigidBodyHandle body) {
        return body == null ? new Vector3d() : body.getAngularVelocity(new Vector3d());
    }

    private static double inverseInertia(@Nullable ServerSubLevel plot, Vector3d unit) {
        if (plot == null) return 0;
        var local = plot.logicalPose().transformNormalInverse(unit, new Vector3d());
        return plot.getMassTracker().getInverseInertiaTensor().transform(local, new Vector3d()).dot(local);
    }

    private static Vector3d limit(Vector3d vector, double max) {
        double lengthSquared = vector.lengthSquared();
        return lengthSquared > max * max ? vector.mul(max / Math.sqrt(lengthSquared)) : vector;
    }
}
