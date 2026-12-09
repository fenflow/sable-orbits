package space.sableorbit;

import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** A change of pressurized hull is the only time we need to look for a passage. */
final class DockPassage {
    private DockPassage() {}

    record Arrival(BlockPos floor, boolean blocked) {}

    static Arrival enter(ServerPlayer player, ServerSubLevel deck, UUID previous) {
        var pose = deck.logicalPose();
        var center = pose.transformPositionInverse(player.getBoundingBox().getCenter());
        var door = atCrossing(deck, center, previous);
        if (door == null) return new Arrival(null, false);

        var facing = door.facing();
        var floor = facing == Direction.DOWN ? door.getBlockPos() : null;
        var up = pose.transformNormal(new Vec3(0, 1, 0));
        if (GravityFrame.resolve(player).up().dot(up) > .99999) return new Arrival(floor, false);

        // Pivot around the torso instead of swinging the head through the rim.
        // A lateral entrance may need a small vertical adjustment in a 2x2 opening.
        var origin = DockingPortBlock.matingCenter(door.getBlockPos(), door.getBlockState());
        double width = ((DockingPortBlock)door.getBlockState().getBlock()).width() - 2;
        var localFeet = alignedFeet(center, origin, facing, width, player.getBbHeight());
        var feet = pose.transformPosition(localFeet);
        var body = Attitude.deckBody(player, up, player.getYRot());
        boolean aligned = BodyClearance.fitsAt(player, player.getPose(), feet, body, 0, deck)
            && Boarding.arrive(player, deck, feet, false);
        return new Arrival(floor, !aligned);
    }

    static Vec3 alignedFeet(Vec3 center, Vec3 origin, Direction facing, double width, double height) {
        double y = center.y - height * .5;
        if (facing == Direction.DOWN) y = Math.max(y, origin.y + .025);
        else if (facing.getAxis().isHorizontal()) {
            y = Mth.clamp(y, origin.y - width * .5, origin.y + width * .5 - height);
        }
        return new Vec3(center.x, y, center.z);
    }

    private static DockingPortTile atCrossing(ServerSubLevel deck, Vec3 center, UUID previous) {
        var cell = BlockPos.containing(center);
        // Feet and the interior body probe can change cabins at slightly different
        // depths. Check the contiguous cells along the passage, never nearby actors.
        var door = open(deck, cell);
        if (pairedWith(door, previous)) return door;
        for (var direction : Direction.values()) {
            for (int distance = 1; distance <= 2; distance++) {
                door = open(deck, cell.relative(direction, distance));
                if (door != null && door.facing().getAxis() == direction.getAxis()
                        && pairedWith(door, previous)) return door;
            }
        }
        return null;
    }

    private static boolean pairedWith(DockingPortTile door, UUID previous) {
        if (door == null || !door.open()) return false;
        var peer = door.partner();
        var source = peer == null ? null : peer.plot();
        return source != null && peer.open() && previous.equals(source.getUniqueId());
    }

    private static DockingPortTile open(ServerSubLevel deck, BlockPos cell) {
        var level = deck.getLevel();
        if (!level.hasChunkAt(cell) || !DockingPortBlock.openDoor(level.getBlockState(cell))) return null;
        var door = DockingPortBlock.tileAt(level, cell);
        return door != null && door.plot() == deck ? door : null;
    }

    static BlockPos retainFloor(ServerPlayer player, ServerSubLevel deck, BlockPos master) {
        if (player.isShiftKeyDown()) return null;
        var feet = deck.logicalPose().transformPositionInverse(player.position());
        if (feet.y < master.getY() - .05 || feet.y > master.getY() + 3) return null;
        var door = open(deck, BlockPos.containing(feet.x, master.getY(), feet.z));
        return door != null && door.facing() == Direction.DOWN && door.getBlockPos().equals(master)
            && door.partner() != null ? master : null;
    }

    // In deck coordinates a floor opening is one block deep. Ease feet up to the
    // lip, then allow jumps and horizontal movement until the player steps clear.
    static double support(double speed, double rise) {
        return Math.max(speed, Math.min(.12, rise));
    }
}
