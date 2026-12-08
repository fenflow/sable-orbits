package space.sableorbit;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.ntmspace.orbit.Orbit;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

final class StationCommand {
    static final String TEAM_COMMAND = "sableorbits-team";

    static void register(RegisterCommandsEvent event) {
        var station = Commands.literal("station");
        station.then(Commands.literal("list").executes(ctx -> {
            var roots=Rendezvous.stations(ctx.getSource().getServer());
            for (var root:roots) {
                var nativeStation=Stations.nativeStation(root);
                if(nativeStation!=null) ctx.getSource().sendSuccess(() -> Component.literal(nativeStation.name+"  "+nativeStation.orbiting.name+"  "+root.getUniqueId()),false);
            }
            return roots.size();
        }));
        station.then(Commands.literal("tp").then(Commands.argument("uuid",StringArgumentType.word())
            .suggests((ctx,b) -> {
                Rendezvous.stations(ctx.getSource().getServer()).forEach(s -> b.suggest(s.getUniqueId().toString()));
                return b.buildFuture();
            }).executes(ctx -> {
                var player=ctx.getSource().getPlayerOrException();
                for (var root:Rendezvous.stations(player.getServer()))
                    if(root.getUniqueId().toString().equals(StringArgumentType.getString(ctx,"uuid")) && board(player,root)) return 1;
                ctx.getSource().sendFailure(Component.literal("Station unavailable or no clear boarding position."));
                return 0;
            })));
        station.then(Commands.literal("event")
            .then(Commands.literal("loose").executes(ctx -> triggerEvent(ctx.getSource(), StationStructures.Kind.ORBITAL)))
            .then(Commands.literal("falling").executes(ctx -> triggerEvent(ctx.getSource(), StationStructures.Kind.FALLING))));
        station.then(StationWorkshop.command());
        event.getDispatcher().register(Commands.literal("sableorbits").requires(s -> s.hasPermission(2)).then(station));
        event.getDispatcher().register(Commands.literal(TEAM_COMMAND)
            .then(Commands.literal("accept").then(Commands.argument("station", UuidArgument.uuid())
                .executes(ctx -> answerInvitation(ctx.getSource(), UuidArgument.getUuid(ctx, "station"), true))))
            .then(Commands.literal("decline").then(Commands.argument("station", UuidArgument.uuid())
                .executes(ctx -> answerInvitation(ctx.getSource(), UuidArgument.getUuid(ctx, "station"), false)))));
    }

    private static int answerInvitation(CommandSourceStack source, UUID id, boolean accept) throws CommandSyntaxException {
        var player = source.getPlayerOrException();
        var container = SubLevelContainer.getContainer(player.serverLevel());
        if (container == null || !(container.getSubLevel(id) instanceof ServerSubLevel root) || !StationAccess.answer(player, root, accept))
            return fail(source, "No invitation is available here. Board the inviting station to respond.");
        source.sendSuccess(() -> Component.literal(accept ? "You joined the station team." : "You declined the station invitation."), false);
        return 1;
    }

    private static int triggerEvent(CommandSourceStack source, StationStructures.Kind kind) throws CommandSyntaxException {
        var player = source.getPlayerOrException();
        if (kind == StationStructures.Kind.FALLING && (!player.isAlive() || player.isSpectator())) {
            return fail(source, "Falling stations require a living player outside Spectator mode.");
        }

        var level = player.serverLevel();
        boolean inOrbit = Orbit.inOrbit(level);
        if (inOrbit && kind == StationStructures.Kind.FALLING) return fail(source, "Run this command on the planet's surface.");
        var body = inOrbit ? LooseStations.orbitingBody(player) : Orbit.bodyOf(level);
        if (body == null || (!inOrbit && !level.dimension().equals(Orbit.levelOf(body)))) {
            return fail(source, "Station events require a planet's surface or a stable orbit.");
        }

        if (kind == StationStructures.Kind.ORBITAL) {
            var selected = StationStructures.pickOrbital(level, body.name);
            if (selected.isEmpty()) return fail(source, "No orbital station designs for " + body.name + ".");
            var entry = selected.get();
            var hull = LooseStations.discover(level.getServer().overworld(), body, entry);
            if (hull == null) return fail(source, "The loose station could not be placed in orbit.");
            source.sendSuccess(() -> Component.literal("Spawned " + hull.getName() + " around " + body.name
                + " from " + entry.id() + " (" + hull.getUniqueId() + ")."), false);
        } else {
            var selected = StationStructures.pickFalling(level, body.name);
            if (selected.isEmpty()) return fail(source, "No falling wreck templates for " + body.name + ".");
            var template = selected.get();
            var falling = FallingStations.strike(player, template);
            if (falling == null) return fail(source, "A meteor charm blocked the falling station.");
            if (!falling.isAddedToLevel()) return fail(source, "The falling station could not enter the world.");
            source.sendSuccess(() -> Component.literal("A falling station from " + template + " is approaching."), false);
        }
        return 1;
    }

    private static int fail(CommandSourceStack source, String message) {
        source.sendFailure(Component.literal(message));
        return 0;
    }

    static boolean board(ServerPlayer player,ServerSubLevel root) {
        var level=root.getLevel();
        for (var node:HullDistance.sections(root)) {
            for(int y=15;y>=0;y--) for(int x=0;x<16;x++) for(int z=0;z<16;z++) {
                var pos=new BlockPos(node.x()+x,node.y()+y,node.z()+z);
                var state=node.section().getBlockState(x,y,z);
                if(state.isAir()) continue;
                var pose=node.part().logicalPose();
                for(var box:state.getCollisionShape(level,pos).toAabbs()) {
                    var shape=box.move(pos);
                    var center=pose.transformPosition(shape.getCenter());
                    var hit=shape.clip(pose.transformPositionInverse(center.add(0,2,0)),pose.transformPositionInverse(center.add(0,-2,0)));
                    if(hit.isEmpty()) continue;
                    var feet=pose.transformPosition(hit.get()).add(0,.015,0);
                    if(!level.noCollision(player,player.getBoundingBox().move(feet.subtract(player.position())))) continue;
                    return Boarding.arrive(player,node.part(),feet,true);
                }
            }
        }
        // Plants and other collisionless hulls still have an address and can be visited in EVA.
        var bounds=Rendezvous.bounds(root);
        if(bounds!=null) {
            var position=new Vec3(bounds.getCenter().x,bounds.maxY+.1,bounds.getCenter().z);
            if(level.noCollision(player,player.getBoundingBox().move(position.subtract(player.position())))) {
                return Boarding.arrive(player,root,position,false);
            }
        }
        return false;
    }
}
