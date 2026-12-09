package space.sableorbit;

import com.hbm.sound.ModDoorSounds;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;

/** A line of latched doors shares a single seal check between its two free faces. */
final class DockingDoorTile extends DockingPortTile {
    static final int MAX_DOORS = 64;
    private static final int TRAVEL = 16;
    private boolean opening, blocked, passable, resetSections;
    private int slide;
    private long changedAt, retryAt;
    private BlockState footprint;
    private List<BlockPos> aperture;
    private Chain chain;

    DockingDoorTile(BlockPos pos, BlockState state) {
        super(DockingPorts.DOOR_ENTITY.get(), pos, state);
    }

    @Override List<BlockPos> aperture() {
        var state = getBlockState();
        if (footprint != state) {
            var door = (DockingDoorBlock)state.getBlock();
            var cells = door.cells(worldPosition, state);
            var positions = new ArrayList<BlockPos>();
            for (int i = 0; i < cells.size(); i++) if (door.aperture(i)) positions.add(cells.get(i));
            aperture = List.copyOf(positions);
            footprint = state;
        }
        return aperture;
    }

    @Override @Nullable DockingDoorTile partner(boolean rear) {
        return super.partner(rear) instanceof DockingDoorTile door ? door : null;
    }

    boolean connectsTo(UUID previousHull) {
        if (chain == null || !passable || onHull(previousHull)) return false;
        return chain.doors.getFirst().onHull(previousHull) || chain.doors.getLast().onHull(previousHull);
    }

    private boolean onHull(UUID hull) {
        var plot = plot();
        return plot != null && plot.getUniqueId().equals(hull);
    }

    private List<BlockPos> cabin() {
        var inward = side(partner(false) != null);
        return aperture().stream().map(pos -> pos.relative(inward)).toList();
    }
    @Override boolean open() { return chain != null && passable; }
    boolean blocked() { return blocked; }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel) {
            footprint = null;
            opening = blocked = passable = false;
            slide = 0;
            resetSections = true;
            invalidateChain();
        }
    }

    static void tickDoor(Level level, BlockPos pos, BlockState state, DockingDoorTile tile) {
        if (!(level instanceof ServerLevel server)) return;
        // Never trust saved open sections until the matching joint and room checks have been restored.
        if (tile.resetSections) {
            tile.setPassable(false);
            tile.resetSections = false;
            // Assembly can move the rim before its scheduled redstone tick runs.
            // Recheck once after the plot has installed all of its sections.
            if (!tile.powered()) ((DockingDoorBlock)state.getBlock()).refreshPower(server, pos, state);
        }
        serverTick(level, pos, state, tile);
        if (tile.chain == null && (tile.opening || tile.blocked)) tile.command(false, false);
    }

    // Called from joint installation, removal and unload. Do not touch world
    // blocks here, since Sable can already have removed one of the bodies.
    void invalidateChain() {
        retryAt = 0;
        if (chain == null) return;
        var old = chain;
        old.air.disconnect();
        for (var door : old.doors) door.chain = null;
    }

    void checkSeal(ServerLevel server, DockingDoorTile peer) {
        long now = server.getGameTime();
        if (now < retryAt) return;
        if (chain != peer.chain) {
            invalidateChain();
            peer.invalidateChain();
        }
        if (chain == null) {
            var ordered = new ArrayDeque<DockingDoorTile>();
            var seen = new HashSet<DockingDoorTile>();
            ordered.add(this);
            seen.add(this);
            if (!extend(ordered, seen, false) || !extend(ordered, seen, true) || !seen.contains(peer)) {
                // A loop has no cabin ends. Refuse it once per retry interval,
                // even if every joint attempts to run maintenance this tick.
                for (var door : seen) {
                    door.invalidateChain();
                    door.retryAt = now + 20;
                }
                return;
            }
            var next = new Chain(server, List.copyOf(ordered));
            for (var door : ordered) door.chain = next;
        }
        chain.tick(now);
    }

    private boolean extend(ArrayDeque<DockingDoorTile> ordered, HashSet<DockingDoorTile> seen, boolean rear) {
        var previous = this;
        var next = partner(rear);
        while (next != null) {
            if (seen.size() >= MAX_DOORS || !seen.add(next)) return false;
            var frontPeer = next.partner(false);
            var backPeer = next.partner(true);
            if ((frontPeer == previous) == (backPeer == previous)) return false;
            if (rear) ordered.addFirst(next);
            else ordered.addLast(next);
            var onward = frontPeer == previous ? backPeer : frontPeer;
            previous = next;
            next = onward;
        }
        return true;
    }

    private static final class Chain {
        final List<DockingDoorTile> doors;
        final DockAir air;
        long nextCheck, openAt = Long.MAX_VALUE;

        Chain(ServerLevel level, List<DockingDoorTile> doors) {
            this.doors = doors;
            air = new DockAir(level, doors.getFirst().cabin(), doors.getLast().cabin(), doors);
        }

        void tick(long now) {
            if (now >= nextCheck || air.needsCheck()) {
                boolean allow = air.allow();
                nextCheck = now + (allow ? 5 : 20);
                openAt = Long.MAX_VALUE;
                for (var door : doors) {
                    door.command(allow, !allow);
                    if (allow && !door.passable) {
                        long ready = door.changedAt + TRAVEL - door.slide;
                        openAt = openAt == Long.MAX_VALUE ? ready : Math.max(openAt, ready);
                    }
                }
            }
            if (now >= openAt) {
                for (var door : doors) door.setPassable(true);
                openAt = Long.MAX_VALUE;
            }
        }
    }

    private void setPassable(boolean value) {
        passable = value;
        for (var pos : aperture()) {
            if (!level.hasChunkAt(pos)) continue;
            var state = level.getBlockState(pos);
            if (state.is(getBlockState().getBlock()) && state.getValue(OPEN) != value
                    && DockingPortBlock.tileAt(level, pos) == this) {
                level.setBlock(pos, state.setValue(OPEN, value), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    private float travel(float partial) {
        return Math.clamp(slide + (opening ? 1 : -1) * (level.getGameTime() - changedAt + partial), 0, TRAVEL);
    }

    float progress(float partial) { return travel(partial) / TRAVEL; }

    void command(boolean allow, boolean warning) {
        if (opening == allow && blocked == warning) return;
        if (opening != allow) {
            slide = Math.round(travel(0));
            changedAt = level.getGameTime();
            opening = allow;
            if (!allow && passable) setPassable(false);
            var center = Sable.HELPER.projectOutOfSubLevel(level, DockingPortBlock.matingCenter(worldPosition, getBlockState()));
            var sound = allow ? ModDoorSounds.SLIDING_DOOR_OPENING : ModDoorSounds.SLIDING_DOOR_SHUT;
            level.playSound(null, center.x, center.y, center.z, sound.get(), SoundSource.BLOCKS, .7f, 1);
        }
        blocked = warning;
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        var tag = new CompoundTag();
        tag.putInt("slide", Math.round(travel(0)));
        tag.putBoolean("opening", opening);
        tag.putBoolean("blocked", blocked);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        if (tag.contains("slide") && level != null && level.isClientSide) {
            slide = tag.getInt("slide");
            opening = tag.getBoolean("opening");
            blocked = tag.getBoolean("blocked");
            changedAt = level.getGameTime();
        }
    }
}
