package space.sableorbit;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.ntmspace.atmosphere.AtmosphereBlob;
import com.ntmspace.atmosphere.AtmosphereProvider;
import com.ntmspace.tileentity.TileEntityAirPump;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** One tunnel between two cabin mouths. Every relay draws directly from the original pump. */
public final class DockAir {
    private final ServerLevel level;
    private final DockAtmosphere atmosphere;
    private final List<BlockPos> insideA, insideB;
    private final List<DockingDoorTile> doors;
    private final List<SharedVent> passages = new ArrayList<>();
    private AtmosphereBlob sourceA, sourceB;
    private SharedVent extension;
    private boolean recheck;

    DockAir(ServerLevel level, List<BlockPos> insideA, List<BlockPos> insideB, List<DockingDoorTile> doors) {
        this.level = level;
        atmosphere = DockAtmosphere.of(level);
        this.insideA = insideA;
        this.insideB = insideB;
        this.doors = doors;
    }

    public interface Supply {
        void sableorbits$adjustVolume(int delta);
    }

    boolean needsCheck() {
        return recheck || extension != null && extension.fill.dirty();
    }

    boolean allow() {
        recheck = false;
        var left = atmosphere.source(insideA, extension);
        var right = atmosphere.source(insideB, extension);
        if (left != sourceA || right != sourceB) {
            disconnect();
            // A former downstream room can disappear while detaching a branch.
            if (!live(left) || !live(right)) return false;
            sourceA = left;
            sourceB = right;
            subscribe(left);
            subscribe(right);
        }
        if (left == null && right == null) return true;

        if (!connect(insideA, left, right) || !connect(insideB, right, left)) {
            closePassages();
            if (extension != null && extension.published) disconnectOutput();
            return false;
        }
        if (extension != null) extension.publish();
        if (passages.isEmpty()) {
            for (int i = 0; i < doors.size(); i++) {
                var cells = doors.get(i).aperture();
                // Where both ends have a vent, each supplies its nearest half.
                var supply = right == null || left != null && i < (doors.size() + 1) / 2 ? left : right;
                var passage = new SharedVent(this, cells.getFirst(), pump(supply), cells);
                passage.publish();
                passages.add(passage);
            }
        }
        return true;
    }

    private static TileEntityAirPump pump(AtmosphereBlob room) {
        return room.provider() instanceof SharedVent relay ? relay.pump : (TileEntityAirPump)room.provider();
    }

    private static boolean live(AtmosphereBlob room) {
        return room == null || !(room.provider() instanceof SharedVent relay) || relay.blob.getBlobSize() != 0;
    }

    private boolean connect(List<BlockPos> inside, AtmosphereBlob local, AtmosphereBlob remote) {
        if (local == null) {
            if (extension != null && !extension.fill.dirty()) return extension.fill.size() != 0;
            var previous = extension == null ? null : extension.fill.previousProof();
            var changed = extension == null ? null : extension.fill.changedCell();
            if (extension != null) disconnectOutput();
            BlockPos root = null;
            for (var cell : inside) {
                // An unloaded mouth is not a physical end wall on a bare plot.
                if (!level.hasChunkAt(cell)) return false;
                if (root == null && !AtmosphereBlob.isBlockSealed(level, cell)) root = cell;
            }
            if (root == null) {
                if (previous != null) previous.pressureLost(changed);
                return true;
            }
            extension = new SharedVent(this, root, pump(remote), List.of());
            extension.prove(inside, previous, changed);
            return extension.fill.size() != 0;
        }
        // A partition across the mouth must not hide a second, leaking compartment.
        for (var cell : inside) {
            if (!level.hasChunkAt(cell) || !local.contains(cell) && !AtmosphereBlob.isBlockSealed(level, cell)) return false;
        }
        return true;
    }

    private void subscribe(AtmosphereBlob source) {
        if (source != null && source.provider() instanceof SharedVent relay) relay.consumers.add(this);
    }

    private void unsubscribe(AtmosphereBlob source) {
        if (source != null && source.provider() instanceof SharedVent relay) relay.consumers.remove(this);
    }

    void disconnect() {
        detachInputs();
        if (extension != null) disconnectOutput();
    }

    private void detachInputs() {
        unsubscribe(sourceA);
        unsubscribe(sourceB);
        sourceA = sourceB = null;
        closePassages();
    }

    private void closePassages() {
        passages.forEach(SharedVent::close);
        passages.clear();
    }

    // Revoke descendants immediately, while retaining a dirty or failed proof until its next check.
    private void revokeConsumers(SharedVent source) {
        var queue = new ArrayDeque<SharedVent>();
        queue.add(source);
        while (!queue.isEmpty()) {
            var room = queue.removeFirst();
            for (var link : List.copyOf(room.consumers)) {
                if (link.extension != null) {
                    var next = link.extension;
                    link.extension = null;
                    next.close();
                    queue.add(next);
                }
                link.detachInputs();
            }
        }
    }

