package space.sableorbit;

import com.hbm.api.fluidmk2.FluidGraph;
import com.hbm.api.fluidmk2.IFluidPipeMK2;
import com.hbm.api.fluidmk2.IFluidProviderMK2;
import com.hbm.blocks.network.BlockFluidDuct;
import com.hbm.capability.CapRole;
import com.hbm.capability.NativeContacts;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.ntmspace.orbit.OrbitalStation;
import com.ntmspace.orbit.Propulsion;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Quotes missile fuel and plans the withdrawals for NTM's validated departure. */
public final class MissileFuel {
    // A null buffer represents the solid engine's charge store.
    private static final FluidTankNTM[] SOLID_CHARGE = {null};
    record Row(FluidType fluid, long required, long available, long missing) {}
    record Plan(List<Row> rows, Runnable debit) {}

    private static final class Budget {
        final Set<Edge> sources = new HashSet<>();
        long required;
        long missing;

        Row row(FluidType fluid) {
            long available = 0;
            for (var source : sources) {
                long capacity = source.remaining + source.reverse.remaining;
                available += Math.min(capacity, Long.MAX_VALUE - available);
            }
            return new Row(fluid, required, available, missing);
        }
    }

    private interface Source {
        long available();
        void take(long amount);
    }

    private record EngineBuffer(EngineTile engine, FluidTankNTM tank) implements Source {
        public long available() { return tank == null ? engine.solidFuel() : tank.getFill(); }
        public void take(long amount) {
            if (tank == null) engine.consumeSolid((int)amount);
            else {
                tank.setFill(tank.getFill() - (int)amount);
                engine.setChanged();
            }
        }
    }

    private record Magazine(SolidFuselageTile tank) implements Source {
        public long available() { return tank.charge(); }
        public void take(long amount) { tank.consumeCharge((int)amount); }
    }

    private record Provider(IFluidProviderMK2 tank, FluidType fluid, int pressure) implements Source {
        public long available() { return tank.getFluidAvailable(fluid, pressure); }
        public void take(long amount) {
            tank.useUpFluid(fluid, pressure, amount);
            if (tank instanceof BlockEntity tile) tile.setChanged();
        }
    }

    // Standard NeoForge tanks, including Create's multiblock tank, expose one shared inventory identity.
    private record ForgeTank(FluidTank tank, FluidType fluid) implements Source {
        public long available() { return tank.drain(new FluidStack(fluid.getFluid(), Integer.MAX_VALUE), FluidAction.SIMULATE).getAmount(); }
        public void take(long amount) { tank.drain(new FluidStack(fluid.getFluid(), (int)amount), FluidAction.EXECUTE); }
    }

    public static boolean payForDeparture(ServerLevel level, OrbitalStation station) {
        if (!OrbitSpaces.isolated(level)) return true;
        var engines = station.engines().stream().filter(EngineTile.class::isInstance).map(EngineTile.class::cast)
            .sorted(Comparator.comparing(EngineTile::getBlockPos)).toList();
        if (engines.isEmpty()) return true;
        var owner = Hooks.travelRoot(level, station);
        if (owner == null) return false;
        var plan = new MissileFuel(Flight.group(owner));
        for (var engine : engines) {
            for (var buffer : buffers(engine)) {
                long missing = plan.reserve(level, engine, buffer, engine.transferCost(), null);
                if (missing > 0) {
                    var message = Component.literal("Missile thruster needs " + missing);
                    if (buffer == null) message.append(" more solid propellant charge.");
                    else message.append(" mB more ").append(buffer.getFluid().getDisplayName()).append(".");
                    engine.transferError(message);
                    station.errorsAt.add(engine.getBlockPos());
                    station.errorTimer = 100;
                    return false;
                }
            }
        }
        plan.debit();
        return true;
    }

    private void debit() {
        for (var entry : debits.entrySet()) {
            long amount = entry.getValue().reverse.remaining;
            if (amount > 0) entry.getKey().take(amount);
        }
    }

    private final Map<Source, Edge> debits = new LinkedHashMap<>();
    private final Node sink = new Node();
    private final Set<ServerSubLevel> parts;

