package space.sableorbit;

import com.hbm.tileentity.network.TileEntityPylonBase;
import com.ntmspace.orbit.Propulsion;
import com.ntmspace.tileentity.station.TileEntityOrbitalStation;
import com.ntmspace.tileentity.station.TileEntityOrbitalStationComputer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/** Membership follows the loaded block-entity map. Power, alignment and latch state are always read live. */
public record ChunkEquipment(List<TileEntityOrbitalStation> ports, List<Propulsion> engines,
                             List<TileEntityPylonBase> pylons, List<TileEntityOrbitalStationComputer> computers,
                             List<BlockEntity> docks) {
    public interface Access {
        ChunkEquipment sableorbits$equipment();
    }

    static ChunkEquipment of(LevelChunk chunk) {
        return ((Access) chunk).sableorbits$equipment();
    }

    public static ChunkEquipment scan(LevelChunk chunk) {
        var ports = new ArrayList<TileEntityOrbitalStation>();
        var engines = new ArrayList<Propulsion>();
        var pylons = new ArrayList<TileEntityPylonBase>();
        var computers = new ArrayList<TileEntityOrbitalStationComputer>();
        var docks = new ArrayList<BlockEntity>();
        for (var tile : chunk.getBlockEntities().values()) {
            if (tile instanceof TileEntityOrbitalStation port) ports.add(port);
            if (tile instanceof Propulsion engine) engines.add(engine);
            if (tile instanceof TileEntityPylonBase pylon) pylons.add(pylon);
            if (tile instanceof TileEntityOrbitalStationComputer computer) computers.add(computer);
            if (tile instanceof DockingPortTile || tile instanceof AeronauticsDock) docks.add(tile);
        }
        return new ChunkEquipment(List.copyOf(ports), List.copyOf(engines), List.copyOf(pylons),
            List.copyOf(computers), List.copyOf(docks));
    }
}
