package space.sableorbit;

import com.hbm.api.fluidmk2.IFluidPipeMK2;
import com.hbm.inventory.fluid.FluidType;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Finds a first hop for one unit of propellant, shared by liquid tanks and solid magazines. */
final class FuselageRemainderRoute {
    private static final int WORK_PER_TICK = 32;
    private static final int MAX_RETRY = 80;
    private static final class ModeChanges { long revision; }
    private static final WeakHashMap<ServerLevel, ModeChanges> modes = new WeakHashMap<>();
    private record Relay(FuselageTile tank, Relay parent, FuselageTile.Port incoming, FuselageTile firstHop, int depth) {}
    static final class Proof { boolean valid = true; }

    private static final class Search {
        final HashSet<FuselageTile> visited = new HashSet<>();
        final ArrayDeque<Relay> frontier = new ArrayDeque<>();
        int portIndex;
        Relay terminalRelay;
        FuselageTile.Port outlet;
        Relay checking;
        Proof proof;
    }

    long lastUsed = Long.MIN_VALUE;
    private long retryAt = Long.MIN_VALUE;
    private int delay = 10;
    private FluidType fluid;
    private int pressure;
    private Search search;
    private ModeChanges levelModes;
    private long searchedRevision;

    static void modeChanged(ServerLevel level) {
        var changes = modes.get(level);
        if (changes != null) changes.revision++;
    }

    FuselageTile advance(ServerLevel level, FuselageTile source, FluidType type, int tankPressure,
                         List<FuselageTile.AdjacentTank> adjacent) {
        long tick = level.getGameTime();
        if (lastUsed == tick) return null;
        lastUsed = tick;
        if (levelModes == null) {
            levelModes = modes.computeIfAbsent(level, ignored -> new ModeChanges());
            searchedRevision = levelModes.revision;
        }
        if (type != fluid || tankPressure != pressure) {
            search = null;
            retryAt = Long.MIN_VALUE;
            delay = 10;
            fluid = type;
            pressure = tankPressure;
        }
        if (search == null) {
            if (searchedRevision != levelModes.revision) {
                // A remote tank can become a sink while this source is in its idle backoff.
                searchedRevision = levelModes.revision;
                delay = 10;
            } else if (retryAt == Long.MIN_VALUE && Math.floorMod(tick + source.getBlockPos().asLong(), 10) != 0
                    || tick < retryAt) return null;
            search = new Search();
            search.visited.add(source);
            for (var contact : adjacent) {
                var next = contact.tank();
                if (relay(next) && search.visited.add(next))
                    search.frontier.add(new Relay(next, null, contact.port(), next, 1));
            }
        }
        for (int work = 0; work < WORK_PER_TICK; work++) {
            if (search.terminalRelay != null) {
                if (search.proof != null && !search.proof.valid) return retry(tick);
                var step = search.checking;
                if (step != null) {
                    if (!verifyHop(level, source, step)) return retry(tick);
                    search.checking = step.parent;
                    continue;
                }
                // The terminal can be any native receiver. Sample its demand again when moving the unit.
                if (!hasOutlet(level, search.terminalRelay, search.outlet)) return retry(tick);
                var first = search.terminalRelay.firstHop;
                search = null;
                retryAt = tick + 10;
                delay = 10;
                return first;
            }
            var head = search.frontier.peek();
            if (head == null) {
                search = null;
                retryAt = tick + delay;
                delay = Math.min(MAX_RETRY, delay * 2);
                return null;
            }
            if (head.tank.isRemoved() || search.portIndex >= head.tank.endPorts().size()) {
                search.frontier.removeFirst();
                search.portIndex = 0;
                continue;
            }
            var port = head.tank.endPorts().get(search.portIndex++);
            if (!level.hasChunkAt(port.target())) continue;
            var neighbor = level.getBlockEntity(port.target());
            if (neighbor instanceof FuselageTile section) {
                var next = section.endTank(port.targetFace());
                if (next == null || search.visited.contains(next)) continue;
                if (relay(next)) {
                    search.visited.add(next);
                    search.frontier.addLast(new Relay(next, head, port, head.firstHop, head.depth + 1));
                    continue;
                }
            }
            if (accepts(level, port, neighbor)) {
                search.terminalRelay = head;
                search.checking = head;
                search.outlet = port;
                if (head.depth + 1 > WORK_PER_TICK - work - 1) search.proof = new Proof();
            }
        }
        return null;
    }

    private FuselageTile retry(long tick) {
        search = null;
        delay = 10;
        retryAt = tick + delay;
        return null;
    }

    private boolean relay(FuselageTile tile) {
        return tile != null && tile.canReceive() && tile.canExport() && tile.hasRemainderSpace(fluid, pressure, true);
    }

    private boolean verifyHop(ServerLevel level, FuselageTile source, Relay step) {
        var port = step.incoming;
        if (!level.hasChunkAt(port.cell()) || !level.hasChunkAt(port.target())) return false;
        var from = step.parent == null ? source : step.parent.tank;
        if (!(level.getBlockEntity(port.cell()) instanceof FuselageTile out) || out.endTank(port.face()) != from
                || !(level.getBlockEntity(port.target()) instanceof FuselageTile in)
                || in.endTank(port.targetFace()) != step.tank || !relay(step.tank)) return false;
        // A long path can take several validation ticks. A changed tank, replaced section or
        // unloaded block invalidates a hop already checked. Completed searches release the proof.
        if (search.proof != null) {
            out.observeRoute(search.proof);
            in.observeRoute(search.proof);
            step.tank.observeRoute(search.proof);
        }
        return true;
    }

    private boolean hasOutlet(ServerLevel level, Relay relay, FuselageTile.Port port) {
        return level.hasChunkAt(port.cell()) && level.hasChunkAt(port.target())
            && level.getBlockEntity(port.cell()) instanceof FuselageTile out && out.endTank(port.face()) == relay.tank
            && accepts(level, port, level.getBlockEntity(port.target()));
    }

    private boolean accepts(ServerLevel level, FuselageTile.Port port, BlockEntity neighbor) {
        if (neighbor instanceof FuselageTile section) {
            var sink = section.endTank(port.targetFace());
            return sink != null && sink.canReceive() && !sink.canExport() && sink.hasRemainderSpace(fluid, pressure, false);
        }
        return !(neighbor instanceof IFluidPipeMK2) && (neighbor != null || !level.isEmptyBlock(port.target()))
            && FuselageTile.consumesRemainder(level, port.target(), port.targetFace(), neighbor, fluid, pressure);
    }
}
