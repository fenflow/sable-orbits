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
    private static final Arrival HOLD = new Arrival(null, true);
    private static final Arrival CONTINUE = new Arrival(null, false);
    private record Crossing(DockingDoorTile door, boolean rear) {}

    static Arrival enter(ServerPlayer player, ServerSubLevel deck, UUID previous, boolean gravity) {
        var pose = deck.logicalPose();
        var current = GravityFrame.resolve(player);
        var oldUp = current.up();
        // A Sable contact can change before the collider has rotated. Use the
        // accepted feet and the authoritative old up axis for the torso instead.
        var feetWorld = player.position();
        if (current.deck() != null) {
            var local = Spacewalk.contactFeet(player, current.deck(), feetWorld);
            if (local != null) feetWorld = current.deck().logicalPose().transformPosition(local);
        }
        var center = pose.transformPositionInverse(feetWorld.add(oldUp.scale(player.getBbHeight() * .5)));
        var crossing = atCrossing(deck, center, previous);
        if (crossing == null) return CONTINUE;

        var door = crossing.door;
        // The middle of a tunnel has oxygen but is not a new gravity frame.
        if (door.partner(!crossing.rear) != null) return HOLD;
        var facing = door.side(crossing.rear);
        var origin = door.matingCenter(crossing.rear);
        double depth = origin.subtract(center).dot(Vec3.atLowerCornerOf(facing.getNormal()));
        // Both pressure blobs can touch a player at the seam. Require the torso
        // to clear it by a body radius in either direction before switching.
        if (depth < player.getBbWidth() * .5 + .04) return HOLD;
        if (!gravity) return CONTINUE;
        var floor = facing == Direction.DOWN ? door.getBlockPos() : null;
        var up = pose.transformNormal(new Vec3(0, 1, 0));
        if (oldUp.dot(up) > .99999) return new Arrival(floor, false);

        // Pivot around the torso instead of swinging the head through the rim.
        // A lateral entrance may need a small vertical adjustment in a 2x2 opening.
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

    private static Crossing atCrossing(ServerSubLevel deck, Vec3 center, UUID previous) {
        var cell = BlockPos.containing(center);
        // Feet and the interior body probe can change cabins at slightly different
        // depths. Check the contiguous cells along the passage, never nearby actors.
        var crossing = incoming(open(deck, cell), previous);
        if (crossing != null) return crossing;
        for (var direction : Direction.values()) {
            for (int distance = 1; distance <= 2; distance++) {
                var door = open(deck, cell.relative(direction, distance));
                if (door != null && door.facing().getAxis() == direction.getAxis()) {
                    crossing = incoming(door, previous);
                    if (crossing != null) return crossing;
                }
            }
        }
        return null;
    }

    private static Crossing incoming(DockingDoorTile door, UUID previous) {
        if (door == null || !door.connectsTo(previous)) return null;
        return new Crossing(door, door.partner(false) == null);
    }

    private static DockingDoorTile open(ServerSubLevel deck, BlockPos cell) {
        var level = deck.getLevel();
        if (!level.hasChunkAt(cell) || !DockingPortBlock.openDoor(level.getBlockState(cell))) return null;
        return DockingPortBlock.tileAt(level, cell) instanceof DockingDoorTile door && door.plot() == deck ? door : null;
    }

    static BlockPos retainFloor(ServerPlayer player, ServerSubLevel deck, BlockPos master) {
        if (player.isShiftKeyDown()) return null;
        var feet = deck.logicalPose().transformPositionInverse(player.position());
        if (feet.y < master.getY() - .05 || feet.y > master.getY() + 3) return null;
        var door = open(deck, BlockPos.containing(feet.x, master.getY(), feet.z));
        return door != null && door.getBlockPos().equals(master) && door.facing().getAxis().isVertical()
            && door.partner(door.facing() == Direction.UP) != null ? master : null;
    }

    // In deck coordinates a floor opening is one block deep. Ease feet up to the
    // lip, then allow jumps and horizontal movement until the player steps clear.
    static double support(double speed, double rise) {
        return Math.max(speed, Math.min(.12, rise));
    }
}
