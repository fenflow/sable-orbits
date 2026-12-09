package space.sableorbit;

import com.hbm.lib.ForgeDirection;
import com.hbm.tileentity.MachineCore;
import com.ntmspace.orbit.OrbitalStation;
import com.ntmspace.orbit.Propulsion;
import com.ntmspace.tileentity.station.TileEntityMachineHTR3;
import com.ntmspace.tileentity.station.TileEntityMachineHTRNeo;
import com.ntmspace.tileentity.station.TileEntityMachineLPW2Space;
import com.ntmspace.tileentity.station.TileEntityXenonThruster;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import space.sableorbit.mixin.EquipmentAccess;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public final class StationThrusters {
    private static final double ALIGNMENT_DOT = Math.cos(Math.toRadians(1));

    public interface Alignment {
        boolean sableorbits$wrongDirection();
        void sableorbits$wrongDirection(boolean wrong);
    }

    record Thruster(Propulsion engine, ServerSubLevel plot) {
        boolean directional() { return engine instanceof Alignment || engine instanceof EngineTile; }

        Vec3 exhaustDirection() {
            var tile = engine.getBlockEntity();
            if (tile instanceof EngineTile missile)
                return plot.logicalPose().transformNormal(Vec3.atLowerCornerOf(missile.nozzle().getNormal())).normalize();
            // Xenon's nozzle follows the core facing. The other models use its clockwise quarter turn.
            var facing = MachineCore.facing(tile.getBlockState());
            var exhaust = tile instanceof TileEntityXenonThruster ? facing : facing.getRotation(ForgeDirection.UP);
            return plot.logicalPose().transformNormal(new Vec3(exhaust.offsetX, exhaust.offsetY, exhaust.offsetZ)).normalize();
        }
    }

    private record Heading(Vec3 exhaust, List<Thruster> engines) {}

    public static boolean burning(BlockEntity tile) {
        return switch (tile) {
            case EngineTile missile -> missile.transferBurn();
            case TileEntityXenonThruster thruster -> thruster.isOn;
            case TileEntityMachineHTR3 thruster -> thruster.isOn;
            case TileEntityMachineHTRNeo thruster -> thruster.isOn;
            case TileEntityMachineLPW2Space thruster -> thruster.isOn;
            case null, default -> false;
        };
    }

    static List<Thruster> installed(List<ServerSubLevel> parts, FlightTopology topology) {
        var thrusters = new ArrayList<Thruster>();
        for (var part : parts) for (var engine : topology.equipment(part).engines())
            thrusters.add(new Thruster(engine, part));
        return thrusters;
    }

    static Set<Thruster> alignedDirectional(List<Thruster> thrusters) {
        // In a tie, the lowest plot block position chooses the reference direction.
        var directional = thrusters.stream().filter(Thruster::directional)
            .sorted(Comparator.comparing(thruster -> thruster.engine().getBlockEntity().getBlockPos())).toList();
        var headings = new ArrayList<Heading>();
        Heading preferred = null;
        for (var thruster : directional) {
            var exhaust = thruster.exhaustDirection();
            Heading heading = null;
            for (var candidate : headings) {
                if (candidate.exhaust().dot(exhaust) >= ALIGNMENT_DOT) {
                    heading = candidate;
                    break;
                }
            }
            if (heading == null) {
                heading = new Heading(exhaust, new ArrayList<>());
                headings.add(heading);
            }
            heading.engines().add(thruster);
        }
        for (var heading : headings) {
            if (preferred == null || heading.engines().size() > preferred.engines().size()) preferred = heading;
        }
        return preferred == null ? Set.of() : Set.copyOf(preferred.engines());
    }

    static List<Propulsion> refresh(OrbitalStation station, List<Thruster> thrusters) {
        var engines = ((EquipmentAccess)(Object)station).sableorbits$engines();
        if (thrusters.isEmpty()) {
            if (!engines.isEmpty()) engines.clear();
            return List.of();
        }
        var aligned = alignedDirectional(thrusters);
        var eligible = new ArrayList<Propulsion>();
        boolean inBurn = station.state == OrbitalStation.StationState.LEAVING || station.state == OrbitalStation.StationState.TRANSFER;
        List<Propulsion> excludedBurns = List.of();
        for (var thruster : thrusters) {
            if (!thruster.directional()) {
                eligible.add(thruster.engine());
                continue;
            }
            boolean wrong = !aligned.contains(thruster);
            var tile = thruster.engine().getBlockEntity();
            if (tile instanceof Alignment alignment && alignment.sableorbits$wrongDirection() != wrong) {
                alignment.sableorbits$wrongDirection(wrong);
                thruster.plot().getLevel().getChunkSource().blockChanged(tile.getBlockPos());
            }
            // Preserve the departure burn if a plot turns during flight or is restored from a save.
            if (inBurn ? burning(tile) : !wrong) eligible.add(thruster.engine());
            if (wrong && station.state == OrbitalStation.StationState.ORBIT && burning(tile)) {
                if (excludedBurns.isEmpty()) excludedBurns = new ArrayList<>();
                excludedBurns.add(thruster.engine());
            }
        }
        // NTM distributes thrust in registration order. Preserve that order after replacements as well.
        if (!com.google.common.collect.Iterables.elementsEqual(engines, eligible)) {
            engines.clear();
            engines.addAll(eligible);
        }
        return excludedBurns;
    }
}
