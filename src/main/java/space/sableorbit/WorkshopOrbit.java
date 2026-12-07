package space.sableorbit;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

final class WorkshopOrbit {
    private static final String PLATFORM = "sableorbits_workshop_platform";

    static boolean rendezvous(ServerPlayer player, ServerSubLevel derelict) {
        var orbit = derelict.getLevel();
        var plots = SubLevelContainer.getContainer(orbit);
        var hostBody = RigidBodyHandle.of(derelict);
        if (plots == null || hostBody == null || !hostBody.isValid()) return false;

        ServerSubLevel platform = null;
        boolean arrived = false;
        try {
            var members = Rendezvous.spatialParts(derelict);
            var hostBounds = derelict.boundingBox().toMojang();
            var hostCenter = hostBounds.getCenter();
            for (var part : members) hostBounds = hostBounds.minmax(part.boundingBox().toMojang());
            var pose = new Pose3d();
            pose.position().set(hostBounds.maxX + Rendezvous.ARRIVAL_CLEARANCE + 1.5, hostCenter.y, hostCenter.z);
            platform = (ServerSubLevel)plots.allocateNewSubLevel(pose);
            var plot = platform.getPlot();
            var center = plot.getCenterBlock();
            plot.newEmptyChunk(new ChunkPos(center));
            for (var cell : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
                if (!orbit.setBlock(cell, Blocks.IRON_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS)) return false;
            }
            var mass = platform.getMassTracker().getCenterOfMass();
            if (mass == null) return false;
            var platformPose = platform.logicalPose();
            platformPose.rotationPoint().set(mass);
            plot.updateBoundingBox();
            platform.forceUpdateGlobalBounds();
            var offset = Rendezvous.withArrivalClearance(HullDistance.hull(members),
                HullDistance.hull(List.of(platform)), Vec3.ZERO);
            if (offset == null) return false;

            platformPose.position().add(offset.x, offset.y, offset.z);
            plots.physicsSystem().getPipeline().teleport(platform, platformPose.position(), platformPose.orientation());
            platform.forceUpdateGlobalBounds();
            platform.updateLastPose();
            var platformBody = RigidBodyHandle.of(platform);
            if (platformBody == null || !platformBody.isValid()) return false;
            for (var member : members) {
                var body = RigidBodyHandle.of(member);
                if (body == null || !body.isValid()) return false;
                body.addLinearAndAngularVelocity(new Vector3d(1.5, 0, 0),
                    members.size() == 1 ? new Vector3d(0, .04, 0) : new Vector3d());
            }
            var hostVelocity = hostBody.getLinearVelocity(new Vector3d());
            platformBody.addLinearAndAngularVelocity(hostVelocity.sub(platformBody.getLinearVelocity()), new Vector3d());

            var tag = new CompoundTag();
            tag.putBoolean(PLATFORM, true);
            platform.setUserDataTag(tag);
            platform.setName("Workshop arrival platform");
            Stations.track(platform);

            var feet = platformPose.transformPosition(center.above().getBottomCenter()).add(0, .015, 0);
            orbit.getChunkAt(BlockPos.containing(feet));
            var towardHull = hostCenter.subtract(feet);
            arrived = Boarding.arrive(player, platform, feet, true, Attitude.yaw(towardHull), Attitude.pitch(towardHull));
            return arrived;
        } catch (RuntimeException error) {
            Sable.LOGGER.error("Could not stage a workshop arrival platform in {}", orbit.dimension().location(), error);
            return false;
        } finally {
            if (!arrived && platform != null && !platform.isRemoved()) plots.removeSubLevel(platform, SubLevelRemovalReason.REMOVED);
        }
    }

    static boolean isPlatform(ServerSubLevel part) {
        var tag = part.getUserDataTag();
        return tag != null && tag.getBoolean(PLATFORM);
    }

    static void removePlatforms(ServerLevel orbit) {
        var plots = SubLevelContainer.getContainer(orbit);
        for (var part : Stations.loaded(orbit)) if (!part.isRemoved() && isPlatform(part)) {
            plots.removeSubLevel(part, SubLevelRemovalReason.REMOVED);
        }
    }
}
