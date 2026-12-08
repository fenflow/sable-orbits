package space.sableorbit;

import com.hbm.sound.ModSounds;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

import java.util.List;

final class EmergencyDescent {
    static final int COUNTDOWN = 300;
    private static final String DESCENT = "sableorbits_emergency_descent";
    private static final String TICKET = "emergency_descent";
    // NTM meteors descend at 2.5 blocks per game tick. Sable uses blocks per second.
    private static final double TERMINAL_SPEED = 50;
    private static final int MAX_DESCENT_TICKS = 600;
    private static final int CREW_LANDING_RADIUS = 384;
    private static final double[] TERRAIN_PROBES = {.5, .1, .9};

    record Plan(Vec3 offset, Vector3d velocity) {}

    static Plan plan(ServerLevel surface, List<ServerSubLevel> group, boolean crewed) {
        var witness = groundedPlayer(surface);
        if (witness == null && !crewed) return null;
        var bounds = worldBounds(group.getFirst().boundingBox());
        for (int index = 1; index < group.size(); index++)
            bounds = bounds.minmax(worldBounds(group.get(index).boundingBox()));
        double radius = Math.hypot(bounds.getXsize(), bounds.getZsize()) * .5;
        double start = surface.getMaxBuildHeight() + 12;
        if (witness != null) {
            var nearby = nearPlayer(witness, bounds, radius, start);
            if (nearby != null || !crewed) return nearby;
        }
        return nearSpawn(surface, bounds, radius, start);
    }

    private static ServerPlayer groundedPlayer(ServerLevel surface) {
        ServerPlayer selected = null;
        int eligible = 0;
        for (var player : surface.players()) {
            if (player.isAlive() && !player.isSpectator() && player.onGround() && !player.getAbilities().flying
                    && !player.isPassenger() && Sable.HELPER.getTrackingOrVehicleSubLevel(player) == null
                    && surface.random.nextInt(++eligible) == 0) {
                selected = player;
            }
        }
        return selected;
    }

