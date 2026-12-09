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
    private final ServerLevel level;
    private final List<BlockPos> insideA, insideB;
    private final List<DockingDoorTile> doors;
    private final List<SharedVent> passages = new ArrayList<>();
    private TileEntityAirPump pumpA, pumpB;
    private SharedVent extension;

    DockAir(ServerLevel level, List<BlockPos> insideA, List<BlockPos> insideB, List<DockingDoorTile> doors) {
        this.level = level;
        this.insideA = insideA;
        this.insideB = insideB;
        this.doors = doors;
    }

    public interface Supply {
        void sableorbits$share(SharedVent vent, boolean connected);
    }

    boolean allow() {
        var left = source(insideA);
        var right = source(insideB);
        if (left != pumpA || right != pumpB) {
            disconnect();
            pumpA = left;
            pumpB = right;
        }
        if (left == null && right == null) return true;

        // Only the two free faces touch cabins. An intermediate plot has vacuum
        // on both sides of its own cells, even inside a pressurized passage.
        if (!connect(insideA, left, right) || !connect(insideB, right, left)) {
            disconnect();
            return false;
        }
        if (passages.isEmpty()) {
            for (int i = 0; i < doors.size(); i++) {
                var cells = doors.get(i).aperture();
                // Where both ends have a vent, each supplies its nearest half.
                var supply = right == null || left != null && i < (doors.size() + 1) / 2 ? left : right;
                passages.add(new SharedVent(level, cells.getFirst(), supply, cells));
            }
        }
        return true;
    }

    private TileEntityAirPump source(List<BlockPos> inside) {
        for (var room : AtmosphereHandler.blobsOf(level)) {
            if (!(room.provider() instanceof TileEntityAirPump pump) || pump.isRemoved()
                || pump.getFluidType() != Fluids.OXYGEN || room.getBlobSize() == 0) continue;
            int radius = pump.getMaxBlobRadius() + 4;
            if (inside.isEmpty() || inside.getFirst().distSqr(room.getRootPosition()) > radius * radius) continue;
            for (var cell : inside) if (room.contains(cell)) return pump;
        }
        return null;
    }

    private boolean connect(List<BlockPos> inside, TileEntityAirPump local, TileEntityAirPump remote) {
        if (local == null && extension == null) {
            for (var cell : inside) {
                if (AtmosphereBlob.isBlockSealed(level, cell)) continue;
                extension = new SharedVent(level, cell, remote, List.of());
                break;
            }
        }
        var air = local != null ? local.blob() : extension == null ? null : extension.blob;
        if (air == null || air.getBlobSize() == 0) return false;
        // A partition across the mouth must not hide a second, leaking compartment.
        for (var cell : inside) {
            if (!air.contains(cell) && !AtmosphereBlob.isBlockSealed(level, cell)) return false;
        }
        return true;
    }

    void disconnect() {
        if (extension != null) extension.close();
        extension = null;
        passages.forEach(SharedVent::close);
        passages.clear();
        pumpA = pumpB = null;
    }

    public static final class SharedVent implements AtmosphereProvider {
        private final ServerLevel level;
        private final BlockPos root;
        private final TileEntityAirPump pump;
        private final List<BlockPos> passage;
        private AtmosphereBlob blob;

        private SharedVent(ServerLevel level, BlockPos root,
                           TileEntityAirPump pump, List<BlockPos> passage) {
            this.level = level;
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

        public List<BlockPos> passage() { return passage; }
        public int volume() { return blob == null ? 0 : blob.getBlobSize(); }
        @Override public Level atmosphereLevel() { return level; }
        @Override public BlockPos getRootPosition() { return root; }
        @Override public int getMaxBlobRadius() { return passage.isEmpty() ? pump.getMaxBlobRadius() : 0; }
        @Override public FluidType getFluidType() { return pump.getFluidType(); }
        @Override public double getFluidPressure() {
            return blob == null || pump.isRemoved() || pump.getLevel() != level ? 0 : pump.getFluidPressure();
        }
        @Override public void consume(int amount) { pump.consume(amount); }
        @Override public void produce(int amount) { pump.produce(amount); }
        @Override public void onBlobCreated(AtmosphereBlob room) { blob = room; }
    }
}
