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

import java.util.ArrayList;
import java.util.List;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;

/** One authoritative controller per rim. Only a live fixed joint can open the pair. */
final class DockingDoorTile extends DockingPortTile {
    private static final int TRAVEL = 16;
    private boolean opening, blocked, passable;
    private int slide;
    private long changedAt, nextCheck;
    private BlockState footprint;
    private List<BlockPos> aperture, interior;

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
            interior = positions.stream().map(pos -> pos.relative(facing().getOpposite())).toList();
            footprint = state;
        }
        return aperture;
    }

    private List<BlockPos> cabin() { aperture(); return interior; }
    @Override boolean open() { return passable; }
    boolean blocked() { return blocked; }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel) {
            footprint = null;
            opening = blocked = passable = false;
            slide = 0;
            nextCheck = 0;
        }
    }

    static void tickDoor(Level level, BlockPos pos, BlockState state, DockingDoorTile tile) {
        if (!(level instanceof ServerLevel)) return;
        // Never trust saved open sections until the matching joint and room checks have been restored.
        if (tile.footprint == null) tile.setPassable(false);
        serverTick(level, pos, state, tile);
        if ((tile.opening || tile.blocked) && tile.partner() == null) tile.command(false, false);
    }

    void checkSeal(ServerLevel server, DockingDoorTile peer) {
        long now = server.getGameTime();
        if (now >= nextCheck) {
            boolean allow = DockAir.allow(server, worldPosition, cabin(), peer.worldPosition, peer.cabin());
            command(allow, !allow);
            peer.command(allow, !allow);
            nextCheck = now + (allow ? 5 : 20);
        }
        if (opening && !passable && progress(0) >= 1 && peer.progress(0) >= 1) {
            setPassable(true);
            peer.setPassable(true);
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
        if (!allow && !warning) nextCheck = 0;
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