    private static Plan nearPlayer(ServerPlayer witness, AABB bounds, double radius, double start) {
        var surface = witness.serverLevel();
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = surface.random.nextDouble() * Math.TAU;
            double directionX = Math.cos(angle);
            double directionZ = Math.sin(angle);
            // Try closer sites when the witness is near the world border.
            double distance = radius + (attempt < 8 ? 48 : 12) + surface.random.nextDouble() * 24;
            double x = witness.getX() + directionX * distance;
            double z = witness.getZ() + directionZ * distance;
            double drift = attempt < 8 ? 5 : 0;
            double clearance = radius + 2 + drift * (start - surface.getMinBuildHeight()) / TERMINAL_SPEED;
            if (fits(surface, x, z, clearance))
                return approach(bounds, x, z, start, directionX * drift, directionZ * drift);
        }
        return null;
    }

    private static Plan nearSpawn(ServerLevel surface, AABB bounds, double radius, double start) {
        var border = surface.getWorldBorder();
        var spawn = surface.getSharedSpawnPos();
        double clearance = radius + 2;
        double minX = border.getMinX() + clearance;
        double maxX = border.getMaxX() - clearance;
        double minZ = border.getMinZ() + clearance;
        double maxZ = border.getMaxZ() - clearance;
        if (minX >= maxX || minZ >= maxZ) return null;
        double centerX = Mth.clamp(spawn.getX() + .5, minX, maxX);
        double centerZ = Mth.clamp(spawn.getZ() + .5, minZ, maxZ);
        minX = Math.max(minX, centerX - CREW_LANDING_RADIUS);
        maxX = Math.min(maxX, centerX + CREW_LANDING_RADIUS);
        minZ = Math.max(minZ, centerZ - CREW_LANDING_RADIUS);
        maxZ = Math.min(maxZ, centerZ + CREW_LANDING_RADIUS);
        for (int attempt = 0; attempt < 12; attempt++) {
            double x = Mth.lerp(surface.random.nextDouble(), minX, maxX);
            double z = Mth.lerp(surface.random.nextDouble(), minZ, maxZ);
            if (fits(surface, x, z, clearance) && hasSurface(surface, Mth.floor(x), Mth.floor(z)))
                return approach(bounds, x, z, start, 0, 0);
        }
        return null;
    }

    private static boolean fits(ServerLevel surface, double x, double z, double clearance) {
        return surface.getWorldBorder().isWithinBounds(x - clearance, z - clearance)
            && surface.getWorldBorder().isWithinBounds(x + clearance, z + clearance)
            && !Sable.HELPER.isInPlotGrid(surface, BlockPos.containing(x, 0, z));
    }

    private static boolean hasSurface(ServerLevel surface, int x, int z) {
        var chunks = surface.getChunkSource();
        var loaded = chunks.getChunkNow(x >> 4, z >> 4);
        int height = loaded == null
            ? chunks.getGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, surface, chunks.randomState())
            : loaded.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) + 1;
        return height > surface.getMinBuildHeight();
    }

    private static Plan approach(AABB bounds, double x, double z, double start, double velocityX, double velocityZ) {
        var center = bounds.getCenter();
        return new Plan(new Vec3(x - center.x, start - bounds.minY, z - center.z),
            new Vector3d(velocityX, -TERMINAL_SPEED, velocityZ));
    }

    private static AABB worldBounds(BoundingBox3dc box) {
        return new AABB(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
    }

    static void begin(List<ServerSubLevel> group, Vector3d velocity, List<ServerPlayer> crew) {
        var level = group.getFirst().getLevel();
        var plots = SubLevelContainer.getContainer(level);
        for (var part : group) {
            var body = RigidBodyHandle.of(part);
            if (body == null || !body.isValid()) continue;
            part.getUserDataTag().putLong(DESCENT, level.getGameTime() + MAX_DESCENT_TICKS);
            plots.addForceLoadTicket(part, Stations.TICKET, TICKET);
            body.addLinearAndAngularVelocity(new Vector3d(velocity).sub(body.getLinearVelocity()), new Vector3d());
        }
        var initialDeckMotion = new Vec3(velocity.x / 20, velocity.y / 20, velocity.z / 20);
        for (var player : crew) {
            if (player.serverLevel() != level || player.isPassenger()) continue;
            // Players use blocks per tick. Match the first deck step on the server and client.
            Flight.beginDescent(player, initialDeckMotion);
        }
    }

    static boolean tick(ServerSubLevel part) {
        var tag = part.getUserDataTag();
        if (tag == null || !tag.contains(DESCENT)) return false;
        var level = part.getLevel();
        var body = RigidBodyHandle.of(part);
        if (body == null || !body.isValid() || level.getGameTime() >= tag.getLong(DESCENT)
                || part.boundingBox().maxY() < level.getMinBuildHeight()) {
            finish(part);
            return true;
        }
        double verticalSpeed = body.getLinearVelocity().y();
        if (verticalSpeed < -TERMINAL_SPEED) {
            body.addLinearAndAngularVelocity(new Vector3d(0, -TERMINAL_SPEED - verticalSpeed, 0), new Vector3d());
            verticalSpeed = -TERMINAL_SPEED;
        }
        var impact = verticalSpeed <= 0 ? impactPoint(part, verticalSpeed) : null;
        if (impact != null) {
            // A downward step at meteor speed can cross a terrain collider before Sable resolves it.
            // Stop at the swept contact and leave the existing body in Sable's physics pipeline.
            if (verticalSpeed < -1 || part.boundingBox().minY() < impact.y) {
                var pose = part.logicalPose();
                var supported = new Vector3d(pose.position()).add(0, impact.y - part.boundingBox().minY() + .03, 0);
                body.teleport(supported, pose.orientation());
                pose.position().set(supported);
                part.forceUpdateGlobalBounds();
                part.updateLastPose();
                body.addLinearAndAngularVelocity(new Vector3d(body.getLinearVelocity()).negate(), new Vector3d());
            }
            finish(part);
            level.playSound(null, impact.x, impact.y, impact.z, ModSounds.OLD_EXPLOSION.get(), SoundSource.BLOCKS, 9F, .8F);
            particles(level, ParticleTypes.POOF, impact.x, impact.y, impact.z, 32, 3, .65, .09);
            particles(level, ParticleTypes.LARGE_SMOKE, impact.x, impact.y, impact.z, 12, 1.6, .6, .04);
            return true;
        }
        if (verticalSpeed < -12 && level.getGameTime() % 2 == 0) {
            var box = part.boundingBox();
            double x = (box.minX() + box.maxX()) * .5;
            double y = box.maxY();
            double z = (box.minZ() + box.maxZ()) * .5;
            double spread = Math.clamp(Math.max(box.maxX() - box.minX(), box.maxZ() - box.minZ()) * .18, .35, 5);
            particles(level, ParticleTypes.FLAME, x, y, z, 9, spread, .45, .02);
            particles(level, ParticleTypes.LARGE_SMOKE, x, y, z, 5, spread, .55, .02);
        }
        return true;
    }

    private static void particles(ServerLevel level, ParticleOptions particle, double x, double y, double z,
                                  int count, double spread, double rise, double speed) {
        for (var player : level.players()) {
            if (player.distanceToSqr(x, y, z) <= 256 * 256)
                level.sendParticles(player, particle, true, x, y, z, count, spread, rise, spread, speed);
        }
    }

    private static Vec3 impactPoint(ServerSubLevel part, double verticalSpeed) {
        var level = part.getLevel();
        var box = part.boundingBox();
        double bottom = box.minY();
        double nextBottom = bottom + verticalSpeed / 20 - .12;
        int minY = Math.max(level.getMinBuildHeight(), Mth.floor(nextBottom));
        int maxY = Math.min(level.getMaxBuildHeight() - 1, Mth.floor(bottom + .12));
        if (minY > maxY) return null;
        var chunks = level.getChunkSource();
        var block = new BlockPos.MutableBlockPos();
        Vec3 highest = null;
        for (double xFraction : TERRAIN_PROBES) {
            double sampleX = Mth.lerp(xFraction, box.minX(), box.maxX());
            int x = Mth.floor(sampleX);
            for (double zFraction : TERRAIN_PROBES) {
                double sampleZ = Mth.lerp(zFraction, box.minZ(), box.maxZ());
                int z = Mth.floor(sampleZ);
                var chunk = chunks.getChunkNow(x >> 4, z >> 4);
                if (chunk == null || chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) < minY) continue;
                for (int y = maxY; y >= minY; y--) {
                    block.set(x, y, z);
                    var state = chunk.getBlockState(block);
                    if (state.isAir()) continue;
                    var shape = state.getCollisionShape(level, block);
                    if (shape.isEmpty()) continue;
                    for (var collision : shape.toAabbs()) {
                        double top = y + collision.maxY;
                        if (sampleX < x + collision.minX || sampleX > x + collision.maxX
                                || sampleZ < z + collision.minZ || sampleZ > z + collision.maxZ
                                || top < nextBottom || top > bottom + 1
                                || (highest != null && top <= highest.y)) continue;
                        highest = new Vec3(sampleX, top, sampleZ);
                    }
                }
            }
        }
        return highest;
    }

    private static void finish(ServerSubLevel part) {
        part.getUserDataTag().remove(DESCENT);
        SubLevelContainer.getContainer(part.getLevel()).removeForceLoadTicket(part, Stations.TICKET, TICKET);
    }
}
