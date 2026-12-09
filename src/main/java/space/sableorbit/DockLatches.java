package space.sableorbit;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.StreamSupport;

final class DockLatches {
    record Connection(ServerSubLevel peer, boolean latched) {}

    static boolean latchedToAnotherStation(ServerSubLevel root, List<ServerSubLevel> parts) {
        var checked = new HashSet<>(parts);
        var pending = new ArrayDeque<>(parts);
        while (!pending.isEmpty()) {
            var plot = pending.removeFirst();
            for (var holder : plot.getPlot().getLoadedChunks()) for (var actor : ChunkEquipment.of(holder.getChunk()).docks()) {
                var connection = connection(plot, actor);
                if (connection == null || !connection.latched() || !checked.add(connection.peer())) continue;
                var peer = Stations.info(connection.peer());
                if (peer.hasUUID("root") && !root.getUniqueId().equals(peer.getUUID("root"))) return true;
                pending.addLast(connection.peer());
            }
        }
        return false;
    }

    static Connection connection(ServerSubLevel plot, Object actor) {
        if (actor instanceof DockingPortTile port && !port.isRemoved()) {
            var partner = port.partner();
            var peerPlot = partner == null ? null : partner.plot();
            if (peerPlot != null) return new Connection(peerPlot, true);
            // A reciprocal saved link can exist while Sable is rebuilding the joint after load.
            // It is only a restoration hint. An unlatched port cannot authorize a departure.
            for (var saved : port.sable$getConnectionDependencies()) {
                if (saved instanceof ServerSubLevel peer) return new Connection(peer, false);
            }
        }
        if (actor instanceof AeronauticsDock dock && actor instanceof BlockEntity tile && !tile.isRemoved()) {
            var other = reciprocal(plot, tile, dock);
            if (other instanceof AeronauticsDock peer
                    && Sable.HELPER.getContaining(plot.getLevel(), other.getBlockPos()) instanceof ServerSubLevel otherPlot) {
                boolean latched = dock.sableorbits$locked() && peer.sableorbits$locked()
                    && (dock.sableorbits$hasJoint() || peer.sableorbits$hasJoint());
                return new Connection(otherPlot, latched);
            }
        }
        return null;
    }

    private static BlockEntity reciprocal(ServerSubLevel plot, BlockEntity tile, AeronauticsDock dock) {
        var peerPos = dock.sableorbits$peerPosition();
        var peerId = dock.sableorbits$peerPlot();
        if (peerPos == null || peerId == null) return null;
        var container = SubLevelContainer.getContainer(plot.getLevel());
        if (!(container.getSubLevel(peerId) instanceof ServerSubLevel peer) || peer.isRemoved()) return null;
        var chunkPos = new ChunkPos(peerPos);
        if (!peer.getPlot().contains(chunkPos)) return null;
        var chunk = peer.getPlot().getChunk(peer.getPlot().toLocal(chunkPos));
        var other = chunk == null ? null : chunk.getBlockEntity(peerPos);
        if (!(other instanceof AeronauticsDock mate) || other.isRemoved()) return null;
        return plot.getUniqueId().equals(mate.sableorbits$peerPlot()) && tile.getBlockPos().equals(mate.sableorbits$peerPosition())
            ? other : null;
    }

    static void finishTransfer(ServerSubLevel source, ServerSubLevel destination, Set<UUID> movedPlots) {
        DockingPortTile.finishTransfer(source, destination, movedPlots);
        var actors = StreamSupport.stream(source.getPlot().getBlockEntityActors().spliterator(), false).toList();
        for (var actor : actors) {
            if (!(actor instanceof AeronauticsDock dock) || !(actor instanceof BlockEntity tile)
                    || dock.sableorbits$peerPosition() == null) continue;
            var peerPlot = dock.sableorbits$peerPlot();
            if (peerPlot != null && movedPlots.contains(peerPlot)) continue;
            var other = reciprocal(source, tile, dock);
            dock.sableorbits$release(other != null);
            if (other instanceof AeronauticsDock mate) {
                mate.sableorbits$release(true);
                other.setChanged();
            }
            var copy = destination.getLevel().getBlockEntity(tile.getBlockPos());
            if (copy instanceof AeronauticsDock moved) {
                moved.sableorbits$release(false);
                copy.setChanged();
            }
        }
    }
}
