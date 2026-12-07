package space.sableorbit;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.simulated_team.simulated.content.blocks.rope.RopeStrandHolderBlockEntity;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.RopeAttachment;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.RopeAttachmentPoint;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.ServerRopeStrand;
import java.util.ArrayList;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniondc;
import org.joml.Vector3d;

/** Only loaded after checking for Simulated. */
final class SimulatedAssemblyRope {
    private SimulatedAssemblyRope() {}

    @Nullable
    static StationAssembly.LiveLink inspect(BlockEntity tile) {
        if (!(tile instanceof RopeStrandHolderBlockEntity holder)) return null;
        var behavior = holder.getBehavior();
        var owned = behavior.getOwnedStrand();
        var strand = owned != null ? owned : behavior.getAttachedStrand();
        if (strand == null) return null;
        var start = strand.getAttachment(RopeAttachmentPoint.START);
        var end = strand.getAttachment(RopeAttachmentPoint.END);
        if (start == null || end == null) return null;
        double length = Math.max(0, strand.getPoints().size() - 2) * ServerRopeStrand.SEGMENT_LENGTH + strand.getExtension();
        return new StationAssembly.LiveLink(StationAssembly.LinkKind.SIMULATED_ROPE, start.blockAttachment(), end.blockAttachment(), length);
    }

    static CompoundTag captureShape(ServerLevel level, BlockPos owner, Quaterniondc inverse, Vec3 sceneOrigin) {
        var holder = (RopeStrandHolderBlockEntity)level.getBlockEntity(owner);
        if (holder == null || holder.getBehavior().getOwnedStrand() == null)
            throw new IllegalArgumentException("A Simulated rope owner at " + owner.toShortString() + " is unavailable.");
        var strand = holder.getBehavior().getOwnedStrand();
        var points = new ListTag();
        for (var point : strand.getPoints()) {
            points.add(StationAssembly.vectorTag(inverse.transform(new Vector3d(point).sub(sceneOrigin.x, sceneOrigin.y, sceneOrigin.z))));
        }
        var result = new CompoundTag();
        result.put("points", points);
        result.putDouble("extension", strand.getExtension());
        return result;
    }

    static boolean valid(CompoundTag details) {
        var points = details.getList("points", Tag.TAG_LIST);
        var extension = details.getDouble("extension");
        if (points.size() < 2 || points.size() > 1025 || !Double.isFinite(extension) || extension < 0 || extension > 1024)
            return false;
        for (var value : points) {
            if (StationAssembly.readVector((ListTag)value).lengthSquared() > 1536 * 1536) return false;
        }
        return true;
    }

    static boolean restore(ServerLevel level, BlockPos start, BlockPos end, CompoundTag details,
                           Quaterniondc orientation, Vec3 sceneOrigin) {
        if (!(level.getBlockEntity(start) instanceof RopeStrandHolderBlockEntity first)
                || !(level.getBlockEntity(end) instanceof RopeStrandHolderBlockEntity second)
                || !(Sable.HELPER.getContaining(level, start) instanceof ServerSubLevel firstHull)
                || !(Sable.HELPER.getContaining(level, end) instanceof ServerSubLevel secondHull)
                || first.getBehavior().isAttached() || second.getBehavior().isAttached() || !valid(details)) return false;

        var worldPoints = new ArrayList<Vector3d>();
        for (var value : details.getList("points", Tag.TAG_LIST)) {
            worldPoints.add(orientation.transform(StationAssembly.readVector((ListTag)value)).add(sceneOrigin.x, sceneOrigin.y, sceneOrigin.z));
        }
        var firstPoint = firstHull.logicalPose().transformPosition(first.getBehavior().getAttachmentPoint());
        var lastPoint = secondHull.logicalPose().transformPosition(second.getBehavior().getAttachmentPoint());
        worldPoints.getFirst().set(firstPoint.x, firstPoint.y, firstPoint.z);
        worldPoints.getLast().set(lastPoint.x, lastPoint.y, lastPoint.z);
        var freshId = UUID.randomUUID();
        var strand = new ServerRopeStrand(freshId, worldPoints);
        strand.updateFirstSegmentExtension(details.getDouble("extension"));
        strand.addAttachment(level, RopeAttachmentPoint.START, new RopeAttachment(RopeAttachmentPoint.START, firstHull.getUniqueId(), start));
        strand.addAttachment(level, RopeAttachmentPoint.END, new RopeAttachment(RopeAttachmentPoint.END, secondHull.getUniqueId(), end));
        var ownerTag = new CompoundTag();
        ownerTag.putUUID("HasRopeAttached", freshId);
        ownerTag.putBoolean("OwnStrand", true);
        ownerTag.put("Strand", ServerRopeStrand.CODEC.encodeStart(NbtOps.INSTANCE, strand).getOrThrow());
        var peerTag = new CompoundTag();
        peerTag.putUUID("HasRopeAttached", freshId);
        first.getBehavior().read(ownerTag, level.registryAccess(), false);
        second.getBehavior().read(peerTag, level.registryAccess(), false);
        return first.getBehavior().getOwnedStrand() != null && second.getBehavior().isAttached();
    }
}
