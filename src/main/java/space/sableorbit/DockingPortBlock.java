package space.sableorbit;

import com.hbm.sound.ModDoorSounds;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockSubLevelCollisionShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

class DockingPortBlock extends BaseEntityBlock implements BlockSubLevelCollisionShape {
    static final DirectionProperty FACING = BlockStateProperties.FACING;
    static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    static final IntegerProperty SECTION = IntegerProperty.create("section", 0, 3);
    static final EnumProperty<Rotation> FOOTPRINT_ROTATION = RocketPlacement.FOOTPRINT_ROTATION;
    private static final MapCodec<DockingPortBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.intRange(10, 20).fieldOf("size").forGetter(DockingPortBlock::size), propertiesCodec()
    ).apply(instance, DockingPortBlock::new));

    private final int size;
    private final Map<BlockState, VoxelShape> shapes = new IdentityHashMap<>();
    private final Map<BlockState, VoxelShape> physicsShapes = new IdentityHashMap<>();

    DockingPortBlock(int size) {
        this(size, Properties.of().strength(2.5F, 6).requiresCorrectToolForDrops().sound(SoundType.METAL)
            .noOcclusion().pushReaction(PushReaction.BLOCK));
    }

    DockingPortBlock(int size, Properties properties) {
        super(properties);
        this.size = size;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP).setValue(POWERED, false)
            .setValue(sectionProperty(), 0).setValue(FOOTPRINT_ROTATION, Rotation.NONE));
        if (door()) return;
        for (var state : stateDefinition.getPossibleStates()) {
            if (!state.getValue(POWERED)) {
                shapes.put(state, shape(state, 0));
                // Give the mating faces clearance while retaining the rest of each hull's collision.
                physicsShapes.put(state, shape(state, 1));
            }
        }
    }

    private VoxelShape shape(BlockState state, double inset) {
        var facing = state.getValue(FACING);
        var axis = facing.getAxis();
        double back = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 0 : 8 + inset;
        double depth = 8 - inset;
        var diagonal = wide() ? sectionOffset(state, 3) : BlockPos.ZERO;
        var offset = wide() ? sectionOffset(state, state.getValue(sectionProperty())) : BlockPos.ZERO;
        double x = 8 + 8 * diagonal.getX() - 16 * offset.getX();
        double y = 8 + 8 * diagonal.getY() - 16 * offset.getY();
        double z = 8 + 8 * diagonal.getZ() - 16 * offset.getZ();
        double u = axis == Direction.Axis.X ? y : x;
        double v = axis == Direction.Axis.Z ? y : z;
        double rim = size * .8;
        double corner = rim / Math.sqrt(2);
        if (!wide()) return portBox(axis, back, depth, u, v, rim, rim);
        // Keep every part of the circle in its own cell and leave the front half free for its mate.
        return Shapes.or(portBox(axis, back, depth, u, v, rim, corner), portBox(axis, back, depth, u, v, corner, rim));
    }

    private static VoxelShape portBox(Direction.Axis axis, double back, double depth, double u, double v, double width, double height) {
        double u0 = Math.max(0, u - width), u1 = Math.min(16, u + width);
        double v0 = Math.max(0, v - height), v1 = Math.min(16, v + height);
        return switch (axis) {
            case X -> box(back, u0, v0, back + depth, u1, v1);
            case Y -> box(u0, back, v0, u1, back + depth, v1);
            case Z -> box(u0, v0, back, u1, v1, back + depth);
        };
    }

    int size() { return size; }
    IntegerProperty sectionProperty() { return SECTION; }
    boolean door() { return false; }
    int width() { return wide() ? 2 : 1; }
    boolean aperture(int section) { return false; }

    static boolean openDoor(BlockState state) {
        return state.getBlock() instanceof DockingDoorBlock door && door.aperture(state.getValue(door.sectionProperty()))
            && state.getValue(BlockStateProperties.OPEN);
    }

    private static BlockState structural(BlockState state) {
        var unpowered = state.setValue(POWERED, false);
        return state.getBlock() instanceof DockingDoorBlock ? unpowered.setValue(BlockStateProperties.OPEN, false) : unpowered;
    }

    boolean wide() { return size > 10; }

    static BlockPos sectionOffset(BlockState state, int section) {
        var facing = state.getValue(FACING);
        var across = facing.getAxis().isVertical() ? Direction.EAST : facing.getClockWise();
        var acrossOther = switch (facing) {
            case UP -> Direction.SOUTH;
            case DOWN -> Direction.NORTH;
            default -> Direction.UP;
        };
        int width = ((DockingPortBlock)state.getBlock()).width();
        var offset = BlockPos.ZERO.relative(across, section % width).relative(acrossOther, section / width);
        return facing.getAxis().isVertical() ? offset.rotate(state.getValue(FOOTPRINT_ROTATION)) : offset;
    }

    List<BlockPos> cells(BlockPos master, BlockState state) {
        if (!wide()) return List.of(master);
        int count = width() * width();
        var result = new ArrayList<BlockPos>(count);
        for (int i = 0; i < count; i++) result.add(master.offset(sectionOffset(state, i)));
        return result;
    }

    static Vec3 matingCenter(BlockPos master, BlockState state) {
        var block = (DockingPortBlock)state.getBlock();
        int last = block.width() * block.width() - 1;
        var center = master.getCenter().add(Vec3.atLowerCornerOf(sectionOffset(state, last)).scale(.5));
        return block.door() ? center.relative(state.getValue(FACING), .5) : center;
    }

    static DockingPortTile tileAt(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) return null;
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof DockingPortBlock block)) return null;
        int section = state.getValue(block.sectionProperty());
        var master = pos.subtract(sectionOffset(state, section));
        return level.hasChunkAt(master) && level.getBlockEntity(master) instanceof DockingPortTile tile && !tile.isRemoved() && tile.getBlockState().is(block)
            && structural(tile.getBlockState()) == structural(state.setValue(block.sectionProperty(), 0)) ? tile : null;
    }

    @Override protected MapCodec<DockingPortBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (door() || player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        var port = tileAt(level, pos);
        if (port == null) return InteractionResult.PASS;
        if (player instanceof ServerPlayer pilot && !DockingPortMenu.open(pilot, port, pos)) return InteractionResult.FAIL;
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.setValue(POWERED, false));
    }

    @Override public VoxelShape getSubLevelCollisionShape(BlockGetter level, BlockState state) {
        return physicsShapes.get(state.setValue(POWERED, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, SECTION, FOOTPRINT_ROTATION);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return wide() ? null : defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        if (wide() && state.getValue(FACING).getAxis().isVertical()) {
            return state.setValue(FOOTPRINT_ROTATION, state.getValue(FOOTPRINT_ROTATION).getRotated(rotation));
        }
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    boolean place(ServerLevel level, Player player, RocketPlacement placement) {
        var state = defaultBlockState().setValue(FACING, placement.facing());
        var cells = placement.cells();
        var snapshots = new ArrayList<BlockSnapshot>(cells.size());
        int flags = UPDATE_KNOWN_SHAPE | UPDATE_INVISIBLE;
        for (int index = 0; index < cells.size(); index++) {
            var pos = cells.get(index);
            var snapshot = BlockSnapshot.create(level.dimension(), level, pos, flags);
            if (!level.setBlock(pos, state.setValue(sectionProperty(), index), flags)) {
                RocketPlacement.restore(snapshots);
                return false;
            }
            snapshots.add(snapshot);
        }
        var eventSnapshots = new ArrayList<>(snapshots);
        Collections.swap(eventSnapshots, 0, cells.indexOf(placement.contact()));
        if (EventHooks.onMultiBlockPlace(player, eventSnapshots, placement.facing()) || !complete(level, placement.origin(), state)) {
            RocketPlacement.restore(snapshots);
            return false;
        }
        for (var snapshot : snapshots) {
            var pos = snapshot.getPos();
            level.markAndNotifyBlock(pos, level.getChunkAt(pos), snapshot.getState(), level.getBlockState(pos), UPDATE_ALL, UPDATE_LIMIT);
        }
        var contact = placement.contact();
        var sound = state.getSoundType(level, contact, player);
        level.playSound(null, contact, sound.getPlaceSound(), SoundSource.BLOCKS,
            (sound.getVolume() + 1) / 2, sound.getPitch() * .8F);
        level.gameEvent(GameEvent.BLOCK_PLACE, contact, GameEvent.Context.of(player, state));
        return true;
    }

    boolean complete(Level level, BlockPos master, BlockState state) {
        return complete(level, cells(master, state), state);
    }

    private boolean complete(Level level, List<BlockPos> cells, BlockState state) {
        var expected = structural(state);
        for (int index = 0; index < cells.size(); index++) {
            var pos = cells.get(index);
            if (!level.hasChunkAt(pos) || !matchesSection(level.getBlockState(pos), expected, index)) return false;
        }
        return true;
    }

    private boolean matchesSection(BlockState current, BlockState expected, int index) {
        return current.is(this) && structural(current) == expected.setValue(sectionProperty(), index);
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
        super.onPlace(state, level, pos, previous, moving);
        if (!previous.is(this) && level instanceof ServerLevel server) {
            var master = pos.subtract(sectionOffset(state, state.getValue(sectionProperty())));
            boolean hasMaster = level.hasChunkAt(master) && matchesSection(level.getBlockState(master), structural(state), 0);
            server.scheduleTick(hasMaster ? master : pos, this, 1);
        }
    }

    @Override protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!(level instanceof ServerLevel server)) return;
        var tile = tileAt(level, pos);
        if (tile != null) refreshPower(server, tile.getBlockPos(), tile.getBlockState());
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int section = state.getValue(sectionProperty());
        if (!wide()) {
            if (section == 0) refreshPower(level, pos, state);
            return;
        }
        var master = pos.subtract(sectionOffset(state, section));
        var expected = structural(state);
        if (section != 0 && level.hasChunkAt(master) && matchesSection(level.getBlockState(master), expected, 0)) {
            level.scheduleTick(master, this, 1);
            return;
        }
        var cells = cells(master, state);
        boolean complete = true;
        for (int index = 0; index < cells.size(); index++) {
            var cell = cells.get(index);
            if (!level.hasChunkAt(cell)) {
                level.scheduleTick(pos, this, 20);
                return;
            }
            if (complete && !matchesSection(level.getBlockState(cell), expected, index)) complete = false;
        }
        if (complete) {
            refreshPower(level, master, state, cells, true);
            return;
        }
        for (int index = 0; index < cells.size(); index++) {
            var cell = cells.get(index);
            if (matchesSection(level.getBlockState(cell), expected, index)) level.removeBlock(cell, false);
        }
    }

    void refreshPower(ServerLevel level, BlockPos pos, BlockState state) {
        refreshPower(level, pos, state, cells(pos, state), false);
    }

    private void refreshPower(ServerLevel level, BlockPos pos, BlockState state, List<BlockPos> cells, boolean structureComplete) {
        boolean powered = false;
        for (int index = 0; index < cells.size(); index++) {
            if (!aperture(index) && level.hasChunkAt(cells.get(index)) && level.hasNeighborSignal(cells.get(index))) {
                powered = structureComplete || !wide() || complete(level, cells, state);
                break;
            }
        }
        if (powered == state.getValue(POWERED) || !level.setBlock(pos, state.setValue(POWERED, powered), UPDATE_CLIENTS)) return;
        if (powered && !door()) {
            var center = Sable.HELPER.projectOutOfSubLevel(level, matingCenter(pos, state));
            level.playSound(null, center.x, center.y, center.z, ModDoorSounds.SLIDING_SEAL_OPEN.get(), SoundSource.BLOCKS, 1, 1);
        } else if (!powered && level.getBlockEntity(pos) instanceof DockingPortTile port) {
            port.powerChanged();
        }
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (level instanceof ServerLevel server && !moving && !next.is(this)) {
            int section = state.getValue(sectionProperty());
            var master = pos.subtract(sectionOffset(state, section));
            var expected = structural(state);
            if (server.hasChunkAt(master) && server.getBlockEntity(master) instanceof DockingPortTile port
                    && matchesSection(port.getBlockState(), expected, 0)) {
                port.disconnect();
                if (wide() && section != 0 && port.powered()) {
                    server.setBlock(master, port.getBlockState().setValue(POWERED, false), UPDATE_CLIENTS);
                }
            }
            if (wide()) {
                var cells = cells(master, state);
                for (int index = 0; index < cells.size(); index++) {
                    var cell = cells.get(index);
                    if (!cell.equals(pos) && server.hasChunkAt(cell) && matchesSection(server.getBlockState(cell), expected, index)) {
                        server.scheduleTick(cell, this, 1);
                        break;
                    }
                }
            }
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (wide() && level instanceof ServerLevel server) {
            var master = pos.subtract(sectionOffset(state, state.getValue(sectionProperty())));
            if (complete(server, master, state)) {
                if (!pos.equals(master) && !player.isCreative() && player.hasCorrectToolForDrops(state)) {
                    popResource(server, pos, new ItemStack(this));
                }
                for (var cell : cells(master, state)) if (!cell.equals(pos)) server.removeBlock(cell, false);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new DockingPortTile(pos, state); }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || state.getValue(sectionProperty()) != 0 ? null
            : createTickerHelper(type, DockingPorts.PORT_ENTITY.get(), DockingPortTile::serverTick);
    }
}
