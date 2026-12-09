package space.sableorbit;

import dev.ryanhcode.sable.api.physics.constraint.FixedConstraintConfiguration;
import dev.ryanhcode.sable.api.physics.constraint.PhysicsConstraintHandle;
import dev.ryanhcode.sable.api.physics.constraint.RotaryConstraintConfiguration;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;

import javax.annotation.Nullable;

/** Aligns two powered mating planes before latching their centers. */
final class PortCoupling {
    private static final double LOCK_DISTANCE = .18;
    private static final double LOCK_ANGLE = 2 * Math.sin(Math.toRadians(12) / 2);
    private static final double BREAK_CAPTURE_RANGE = 5;
    final DockingPortTile first;
    private final DockingPortTile second;
    private final DockingPortTile.Socket firstSocket;
    private final DockingPortTile.Socket secondSocket;
    private final ServerSubLevel firstPlot;
    private final ServerSubLevel secondPlot;
    private final Direction firstFacing;
    private final Direction secondFacing;
    private final Quaterniond mountedRotation;
    private final Vector3d firstAnchor;
    private final Vector3d secondAnchor;
    private final Vector3d firstAxis;
    private final Vector3d secondAxis;
    private PhysicsConstraintHandle joint;
    private boolean jointRotationLocked;

    PortCoupling(DockingPortTile.Socket a, ServerSubLevel firstPlot, DockingPortTile.Socket b,
                 @Nullable ServerSubLevel secondPlot, @Nullable Quaterniondc restoredRotation) {
        firstSocket = a;
        secondSocket = b;
        first = a.tile();
        second = b.tile();
        this.firstPlot = firstPlot;
        this.secondPlot = secondPlot;
        firstFacing = first.side(a.rear);
        secondFacing = second.side(b.rear);
        firstAnchor = first.localCenter(a.rear);
        secondAnchor = second.localCenter(b.rear);
        firstAxis = axis(firstFacing);
        secondAxis = axis(secondFacing.getOpposite());
        mountedRotation = restoredRotation == null || first.door() ? nearestOpposingRotation() : new Quaterniond(restoredRotation);
    }

    private Quaterniond nearestOpposingRotation() {
        var relative = relativeRotation(firstPlot, secondPlot);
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

    private static Vector3d axis(Direction direction) {
        return new Vector3d(direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }

    static Quaterniond relativeRotation(ServerSubLevel first, @Nullable ServerSubLevel second) {
        return new Quaterniond(first.logicalPose().orientation()).conjugate().mul(orientation(second)).normalize();
    }

    DockingPortTile other(DockingPortTile tile) { return tile == first ? second : first; }

    boolean valid() {
        return first.powered() && second.powered() && first.side(firstSocket.rear) == firstFacing
            && second.side(secondSocket.rear) == secondFacing
            && first.plot() == firstPlot && second.plot() == secondPlot;
    }

    boolean docked() { return joint != null && joint.isValid() && valid(); }

    boolean rotationLocked() { return jointRotationLocked; }

    private boolean wantsRotationLocked() { return first.rotationLocked() && second.rotationLocked(); }

    boolean canRestore() {
        return displacement().lengthSquared() <= .5 * .5
            && turnError().lengthSquared() <= .5 * .5;
    }

    void maintain(ServerLevel level) {
        if (joint != null) {
            if (!joint.isValid()) suspend();
            else if (first instanceof DockingDoorTile door) door.checkSeal(level, (DockingDoorTile)second);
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
        if (lock(level)) savePeers();
    }

    boolean lock(ServerLevel level) {
        return install(level, wantsRotationLocked(), mountedRotation);
    }

    boolean refreshRotation(ServerLevel level) {
        boolean locked = wantsRotationLocked();
        if (!docked() || locked == jointRotationLocked) return true;
        var relative = relativeRotation(firstPlot, secondPlot);
        if (!install(level, locked, relative)) return false;
        mountedRotation.set(relative);
        savePeers();
        return true;
    }

    private boolean install(ServerLevel level, boolean rotationLocked, Quaterniondc rotation) {
        var physics = SubLevelPhysicsSystem.get(level);
        if (physics == null || !ready(firstPlot, RigidBodyHandle.of(firstPlot))
                || secondPlot != null && !ready(secondPlot, RigidBodyHandle.of(secondPlot))) return false;
        var pipeline = physics.getPipeline();
        PhysicsConstraintHandle replacement = rotationLocked
            ? pipeline.addConstraint(firstPlot, secondPlot, new FixedConstraintConfiguration(firstAnchor, secondAnchor, rotation))
            : pipeline.addConstraint(firstPlot, secondPlot,
                new RotaryConstraintConfiguration(firstAnchor, secondAnchor, firstAxis, secondAxis));
        if (replacement == null || !replacement.isValid()) return false;
        if (joint != null && joint.isValid()) joint.remove();
        if (first instanceof DockingDoorTile a && second instanceof DockingDoorTile b) {
            a.invalidateChain();
            b.invalidateChain();
        }
        joint = replacement;
        jointRotationLocked = rotationLocked;
        pipeline.wakeUp(firstPlot);
        if (secondPlot != null) pipeline.wakeUp(secondPlot);
        return true;
    }

    void savePeers() {
        firstSocket.savePeer(secondSocket, jointRotationLocked ? mountedRotation : null);
        secondSocket.savePeer(firstSocket, jointRotationLocked ? new Quaterniond(mountedRotation).conjugate() : null);
    }

    void release() {
        suspend();
        firstSocket.clearPeer();
        secondSocket.clearPeer();
    }

    void suspend() {
        // During unload, release the air graph without changing blocks on a removed body.
        if (joint != null && first instanceof DockingDoorTile a && second instanceof DockingDoorTile b) {
            a.invalidateChain();
            b.invalidateChain();
        }
        if (joint != null && joint.isValid()) joint.remove();
        joint = null;
        firstSocket.forget(this);
        secondSocket.forget(this);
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

        var relativeSpin = spin(secondBody).sub(spin(firstBody));
        if (!wantsRotationLocked()) {
            var axis = firstPlot.logicalPose().transformNormal(firstAxis, new Vector3d());
            relativeSpin.fma(-relativeSpin.dot(axis), axis);
        }
        var angular = limit(turnError().mul(4).add(relativeSpin).mul(12), 28);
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

    private Vector3d displacement() {
        var target = new Vector3d(secondAnchor);
        if (secondPlot != null) secondPlot.logicalPose().transformPosition(target);
        return target.sub(firstPlot.logicalPose().transformPosition(firstAnchor, new Vector3d()));
    }

    private Vector3d turnError() {
        Quaterniond error;
        if (wantsRotationLocked()) {
            var target = new Quaterniond(firstPlot.logicalPose().orientation()).mul(mountedRotation);
            error = new Quaterniond(orientation(secondPlot)).mul(target.conjugate());
        } else {
            var from = firstPlot.logicalPose().transformNormal(firstAxis, new Vector3d());
            var to = orientation(secondPlot).transform(secondAxis, new Vector3d());
            error = new Quaterniond().rotationTo(from, to);
        }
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
