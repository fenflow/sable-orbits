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

import java.util.ArrayList;
import java.util.List;

/** An open docking door links air volumes, never the two plots' storage coordinates. */
public final class DockAir {
    private DockAir() {}

    public interface Supply {
        void sableorbits$share(SharedVent vent, boolean connected);
    }

    static boolean allow(ServerLevel level, BlockPos a, List<BlockPos> insideA,
                         BlockPos b, List<BlockPos> insideB) {
        var left = source(level, insideA);
        var right = source(level, insideB);
        if (left == null && right == null) {
            disconnect(level, a);
            return true;
        }
        // A native vent can see only its own plot. Register a second, plot-local blob
        // for the far room, charging its volume and ongoing consumption to the real vent.
        if (!connect(level, a, b, insideA, left, right) || !connect(level, b, a, insideB, right, left)) {
            disconnect(level, a);
            return false;
        }
        return true;
    }

    private static TileEntityAirPump source(ServerLevel level, List<BlockPos> inside) {
        for (var room : AtmosphereHandler.blobsOf(level)) {
            if (!(room.provider() instanceof TileEntityAirPump pump) || pump.isRemoved()
                || pump.getFluidType() != Fluids.OXYGEN || room.getBlobSize() == 0) continue;
            int radius = pump.getMaxBlobRadius() + 4;
            if (inside.isEmpty() || inside.getFirst().distSqr(room.getRootPosition()) > radius * radius) continue;
            for (var cell : inside) if (room.contains(cell)) return pump;
        }
        return null;
    }

    private static boolean connect(ServerLevel level, BlockPos master, BlockPos peer, List<BlockPos> inside,
                                   TileEntityAirPump local, TileEntityAirPump remote) {
        var supply = local != null ? local : remote;
        SharedVent room = null;
        SharedVent passage = null;
        for (var blob : AtmosphereHandler.blobsOf(level)) {
            if (blob.provider() instanceof SharedVent vent && vent.master.equals(master)) {
                if (vent.passage.isEmpty()) room = vent;
                else passage = vent;
            }
        }
        if (room != null && (local != null || !room.matches(peer, supply))) {
            room.close();
            room = null;
        }
        if (local == null && room == null) {
            for (var cell : inside) {
                if (AtmosphereBlob.isBlockSealed(level, cell)) continue;
                room = new SharedVent(level, master, peer, cell, supply, List.of());
                break;
            }
        }
        var air = local != null ? local.blob() : room == null ? null : room.blob;
        if (air == null || air.getBlobSize() == 0) return false;
        // A partition across the mouth must not hide a second, leaking compartment.
        for (var cell : inside) {
            if (!air.contains(cell) && !AtmosphereBlob.isBlockSealed(level, cell)) return false;
        }
        if (passage != null && !passage.matches(peer, supply)) {
            passage.close();
            passage = null;
        }
        if (passage == null && level.getBlockEntity(master) instanceof DockingPortTile door) {
            var cells = door.aperture();
            if (!cells.isEmpty()) new SharedVent(level, master, peer, cells.getFirst(), supply, cells);
        }
        return true;
    }

    static void disconnect(ServerLevel level, BlockPos master) {
        List<SharedVent> remove = null;
        for (var room : AtmosphereHandler.blobsOf(level)) {
            if (room.provider() instanceof SharedVent vent && (master.equals(vent.master) || master.equals(vent.peer))) {
                if (remove == null) remove = new ArrayList<>(3);
                remove.add(vent);
            }
        }
        if (remove != null) remove.forEach(SharedVent::close);
    }

    public static final class SharedVent implements AtmosphereProvider {
        private final ServerLevel level;
        private final BlockPos master, peer, root;
        private final TileEntityAirPump pump;
        private final List<BlockPos> passage;
        private AtmosphereBlob blob;

        private SharedVent(ServerLevel level, BlockPos master, BlockPos peer, BlockPos root,
                           TileEntityAirPump pump, List<BlockPos> passage) {
            this.level = level;
            this.master = master;
            this.peer = peer;
            this.root = root;
            this.pump = pump;
            this.passage = passage;
            AtmosphereHandler.registerAtmosphere(this);
            ((Supply)pump).sableorbits$share(this, true);
        }

        private void close() {
            AtmosphereHandler.unregisterAtmosphere(this);
            ((Supply)pump).sableorbits$share(this, false);
            blob = null;
        }

        boolean matches(BlockPos other, TileEntityAirPump source) {
            return peer.equals(other) && source == pump;
        }

        public List<BlockPos> passage() { return passage; }
        public int volume() { return blob == null ? 0 : blob.getBlobSize(); }
        @Override public Level atmosphereLevel() { return level; }
        @Override public BlockPos getRootPosition() { return root; }
        @Override public int getMaxBlobRadius() { return passage.isEmpty() ? pump.getMaxBlobRadius() : 0; }
        @Override public FluidType getFluidType() { return pump.getFluidType(); }
        @Override public double getFluidPressure() {
            return pump.isRemoved() || pump.getLevel() != level ? 0 : pump.getFluidPressure();
        }
        @Override public void consume(int amount) { pump.consume(amount); }
        @Override public void produce(int amount) { pump.produce(amount); }
        @Override public void onBlobCreated(AtmosphereBlob room) { blob = room; }
    }
}
