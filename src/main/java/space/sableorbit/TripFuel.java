package space.sableorbit;

import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.ntmspace.fluid.trait.FT_Rocket;
import com.ntmspace.orbit.OrbitalStation;
import com.ntmspace.tileentity.station.TileEntityMachineHTR3;
import com.ntmspace.tileentity.station.TileEntityMachineHTRF4;
import com.ntmspace.tileentity.station.TileEntityMachineHTRNeo;
import com.ntmspace.tileentity.station.TileEntityMachineLPW2Space;
import com.ntmspace.tileentity.station.TileEntityStationPropulsionCreative;
import com.ntmspace.tileentity.station.TileEntityXenonThruster;
import com.ntmspace.world.SolarSystem;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only transfer costs. NTM's canPerformBurn writes to the live engine and station. */
final class TripFuel {
    record Row(Component name, String unit, long required, long available, long missing) {}
    record Quote(List<Row> rows, Component note) {}
    private record Resource(Component name, String unit) {}

    private static final Resource POWER = new Resource(Component.literal("Power"), "HE");
    private static final Resource PLASMA = new Resource(Component.literal("Plasma energy"), "TU");
    private static final Resource SOLID = new Resource(Component.literal("Solid propellant"), "charge");

    private final Map<Resource, Row> rows = new LinkedHashMap<>();

    static Quote preview(ServerSubLevel root, SolarSystem.Body destination) {
        var station = Stations.nativeStation(root);
        if (station == null || station.orbiting == null || destination == null)
            return new Quote(List.of(), Component.literal("Route unavailable."));
        var topology = new FlightTopology(root.getLevel());
        var parts = Flight.group(root, false, topology);
        var installed = StationThrusters.installed(parts, topology);
        var aligned = StationThrusters.alignedDirectional(installed);
        var engines = installed.stream().filter(thruster -> !thruster.directional() || aligned.contains(thruster))
            .map(StationThrusters.Thruster::engine).distinct().toList();
        if (engines.isEmpty()) return new Quote(List.of(), Component.literal("No transfer thrusters."));

        // OrbitalStation.canTravel divides the ship mass using single-precision thrust in registration order.
        float totalThrust = 0;
        for (var engine : engines) totalThrust += engine.getThrust();
        double deltaV = SolarSystem.getDeltaVBetween(station.orbiting, destination);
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
                    // Both native powerCost methods multiply as ints before widening to long.
                    costs.add(POWER, Math.max(0, cost * 5_000), thruster.getPower());
                }
                case TileEntityMachineHTRF4 thruster -> {
                    int cost = costs.tanks(thruster.tanks, mass, deltaV);
                    costs.add(POWER, Math.max(0, cost * 250_000), thruster.getPower());
                }
                case TileEntityMachineHTRNeo thruster -> {
                    costs.add(PLASMA, SolarSystem.getFuelCost(deltaV, mass, 250), thruster.plasmaEnergySync);
                    costs.add(POWER, thruster.getMaxPower(), thruster.getPower());
                    if (!thruster.isCool()) note = Component.literal("Thruster coolant loop offline.");
                }
                case TileEntityStationPropulsionCreative ignored -> {}
                default -> note = Component.literal("Fuel cost unavailable for an installed thruster.");
            }
        }
        for (var row : MissileFuel.preview(root.getLevel(), parts, missiles)) {
            var resource = row.fluid() == null ? SOLID : new Resource(row.fluid().getDisplayName(), "mB");
            costs.add(resource, row.required(), row.available(), row.missing());
        }
        if (costs.rows.isEmpty() && note == null) note = Component.literal("No fuel required.");
        return new Quote(List.copyOf(costs.rows.values()), note);
    }

    private int tanks(FluidTankNTM[] tanks, int mass, double deltaV) {
        var rocket = tanks[0].getTankType().getTrait(FT_Rocket.class);
        int cost = SolarSystem.getFuelCost(deltaV, mass, rocket == null ? 300 : rocket.getISP());
        for (var tank : tanks) add(new Resource(tank.getTankType().getDisplayName(), "mB"), cost, tank.getFill());
        return cost;
    }

    private void add(Resource resource, long required, long available) {
        add(resource, required, available, Math.max(0, required - available));
    }

    private void add(Resource resource, long required, long available, long missing) {
        // Sum individual shortfalls. Surplus in one engine may be unreachable from another.
        var row = new Row(resource.name(), resource.unit(), required, available, missing);
        rows.merge(resource, row, (a, b) -> new Row(a.name(), a.unit(), a.required() + b.required(),
            a.available() + Math.min(b.available(), Long.MAX_VALUE - a.available()), a.missing() + b.missing()));
    }
}