    private void disconnectOutput() {
        var room = extension;
        extension = null;
        room.close();
        revokeConsumers(room);
    }

    static final class SharedVent implements AtmosphereProvider {
        private final DockAir link;
        private BlockPos root;
        private final TileEntityAirPump pump;
        private final List<BlockPos> passage;
        private final Set<DockAir> consumers;
        final RoomBlob blob;
        private DockAtmosphere.Fill fill;
        private BlockPos breach;
        private Direction breachDirection;
        private int charged;
        boolean published;

        private SharedVent(DockAir link, BlockPos root, TileEntityAirPump pump, List<BlockPos> passage) {
            this.link = link;
            this.root = root;
            this.pump = pump;
            this.passage = passage;
            consumers = passage.isEmpty() ? new HashSet<>() : Set.of();
            blob = new RoomBlob(this);
        }

        private void close() {
            if (fill != null) fill.close();
            withdraw();
        }

        void invalidate() {
            withdraw();
            link.closePassages();
            link.revokeConsumers(this);
            link.recheck = true;
        }

        private void prove(List<BlockPos> mouth, DockAtmosphere.Fill previous, BlockPos changed) {
            fill = link.atmosphere.new Fill(this, mouth, previous, changed);
            fill.start();
        }

        boolean revalidate(List<BlockPos> mouth, BlockPos changed, Direction incoming) {
            BlockPos start = null;
            for (var cell : mouth) {
                if (!link.level.hasChunkAt(cell)) return false;
                if (start == null && !AtmosphereBlob.isBlockSealed(link.level, cell)) start = cell;
            }
            if (start == null) {
                fill.pressureLost(changed);
                return false;
            }
            var previous = fill;
            previous.close();
            root = start;
            blob.resetBounds();
            breach = incoming == null ? null : changed.immutable();
            breachDirection = incoming;
            // The old identity and charge survive if a small proof completes within its slice.
            prove(mouth, previous, changed);
            return fill.size() != 0;
        }

        void leaked() {
            if (breach == null) return;
            blob.decompress(breach, breachDirection);
            breach = null;
        }

        List<BlockPos> passage() { return passage; }
        boolean hasPump() { return !pump.isRemoved() && pump.getLevel() == link.level && pump.getFluidType() == Fluids.OXYGEN; }

        private void publish() {
            if (published) return;
            published = true;
            link.atmosphere.activate(this);
            refreshVolume();
        }

        private void withdraw() {
            if (!published) return;
            published = false;
            link.atmosphere.deactivate(this);
            refreshVolume();
        }

        private void refreshVolume() {
            int size = blob.getBlobSize();
            if (size == charged) return;
            ((Supply)pump).sableorbits$adjustVolume(size - charged);
            charged = size;
        }

        @Override public Level atmosphereLevel() { return link.level; }
        @Override public BlockPos getRootPosition() { return root; }
        @Override public int getMaxBlobRadius() { return passage.isEmpty() ? pump.getMaxBlobRadius() : 0; }
        @Override public FluidType getFluidType() { return pump.getFluidType(); }
        @Override public double getFluidPressure() { return blob.getBlobSize() == 0 || !hasPump() ? 0 : pump.getFluidPressure(); }
        @Override public void consume(int amount) { pump.consume(amount); }
        @Override public void produce(int amount) { pump.produce(amount); }

        @Override public void onBlobCreated(AtmosphereBlob room) {
            breach = null;
            refreshVolume();
            link.recheck = true;
        }
    }

    static final class RoomBlob extends AtmosphereBlob implements GravityFrame.RoomBounds {
        private final SharedVent vent;
        private BoundingBox3i bounds;

        private RoomBlob(SharedVent vent) {
            super(vent);
            this.vent = vent;
            resetBounds();
            for (var pos : vent.passage) include(pos);
        }

        void include(BlockPos pos) { bounds.expandTo(pos.getX(), pos.getY(), pos.getZ()); }
        void resetBounds() { bounds = new BoundingBox3i(vent.root, vent.root); }

        @Override public boolean contains(BlockPos pos) {
            if (!vent.published) return false;
            return vent.fill == null ? vent.passage.contains(pos) : vent.fill.contains(pos);
        }

        @Override public int getBlobSize() {
            if (!vent.published) return 0;
            return vent.fill == null ? vent.passage.size() : vent.fill.size();
        }

        @Override public Set<BlockPos> getLocations() {
            if (!vent.published) return Set.of();
            return Set.copyOf(vent.fill == null ? vent.passage : vent.fill.cells());
        }

        @Override public boolean sableorbits$intersectsRoomBounds(BlockPos min, BlockPos max) {
            return bounds.intersects(min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
        }
    }
}
