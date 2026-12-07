package space.sableorbit;

import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.ntmspace.fluid.trait.FT_Rocket;
import com.ntmspace.orbit.OrbitalStation;
import com.ntmspace.tileentity.station.TileEntityMachineHTR3;
import com.ntmspace.tileentity.station.TileEntityMachineHTRNeo;
import com.ntmspace.tileentity.station.TileEntityMachineLPW2Space;
import com.ntmspace.tileentity.station.TileEntityStationPropulsionCreative;
import com.ntmspace.tileentity.station.TileEntityXenonThruster;
import com.ntmspace.world.SolarSystem;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Shares the fuel calculation between read-only quotes and the staged rendezvous debit. */
final class TripFuel {
    private static final double RENDEZVOUS_DELTA_V = 100;
    record Row(Component name, String unit, long required, long available, long missing) {}
    record Quote(List<Row> rows, Component note) {}
    record RendezvousQuote(Quote quote, boolean ready) {}
    private record Resource(Component name, String unit) {}
    private record Plan(RendezvousQuote result, List<Runnable> debits) {}

    private static final Resource POWER = new Resource(Component.literal("Power"), "HE");
    private static final Resource PLASMA = new Resource(Component.literal("Plasma energy"), "TU");
    private static final Resource SOLID = new Resource(Component.literal("Solid propellant"), "charge");

    private final Map<Resource, Row> rows = new LinkedHashMap<>();
    private final List<Runnable> debits = new ArrayList<>();

    static Quote preview(ServerSubLevel root, SolarSystem.Body destination) {
        var station = Stations.nativeStation(root);
        if (station == null || station.orbiting == null || destination == null)
            return new Quote(List.of(), Component.literal("Route unavailable."));
        var topology = new FlightTopology(root.getLevel());
        var parts = Flight.group(root, false, topology);
        return plan(parts, topology, SolarSystem.getDeltaVBetween(station.orbiting, destination), false).result().quote();
    }

    static RendezvousQuote rendezvousPreview(ServerSubLevel root) {
        var topology = new FlightTopology(root.getLevel());
        return rendezvousPreview(Flight.group(root, false, topology), topology);
    }

    static RendezvousQuote rendezvousPreview(List<ServerSubLevel> parts, FlightTopology topology) {
        return plan(parts, topology, RENDEZVOUS_DELTA_V, true).result();
    }

    static void payForRendezvous(List<ServerSubLevel> stagedGuest) {
        var topology = new FlightTopology(stagedGuest.getFirst().getLevel());
        var plan = plan(stagedGuest, topology, RENDEZVOUS_DELTA_V, true);
        if (!plan.result().ready())
            throw new IllegalStateException("Rendezvous propulsion changed during transfer " + plan.result().quote());
        plan.debits().forEach(Runnable::run);
    }

    private static Plan plan(List<ServerSubLevel> parts, FlightTopology topology, double deltaV, boolean rendezvous) {
        var installed = StationThrusters.installed(parts, topology);
        var aligned = StationThrusters.alignedDirectional(installed);
        var engines = installed.stream().filter(thruster -> !thruster.directional() || aligned.contains(thruster))
            .map(StationThrusters.Thruster::engine).distinct().toList();

        // OrbitalStation.canTravel divides the ship mass using single-precision thrust in registration order.
        float totalThrust = 0;
        for (var engine : engines) totalThrust += engine.getThrust();
        if (!(totalThrust > 0) || !Float.isFinite(totalThrust)) {
            var note = Component.literal(rendezvous ? "Rendezvous requires working thrusters." : "No transfer thrusters.");
            return new Plan(new RendezvousQuote(new Quote(List.of(), note), false), List.of());
        }

        var costs = new TripFuel();
        var missiles = new LinkedHashMap<EngineTile, Integer>();
        Component note = null;
        for (var engine : engines) {
            int mass = Math.round(OrbitalStation.SHIP_MASS * (engine.getThrust() / totalThrust));
            switch (engine) {
                case EngineTile missile -> {
                    int cost = missile.transferCost(mass, deltaV);
                    if (cost >= 0) missiles.put(missile, cost);
                    else note = Component.literal("Missile thruster fuel cost unavailable.");
                }
                case TileEntityMachineHTR3 thruster -> costs.tanks(thruster.tanks, mass, deltaV);
                case TileEntityMachineLPW2Space thruster -> costs.tanks(thruster.tanks, mass, deltaV);
                case TileEntityXenonThruster thruster -> {
                    int cost = costs.tanks(thruster.tanks, mass, deltaV);
                    // The native powerCost multiplies as ints before widening to long.
                    long power = Math.max(0, cost * 5_000);
                    costs.add(POWER, power, thruster.getPower(), () -> thruster.setPower(thruster.getPower() - power));
                }
                case TileEntityMachineHTRNeo thruster -> {
                    int plasma = SolarSystem.getFuelCost(deltaV, mass, 250);
                    costs.add(PLASMA, plasma, rendezvous ? thruster.plasmaEnergy : thruster.plasmaEnergySync, () -> {
                        thruster.plasmaEnergy -= plasma;
                        thruster.plasmaEnergySync = thruster.plasmaEnergy;
                    });
                    long power = thruster.getMaxPower();
                    costs.add(POWER, power, thruster.getPower(), () -> thruster.setPower(thruster.getPower() - power));
                    if (!thruster.isCool()) note = Component.literal("Thruster coolant loop offline.");
                }
                case TileEntityStationPropulsionCreative ignored -> {}
                default -> note = Component.literal("Fuel cost unavailable for an installed thruster.");
            }
            if (rendezvous && !(engine instanceof EngineTile)) costs.debits.add(engine.getBlockEntity()::setChanged);
        }
        var missilePlan = MissileFuel.plan(parts.getFirst().getLevel(), parts, missiles);
        for (var row : missilePlan.rows()) {
            var resource = row.fluid() == null ? SOLID : new Resource(row.fluid().getDisplayName(), "mB");
            costs.add(resource, row.required(), row.available(), row.missing());
        }
        costs.debits.add(missilePlan.debit());
        boolean ready = note == null && costs.rows.values().stream().noneMatch(row -> row.missing() > 0);
        if (costs.rows.isEmpty() && note == null) note = Component.literal("No fuel required.");
        return new Plan(new RendezvousQuote(new Quote(List.copyOf(costs.rows.values()), note), ready), costs.debits);
    }

    private int tanks(FluidTankNTM[] tanks, int mass, double deltaV) {
        var rocket = tanks[0].getTankType().getTrait(FT_Rocket.class);
        int cost = SolarSystem.getFuelCost(deltaV, mass, rocket == null ? 300 : rocket.getISP());
        for (var tank : tanks) add(new Resource(tank.getTankType().getDisplayName(), "mB"), cost, tank.getFill(),
            () -> tank.setFill(tank.getFill() - cost));
        return cost;
    }

    private void add(Resource resource, long required, long available, Runnable debit) {
        add(resource, required, available, Math.max(0, required - available));
        if (required > 0) debits.add(debit);
    }

    private void add(Resource resource, long required, long available, long missing) {
        // Sum individual shortfalls. Surplus in one engine may be unreachable from another.
        var row = new Row(resource.name(), resource.unit(), required, available, missing);
        rows.merge(resource, row, (a, b) -> new Row(a.name(), a.unit(), a.required() + b.required(),
            a.available() + Math.min(b.available(), Long.MAX_VALUE - a.available()), a.missing() + b.missing()));
    }
}
