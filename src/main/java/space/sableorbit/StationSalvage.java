package space.sableorbit;

import com.hbm.blocks.multiblock.BlockMultiblockCore;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.mojang.serialization.MapCodec;
import dev.golem.core.world.Protection;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockSubLevelCollisionShape;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.registries.DeferredRegister;

final class StationSalvage {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("sableorbits");
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "sableorbits");
    private static final Supplier<SalvageBlock> PROP = BLOCKS.register("salvage_prop", () -> new SalvageBlock());
    private static final Supplier<SalvageBlock> PILE = BLOCKS.register("loot_pile", () -> new SalvageBlock());
    static final Supplier<BlockEntityType<Tile>> TYPE = TYPES.register("station_salvage", () ->
        BlockEntityType.Builder.of(Tile::new, PROP.get(), PILE.get()).build(null));

    static final int MAX_REWARD_STACKS = 54;
    private static final int MAX_GROUP_CELLS = 4096;
    private static final int MAX_SHAPE_BOXES = 64;
    private static final int MAX_PILE_COMPANIONS = 2;
    private static final VoxelShape ITEM_SHAPE = Block.box(2, 0, 2, 14, 4, 14);
    private static final VoxelShape ITEM_OUTLINE = Block.box(2, 0, 2, 14, 10, 14);
    private static final VoxelShape PILE_OUTLINE = Block.box(1, 0, 1, 15, 3, 15);
    private static final VoxelShape LOWER_HALF = Block.box(0, 0, 0, 16, 8, 16);
    private static final VoxelShape UPPER_HALF = Block.box(0, 8, 0, 16, 16, 16);
    private static final int STAGING_FLAGS = Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_INVISIBLE
        | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_MOVE_BY_PISTON;

    private StationSalvage() {}

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        TYPES.register(bus);
    }

    static Block lootPile() { return PILE.get(); }
    static Block prop() { return PROP.get(); }

    record Reward(List<ItemStack> stacks, @Nullable ResourceLocation lootTable) {
        static final Reward EMPTY = new Reward(List.of(), null);

        Reward {
            stacks = stacks.stream().filter(stack -> !stack.isEmpty()).limit(MAX_REWARD_STACKS)
                .map(ItemStack::copy).toList();
            if (lootTable != null && lootTable.getPath().isEmpty()) lootTable = null;
        }

        CompoundTag encode(HolderLookup.Provider registries) {
            var tag = new CompoundTag();
            write(tag, registries);
            return tag;
        }

        void write(CompoundTag tag, HolderLookup.Provider registries) {
            if (!stacks.isEmpty()) {
                var entries = new ListTag();
                stacks.forEach(stack -> entries.add(stack.save(registries)));
                tag.put("stacks", entries);
            }
            if (lootTable != null) tag.putString("lootTable", lootTable.toString());
        }

        static Reward decode(CompoundTag tag, HolderLookup.Provider registries) {
            var entries = tag.getList("stacks", Tag.TAG_COMPOUND);
            var stacks = new ArrayList<ItemStack>(Math.min(entries.size(), MAX_REWARD_STACKS));
            for (int index = 0; index < Math.min(entries.size(), MAX_REWARD_STACKS); index++) {
                stacks.add(ItemStack.parseOptional(registries, entries.getCompound(index)));
            }
            return new Reward(stacks, ResourceLocation.tryParse(tag.getString("lootTable")));
        }

        List<ItemStack> roll(ServerLevel level, BlockPos pos, Player player) {
            var result = new ArrayList<ItemStack>();
            stacks.forEach(stack -> result.add(stack.copy()));
            if (lootTable != null) {
                var origin = Sable.HELPER.projectOutOfSubLevel(level, pos.getCenter());
                var params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, origin)
                    .withParameter(LootContextParams.THIS_ENTITY, player).withLuck(player.getLuck())
                    .create(LootContextParamSets.CHEST);
                var table = StationLootTables.resolve(level, lootTable, StationWorkshop.isPreview(level));
                result.addAll(table.getRandomItems(params));
            }
            return result;
        }
    }

    static boolean hasLootTable(ServerLevel level, ResourceLocation id) {
        return StationLootTables.resolve(level, id, true) != LootTable.EMPTY;
    }

    @Nullable static Tile tileAt(ServerLevel level, BlockPos anyCell) {
        var tile = rawTile(level, anyCell);
        return tile == null ? null : tile.master(level);
    }

    @Nullable private static Tile rawTile(ServerLevel level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof Tile tile ? tile : null;
    }

    @Nullable static Component capture(ServerPlayer builder, BlockPos source, Reward reward) {
        var level = builder.serverLevel();
        if (!canEdit(builder, source)) return Component.translatable("sableorbits.salvage.denied");
        var original = level.getBlockState(source);
        if (original.isAir() || !original.getFluidState().isEmpty() || original.getBlock() instanceof SalvageBlock
                || original.getDestroySpeed(level, source) < 0 || original.getBlock() instanceof EngineBlock
                || original.getBlock() instanceof FuselageBlock || original.getBlock() instanceof DockingPortBlock) {
            return Component.translatable("sableorbits.salvage.unsupported");
        }
        var core = MultiblockSurface.coreOfAny(level, source);
        if (core == null && MultiblockSurface.isFoldedCell(original)) {
            return Component.translatable("sableorbits.salvage.incomplete");
        }
        var master = core == null ? source : core;
        var footprint = new LinkedHashSet<BlockPos>();
        footprint.add(master);
        var machineState = level.getBlockState(master);
        var machine = MultiblockSurface.foldedCore(machineState);
        if (machine != null) {
            machine.visitPlacedCells(level, master, machineState.getValue(BlockMultiblockCore.FACING), (cell, mask) -> {
                if (footprint.size() <= MAX_GROUP_CELLS) footprint.add(cell.immutable());
            });
            if (!footprint.contains(source) || footprint.size() > MAX_GROUP_CELLS) {
                return Component.translatable("sableorbits.salvage.incomplete");
            }
        }
        var positions = List.copyOf(footprint);
        var plot = Sable.HELPER.getContaining(level, master);
        var captured = new ArrayList<Captured>(positions.size());
        for (var pos : positions) {
            if (!canEdit(builder, pos) || Sable.HELPER.getContaining(level, pos) != plot) {
                return deniedAt(pos);
            }
            var state = level.getBlockState(pos);
            if (!pos.equals(master) && (machine == null || !machine.isCellOf(state)
                    || !master.equals(MultiblockSurface.coreOfAny(level, pos)))) {
                return Component.translatable("sableorbits.salvage.incomplete");
            }
            if (CommonHooks.fireBlockBreak(level, builder.gameMode.getGameModeForPlayer(), builder, pos, state).isCanceled()) {
                return deniedAt(pos);
            }
            captured.add(new Captured(pos, state, state.getShape(level, pos), state.getCollisionShape(level, pos)));
        }
        var group = positions.size() > 1 ? UUID.randomUUID() : null;
        var neighbors = positions.stream().filter(pos -> !pos.equals(master)).map(pos -> pos.subtract(master)).toList();
        var snapshots = new ArrayList<BlockSnapshot>(positions.size());
        BlockMultiblockCore.withoutTeardown(() -> {
            for (var cell : captured) {
                var pos = cell.position();
                snapshots.add(BlockSnapshot.create(level.dimension(), level, pos, STAGING_FLAGS));
                // Converting a loaded container discards its real contents before its native removal hook runs.
                level.removeBlockEntity(pos);
                if (!level.setBlock(pos, SalvageBlock.state(prop(), CollisionProfile.forCaptured(cell.collision())), STAGING_FLAGS)
                        || !(level.getBlockEntity(pos) instanceof Tile tile)) return;
                boolean first = pos.equals(master);
                tile.init(cell.state(), cell.outline(), cell.collision(), group, master.subtract(pos),
                    first ? neighbors : List.of(), first ? reward : Reward.EMPTY, ItemStack.EMPTY);
            }
        });
        var missing = positions.stream().filter(pos -> rawTile(level, pos) == null).findFirst();
        var placed = snapshots.size() == captured.size() && missing.isEmpty();
        if (placed) {
            var eventSnapshots = new ArrayList<>(snapshots);
            Collections.swap(eventSnapshots, 0, positions.indexOf(source));
            placed = !EventHooks.onMultiBlockPlace(builder, eventSnapshots, Direction.UP)
                && positions.stream().allMatch(pos -> rawTile(level, pos) != null);
        }
        if (!placed) {
            BlockMultiblockCore.withoutTeardown(() -> RocketPlacement.restore(snapshots));
            if (machine != null) machine.reindexLoadedCells(level, master);
            return deniedAt(missing.orElse(source));
        }
        notifyPlaced(level, snapshots);
        return null;
    }

    private record Captured(BlockPos position, BlockState state, VoxelShape outline, VoxelShape collision) {}

    private static Component deniedAt(BlockPos pos) {
        return Component.translatable("sableorbits.salvage.denied").append(" (" + pos.toShortString() + ")");
    }

    @Nullable static Component placePile(ServerPlayer builder, BlockPos destination, ItemStack display, Reward reward) {
        var icon = display.isEmpty() ? new ItemStack(Items.IRON_NUGGET) : display;
        return placeDisplay(builder, destination, icon, reward, lootPile());
    }

    @Nullable static Component captureItem(ServerPlayer builder, BlockPos destination, ItemStack display, Reward reward) {
        return placeDisplay(builder, destination, display, reward, prop());
    }

    @Nullable private static Component placeDisplay(ServerPlayer builder, BlockPos destination, ItemStack display, Reward reward, Block block) {
        var level = builder.serverLevel();
        if (!canEdit(builder, destination) || !level.getBlockState(destination).canBeReplaced()
                || !level.getFluidState(destination).isEmpty()) return Component.translatable("sableorbits.salvage.occupied");
        if (display.isEmpty()) return Component.translatable("sableorbits.salvage.empty_display");
        var snapshot = BlockSnapshot.create(level.dimension(), level, destination, STAGING_FLAGS);
        boolean pile = block == lootPile();
        if (!level.setBlock(destination, SalvageBlock.state(block, pile ? CollisionProfile.EMPTY : CollisionProfile.ITEM), STAGING_FLAGS)) {
            return Component.translatable("sableorbits.salvage.denied");
        }
        if (EventHooks.onBlockPlace(builder, snapshot, Direction.UP) || !(level.getBlockEntity(destination) instanceof Tile tile)) {
            RocketPlacement.restore(List.of(snapshot));
            return Component.translatable("sableorbits.salvage.denied");
        }
        tile.init(null, pile ? PILE_OUTLINE : ITEM_OUTLINE, pile ? Shapes.empty() : ITEM_SHAPE,
            null, BlockPos.ZERO, List.of(), reward, display);
        notifyPlaced(level, List.of(snapshot));
        return null;
    }

    private static boolean canEdit(ServerPlayer builder, BlockPos pos) {
        return builder.isCreative() && builder.hasPermissions(2) && canAlter(builder.serverLevel(), pos, builder);
    }

    private static boolean canAlter(ServerLevel level, BlockPos pos, Player player) {
        if (level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos)) return false;
        var world = BlockPos.containing(Sable.HELPER.projectOutOfSubLevel(level, pos.getCenter()));
        return level.getWorldBorder().isWithinBounds(world) && level.mayInteract(player, world)
            && Protection.mayAlter(level, world, Protection.Source.of(player), Protection.Cause.PLACEMENT);
    }

    private static void notifyPlaced(ServerLevel level, List<BlockSnapshot> snapshots) {
        for (var snapshot : snapshots) {
            var pos = snapshot.getPos();
            level.markAndNotifyBlock(pos, level.getChunkAt(pos), snapshot.getState(), level.getBlockState(pos),
                Block.UPDATE_ALL, Block.UPDATE_LIMIT);
        }
    }

    @Nullable static BlockState capturedVisual(HolderLookup.Provider registries, CompoundTag tag) {
        return tag.contains("visualState", Tag.TAG_COMPOUND)
            ? NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound("visualState")) : null;
    }

    static void validateTemplateBlock(ServerLevel level, BlockPos relative, CompoundTag tag,
                                      Map<BlockPos, CompoundTag> tiles, List<String> errors) {
        if (!tag.getString("id").equals("sableorbits:station_salvage")) return;
        if (tag.contains("lootTable", Tag.TAG_STRING)) {
            var savedId = tag.getString("lootTable");
            var id = ResourceLocation.tryParse(savedId);
            if (savedId.isBlank() || (id != null && id.getPath().isEmpty())) {
                // Older versions saved an empty editor field as "minecraft:".
                tag.remove("lootTable");
            } else if (id == null || !hasLootTable(level, id)) {
                errors.add("Salvage at " + relative.toShortString() + " has a missing loot table: " + savedId);
            }
        }
        if (!tag.hasUUID("group")) return;
        var group = tag.getUUID("group");
        var offset = BlockPos.of(tag.getLong("masterOffset"));
        var rotation = readRotation(tag);
        if (!offset.equals(BlockPos.ZERO) && !isGroup(tiles.get(relative.offset(transform(offset, rotation, tag.getBoolean("reflected")))), group)) {
            errors.add("Salvage at " + relative.toShortString() + " is missing its master cell.");
        }
        for (long packed : tag.getLongArray("otherOffsets")) {
            var other = relative.offset(transform(BlockPos.of(packed), rotation, tag.getBoolean("reflected")));
            if (!isGroup(tiles.get(other), group)) {
                errors.add("Salvage at " + relative.toShortString() + " is missing its cell at " + other.toShortString() + ".");
                break;
            }
        }
    }

    private static boolean isGroup(@Nullable CompoundTag tag, UUID group) {
        return tag != null && tag.hasUUID("group") && group.equals(tag.getUUID("group"));
    }

    private static Rotation readRotation(CompoundTag tag) {
        var rotations = Rotation.values();
        return rotations[Math.min(Byte.toUnsignedInt(tag.getByte("rotation")), rotations.length - 1)];
    }

    private static BlockPos transform(BlockPos offset, Rotation rotation, boolean reflected) {
        return (reflected ? new BlockPos(offset.getX(), offset.getY(), -offset.getZ()) : offset).rotate(rotation);
    }

    private static Rotation inverse(Rotation rotation) {
        return switch (rotation) {
            case NONE, CLOCKWISE_180 -> rotation;
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
        };
    }

    private static VoxelShape transform(VoxelShape shape, Rotation rotation, boolean reflected) {
        if (rotation == Rotation.NONE && !reflected) return shape;
        var result = Shapes.empty();
        for (var box : shape.toAabbs()) {
            var a = orient(box.minX, box.minZ, rotation, reflected);
            var b = orient(box.maxX, box.maxZ, rotation, reflected);
            result = Shapes.or(result, Shapes.box(Math.min(a[0], b[0]), box.minY, Math.min(a[1], b[1]),
                Math.max(a[0], b[0]), box.maxY, Math.max(a[1], b[1])));
        }
        return result;
    }

    private static double[] orient(double x, double z, Rotation rotation, boolean reflected) {
        if (reflected) z = 1 - z;
        return switch (rotation) {
            case NONE -> new double[]{x, z};
            case CLOCKWISE_90 -> new double[]{1 - z, x};
            case CLOCKWISE_180 -> new double[]{1 - x, 1 - z};
            case COUNTERCLOCKWISE_90 -> new double[]{z, 1 - x};
        };
    }

    private static ListTag encodeShape(VoxelShape shape) {
        var result = new ListTag();
        var boxes = shape.toAabbs();
        if (boxes.size() > MAX_SHAPE_BOXES) boxes = List.of(shape.bounds());
        for (var box : boxes) {
            result.add(DoubleTag.valueOf(box.minX));
            result.add(DoubleTag.valueOf(box.minY));
            result.add(DoubleTag.valueOf(box.minZ));
            result.add(DoubleTag.valueOf(box.maxX));
            result.add(DoubleTag.valueOf(box.maxY));
            result.add(DoubleTag.valueOf(box.maxZ));
        }
        return result;
    }

    private static VoxelShape decodeShape(CompoundTag tag, String key, VoxelShape fallback) {
        if (!tag.contains(key, Tag.TAG_LIST)) return fallback;
        var boxes = tag.getList(key, Tag.TAG_DOUBLE);
        var shape = Shapes.empty();
        for (int index = 0; index + 5 < Math.min(boxes.size(), MAX_SHAPE_BOXES * 6); index += 6) {
            var minX = boxes.getDouble(index);
            var minY = boxes.getDouble(index + 1);
            var minZ = boxes.getDouble(index + 2);
            var maxX = boxes.getDouble(index + 3);
            var maxY = boxes.getDouble(index + 4);
            var maxZ = boxes.getDouble(index + 5);
            if (!(Double.isFinite(minX + minY + minZ + maxX + maxY + maxZ)
                    && minX < maxX && minY < maxY && minZ < maxZ)) continue;
            shape = Shapes.or(shape, Shapes.box(minX, minY, minZ, maxX, maxY, maxZ));
        }
        return shape;
    }

    private enum CollisionProfile implements StringRepresentable {
        FULL("full", Shapes.block()), EMPTY("empty", Shapes.empty()), ITEM("item", ITEM_SHAPE),
        LOWER("lower", LOWER_HALF), UPPER("upper", UPPER_HALF);

        private final String name;
        private final VoxelShape shape;

        CollisionProfile(String name, VoxelShape shape) { this.name = name; this.shape = shape; }
        @Override public String getSerializedName() { return name; }

        static CollisionProfile forCaptured(VoxelShape shape) {
            if (shape.isEmpty()) return EMPTY;
            var bounds = shape.bounds();
            if (bounds.maxY <= .5) return LOWER;
            if (bounds.minY >= .5) return UPPER;
            return FULL;
        }
    }

    private static final class SalvageBlock extends BaseEntityBlock implements BlockSubLevelCollisionShape {
        private static final MapCodec<SalvageBlock> CODEC = simpleCodec(SalvageBlock::new);
        private static final EnumProperty<Rotation> ROTATION = EnumProperty.create("rotation", Rotation.class);
        private static final BooleanProperty REFLECTED = BooleanProperty.create("reflected");
        private static final EnumProperty<CollisionProfile> COLLISION = EnumProperty.create("collision", CollisionProfile.class);

        SalvageBlock() {
            this(Properties.of().strength(1.1F, 4).sound(SoundType.METAL).noOcclusion().dynamicShape()
                .noLootTable().pushReaction(PushReaction.BLOCK));
        }

        private SalvageBlock(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(ROTATION, Rotation.NONE).setValue(REFLECTED, false)
                .setValue(COLLISION, CollisionProfile.FULL));
        }

        static BlockState state(Block block, CollisionProfile collision) { return block.defaultBlockState().setValue(COLLISION, collision); }

        @Override protected MapCodec<SalvageBlock> codec() { return CODEC; }
        @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Tile(pos, state); }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(ROTATION, REFLECTED, COLLISION);
        }

        @Override protected BlockState rotate(BlockState state, Rotation rotation) {
            return state.setValue(ROTATION, state.getValue(ROTATION).getRotated(rotation));
        }

        @Override protected BlockState mirror(BlockState state, Mirror mirror) {
            if (mirror == Mirror.NONE) return state;
            var rotation = inverse(state.getValue(ROTATION));
            if (mirror == Mirror.FRONT_BACK) rotation = rotation.getRotated(Rotation.CLOCKWISE_180);
            return state.setValue(ROTATION, rotation).cycle(REFLECTED);
        }

        @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            if (state.is(lootPile())) return PILE_OUTLINE;
            return level.getBlockEntity(pos) instanceof Tile tile ? tile.shape(state, false) : state.getValue(COLLISION).shape;
        }

        @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            if (state.is(lootPile())) return Shapes.empty();
            return level.getBlockEntity(pos) instanceof Tile tile ? tile.shape(state, true) : state.getValue(COLLISION).shape;
        }

        // Sable's rigid-body cache only has a block state. Vanilla picking and living collisions use the exact tile shape.
        @Override public VoxelShape getSubLevelCollisionShape(BlockGetter level, BlockState state) {
            return state.is(lootPile()) ? Shapes.empty() : state.getValue(COLLISION).shape;
        }

        @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!state.is(lootPile()) || player.isSpectator()) return InteractionResult.PASS;
            if (level instanceof ServerLevel server && server.getBlockEntity(pos) instanceof Tile tile
                    && canAlter(server, pos, player)) tile.open(server, player);
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                                     boolean willHarvest, FluidState fluid) {
            if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof Tile tile) {
                var master = tile.master(server);
                if (master != null && master.group != null && !master.canDismantle(server, pos, player)) return false;
            }
            return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        }

        @Override public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity entity, ItemStack tool) {
            super.playerDestroy(level, player, pos, state, entity, tool);
            if (!(level instanceof ServerLevel server) || !(entity instanceof Tile tile) || state.is(lootPile())
                    || !server.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) return;
            var master = tile.master(server);
            if (master == null) return;
            for (var stack : master.claim(server, player, pos)) Block.popResource(server, pos, stack);
            if (master.group != null) master.dismantle(server);
        }

        @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
            if (!replacement.is(this) && level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof Tile tile) {
                tile.scheduleGroupCheck(server);
            }
            super.onRemove(state, level, pos, replacement, moving);
        }

        @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            var tile = rawTile(level, pos);
            if (tile != null) tile.checkGroup(level);
        }
    }

    static final class Tile extends BlockEntity {
        @Nullable private BlockState visual;
        private ItemStack display = ItemStack.EMPTY;
        private Reward reward = Reward.EMPTY;
        private List<ItemStack> pileCompanions = List.of();
        private VoxelShape outline = Shapes.block();
        private VoxelShape collision = Shapes.block();
        @Nullable private BlockState shapeState;
        private VoxelShape rotatedOutline = outline;
        private VoxelShape rotatedCollision = collision;
        @Nullable private BlockState boundsState;
        private AABB renderBounds;
        @Nullable private UUID group;
        private BlockPos masterOffset = BlockPos.ZERO;
        private List<BlockPos> otherOffsets = List.of();
        private Set<BlockPos> memberOffsets = Set.of();
        private boolean spent;

        Tile(BlockPos pos, BlockState state) { super(TYPE.get(), pos, state); }

        void init(@Nullable BlockState state, VoxelShape shape, VoxelShape solid, @Nullable UUID group,
                  BlockPos masterOffset, List<BlockPos> otherOffsets, Reward reward, ItemStack display) {
            visual = state;
            outline = shape.isEmpty() ? ITEM_SHAPE : shape;
            collision = solid;
            shapeState = null;
            boundsState = null;
            this.group = group;
            this.masterOffset = masterOffset;
            this.otherOffsets = otherOffsets;
            memberOffsets = Set.copyOf(otherOffsets);
            this.display = displayOnly(display);
            setReward(reward);
            setChanged();
        }

        Reward reward() { return new Reward(reward.stacks(), reward.lootTable()); }
        ItemStack display() { return display.copy(); }
        List<ItemStack> pileCompanions() { return pileCompanions; }
        boolean spent() { return spent; }

        void configure(Reward reward, ItemStack display) {
            setReward(reward);
            if (visual == null && !display.isEmpty()) this.display = displayOnly(display);
            changed();
        }

        private void setReward(Reward reward) {
            this.reward = reward;
            pileCompanions = getBlockState().is(lootPile()) ? reward.stacks().stream().limit(MAX_PILE_COMPANIONS)
                .map(Tile::displayOnly).toList() : List.of();
        }

        private static ItemStack displayOnly(ItemStack stack) {
            var icon = stack.copyWithCount(1);
            if (icon.isEmpty()) return ItemStack.EMPTY;
            icon.remove(DataComponents.CONTAINER);
            icon.remove(DataComponents.BUNDLE_CONTENTS);
            icon.remove(DataComponents.BLOCK_ENTITY_DATA);
            icon.remove(DataComponents.ENTITY_DATA);
            return icon;
        }

        @Nullable BlockState visual() {
            if (visual == null) return null;
            var state = getBlockState();
            return visual.mirror(state.getValue(SalvageBlock.REFLECTED) ? Mirror.LEFT_RIGHT : Mirror.NONE)
                .rotate(state.getValue(SalvageBlock.ROTATION));
        }

        VoxelShape shape(BlockState state, boolean solid) {
            if (shapeState != state) {
                var rotation = state.getValue(SalvageBlock.ROTATION);
                var reflected = state.getValue(SalvageBlock.REFLECTED);
                rotatedOutline = transform(outline, rotation, reflected);
                rotatedCollision = transform(collision, rotation, reflected);
                shapeState = state;
            }
            return solid ? rotatedCollision : rotatedOutline;
        }

        BlockPos offset(BlockPos local) {
            var state = getBlockState();
            return worldPosition.offset(transform(local, state.getValue(SalvageBlock.ROTATION), state.getValue(SalvageBlock.REFLECTED)));
        }

        AABB renderBounds() {
            if (boundsState != getBlockState()) {
                renderBounds = new AABB(worldPosition);
                for (var local : otherOffsets) renderBounds = renderBounds.minmax(new AABB(offset(local)));
                boundsState = getBlockState();
            }
            return renderBounds;
        }

        @Nullable Tile master(ServerLevel level) {
            if (masterOffset.equals(BlockPos.ZERO)) return this;
            var other = rawTile(level, offset(masterOffset));
            return inGroup(other) && other.masterOffset.equals(BlockPos.ZERO) && other.owns(this) ? other : null;
        }

        boolean inGroup(@Nullable Tile tile) { return tile != null && group != null && group.equals(tile.group); }

        private boolean owns(Tile tile) {
            var state = getBlockState();
            var local = tile.worldPosition.subtract(worldPosition).rotate(inverse(state.getValue(SalvageBlock.ROTATION)));
            if (state.getValue(SalvageBlock.REFLECTED)) local = new BlockPos(local.getX(), local.getY(), -local.getZ());
            return memberOffsets.contains(local);
        }

        private boolean isMember(@Nullable Tile tile) {
            return inGroup(tile) && !tile.masterOffset.equals(BlockPos.ZERO) && tile.offset(tile.masterOffset).equals(worldPosition);
        }

        @Override public void onLoad() {
            super.onLoad();
            if (group != null && level instanceof ServerLevel server) {
                server.scheduleTick(worldPosition, getBlockState().getBlock(), 2);
                if (!masterOffset.equals(BlockPos.ZERO)) scheduleCheck(server, offset(masterOffset));
            }
        }

        private void scheduleGroupCheck(ServerLevel level) {
            if (group == null) return;
            if (!masterOffset.equals(BlockPos.ZERO)) scheduleCheck(level, offset(masterOffset));
            for (var local : otherOffsets) scheduleCheck(level, offset(local));
        }

        private void scheduleCheck(ServerLevel level, BlockPos pos) {
            if (inGroup(rawTile(level, pos))) level.scheduleTick(pos, prop(), 2);
        }

        private void checkGroup(ServerLevel level) {
            if (group == null) return;
            if (!masterOffset.equals(BlockPos.ZERO)) {
                if (level.hasChunkAt(offset(masterOffset)) && master(level) == null) level.removeBlock(worldPosition, false);
                return;
            }
            for (var local : otherOffsets) {
                var member = offset(local);
                if (level.hasChunkAt(member) && !isMember(rawTile(level, member))) {
                    dismantle(level);
                    return;
                }
            }
        }

        private boolean canDismantle(ServerLevel level, BlockPos broken, Player player) {
            if (!canAlter(level, worldPosition, player)) return false;
            for (var local : otherOffsets) {
                var pos = offset(local);
                if (!pos.equals(broken) && isMember(rawTile(level, pos)) && !canAlter(level, pos, player)) return false;
            }
            return true;
        }

        private void dismantle(ServerLevel level) {
            for (var local : otherOffsets) {
                var pos = offset(local);
                if (isMember(rawTile(level, pos))) level.removeBlock(pos, false);
            }
            if (inGroup(rawTile(level, worldPosition))) level.removeBlock(worldPosition, false);
        }

        private void open(ServerLevel level, Player player) {
            if (spent) return;
            var items = claim(level, player, worldPosition);
            var point = Vec3.atBottomCenterOf(worldPosition).add(0, .125, 0);
            for (var stack : items) {
                var drop = new ItemEntity(level, point.x, point.y, point.z, stack);
                drop.setDefaultPickUpDelay();
                level.addFreshEntity(drop);
            }
            level.removeBlock(worldPosition, false);
        }

        private List<ItemStack> claim(ServerLevel level, Player player, BlockPos pos) {
            if (spent) return List.of();
            var stacks = reward.roll(level, pos, player);
            spent = true;
            if (!isRemoved()) changed();
            return stacks;
        }

        private void changed() {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }

        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            writeVisual(tag, registries);
            reward.write(tag, registries);
            if (group != null) {
                tag.putUUID("group", group);
                tag.putLong("masterOffset", masterOffset.asLong());
                if (!otherOffsets.isEmpty()) tag.putLongArray("otherOffsets", otherOffsets.stream().mapToLong(BlockPos::asLong).toArray());
                tag.putByte("rotation", (byte)getBlockState().getValue(SalvageBlock.ROTATION).ordinal());
                tag.putBoolean("reflected", getBlockState().getValue(SalvageBlock.REFLECTED));
            }
        }

        private void writeVisual(CompoundTag tag, HolderLookup.Provider registries) {
            if (visual != null) tag.put("visualState", NbtUtils.writeBlockState(visual));
            if (!display.isEmpty()) tag.put("display", display.save(registries));
            tag.put("outline", encodeShape(outline));
            tag.put("collision", encodeShape(collision));
            if (spent) tag.putBoolean("spent", true);
        }

        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            readVisual(tag, registries);
            setReward(Reward.decode(tag, registries));
            group = tag.hasUUID("group") ? tag.getUUID("group") : null;
            masterOffset = BlockPos.of(tag.getLong("masterOffset"));
            readOtherOffsets(tag);
        }

        private void readOtherOffsets(CompoundTag tag) {
            var offsets = tag.getLongArray("otherOffsets");
            var decoded = new ArrayList<BlockPos>(Math.min(offsets.length, MAX_GROUP_CELLS));
            for (int index = 0; index < Math.min(offsets.length, MAX_GROUP_CELLS); index++) decoded.add(BlockPos.of(offsets[index]));
            otherOffsets = List.copyOf(decoded);
            memberOffsets = Set.copyOf(decoded);
            boundsState = null;
        }

        private void readVisual(CompoundTag tag, HolderLookup.Provider registries) {
            visual = capturedVisual(registries, tag);
            if (visual != null && visual.getBlock() instanceof SalvageBlock) visual = null;
            display = displayOnly(ItemStack.parseOptional(registries, tag.getCompound("display")));
            if (getBlockState().is(lootPile())) {
                outline = PILE_OUTLINE;
                collision = Shapes.empty();
            } else {
                outline = visual == null && !display.isEmpty() ? ITEM_OUTLINE : decodeShape(tag, "outline", Shapes.block());
                collision = decodeShape(tag, "collision", Shapes.block());
            }
            spent = tag.getBoolean("spent");
            shapeState = null;
        }

        @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            var tag = new CompoundTag();
            writeVisual(tag, registries);
            // Sync just the visible sample of the fixed rewards with the block renderer.
            new Reward(pileCompanions, null).write(tag, registries);
            if (!otherOffsets.isEmpty()) tag.putLongArray("otherOffsets", otherOffsets.stream().mapToLong(BlockPos::asLong).toArray());
            return tag;
        }

        @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    }
}
