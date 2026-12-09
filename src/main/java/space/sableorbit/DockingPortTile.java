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
import net.minecraft.world.phys.Vec3;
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

    private final Socket front = new Socket(false);
    private final Socket back;
    private boolean rotationUnlocked;

    DockingPortTile(BlockPos pos, BlockState state) {
        this(DockingPorts.PORT_ENTITY.get(), pos, state);
    }

    DockingPortTile(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        back = door() ? new Socket(true) : null;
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

    Direction side(boolean rear) { return rear ? facing().getOpposite() : facing(); }

    Vec3 matingCenter(boolean rear) {
        var center = DockingPortBlock.matingCenter(worldPosition, getBlockState());
        return rear ? center.relative(facing().getOpposite(), 1) : center;
    }

    Vector3d localCenter() { return localCenter(false); }

    Vector3d localCenter(boolean rear) {
        var center = matingCenter(rear);
        return new Vector3d(center.x, center.y, center.z);
    }

    Vector3d worldCenter(@Nullable ServerSubLevel plot) { return front.center(plot); }

    private Vector3d worldFacing(@Nullable ServerSubLevel plot) {
        var face = facing();
        var outward = new Vector3d(face.getStepX(), face.getStepY(), face.getStepZ());
        return plot == null ? outward : plot.logicalPose().transformNormal(outward);
    }

    @Nullable DockingPortTile partner(boolean rear) {
        var socket = rear ? back : front;
        return socket == null ? null : socket.partner();
    }

    @Nullable DockingPortTile partner() {
        var peer = front.partner();
        return peer != null || back == null ? peer : back.partner();
    }

    boolean door() { return this instanceof DockingDoorTile; }
    boolean open() { return false; }
    List<BlockPos> aperture() { return List.of(); }

    boolean rotationLocked() { return door() || !rotationUnlocked; }

    boolean latchRotationLocked() {
        return front.locked() || back != null && back.locked();
    }

    boolean setRotationLocked(boolean locked) {
        if (!(level instanceof ServerLevel server) || door() && !locked) return false;
        if (rotationLocked() == locked) return true;
        rotationUnlocked = !locked;
        if (front.coupling != null && !front.coupling.refreshRotation(server)) {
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
        front.disconnect(server);
        if (back != null) back.disconnect(server);
    }

    static void finishTransfer(ServerSubLevel source, ServerSubLevel destination, Set<UUID> movedPlots) {
        for (var actor : source.getPlot().getBlockEntityActors()) {
            if (!(actor instanceof DockingPortTile port)) continue;
            port.front.finishTransfer(source.getLevel(), destination, movedPlots);
            if (port.back != null) port.back.finishTransfer(source.getLevel(), destination, movedPlots);
        }
    }

    @Override public void setRemoved() {
        if (front.coupling != null) front.coupling.suspend();
        if (back != null && back.coupling != null) back.coupling.suspend();
        super.setRemoved();
    }

    private void tick(ServerLevel server) {
        if (!powered()) {
            disconnect();
            return;
        }
        front.tick(server);
        if (back != null) back.tick(server);
        if (!front.free() && (back == null || !back.free())) return;
        if (Math.floorMod(server.getGameTime() + worldPosition.hashCode(), 4) != 0) return;
        var plot = plot();
        if (plot != null) findPartner(server, plot);
    }

    boolean restoreWorkshopLatch(DockingPortTile peer, boolean rear, boolean peerRear) {
        if (!(level instanceof ServerLevel server) || peer.level != server) return false;
        var a = rear ? back : front;
        var b = peerRear ? peer.back : peer.front;
        if (a == null || b == null) return false;
        if (a.partner() == peer && b.partner() == this) return true;
        if (!a.free() || !b.free()) return false;
        var plot = plot();
        var peerPlot = peer.plot();
        if (plot == null || peerPlot == null || plot == peerPlot) return false;
        ((DockingPortBlock)getBlockState().getBlock()).refreshPower(server, worldPosition, getBlockState());
        ((DockingPortBlock)peer.getBlockState().getBlock()).refreshPower(server, peer.worldPosition, peer.getBlockState());
        if (!powered() || !matching(peer)) return false;
        var link = new PortCoupling(a, plot, b, peerPlot, PortCoupling.relativeRotation(plot, peerPlot));
        if (!link.canRestore() || !link.lock(server)) return false;
        a.coupling = b.coupling = link;
        link.savePeers();
        return true;
    }

    private boolean matching(DockingPortTile peer) {
        return peer != this && peer.level == level && peer.powered()
            && peer.getBlockState().is(getBlockState().getBlock());
    }

    List<Socket> sockets() { return back == null ? List.of(front) : List.of(front, back); }

    @Override public void sable$physicsTick(ServerSubLevel plot, RigidBodyHandle body, double step) {
        front.pull(plot, body, step);
        if (back != null) back.pull(plot, body, step);
    }

    @Override public Iterable<SubLevel> sable$getConnectionDependencies() {
        if (!(level instanceof ServerLevel server) || !powered()) return List.of();
        var first = front.dependency(server);
        var second = back == null ? null : back.dependency(server);
        if (first == null) return second == null ? List.of() : List.of(second);
        return second == null || first == second ? List.of(first) : List.of(first, second);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (rotationUnlocked) tag.putBoolean("rotationUnlocked", true);
        front.save(tag, "dockedPeer");
        if (back != null) back.save(tag, "dockedRearPeer");
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        rotationUnlocked = !door() && tag.getBoolean("rotationUnlocked");
        front.load(tag.getCompound("dockedPeer"));
        if (back != null) back.load(tag.getCompound("dockedRearPeer"));
    }

    /** State belongs to a single mating plane, even when two joints share the same tile. */
    final class Socket {
        final boolean rear;
        private PortCoupling coupling;
        private Address savedPeer;
        private boolean peerRear;
        private Quaterniond savedRotation;
        private long resolveDeadline = Long.MIN_VALUE;

        Socket(boolean rear) { this.rear = rear; }

        DockingPortTile tile() { return DockingPortTile.this; }
        boolean free() { return coupling == null && savedPeer == null; }
        boolean locked() { return coupling != null && coupling.docked() && coupling.rotationLocked(); }
        @Nullable DockingPortTile partner() {
            return coupling != null && coupling.docked() ? coupling.other(tile()) : null;
        }

        Vector3d center(@Nullable ServerSubLevel plot) {
            var center = localCenter(rear);
            return plot == null ? center : plot.logicalPose().transformPosition(center);
        }

        // Two doors on opposite walls of a short cabin can both be in range.
        // The inside face must not claim a ship through the nearer doorway.
        private boolean behindDoor(double depth) {
            if (depth < .5) return false;
            var normal = side(rear);
            var origin = matingCenter(rear);
            for (double step = .5; step <= depth; step++) {
                var pos = BlockPos.containing(origin.relative(normal, step));
                if (level.hasChunkAt(pos) && level.getBlockState(pos).getBlock() instanceof DockingDoorBlock) return true;
            }
            return false;
        }

        private Socket reciprocal(ServerLevel server) {
            var peer = savedPeer.resolve(server);
            if (peer == null) return null;
            var socket = peerRear ? peer.back : peer.front;
            return socket != null && socket.peerRear == rear && address().equals(socket.savedPeer) ? socket : null;
        }

        @Nullable ServerSubLevel dependency(ServerLevel server) {
            if (savedPeer == null || savedPeer.plot == null) return null;
            var peer = reciprocal(server);
            return peer != null && matching(peer.tile()) ? peer.tile().plot() : null;
        }

        void disconnect(ServerLevel server) {
            if (coupling != null) coupling.release();
            else if (savedPeer != null) {
                var peer = reciprocal(server);
                if (peer != null) peer.clearPeer();
                clearPeer();
            }
        }

        void finishTransfer(ServerLevel server, ServerSubLevel destination, Set<UUID> movedPlots) {
            if (savedPeer == null || savedPeer.plot != null && movedPlots.contains(savedPeer.plot)) return;
            var copy = new Address(worldPosition, destination.getUniqueId()).resolve(destination.getLevel());
            disconnect(server);
            if (copy != null) {
                var socket = rear ? copy.back : copy.front;
                if (socket != null) socket.clearPeer();
            }
        }

        void tick(ServerLevel server) {
            if (coupling != null) {
                if (!coupling.valid()) coupling.suspend();
                else {
                    if (coupling.first == tile()) coupling.maintain(server);
                    return;
                }
            }
            if (savedPeer == null) return;
            var peer = savedPeer.resolve(server);
            if (peer == null) {
                if (resolveDeadline == Long.MIN_VALUE) resolveDeadline = server.getGameTime() + RESTORE_GRACE_TICKS;
                if (server.getGameTime() >= resolveDeadline && !savedPeer.waitingForPlot(server)) clearPeer();
                return;
            }
            var other = peerRear ? peer.back : peer.front;
            var plot = plot();
            var peerPlot = peer.plot();
            if (other == null || other.peerRear != rear || !address().equals(other.savedPeer)
                    || !matching(peer) || plot == peerPlot || center(plot).distanceSquared(other.center(peerPlot)) > .25) {
                disconnect(server);
                return;
            }
            if (plot == null || peerPlot != null && worldPosition.compareTo(peer.worldPosition) >= 0) return;
            var restored = new PortCoupling(this, plot, other, peerPlot, savedRotation);
            if (!restored.canRestore()) disconnect(server);
            else if (restored.lock(server)) coupling = other.coupling = restored;
        }

        void pull(ServerSubLevel plot, RigidBodyHandle body, double step) {
            if (coupling != null && coupling.first == tile()) coupling.pull(plot, body, step);
        }

        void savePeer(Socket peer, @Nullable Quaterniondc rotation) {
            savedPeer = peer.tile().address();
            peerRear = peer.rear;
            savedRotation = rotation == null ? null : new Quaterniond(rotation);
            resolveDeadline = Long.MIN_VALUE;
            setChanged();
        }

        void clearPeer() {
            if (savedPeer == null) return;
            savedPeer = null;
            peerRear = false;
            savedRotation = null;
            resolveDeadline = Long.MIN_VALUE;
            setChanged();
        }

        void forget(PortCoupling link) {
            if (coupling == link) coupling = null;
        }

        void save(CompoundTag tag, String key) {
            if (savedPeer == null) return;
            var peer = new CompoundTag();
            peer.putLong("pos", savedPeer.pos.asLong());
            if (peerRear) peer.putBoolean("rear", true);
            if (savedPeer.plot != null) peer.putUUID("plot", savedPeer.plot);
            if (savedRotation != null) {
                var rotation = new ListTag();
                rotation.add(DoubleTag.valueOf(savedRotation.x));
                rotation.add(DoubleTag.valueOf(savedRotation.y));
                rotation.add(DoubleTag.valueOf(savedRotation.z));
                rotation.add(DoubleTag.valueOf(savedRotation.w));
                peer.put("rotation", rotation);
            }
            tag.put(key, peer);
        }

        void load(CompoundTag peer) {
            savedPeer = peer.contains("pos", Tag.TAG_LONG)
                ? new Address(BlockPos.of(peer.getLong("pos")), peer.hasUUID("plot") ? peer.getUUID("plot") : null) : null;
            peerRear = peer.getBoolean("rear");
            savedRotation = null;
            var rotation = peer.getList("rotation", Tag.TAG_DOUBLE);
            if (savedPeer != null && rotation.size() == 4) {
                var relative = new Quaterniond(rotation.getDouble(0), rotation.getDouble(1), rotation.getDouble(2), rotation.getDouble(3));
                if (relative.isFinite() && Math.abs(relative.lengthSquared() - 1) < .01) savedRotation = relative.normalize();
            }
            resolveDeadline = Long.MIN_VALUE;
        }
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

    private void findPartner(ServerLevel level, ServerSubLevel plot) {
        var container = SubLevelContainer.getContainer(level);
        if (container == null) return;
        var center = front.center(plot);
        var facing = worldFacing(plot);
        if (!center.isFinite() || !facing.isFinite()) return;
        // One spatial query covers both planes. A middle door can acquire both joints in this pass.
        var forward = front.free() ? new Search(front, center, facing) : null;
        var reverse = back != null && back.free() ? new Search(back, back.center(plot), new Vector3d(facing).negate()) : null;
        var search = new BoundingBox3d(center.x, center.y, center.z, center.x, center.y, center.z);
        if (reverse != null) search.expandTo(reverse.center.x, reverse.center.y, reverse.center.z);
        search.expand(CAPTURE_RANGE);
        for (var subLevel : container.queryIntersecting(search)) {
            if (!(subLevel instanceof ServerSubLevel other) || other == plot || other.isRemoved()) continue;
            for (var actor : other.getPlot().getBlockEntityActors()) {
                if (!(actor instanceof DockingPortTile peer) || !peer.getBlockState().is(getBlockState().getBlock())) continue;
                if (forward != null) forward.consider(peer, other);
                if (reverse != null) reverse.consider(peer, other);
            }
        }
        for (int x = SectionPos.posToSectionCoord(search.minX); x <= SectionPos.posToSectionCoord(search.maxX); x++) {
            for (int z = SectionPos.posToSectionCoord(search.minZ); z <= SectionPos.posToSectionCoord(search.maxZ); z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null || container.inBounds(chunk.getPos())) continue;
                for (var tile : chunk.getBlockEntities().values()) {
                    if (!(tile instanceof DockingPortTile peer) || !peer.getBlockState().is(getBlockState().getBlock())) continue;
                    if (forward != null) forward.consider(peer, null);
                    if (reverse != null) reverse.consider(peer, null);
                }
            }
        }
        if (forward != null) forward.capture(plot);
        if (reverse != null) reverse.capture(plot);
    }

    private final class Search {
        final Socket socket;
        final Vector3d center;
        final Vector3d facing;
        double nearest = CAPTURE_RANGE * CAPTURE_RANGE;
        Socket peer;
        ServerSubLevel plot;

        Search(Socket socket, Vector3d center, Vector3d facing) {
            this.socket = socket;
            this.center = center;
            this.facing = facing;
        }

        void consider(DockingPortTile candidate, @Nullable ServerSubLevel other) {
            if (candidate == DockingPortTile.this || candidate.isRemoved()) return;
            var opposite = candidate.worldFacing(other);
            if (!opposite.isFinite()) return;
            double dot = opposite.dot(facing);
            var target = candidate.front;
            if (dot > .25 && candidate.back != null) {
                target = candidate.back;
                opposite.negate();
            } else if (dot >= -.25) return;
            var difference = target.center(other).sub(center);
            double distance = difference.lengthSquared();
            if (!Double.isFinite(distance) || distance >= nearest || difference.dot(facing) < -.125
                    || difference.dot(opposite) > .125) return;
            if (door() && (socket.behindDoor(difference.dot(facing)) || target.behindDoor(-difference.dot(opposite)))) return;
            // A closer, unpowered door still physically blocks capture through its rim.
            if (!target.free() || !candidate.powered()) {
                if (!door()) return;
                peer = null;
            } else peer = target;
            nearest = distance;
            plot = other;
        }

        void capture(ServerSubLevel source) {
            if (peer == null || !peer.free()) return;
            socket.coupling = peer.coupling = new PortCoupling(socket, source, peer, plot, null);
        }
    }
}