    private MissileFuel(List<ServerSubLevel> parts) {
        this.parts = Set.copyOf(parts);
    }

    static List<Row> preview(ServerLevel level, Map<EngineTile, Integer> costs) {
        if (costs.isEmpty() || !(Sable.HELPER.getContaining(level, costs.keySet().iterator().next().getBlockPos()) instanceof ServerSubLevel part))
            return List.of();
        var root = Stations.root(part);
        return preview(level, Flight.group(root == null ? part : root), costs);
    }

    static List<Row> preview(ServerLevel level, List<ServerSubLevel> parts, Map<EngineTile, Integer> costs) {
        return plan(level, parts, costs).rows();
    }

    static Plan plan(ServerLevel level, List<ServerSubLevel> parts, Map<EngineTile, Integer> costs) {
        var plan = new MissileFuel(parts);
        var budgets = new LinkedHashMap<FluidType, Budget>();
        for (var engine : costs.keySet().stream().sorted(Comparator.comparing(EngineTile::getBlockPos)).toList()) {
            int cost = costs.get(engine);
            for (var buffer : buffers(engine)) {
                var fluid = buffer == null ? null : buffer.getDeclaredFluid();
                var budget = budgets.computeIfAbsent(fluid, key -> new Budget());
                budget.required += cost;
                budget.missing += plan.reserve(level, engine, buffer, cost, budget);
            }
        }
        var rows = budgets.entrySet().stream().map(entry -> entry.getValue().row(entry.getKey())).toList();
        return new Plan(rows, plan::debit);
    }

    private static FluidTankNTM[] buffers(EngineTile engine) {
        var tanks = engine.getAllTanks();
        return tanks.length == 0 ? SOLID_CHARGE : tanks;
    }

    private long reserve(ServerLevel level, EngineTile engine, FluidTankNTM buffer, long needed, Budget budget) {
        var demand = new Node();
        var own = new EngineBuffer(engine, buffer);
        var sources = new LinkedHashSet<Source>();
        sources.add(own);
        if (budget != null || own.available() < needed) {
            if (buffer == null) {
                sources.addAll(connected(level, engine, null, 0));
            } else {
                for (var fluid : propellants(buffer))
                    sources.addAll(connected(level, engine, fluid, buffer.getPressure()));
            }
        }
        for (var source : sources) {
            var debit = debits.computeIfAbsent(source, key -> link(new Node(), sink, key.available()));
            link(demand, debit.reverse.to, needed);
            if (budget != null) budget.sources.add(debit);
        }
        while (needed > 0) {
            long allocated = allocate(demand, needed);
            if (allocated == 0) break;
            needed -= allocated;
        }
        return needed;
    }

    static FluidType[] propellants(FluidTankNTM buffer) {
        // An occupied HBM tank can only accept its actual resource. An empty tank
        // offers its configured connection types, which include tag equivalents unless pinned.
        return buffer.getFill() > 0 ? new FluidType[]{buffer.getFluid()} : buffer.connectionTypes();
    }

    private record Contact(BlockPos pos, Direction face) {}

    private boolean ownContact(ServerLevel level, BlockPos pos) {
        return Sable.HELPER.getContaining(level, pos) instanceof ServerSubLevel part && parts.contains(part);
    }

