package space.sableorbit;

import com.mojang.serialization.MapCodec;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.block.BlockSubLevelCollisionShape;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class StationTrigger extends BaseEntityBlock implements BlockSubLevelCollisionShape {
    static final int MAX_ACTIONS = 24;
    static final int MAX_RADIUS = 256;
    static final int MAX_RULES = 8;
    private static final MapCodec<StationTrigger> CODEC = simpleCodec(StationTrigger::new);
    private static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    static final BooleanProperty MIRRORED = BooleanProperty.create("mirrored");
    static final EnumProperty<Rotation> TURN = RocketPlacement.FOOTPRINT_ROTATION;
    static final EnumProperty<Visibility> VISIBILITY = EnumProperty.create("workshop_visibility", Visibility.class);
    private static final VoxelShape OUTLINE = box(4, 0, 4, 12, 3, 12);

    StationTrigger() {
        this(Properties.of().strength(1.5f).sound(SoundType.METAL).dynamicShape().pushReaction(PushReaction.BLOCK));
    }

    private StationTrigger(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false).setValue(MIRRORED, false).setValue(TURN, Rotation.NONE)
            .setValue(TriggerDisguise.ACTIVE, false).setValue(TriggerDisguise.COLLISION, TriggerDisguise.Profile.EMPTY)
            .setValue(VISIBILITY, Visibility.MARKER));
    }

    enum Visibility implements StringRepresentable {
        MARKER("marker"), EDITING("editing"), HIDDEN("hidden");

        private final String name;

        Visibility(String name) { this.name = name; }
        @Override public String getSerializedName() { return name; }
    }

    static BlockState editingState(BlockState state) { return state.getValue(VISIBILITY) == Visibility.HIDDEN
        ? state.setValue(VISIBILITY, Visibility.EDITING) : state; }

    static void publishVisibility(CompoundTag properties) {
        if (properties.getString(VISIBILITY.getName()).equals(Visibility.EDITING.getSerializedName())) {
            properties.putString(VISIBILITY.getName(), Visibility.HIDDEN.getSerializedName());
        }
    }

    private static boolean hidden(BlockState state) { return state.getValue(VISIBILITY) == Visibility.HIDDEN; }

    enum Repeat {
        WRECK("Once per wreck"), VISITOR("Once per visitor"), ENTRY("Every entry");

        final String label;

        Repeat(String label) { this.label = label; }

        static Repeat read(String value) {
            for (var repeat : values()) if (repeat.name().equalsIgnoreCase(value)) return repeat;
            return WRECK;
        }
    }

    record Rule(int radius, boolean lineOfSight, Repeat repeat, int cooldown, boolean enabled, List<StationAction> actions) {
        static Rule read(CompoundTag data) {
            var rules = data.getList("Rules", Tag.TAG_COMPOUND);
            return readOne(rules.isEmpty() ? data : rules.getCompound(0));
        }

        private static Rule readOne(CompoundTag data) {
            var actions = new ArrayList<StationAction>();
            var encoded = data.getList("Actions", Tag.TAG_COMPOUND);
            for (int i = 0; i < Math.min(encoded.size(), MAX_ACTIONS); i++) {
                var action = StationAction.decode(encoded.getCompound(i));
                if (action != null) actions.add(action);
            }
            return new Rule(data.contains("Radius") ? Math.clamp(data.getInt("Radius"), 1, MAX_RADIUS) : 4,
                data.getBoolean("LineOfSight"), Repeat.read(data.getString("Repeat")),
                Math.clamp(data.getInt("Cooldown"), 0, 3600), !data.contains("Enabled") || data.getBoolean("Enabled"),
                List.copyOf(actions));
        }

        CompoundTag write() {
            var data = new CompoundTag();
            data.putInt("Radius", radius);
            data.putBoolean("LineOfSight", lineOfSight);
            data.putString("Repeat", repeat.name().toLowerCase(Locale.ROOT));
            data.putInt("Cooldown", cooldown);
            data.putBoolean("Enabled", enabled);
            var encoded = new ListTag();
            for (var action : actions) encoded.add(action.encode());
            data.put("Actions", encoded);
            return data;
        }
    }

    static List<Rule> readRules(CompoundTag data) {
        var encoded = data.getList("Rules", Tag.TAG_COMPOUND);
        if (encoded.isEmpty()) return List.of(Rule.readOne(data));
        var rules = new ArrayList<Rule>(Math.min(encoded.size(), MAX_RULES));
        for (int index = 0; index < Math.min(encoded.size(), MAX_RULES); index++) {
            rules.add(Rule.readOne(encoded.getCompound(index)));
        }
        return List.copyOf(rules);
    }

    static CompoundTag writeRules(List<Rule> rules) {
        var data = new CompoundTag();
        var encoded = new ListTag();
        for (var rule : rules) encoded.add(rule.write());
        data.put("Rules", encoded);
        return data;
    }

    static List<StationAction> actions(CompoundTag data) {
        return readRules(data).stream().flatMap(rule -> rule.actions().stream()).toList();
    }

    @Override protected MapCodec<StationTrigger> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) {
        return hidden(state) || state.getValue(TriggerDisguise.ACTIVE) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Tile(pos, state); }
    static boolean canDisguise(BlockState state) { return TriggerDisguise.supports(state); }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (hidden(state)) return Shapes.empty();
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? OUTLINE : copy.getShape(level, pos, context);
    }

    @Override protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return hidden(state) || super.canBeReplaced(state, context);
    }

    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (hidden(state)) return Shapes.empty();
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? TriggerDisguise.collision(state) : copy.getCollisionShape(level, pos, context);
    }

    @Override public VoxelShape getSubLevelCollisionShape(BlockGetter level, BlockState state) {
        return hidden(state) ? Shapes.empty() : TriggerDisguise.collision(state);
    }

    @Override protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? Shapes.empty() : copy.getBlockSupportShape(level, pos);
    }

    @Override protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? Shapes.empty() : copy.getOcclusionShape(level, pos);
    }

    @Override protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? Shapes.empty() : copy.getInteractionShape(level, pos);
    }

    @Override protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? Shapes.empty() : copy.getVisualShape(level, pos, context);
    }

    @Override protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null || copy.propagatesSkylightDown(level, pos);
    }

    @Override protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? 0 : copy.getLightBlock(level, pos);
    }

    @Override public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? 0 : copy.getLightEmission(level, pos);
    }

    @Override protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? 1 : copy.getShadeBrightness(level, pos);
    }

    @Override public net.minecraft.world.level.material.MapColor getMapColor(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.level.material.MapColor fallback) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? fallback : copy.getMapColor(level, pos);
    }

    @Override protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? super.getDestroyProgress(state, player, level, pos) : copy.getDestroyProgress(player, level, pos);
    }

    @Override public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? !state.requiresCorrectToolForDrops() || player.hasCorrectToolForDrops(state) : copy.canHarvestBlock(level, pos, player);
    }

    @Override public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? getSoundType(state) : copy.getSoundType(level, pos, entity);
    }

    @Override public float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? getFriction() : copy.getFriction(level, pos, entity);
    }

    @Override public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? getExplosionResistance() : copy.getExplosionResistance(level, pos, explosion);
    }

    @Override public boolean canDropFromExplosion(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null || copy.canDropFromExplosion(level, pos, explosion);
    }

    @Override public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy != null && copy.isFlammable(level, pos, face);
    }

    @Override public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? 0 : copy.getFlammability(level, pos, face);
    }

    @Override public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? 0 : copy.getFireSpreadSpeed(level, pos, face);
    }

    @Override public ItemStack getCloneItemStack(BlockState state, HitResult hit, LevelReader level, BlockPos pos, Player player) {
        var copy = TriggerDisguise.at(state, level, pos);
        return copy == null ? new ItemStack(this) : copy.getCloneItemStack(hit, level, pos, player);
    }

    @Override protected void spawnDestroyParticles(Level level, Player player, BlockPos pos, BlockState state) {
        var copy = TriggerDisguise.at(state, level, pos);
        super.spawnDestroyParticles(level, player, pos, copy == null ? state : copy);
    }

    @Override protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        // Mining and explosions both supply the pre-removal tile to the loot context.
        var tile = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        var copy = tile instanceof Tile trigger ? trigger.disguise(state) : null;
        return copy == null ? List.of() : copy.getDrops(builder.withOptionalParameter(LootContextParams.BLOCK_ENTITY, null));
    }

    @Override public int getExpDrop(BlockState state, LevelAccessor level, BlockPos pos, @Nullable BlockEntity tile,
                                    @Nullable Entity breaker, ItemStack tool) {
        var copy = tile instanceof Tile trigger ? trigger.disguise(state) : TriggerDisguise.at(state, level, pos);
        return copy == null ? 0 : copy.getExpDrop(level, pos, null, breaker, tool);
    }
    @Override protected boolean isSignalSource(BlockState state) { return true; }
    @Override protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) { return state.getValue(POWERED) ? 15 : 0; }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, TURN, MIRRORED, TriggerDisguise.ACTIVE, TriggerDisguise.COLLISION, VISIBILITY);
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(TURN, state.getValue(TURN).getRotated(rotation));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) return state;
        var reversed = Rotation.NONE.getRotated(switch (state.getValue(TURN)) {
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
            case CLOCKWISE_180 -> Rotation.CLOCKWISE_180;
            case NONE -> Rotation.NONE;
        });
        if (mirror == Mirror.FRONT_BACK) reversed = reversed.getRotated(Rotation.CLOCKWISE_180);
        return state.setValue(TURN, reversed).cycle(MIRRORED);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel server
            ? createTickerHelper(type, StationBuilder.TRIGGER_TILE.get(), (ignored, pos, current, tile) -> tile.tick(server)) : null;
    }

    static BlockPos transform(BlockState state, BlockPos offset) {
        return StructureTemplate.transform(offset, state.getValue(MIRRORED) ? Mirror.LEFT_RIGHT : Mirror.NONE,
            state.getValue(TURN), BlockPos.ZERO);
    }

    static BlockPos toStoredOffset(BlockState state, BlockPos relative) {
        var north = transform(state, new BlockPos(0, 0, 1));
        var east = transform(state, new BlockPos(1, 0, 0));
        return new BlockPos(relative.getX() * east.getX() + relative.getZ() * east.getZ(), relative.getY(),
            relative.getX() * north.getX() + relative.getZ() * north.getZ());
    }

    static Vec3 worldPoint(Level level, BlockPos pos) {
        return worldPoint(level, pos, Vec3.atCenterOf(pos));
    }

    static Vec3 worldPoint(Level level, BlockPos pos, Vec3 local) {
        var hull = Sable.HELPER.getContaining(level, pos);
        return hull == null ? local : hull.logicalPose().transformPosition(local);
    }

    static void validateTemplate(CompoundTag data, BlockState state, BlockPos offset, Vec3i size, List<String> errors) {
        var rules = readRules(data);
        for (int index = 0; index < rules.size(); index++) {
            var rule = rules.get(index);
            var trigger = "Trigger at " + offset.toShortString() + ", event " + (index + 1) + " (" + rule.radius() + " blocks)";
            if (rule.actions().isEmpty()) errors.add(trigger + " has no actions");
            for (var action : rule.actions()) {
                var target = offset.offset(transform(state, action.offset()));
                if (target.getX() < 0 || target.getY() < 0 || target.getZ() < 0
                    || target.getX() >= size.getX() || target.getY() >= size.getY() || target.getZ() >= size.getZ()) {
                    errors.add(trigger + " links outside the selection");
                }
            }
        }
    }

    static BlockPos readOffset(CompoundTag action) {
        var target = action.getCompound("target");
        return new BlockPos(target.getInt("x"), target.getInt("y"), target.getInt("z"));
    }

    static void writeOffset(CompoundTag data, BlockPos offset) {
        var target = new CompoundTag();
        target.putInt("x", offset.getX());
        target.putInt("y", offset.getY());
        target.putInt("z", offset.getZ());
        data.put("target", target);
    }

    static void enable(ServerLevel level, BlockPos pos, boolean enable) {
        if (level.getBlockEntity(pos) instanceof Tile tile) {
            tile.events.setEnabled(enable);
            tile.setChanged();
        }
    }

    static final class Tile extends BlockEntity {
        private final TriggerDisguise disguise = new TriggerDisguise();
        private StationTriggerEvents events = new StationTriggerEvents(readRules(new CompoundTag()));
        private boolean draft = true;

        Tile(BlockPos pos, BlockState state) { super(StationBuilder.TRIGGER_TILE.get(), pos, state); }

        @Nullable BlockState disguise() { return disguise(getBlockState()); }

        @Nullable BlockState disguise(BlockState triggerState) {
            return triggerState.getValue(VISIBILITY) == Visibility.MARKER && triggerState.getValue(TriggerDisguise.ACTIVE)
                ? disguise.get(triggerState) : null;
        }

        boolean setDisguise(@Nullable BlockState state) {
            return setAppearance(state, false);
        }

        boolean invisibleOnStructures() { return getBlockState().getValue(VISIBILITY) != Visibility.MARKER; }

        boolean setAppearance(@Nullable BlockState state, boolean invisible) {
            if (!(level instanceof ServerLevel server)) return false;
            var visibility = invisible ? concealedVisibility(server) : Visibility.MARKER;
            return disguise.configure(this, server, state, visibility);
        }

        private Visibility concealedVisibility(ServerLevel level) {
            if (draft) return Visibility.EDITING;
            return hidden(getBlockState()) || Sable.HELPER.getContaining(level, worldPosition) != null
                ? Visibility.HIDDEN : Visibility.EDITING;
        }

        private void saveDisguise(CompoundTag tag, HolderLookup.Provider registries) { disguise.save(tag); }
        private void loadDisguise(CompoundTag tag, HolderLookup.Provider registries) { disguise.load(tag, registries); }

        @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            var tag = new CompoundTag();
            saveDisguise(tag, registries);
            return tag;
        }

        @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) { loadDisguise(tag, registries); }

        @Override public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
            loadDisguise(packet.getTag(), registries);
        }

        @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

        Rule rule() { return rules().getFirst(); }
        List<Rule> rules() { return events.rules(); }
        boolean draft() { return draft; }

        void configure(Rule next, boolean draft) {
            configure(List.of(next), draft);
        }

        void configure(List<Rule> next, boolean draft) {
            events = new StationTriggerEvents(next);
            this.draft = draft;
            if (level instanceof ServerLevel server) setPower(server, false);
            setChanged();
        }

        void setPower(ServerLevel level, boolean powered) {
            if (isRemoved()) return;
            var state = getBlockState();
            var updated = state.setValue(POWERED, powered);
            if (invisibleOnStructures()) updated = updated.setValue(VISIBILITY, concealedVisibility(level));
            if (state != updated) level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
        }

        private void tick(ServerLevel level) {
            setPower(level, !draft && !StationAssemblyEditor.isEditor(level) && events.tick(level, this));
        }

        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            saveDisguise(tag, registries);
            tag.merge(writeRules(rules()));
            if (draft) tag.putBoolean("Draft", true);
            tag.put("Runtime", events.save());
        }

        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            loadDisguise(tag, registries);
            events = new StationTriggerEvents(readRules(tag));
            events.load(tag.getCompound("Runtime"));
            draft = tag.getBoolean("Draft");
        }
    }
}
