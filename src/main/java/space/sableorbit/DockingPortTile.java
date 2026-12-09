package space.sableorbit;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;
import java.util.UUID;

class DockingPortTile extends BlockEntity implements BlockEntitySubLevelActor {
    private static final double CAPTURE_RANGE = 4;
    private static final int RESTORE_GRACE_TICKS = 80;

    private PortCoupling coupling;
    private Address savedPeer;
    private Quaterniond savedRotation;
    private boolean rotationUnlocked;
    private long resolveDeadline = Long.MIN_VALUE;

    DockingPortTile(BlockPos pos, BlockState state) {
        this(DockingPorts.PORT_ENTITY.get(), pos, state);
    }

    DockingPortTile(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, DockingPortTile tile) {
        if (level instanceof ServerLevel server) tile.tick(server);
    }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) server.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
    }

    boolean powered() {
        var state = getBlockState();
        return !isRemoved() && state.getBlock() instanceof DockingPortBlock block && state.getValue(block.sectionProperty()) == 0
            && state.getValue(DockingPortBlock.POWERED);
    }

    Direction facing() { return getBlockState().getValue(DockingPortBlock.FACING); }

    @Nullable ServerSubLevel plot() {
        return level != null && Sable.HELPER.getContaining(level, worldPosition) instanceof ServerSubLevel plot
            && !plot.isRemoved() ? plot : null;
    }

    Vector3d localCenter() {
        var center = DockingPortBlock.matingCenter(worldPosition, getBlockState());
        return new Vector3d(center.x, center.y, center.z);
    }

    Vector3d worldCenter(@Nullable ServerSubLevel plot) {
        var center = localCenter();
        return plot == null ? center : plot.logicalPose().transformPosition(center);
    }

    private Vector3d worldFacing(@Nullable ServerSubLevel plot) {
        var face = facing();
        var outward = new Vector3d(face.getStepX(), face.getStepY(), face.getStepZ());
        return plot == null ? outward : plot.logicalPose().transformNormal(outward);
    }

    @Nullable DockingPortTile partner() {
        return coupling != null && coupling.docked() ? coupling.other(this) : null;
    }

    boolean door() { return this instanceof DockingDoorTile; }
    boolean open() { return false; }
    List<BlockPos> aperture() { return List.of(); }

    boolean rotationLocked() { return door() || !rotationUnlocked; }

    boolean latchRotationLocked() { return coupling != null && coupling.docked() && coupling.rotationLocked(); }

    boolean setRotationLocked(boolean locked) {
        if (!(level instanceof ServerLevel server)) return false;
        if (door() && !locked) return false;
        if (rotationLocked() == locked) return true;
        rotationUnlocked = !locked;
        if (coupling != null && !coupling.refreshRotation(server)) {
            rotationUnlocked = locked;
            return false;
        }
        setChanged();
        return true;
    }

    void powerChanged() {
        if (!powered()) disconnect();
    }

    void disconnect() {
        if (!(level instanceof ServerLevel server)) return;
        if (coupling != null) coupling.release();
        else if (savedPeer != null) {
            var peer = savedPeer.resolve(server);
            if (peer != null && address().equals(peer.savedPeer)) peer.clearPeer();
            clearPeer();
        }
    }

    static void finishTransfer(ServerSubLevel source, ServerSubLevel destination, Set<UUID> movedPlots) {
        for (var actor : source.getPlot().getBlockEntityActors()) {
            if (!(actor instanceof DockingPortTile port) || port.savedPeer == null
                    || port.savedPeer.plot != null && movedPlots.contains(port.savedPeer.plot)) continue;
            // Station separation can move just one end of a hard dock. The staged copy still has its old tag.
            var copy = new Address(port.worldPosition, destination.getUniqueId()).resolve(destination.getLevel());
            port.disconnect();
            if (copy != null) copy.clearPeer();
        }
    }

    @Override public void setRemoved() {
        // Sable also removes block entities while saving an unloaded plot.
        if (coupling != null) coupling.suspend();
        super.setRemoved();
    }

    private void tick(ServerLevel server) {
        if (!powered()) {
            disconnect();
            return;
        }
        if (coupling != null) {
            if (!coupling.valid()) coupling.suspend();
            else {
                if (coupling.first == this) coupling.maintain(server);
                return;
            }
        }
        if (savedPeer != null && restore(server)) return;
        // Search from moving hulls only. A nearby loaded terrain port can also be the peer.
        var plot = plot();
        if (plot != null && Math.floorMod(server.getGameTime() + worldPosition.hashCode(), 4) == 0) findPartner(server, plot);
    }

    private boolean restore(ServerLevel server) {
        var peer = savedPeer.resolve(server);
        if (peer == null) {
            if (resolveDeadline == Long.MIN_VALUE) resolveDeadline = server.getGameTime() + RESTORE_GRACE_TICKS;
            if (server.getGameTime() < resolveDeadline || savedPeer.waitingForPlot(server)) return true;
            clearPeer();
            return false;
        }
        var plot = plot();
        var peerPlot = peer.plot();
        if (!address().equals(peer.savedPeer) || !matching(peer) || plot == peerPlot
                || !(worldCenter(plot).distanceSquared(peer.worldCenter(peerPlot)) <= .5 * .5)) {
            disconnect();
            return false;
        }
        if (plot != null && (peerPlot == null || worldPosition.compareTo(peer.worldPosition) < 0)) {
            var restored = new PortCoupling(this, plot, peer, peerPlot, savedRotation);
            if (!restored.canRestore()) {
                disconnect();
                return false;
            }
            if (restored.lock(server)) connect(peer, restored);
        }
        return true;
    }

    boolean restoreWorkshopLatch(DockingPortTile peer) {
        if (!(level instanceof ServerLevel server) || peer.level != server) return false;
        if (partner() == peer) return true;
        if (coupling != null || savedPeer != null || peer.coupling != null || peer.savedPeer != null) return false;
        var plot = plot();
        var peerPlot = peer.plot();
        if (plot == null || peerPlot == null || plot == peerPlot) return false;
        ((DockingPortBlock)getBlockState().getBlock()).refreshPower(server, worldPosition, getBlockState());
        ((DockingPortBlock)peer.getBlockState().getBlock()).refreshPower(server, peer.worldPosition, peer.getBlockState());
        if (!powered() || !matching(peer)) return false;
        var restored = new PortCoupling(this, plot, peer, peerPlot, PortCoupling.relativeRotation(plot, peerPlot));
        if (!restored.canRestore() || !restored.lock(server)) return false;
        connect(peer, restored);
        restored.savePeers();
        return true;
    }

    private void findPartner(ServerLevel level, ServerSubLevel plot) {
        var container = SubLevelContainer.getContainer(level);
        if (container == null) return;
        var center = worldCenter(plot);
        var facing = worldFacing(plot);
        if (!center.isFinite() || !facing.isFinite()) return;
        var search = new BoundingBox3d(center.x, center.y, center.z, center.x, center.y, center.z).expand(CAPTURE_RANGE);
        var nearby = new Search(center, facing);
        for (var subLevel : container.queryIntersecting(search)) {
            if (!(subLevel instanceof ServerSubLevel other) || other == plot || other.isRemoved()) continue;
            for (var actor : other.getPlot().getBlockEntityActors()) {
                if (actor instanceof DockingPortTile peer) nearby.consider(peer, other);
            }
        }
        for (int x = SectionPos.posToSectionCoord(search.minX); x <= SectionPos.posToSectionCoord(search.maxX); x++) {
            for (int z = SectionPos.posToSectionCoord(search.minZ); z <= SectionPos.posToSectionCoord(search.maxZ); z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null || container.inBounds(chunk.getPos())) continue;
                for (var tile : chunk.getBlockEntities().values()) {
                    if (tile instanceof DockingPortTile peer) nearby.consider(peer, null);
                }
            }
        }
        if (nearby.peer != null) connect(nearby.peer, new PortCoupling(this, plot, nearby.peer, nearby.plot));
    }

    private boolean matching(DockingPortTile peer) {
        return peer != this && peer.level == level && peer.powered()
            && peer.getBlockState().is(getBlockState().getBlock());
    }

    private void connect(DockingPortTile peer, PortCoupling link) {
        coupling = link;
        peer.coupling = link;
    }

    void savePeer(DockingPortTile peer, @Nullable Quaterniondc rotation) {
        savedPeer = peer.address();
        savedRotation = rotation == null ? null : new Quaterniond(rotation);
        resolveDeadline = Long.MIN_VALUE;
        setChanged();
    }

    void clearPeer() {
        if (savedPeer == null) return;
        savedPeer = null;
        savedRotation = null;
        resolveDeadline = Long.MIN_VALUE;
        setChanged();
    }

    void forgetCoupling(PortCoupling link) {
        if (coupling == link) coupling = null;
    }

    @Override public void sable$physicsTick(ServerSubLevel plot, RigidBodyHandle body, double step) {
        if (coupling != null && coupling.first == this) coupling.pull(plot, body, step);
    }

    @Override public Iterable<SubLevel> sable$getConnectionDependencies() {
        if (!(level instanceof ServerLevel server) || savedPeer == null || savedPeer.plot == null || !powered()) return List.of();
        var peer = savedPeer.resolve(server);
        var connected = peer != null && matching(peer) && address().equals(peer.savedPeer) ? peer.plot() : null;
        return connected == null ? List.of() : List.of(connected);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (rotationUnlocked) tag.putBoolean("rotationUnlocked", true);
        if (savedPeer != null) {
            var peer = new CompoundTag();
            peer.putLong("pos", savedPeer.pos.asLong());
            if (savedPeer.plot != null) peer.putUUID("plot", savedPeer.plot);
            if (savedRotation != null) {
                var rotation = new ListTag();
                rotation.add(DoubleTag.valueOf(savedRotation.x));
                rotation.add(DoubleTag.valueOf(savedRotation.y));
                rotation.add(DoubleTag.valueOf(savedRotation.z));
                rotation.add(DoubleTag.valueOf(savedRotation.w));
                peer.put("rotation", rotation);
            }
            tag.put("dockedPeer", peer);
        }
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        rotationUnlocked = !door() && tag.getBoolean("rotationUnlocked");
        var peer = tag.getCompound("dockedPeer");
        savedPeer = peer.contains("pos", Tag.TAG_LONG)
            ? new Address(BlockPos.of(peer.getLong("pos")), peer.hasUUID("plot") ? peer.getUUID("plot") : null) : null;
        savedRotation = null;
        var rotation = peer.getList("rotation", Tag.TAG_DOUBLE);
        if (savedPeer != null && rotation.size() == 4) {
            var relative = new Quaterniond(rotation.getDouble(0), rotation.getDouble(1), rotation.getDouble(2), rotation.getDouble(3));
            if (relative.isFinite() && Math.abs(relative.lengthSquared() - 1) < .01) savedRotation = relative.normalize();
        }
        resolveDeadline = Long.MIN_VALUE;
    }

    private Address address() {
        var plot = plot();
        return new Address(worldPosition, plot == null ? null : plot.getUniqueId());
    }

    private record Address(BlockPos pos, @Nullable UUID plot) {
        @Nullable DockingPortTile resolve(ServerLevel level) {
            var container = SubLevelContainer.getContainer(level);
            if (container == null) return null;
            var chunkPos = new ChunkPos(pos);
            if (plot == null && container.inBounds(chunkPos)) return null;
            var part = plot == null ? null : container.getSubLevel(plot);
            if (plot != null && (!(part instanceof ServerSubLevel) || part.isRemoved() || !part.getPlot().contains(chunkPos))) return null;
            var chunk = part == null ? level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z)
                : part.getPlot().getChunk(part.getPlot().toLocal(chunkPos));
            return chunk != null && chunk.getBlockEntity(pos) instanceof DockingPortTile tile && !tile.isRemoved() ? tile : null;
        }

        boolean waitingForPlot(ServerLevel level) {
            var container = SubLevelContainer.getContainer(level);
            return plot != null && container != null && container.getHoldingChunkMap().getHoldingSubLevel(plot) != null;
        }
    }

    private final class Search {
        final Vector3d center;
        final Vector3d facing;
        double nearest = CAPTURE_RANGE * CAPTURE_RANGE;
        DockingPortTile peer;
        ServerSubLevel plot;

        Search(Vector3d center, Vector3d facing) {
            this.center = center;
            this.facing = facing;
        }

        void consider(DockingPortTile candidate, @Nullable ServerSubLevel other) {
            if (candidate.coupling != null || candidate.savedPeer != null || !matching(candidate)) return;
            var difference = candidate.worldCenter(other).sub(center);
            double distance = difference.lengthSquared();
            if (!Double.isFinite(distance) || distance >= nearest || difference.dot(facing) < -.125) return;
            var opposite = candidate.worldFacing(other);
            if (!opposite.isFinite() || opposite.dot(facing) >= -.25 || difference.dot(opposite) > .125) return;
            nearest = distance;
            peer = candidate;
            plot = other;
        }
    }
}
