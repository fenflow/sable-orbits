package space.sableorbit;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.ryanhcode.sable.Sable;
import dev.simulated_team.simulated.content.blocks.rope.RopeHolderBlock;
import dev.simulated_team.simulated.content.blocks.rope.RopeStrandHolderBehavior;
import dev.simulated_team.simulated.content.blocks.rope.RopeStrandHolderBlockEntity;
import dev.simulated_team.simulated.content.blocks.rope.rope_winch.RopeWinchBlockEntity;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.RopeAttachmentPoint;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.RopeAttachment;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.ServerLevelRopeManager;
import dev.simulated_team.simulated.content.blocks.rope.strand.server.ServerRopeStrand;
import dev.simulated_team.simulated.service.SimConfigService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

/** Loaded only when Simulated is installed. Uses its normal strand behavior for ordinary ropes. */
final class SimulatedTetherAnchor extends SmartBlockEntity implements RopeStrandHolderBlockEntity {
    private RopeStrandHolderBehavior rope;

    private SimulatedTetherAnchor(BlockPos pos, BlockState state) { super(SteelTethers.ANCHOR_TYPE.get(), pos, state); }

    static BlockEntity create(BlockPos pos, BlockState state) { return new SimulatedTetherAnchor(pos, state); }

    static void tick(BlockEntity tile) {
        if (tile instanceof SimulatedTetherAnchor anchor) anchor.tick();
    }

    static void destroy(BlockEntity tile) {
        if (tile instanceof SimulatedTetherAnchor anchor) anchor.destroy();
    }

    static Vec3 point(BlockEntity tile) {
        return tile instanceof RopeStrandHolderBlockEntity holder ? holder.getBehavior().getAttachmentPoint() : null;
    }

    static Vec3 visualPoint(BlockEntity tile) {
        return ((RopeStrandHolderBlockEntity)tile).getVisualAttachmentPoint(tile.getBlockPos(), tile.getBlockState());
    }

    static boolean occupied(BlockEntity tile) {
        return tile instanceof RopeStrandHolderBlockEntity holder && holder.getBehavior().isAttached();
    }

    static boolean isWinch(BlockEntity tile) { return tile instanceof RopeWinchBlockEntity; }

    static boolean isRopeHolder(BlockState state) { return state.getBlock() instanceof RopeHolderBlock<?>; }

    static double winchSpeed(BlockEntity tile) {
        return tile instanceof RopeWinchBlockEntity winch ? winch.getMovementSpeed() : 0;
    }

    static double maxRopeRange() {
        return SimConfigService.INSTANCE.server().blocks.maxRopeRange.get();
    }

    static double maxRopeStretch() {
        return SimConfigService.INSTANCE.server().blocks.maxRopeStretchAllowed.get() / 100.0;
    }

    // Same owner handoff as Simulated's MIT-licensed RopeHolderBlock assembly callback.
    static void moveOrdinaryRope(ServerLevel level, BlockPos previous, BlockPos next) {
        if (!(level.getBlockEntity(previous) instanceof SimulatedTetherAnchor source)
                || !(level.getBlockEntity(next) instanceof SimulatedTetherAnchor destination)) return;
        boolean owner = source.rope.ownsRope();
        var strand = owner ? source.rope.getOwnedStrand() : source.rope.getAttachedStrand();
        if (strand == null) return;
        source.rope.detachRope();
        if (owner) destination.rope.takeOwnedStrand(strand);
        var point = owner ? RopeAttachmentPoint.START : RopeAttachmentPoint.END;
        var plot = Sable.HELPER.getContaining(level, next);
        strand.getTrackingPlayers().clear();
        strand.addAttachment(level, point, new RopeAttachment(point, plot == null ? null : plot.getUniqueId(), next));
        destination.setChanged();
    }

    static boolean cutOrdinaryRope(BlockEntity tile, ServerPlayer player) {
        if (!(tile instanceof RopeStrandHolderBlockEntity holder)) return false;
        var strand = holder.getBehavior().getAttachedStrand();
        if (strand == null || !hasSteelAnchor(player, strand)) return false;
        if (!mayChangeBoth(player, strand)) return true;
        var start = strand.getAttachment(RopeAttachmentPoint.START);
        if (start != null && tile.getLevel().getBlockEntity(start.blockAttachment()) instanceof RopeStrandHolderBlockEntity owner) {
            owner.getBehavior().destroyRope(player, null, !player.hasInfiniteMaterials());
        }
        return true;
    }

    static boolean mayCutOrdinaryRope(ServerPlayer player, UUID id) {
        var manager = ServerLevelRopeManager.getOrCreate(player.serverLevel());
        var strand = manager == null ? null : manager.getStrand(id);
        return strand == null || !hasSteelAnchor(player, strand) || mayChangeBoth(player, strand);
    }

    private static boolean hasSteelAnchor(ServerPlayer player, ServerRopeStrand strand) {
        for (var attachment : strand.getAttachments()) {
            if (SteelTethers.isSteelAnchor(player.serverLevel(), attachment.blockAttachment())) return true;
        }
        return false;
    }

    private static boolean mayChangeBoth(ServerPlayer player, ServerRopeStrand strand) {
        var first = strand.getAttachment(RopeAttachmentPoint.START);
        var second = strand.getAttachment(RopeAttachmentPoint.END);
        return first != null && second != null
            && SteelTethers.mayChangeAnchor(player.serverLevel(), player, first.blockAttachment())
            && SteelTethers.mayChangeAnchor(player.serverLevel(), player, second.blockAttachment());
    }

    @Override public void addBehaviours(List<BlockEntityBehaviour> behaviors) {
        rope = new RopeStrandHolderBehavior(this);
        behaviors.add(rope);
    }

    @Override public RopeStrandHolderBehavior getBehavior() { return rope; }

    @Override public Vec3 getAttachmentPoint(BlockPos pos, BlockState state) { return SteelTetherAnchor.point(pos, state); }

    @Override public Vec3 getVisualAttachmentPoint(BlockPos pos, BlockState state) { return SteelTetherAnchor.visualPoint(pos, state); }
}
