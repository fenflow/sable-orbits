package space.sableorbit;

import com.ntmspace.orbit.Orbit;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod("sableorbits")
public class SableOrbits {
    public SableOrbits(net.neoforged.bus.api.IEventBus bus) {
        ConsoleMenus.MENUS.register(bus);
        BasicStationComputer.register(bus);
        FallingStations.register(bus);
        StationBuilder.register(bus);
        StationSalvage.register(bus);
        Engines.register(bus);
        Fuselages.register(bus);
        DockingPorts.register(bus);
        SteelTethers.register(bus);
        Attitude.register(bus);
        GravityFrame.register(bus);
        LegacyCrew.register();
        FlightOccupants.register();
        OrbitHazards.register();
        LaunchMotion.TYPES.register(bus);
        bus.addListener(FlightVelocity::register);
        bus.addListener(Boarding::register);
        bus.addListener(EvaMove::register);
        EvaPunch.register(bus);
        bus.addListener(PinMenu.Submit::register);
        bus.addListener(PinMenu.Rename::register);
        bus.addListener(ConsoleTarget::register);
        bus.addListener(DerelictStatus::register);
        bus.addListener(RendezvousSky::register);
        NeoForge.EVENT_BUS.addListener(StationStructures::register);
        NeoForge.EVENT_BUS.addListener(StationLootContainers::preventLockedMining);
        NeoForge.EVENT_BUS.addListener(StationLootContainers::preventLockedBreak);
        NeoForge.EVENT_BUS.addListener(LooseStations::loggedOut);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) ->
            e.getServer().getPlayerList().getPlayers().forEach(LooseStations::remember));
        NeoForge.EVENT_BUS.addListener(StationAccess::placed);
        Stations.initialize();
        NeoForge.EVENT_BUS.addListener(Attitude::tick);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> {
            LooseStations.tick(e.getServer());
            StationLife.tick(e.getServer());
            DerelictStatus.tick(e.getServer());
            RendezvousSky.tick(e.getServer());
            OrbitSpaces.drainRetirements(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener(StationCommand::register);
        NeoForge.EVENT_BUS.addListener(Engines::place);
        NeoForge.EVENT_BUS.addListener(ReactionWheelBlock::place);
        NeoForge.EVENT_BUS.addListener(DockingPorts::place);
        NeoForge.EVENT_BUS.addListener(Fuselages::place);
        NeoForge.EVENT_BUS.addListener(Fuselages::tooltip);
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> {
            OrbitSpaces.restore(e.getServer());
            StationWorkshop.restoreRange(e.getServer());
            StationLootTables.migrateDrafts(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent e) -> {
            if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                Stations.forgetSky(player);
                LooseStations.forget(player);
                LegacyCrew.forget(player);
                StationLogin.forget(player);
                Boarding.forget(player);
                Spacewalk.forget(player);
                Attitude.reset(player);
                var previous = player.serverLevel().getServer().getLevel(e.getFrom());
                if (OrbitSpaces.isolated(player.level()) || (previous != null && OrbitSpaces.isolated(previous)))
                    player.getPersistentData().putLong("sableorbits_ordered_until", player.serverLevel().getServer().overworld().getGameTime() + 60);
                // Sable removal packets identify a plot by index only. The respawn packet
                // already clears the client container before its new dimension starts tracking.
                if (previous != null) for (var plot : Stations.loaded(previous))
                    plot.getTrackingPlayers().remove(player.getUUID());
            }
        });
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post e) -> {
            if (e.getLevel() instanceof ServerLevel level) {
                BlastPressure.tick(level);
                Stations.tick(level);
                FallingStations.tick(level);
            }
        });
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e) -> {
            if (e.getEntity() instanceof Player p && Orbit.inOrbit(p.level()) && e.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) e.setCanceled(true);
        });
    }
}
