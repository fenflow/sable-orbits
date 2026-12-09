package space.sableorbit;

import com.hbm.items.weapon.ItemCustomMissilePart.PartType;
import com.hbm.lib.ForgeDirection;
import com.mojang.blaze3d.vertex.PoseStack;
import com.ntmspace.rocket.RocketPart;
import com.ntmspace.rocket.RocketParts;
import dev.golem.core.client.Frames;
import dev.golem.core.render.*;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import space.sableorbit.mixin.PlacementOutlineAccess;
import java.util.WeakHashMap;

final class RocketPlacementOutline {
    private static final double[][] NO_EXTRAS = {};
    private static final int[][] NO_PORT_MARKERS = {};
    private record Aim(InteractionHand hand, Item item, BlockPos anchor, Direction face, boolean secondary) {}
    private record Preview(Aim aim, long tick, RocketPlacement placement, LongOpenHashSet occupied) {}
    private static final WeakHashMap<ClientLevel, Preview> previews = new WeakHashMap<>();

    private static RocketPart held(Minecraft client) {
        if (client.player == null) return null;
        var part = RocketParts.get(client.player.getMainHandItem());
        if (part == null) return null;
        return part.type() == PartType.THRUSTER || Fuselages.isLiquidFuselage(part) || Fuselages.isSolidFuselage(part) ? part : null;
    }

    static void init() {
        WorldEffects.onBegin(RocketPlacementOutline::submit);
        BlockOutlines.suppressWhen(() -> footprintHand(Minecraft.getInstance()) != null || held(Minecraft.getInstance()) != null);
    }

    private static boolean hasFootprint(ItemStack stack) {
        return ReactionWheelBlock.wideWheel(stack) != null || DockingPorts.widePort(stack) != null;
    }

    private static InteractionHand footprintHand(Minecraft client) {
        if (client.player == null) return null;
        if (hasFootprint(client.player.getMainHandItem())) return InteractionHand.MAIN_HAND;
        if (held(client) == null && hasFootprint(client.player.getOffhandItem())) return InteractionHand.OFF_HAND;
        return null;
    }

    private static void submit(CameraInfo camera) {
        var client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui || client.level == null || client.getCameraEntity() != client.player
            || !(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        var hand = footprintHand(client);
        var part = hand == null ? held(client) : null;
        if (hand == null && part == null) return;
        if (hand == null) hand = InteractionHand.MAIN_HAND;
        var stack = client.player.getItemInHand(hand);
        var anchor = hit.getBlockPos();
        var aim = new Aim(hand, stack.getItem(), anchor, hit.getDirection(), client.player.isSecondaryUseActive());
        var previous = previews.get(client.level);
        boolean sameAim = previous != null && previous.aim.equals(aim);
        long tick = client.level.getGameTime();
        if (!sameAim || previous.tick != tick) {
            var use = new UseOnContext(client.player, hand, hit);
            RocketPlacement placement;
            if (part != null) placement = RocketPlacement.of(part, use, sameAim ? previous.placement : null);
            else {
                var port = DockingPorts.widePort(stack);
                placement = port == null ? RocketPlacement.wheel(ReactionWheelBlock.wideWheel(stack), use) : RocketPlacement.dock(port, use);
            }
            var occupied = sameAim && previous.placement.cells().equals(placement.cells()) ? previous.occupied : null;
            if (occupied == null) {
                occupied = new LongOpenHashSet(placement.cells().size());
                for (var cell : placement.cells()) occupied.add(cell.asLong());
            }
            previous = new Preview(aim, tick, placement, occupied);
            previews.put(client.level, previous);
        }
        var placement = previous.placement;
        var occupied = previous.occupied;
        var pose = new PoseStack();
        SubLevelPoses.around(pose, client.level, anchor, camera.pos, Frames.partialTick());
        int pulse = (int)(255 * (0.75 + 0.25 * Math.sin((System.currentTimeMillis() % (1000 * Math.PI)) / 250)));
        int color = 0xff000000 | pulse << (placement.placeable() ? 8 : 16);
        var forward = ForgeDirection.getOrientation(placement.facing());
        WorldEffects.submit(pose, LineRenderTypes.lines(2), 2, (matrix, lines) ->
            PlacementOutlineAccess.drawCells(placement.cells(), occupied, anchor.getX(), anchor.getY(), anchor.getZ(), color,
                NO_EXTRAS, 0, forward, forward.getRotation(ForgeDirection.UP), 0, 0, 0, NO_PORT_MARKERS, 0, 0, 0, 0, matrix, lines));
    }
}
