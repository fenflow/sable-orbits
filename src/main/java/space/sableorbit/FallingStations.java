package space.sableorbit;

import com.hbm.config.WorldConfig;
import com.hbm.entity.projectile.EntityMeteor;
import com.hbm.handler.BossSpawnHandler;
import com.ntmspace.orbit.Orbit;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class FallingStations {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "sableorbits");
    static final Supplier<EntityType<FallingStation>> TYPE = ENTITIES.register("falling_station", () ->
        EntityType.Builder.<FallingStation>of(FallingStation::new, MobCategory.MISC)
            .sized(2, 2).fireImmune().clientTrackingRange(16).updateInterval(2).build("sableorbits:falling_station"));
    private static final ThreadLocal<ResourceLocation> pendingHull = new ThreadLocal<>();

    static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }

    static void tick(ServerLevel level) {
        if (level.getGameTime() % 20 != 0 || level.players().isEmpty() || !WorldConfig.enableMeteorStrikes
            || WorldConfig.meteorStrikeChance <= 0 || Orbit.inOrbit(level)) return;
        var body = Orbit.bodyOf(level);
        if (body == null || !level.dimension().equals(Orbit.levelOf(body))) return;
        // A separate roll at the configured meteor strike rate, independent of showers.
        if (level.random.nextInt(Math.max(1, WorldConfig.meteorStrikeChance / 20)) != 0) return;
        var player = level.players().get(level.random.nextInt(level.players().size()));
        if (player.isAlive() && !player.isSpectator()) {
            StationStructures.pick(level, body.name, StationStructures.Kind.FALLING).ifPresent(id -> strike(player, id));
        }
    }

    static FallingStation strike(ServerPlayer player, ResourceLocation hull) {
        pendingHull.set(hull);
        try {
            // NTM resolves armor mods and nearby charm pedestals and applies the safe flight vector.
            return (FallingStation) BossSpawnHandler.strike(player.serverLevel(), player);
        } finally {
            pendingHull.remove();
        }
    }

    public static EntityMeteor takePendingHull(Level level) {
        var hull = pendingHull.get();
        if (hull == null) return null;
        pendingHull.remove();
        var station = new FallingStation(TYPE.get(), level);
        station.setTemplate(hull);
        return station;
    }
}
