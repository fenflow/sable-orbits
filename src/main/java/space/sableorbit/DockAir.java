package space.sableorbit;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.ntmspace.atmosphere.AtmosphereBlob;
import com.ntmspace.atmosphere.AtmosphereHandler;
import com.ntmspace.atmosphere.AtmosphereProvider;
import com.ntmspace.tileentity.TileEntityAirPump;
import net.minecraft.core.BlockPos;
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
    private final List<BlockPos> insideA, insideB;
    private final List<DockingDoorTile> doors;
    private final List<SharedVent> passages = new ArrayList<>();
    private AtmosphereBlob sourceA, sourceB;
    private SharedVent extension;

    DockAir(ServerLevel level, List<BlockPos> insideA, List<BlockPos> insideB, List<DockingDoorTile> doors) {
        this.level = level;
        this.insideA = insideA;
        this.insideB = insideB;
        this.doors = doors;
    }

    public interface Supply {
        void sableorbits$adjustVolume(int delta);
    }

    boolean allow() {
        var left = source(insideA);
        var right = source(insideB);
        if (left != sourceA || right != sourceB) {
            disconnect();
            // A former downstream room can disappear while detaching a branch.
            // Never let two relays keep each other alive without a pump.
            if (!live(left) || !live(right)) return false;
            sourceA = left;
            sourceB = right;
            subscribe(left);
            subscribe(right);
        }
        if (left == null && right == null) return true;

        if (!connect(insideA, left, right) || !connect(insideB, right, left)) {
            disconnect();
            return false;
        }
        if (passages.isEmpty()) {
            for (int i = 0; i < doors.size(); i++) {
                var cells = doors.get(i).aperture();
                // Where both ends have a vent, each supplies its nearest half.
                var supply = right == null || left != null && i < (doors.size() + 1) / 2 ? left : right;
                passages.add(new SharedVent(level, cells.getFirst(), pump(supply), cells));
            }
        }
        return true;
    }

    private static TileEntityAirPump pump(AtmosphereBlob room) {
        return room.provider() instanceof SharedVent relay ? relay.pump : (TileEntityAirPump)room.provider();
    }

    private static boolean live(AtmosphereBlob room) {
        return room == null || !(room.provider() instanceof SharedVent relay) || relay.blob == room;
    }

    private AtmosphereBlob source(List<BlockPos> inside) {
        AtmosphereBlob indirect = null;
        for (var room : AtmosphereHandler.blobsOf(level)) {
            // A pump may supply several stations. Only an actual cabin at this
            // mouth can relay it, never this link's own output or a door aperture.
            if (room.provider() instanceof SharedVent relay) {
                if (relay == extension || !relay.passage.isEmpty() || relay.blob != room) continue;
            } else if (!(room.provider() instanceof TileEntityAirPump)) continue;
            var pump = pump(room);
            if (pump.isRemoved() || pump.getLevel() != level || pump.getFluidType() != Fluids.OXYGEN) continue;
            int radius = pump.getMaxBlobRadius() + 4;
            if (inside.getFirst().distSqr(room.getRootPosition()) > radius * radius || room.getBlobSize() == 0) continue;
            for (var cell : inside) if (room.contains(cell)) {
                if (room.provider() == pump) return room;
                if (indirect == null) indirect = room;
                break;
            }
        }
        return indirect;
    }

    private boolean connect(List<BlockPos> inside, AtmosphereBlob local, AtmosphereBlob remote) {
        var air = local;
        if (air == null) {
            BlockPos root = null;
            for (var cell : inside) {
                // NTM treats unloaded chunks as sealed during flood fill. They
                // are not evidence of a physical end wall on a bare plot.
                if (!level.hasChunkAt(cell)) return false;
                if (!AtmosphereBlob.isBlockSealed(level, cell)) {
                    root = cell;
                    break;
                }
            }
            // A flush wall encloses the aperture itself, with no cabin beyond.
            if (root == null) {
                if (extension != null) disconnectOutput();
                return true;
            }
            if (extension == null) extension = new SharedVent(level, root, pump(remote), List.of());
            air = extension.blob;
        }
        if (air == null || air.getBlobSize() == 0) return false;
        // A partition across the mouth must not hide a second, leaking compartment.
        for (var cell : inside) {
            if (!level.hasChunkAt(cell) || !air.contains(cell) && !AtmosphereBlob.isBlockSealed(level, cell)) return false;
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
        passages.forEach(SharedVent::close);
        passages.clear();
    }

    // Revoke descendants immediately on undock, breach or a change of supply.
    // Only room outputs can feed another link. Walk them without recursion.
    private void disconnectOutput() {
        var pending = new ArrayDeque<SharedVent>();
        pending.add(extension);
        extension = null;
        while (!pending.isEmpty()) {
            var room = pending.removeFirst();
            room.close();
            for (var link : List.copyOf(room.consumers)) {
                if (link.extension != null) {
                    pending.add(link.extension);
                    link.extension = null;
                }
                link.detachInputs();
            }
        }
    }

    public static final class SharedVent implements AtmosphereProvider {
        private final ServerLevel level;
        private final BlockPos root;
        private final TileEntityAirPump pump;
        private final List<BlockPos> passage;
        private final Set<DockAir> consumers;
        private AtmosphereBlob blob;
        private int charged;
        private boolean closed;

        private SharedVent(ServerLevel level, BlockPos root,
                           TileEntityAirPump pump, List<BlockPos> passage) {
            this.level = level;
            this.root = root;
            this.pump = pump;
            this.passage = passage;
            consumers = passage.isEmpty() ? new HashSet<>() : Set.of();
            AtmosphereHandler.registerAtmosphere(this);
        }

        private void close() {
            AtmosphereHandler.unregisterAtmosphere(this);
            closed = true;
            blob = null;
            refreshVolume();
        }

        public List<BlockPos> passage() { return passage; }

        // Account once when the native flood changes, not on every pressure
        // query for every resident and aperture linked to the same pump.
        public void refreshVolume() {
            int size = blob == null ? 0 : blob.getBlobSize();
            if (size == charged) return;
            ((Supply)pump).sableorbits$adjustVolume(size - charged);
            charged = size;
        }
        @Override public Level atmosphereLevel() { return level; }
        @Override public BlockPos getRootPosition() { return root; }
        @Override public int getMaxBlobRadius() { return passage.isEmpty() ? pump.getMaxBlobRadius() : 0; }
        @Override public FluidType getFluidType() { return pump.getFluidType(); }
        @Override public double getFluidPressure() {
            return blob == null || pump.isRemoved() || pump.getLevel() != level ? 0 : pump.getFluidPressure();
        }
        @Override public void consume(int amount) { pump.consume(amount); }
        @Override public void produce(int amount) { pump.produce(amount); }
        @Override public void onBlobCreated(AtmosphereBlob room) {
            if (closed) return;
            blob = room;
            refreshVolume();
        }
    }
}