    private Set<Source> connected(ServerLevel level, EngineTile engine, FluidType fluid, int pressure) {
        var pending = new ArrayDeque<Contact>();
        for (var cell : engine.cells()) {
            if (!level.hasChunkAt(cell) || !(level.getBlockEntity(cell) instanceof EngineTile section)) continue;
            for (var face : Direction.values()) {
                var master = fluid == null ? section.solidInlet(face) : section.fluidInlet(face);
                if (master == engine) pending.add(new Contact(cell.relative(face), face.getOpposite()));
            }
        }
        var seen = new HashSet<Contact>();
        var traversed = new HashSet<BlockPos>();
        var sources = new LinkedHashSet<Source>();
        var graph = fluid == null ? null : FluidGraph.get(level);
        while (!pending.isEmpty()) {
            var port = pending.removeFirst();
            var pos = port.pos();
            // HBM ducts can link across hulls. Only the initiating station pays for departure.
            if (!seen.add(port) || !ownContact(level, pos) || !level.hasChunkAt(pos)) continue;
            var tile = level.getBlockEntity(pos);
            if (graph != null && (tile instanceof IFluidPipeMK2 || level.getBlockState(pos).getBlock() instanceof BlockFluidDuct)) {
                long key = pos.asLong();
                var data = graph.dataAt(key);
                if (data != null && data.carries(fluid) && (port.face() == null || graph.isOpenAt(key, port.face()))
                        && traversed.add(pos)) {
                    for (var face : Direction.values()) if (graph.isOpenAt(key, face))
                        pending.addLast(new Contact(pos.relative(face), face.getOpposite()));
                    var node = graph.getNode(key);
                    if (node != null && node.hasRemoteLinks()) for (long remote : node.remoteLinks)
                        if (graph.isMember(node.net, remote)) pending.addLast(new Contact(BlockPos.of(remote), null));
                }
                continue;
            }
            if (port.face() == null) continue;
            if (tile instanceof FuselageTile section && section.isEnd(port.face())) {
                var tank = section.master();
                if (tank == null || !ownContact(level, tank.getBlockPos()) || !tank.canExport()) continue;
                if (fluid == null && tank instanceof SolidFuselageTile magazine) sources.add(new Magazine(magazine));
                if (fluid != null && !section.canConnect(fluid, com.hbm.lib.ForgeDirection.getOrientation(port.face()))) continue;
                if ((fluid == null) != (tank instanceof SolidFuselageTile)) continue;
                if (tank.canReceive() && traversed.add(tank.getBlockPos())) {
                    for (var exit : tank.endPorts()) pending.addLast(new Contact(exit.target(), exit.targetFace()));
                }
            }
            if (fluid == null || tile instanceof Propulsion) continue;
            var user = NativeContacts.fluidAt(level, pos, port.face(), fluid, CapRole.FLUID_OUT);
            if (user instanceof IFluidProviderMK2 provider && !(provider instanceof Propulsion)) {
                if (!(provider instanceof BlockEntity owner) || ownContact(level, owner.getBlockPos()))
                    sources.add(new Provider(provider, fluid, pressure));
            } else if (user == null && fluid.getFluid() != null && !(tile instanceof com.hbm.api.fluidmk2.IFluidUserMK2)
                    && level.getCapability(Capabilities.FluidHandler.BLOCK, pos, port.face()) instanceof FluidTank tank) {
                sources.add(new ForgeTank(tank, fluid));
            }
        }
        return sources;
    }

    // Each tank has one debit edge. Reverse edges let a later engine use a shared
    // tank when an earlier engine could instead draw the same fluid from a private supply.
    private static final class Node { final List<Edge> edges = new ArrayList<>(); }
    private static final class Edge {
        final Node to;
        long remaining;
        Edge reverse;
        Edge(Node to, long remaining) { this.to = to; this.remaining = remaining; }
    }
    private static Edge link(Node from, Node to, long capacity) {
        var forward = new Edge(to, capacity);
        var reverse = new Edge(from, 0);
        forward.reverse = reverse;
        reverse.reverse = forward;
        from.edges.add(forward);
        to.edges.add(reverse);
        return forward;
    }
    private long allocate(Node demand, long limit) {
        var via = new HashMap<Node, Edge>();
        var queue = new ArrayDeque<Node>();
        queue.add(demand);
        via.put(demand, null);
        while (!queue.isEmpty() && !via.containsKey(sink)) {
            for (var edge : queue.remove().edges) {
                if (edge.remaining <= 0 || via.containsKey(edge.to)) continue;
                via.put(edge.to, edge);
                queue.add(edge.to);
            }
        }
        if (!via.containsKey(sink)) return 0;
        for (Node at = sink; at != demand; at = via.get(at).reverse.to)
            limit = Math.min(limit, via.get(at).remaining);
        for (Node at = sink; at != demand; at = via.get(at).reverse.to) {
            var edge = via.get(at);
            edge.remaining -= limit;
            edge.reverse.remaining += limit;
        }
        return limit;
    }
}
