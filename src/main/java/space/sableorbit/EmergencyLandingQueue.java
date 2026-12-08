package space.sableorbit;

import com.ntmspace.orbit.StationData;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;

public final class EmergencyLandingQueue {
    static final String KEY = "pendingDescent";

    private EmergencyLandingQueue() {}

    static boolean pending(ServerSubLevel root) {
        if (root == null) return false;
        var tag = Stations.info(root);
        if (tag.getBoolean(KEY)) return true;
        if (!tag.hasUUID("root") || !tag.getUUID("root").equals(root.getUniqueId())) return false;
        var entry = address(root.getLevel().getServer(), tag.getInt("x"), tag.getInt("z"));
        return entry.hasUUID("id") && entry.getUUID("id").equals(root.getUniqueId()) && recorded(entry);
    }

    static void mark(ServerSubLevel root) {
        var tag = Stations.info(root);
        var station = Stations.nativeStation(root);
        if (station == null || (tag.getBoolean(KEY) && !station.hasStation)) return;

        tag.putBoolean(KEY, true);
        // Keep the native disk and body for the eventual transfer. The native sky also checks hasStation.
        station.hasStation = false;
        StationData.get(root.getLevel().getServer()).setDirty();
        StationLife.repairVisits(root.getLevel());
        Rendezvous.saveRoot(root);
    }

    static void clearLandingTag(CompoundTag tag) {
        tag.remove(KEY);
    }

    static boolean recorded(CompoundTag address) {
        return address.getCompound("rootState").getBoolean(KEY);
    }

    public static boolean reservesAddress(MinecraftServer server, int gridX, int gridZ) {
        return recorded(address(server, gridX, gridZ));
    }

    private static CompoundTag address(MinecraftServer server, int gridX, int gridZ) {
        return OrbitSpaces.data(server).addresses.getCompound(gridX + "," + gridZ);
    }

    static void restore(MinecraftServer server) {
        // A world interrupted between the two saved-data writes may have an active native record.
        var data = StationData.get(server);
        for (var station : data.getStations()) {
            if (station.hasStation && reservesAddress(server, station.dX, station.dZ)) {
                station.hasStation = false;
                data.setDirty();
            }
        }
    }
}
