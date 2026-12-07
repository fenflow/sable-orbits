package space.sableorbit;

import dev.ryanhcode.sable.Sable;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class StationBuilder {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("sableorbits");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("sableorbits");
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "sableorbits");
    static final net.neoforged.neoforge.registries.DeferredBlock<StationTrigger> TRIGGER = BLOCKS.register("station_trigger", StationTrigger::new);
    static final net.neoforged.neoforge.registries.DeferredItem<Item> WAND = ITEMS.register("station_builder", BuilderWand::new);
    private static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> TRIGGER_ITEM = ITEMS.registerSimpleBlockItem(TRIGGER);
    static final net.neoforged.neoforge.registries.DeferredHolder<BlockEntityType<?>, BlockEntityType<StationTrigger.Tile>> TRIGGER_TILE =
        TILES.register("station_trigger", () -> BlockEntityType.Builder.of(StationTrigger.Tile::new, TRIGGER.get()).build(null));
    private static final Map<ServerPlayer, Session> SESSIONS = new WeakHashMap<>();

    enum Mode {
        EDIT("Edit or mark a block"), FIRST("Select first corner"), SECOND("Select second corner"),
        PROP("Convert a block or multiblock"), ITEM_PROP("Place floating-item salvage"), PILE("Place loot pile"),
        PLACE_DRAFT("Click a face to place the draft"), PICK_ASSEMBLY("Click a block on the hull to select");

        final String label;

        Mode(String label) { this.label = label; }
    }

    private static final class Session {
        Mode mode = Mode.EDIT;
        ResourceLocation dimension;
        BlockPos mark;
        BlockPos inspected;
        UUID editor;
        BlockEntity editing;
        boolean editingLoot;
        boolean editingAssembly;
        ResourceLocation draftToPlace;

        void enter(ServerLevel level) {
            var next = level.dimension().location();
            if (next.equals(dimension)) return;
            dimension = next;
            mark = null;
            inspected = null;
            editor = null;
            editing = null;
            editingLoot = false;
            editingAssembly = false;
            draftToPlace = null;
            mode = Mode.EDIT;
        }
    }

    private StationBuilder() {}

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
        bus.addListener(StationBuilder::network);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(WAND.get());
                event.accept(TRIGGER_ITEM.get());
            }
        });
    }

    static boolean canBuild(Player player) {
        return player.isCreative() && player.hasPermissions(2);
    }

    private static final class BuilderWand extends Item {
        BuilderWand() { super(new Item.Properties().stacksTo(1)); }

        @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (!canBuild(player)) return InteractionResultHolder.fail(player.getItemInHand(hand));
            if (player instanceof ServerPlayer server) {
                var session = session(server);
                if (StationAssemblyEditor.editing(server)) openAssembly(server, session);
                else open(server, session, null);
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }

        @Override public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
            var player = context.getPlayer();
            if (player == null || !canBuild(player)) return InteractionResult.FAIL;
            if (player instanceof ServerPlayer server) useBlock(server, context);
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
    }

    private static Session session(ServerPlayer player) {
        var session = SESSIONS.computeIfAbsent(player, ignored -> new Session());
        session.enter(player.serverLevel());
        return session;
    }

    private static void useBlock(ServerPlayer player, UseOnContext context) {
        var session = session(player);
        var pos = context.getClickedPos();
        var level = player.serverLevel();
        var next = pos.relative(context.getClickedFace());
        if (player.isShiftKeyDown() && session.mode != Mode.PLACE_DRAFT && session.mode != Mode.PICK_ASSEMBLY) {
            setMark(player, session, pos);
            return;
        }
        switch (session.mode) {
            case EDIT -> {
                var tile = level.getBlockEntity(pos);
                if (tile instanceof StationTrigger.Tile) open(player, session, tile);
                else if (StationLootContainers.supported(tile)) openLoot(player, session, tile);
                else {
                    var salvage = StationSalvage.tileAt(level, pos);
                    if (salvage == null) setMark(player, session, pos);
                    else open(player, session, salvage);
                }
            }
            case FIRST, SECOND -> {
                StationWorkshop.setCorner(player, pos, session.mode == Mode.SECOND);
                session.mode = session.mode == Mode.FIRST ? Mode.SECOND : Mode.EDIT;
                overlay(player, session);
            }
            case PROP -> placed(player, session, pos, StationSalvage.capture(player, pos, StationSalvage.Reward.EMPTY));
            case PICK_ASSEMBLY -> {
                StationAssemblyEditor.pick(player, pos);
                session.mode = Mode.EDIT;
                openAssembly(player, session);
            }
            case PLACE_DRAFT -> {
                if (session.draftToPlace != null && StationWorkshop.placeDraft(player, session.draftToPlace, next) != 0) {
                    session.draftToPlace = null;
                    session.mode = Mode.EDIT;
                    session.mark = null;
                    session.inspected = null;
                    overlay(player, session);
                }
            }
            case ITEM_PROP, PILE -> {
                var display = player.getOffhandItem();
                if (display.isEmpty() && session.mode == Mode.ITEM_PROP) {
                    player.sendSystemMessage(Component.literal("Hold the item to display in your off hand."));
                    return;
                }
                var error = session.mode == Mode.PILE ? StationSalvage.placePile(player, next, display, StationSalvage.Reward.EMPTY)
                    : StationSalvage.captureItem(player, next, display, StationSalvage.Reward.EMPTY);
                placed(player, session, next, error);
            }
        }
    }

    private static void placed(ServerPlayer player, Session session, BlockPos pos, Component error) {
        if (error != null) {
            player.sendSystemMessage(error);
            return;
        }
        session.mode = Mode.EDIT;
        open(player, session, StationSalvage.tileAt(player.serverLevel(), pos));
    }

    private static void setMark(ServerPlayer player, Session session, BlockPos pos) {
        session.mark = pos.immutable();
        player.displayClientMessage(Component.literal("Marked target at " + pos.toShortString()), true);
        overlay(player, session);
    }

    private static void open(ServerPlayer player, Session session, BlockEntity tile) {
        session.editor = UUID.randomUUID();
        session.editing = tile;
        session.editingLoot = false;
        session.editingAssembly = false;
        var data = new CompoundTag();
        if (tile instanceof StationTrigger.Tile trigger) {
            session.inspected = trigger.getBlockPos();
            data = StationTrigger.writeRules(trigger.rules());
            data.putBoolean("Draft", trigger.draft());
            data.putBoolean("InvisibleOnStructures", trigger.invisibleOnStructures());
            var disguise = trigger.disguise();
            if (disguise != null) data.put("Disguise", NbtUtils.writeBlockState(disguise));
            if (session.mark != null && player.serverLevel().hasChunkAt(session.mark)) {
                var marked = player.serverLevel().getBlockState(session.mark);
                if (StationTrigger.canDisguise(marked)) data.put("MarkedDisguise", NbtUtils.writeBlockState(marked));
            }
            overlay(player, session);
        } else if (tile instanceof StationSalvage.Tile salvage) {
            saveReward(data, salvage.reward(), player.registryAccess());
            if (!salvage.display().isEmpty()) data.put("Display", salvage.display().save(player.registryAccess()));
        }
        if (tile == null) {
            var templates = new ListTag();
            try (var ids = StationWorkshop.listTemplates(player.serverLevel())) {
                ids.map(ResourceLocation::toString).filter(id -> id.length() <= 128).distinct().sorted().limit(2500)
                    .forEach(id -> templates.add(StringTag.valueOf(id)));
            }
            data.put("Templates", templates);
        }
        if (tile != null) data.put("AvailableLoot", availableLoot(player.serverLevel()));
        if (tile != null && session.mark != null && sameFrame(player.serverLevel(), tile.getBlockPos(), session.mark)) {
            var offset = session.mark.subtract(tile.getBlockPos());
            if (tile instanceof StationTrigger.Tile trigger) offset = StationTrigger.toStoredOffset(trigger.getBlockState(), offset);
            data.putLong("Mark", offset.asLong());
        }
        data.putString("Mode", session.mode.name());
        int editor = tile instanceof StationTrigger.Tile ? Open.TRIGGER : tile == null ? Open.WORKSHOP : Open.SALVAGE;
        PacketDistributor.sendToPlayer(player, new Open(session.editor, editor, data));
    }

    private static boolean sameFrame(ServerLevel level, BlockPos first, BlockPos second) {
        return Sable.HELPER.getContaining(level, first) == Sable.HELPER.getContaining(level, second);
    }

    private static void overlay(ServerPlayer player, Session session) {
        var data = new CompoundTag();
        StationAssemblyEditor.overlay(player, data);
        if (session.mark != null) data.putLong("Mark", session.mark.asLong());
        StationWorkshop.corner(player, false).ifPresent(first -> data.putLong("First", first.asLong()));
        StationWorkshop.corner(player, true).ifPresent(second -> data.putLong("Second", second.asLong()));
        if (session.inspected != null && player.serverLevel().hasChunkAt(session.inspected)
            && player.serverLevel().getBlockEntity(session.inspected) instanceof StationTrigger.Tile trigger) {
            data.putLong("Trigger", session.inspected.asLong());
            data.putIntArray("Radii", trigger.rules().stream().mapToInt(StationTrigger.Rule::radius).distinct().toArray());
            var targets = new java.util.LinkedHashSet<Long>();
            for (var rule : trigger.rules()) for (var action : rule.actions()) if (action.data().contains("target")) {
                targets.add(session.inspected.offset(StationTrigger.transform(trigger.getBlockState(), action.offset())).asLong());
            }
            data.putLongArray("Targets", java.util.List.copyOf(targets));
        }
        PacketDistributor.sendToPlayer(player, new Overlay(session.dimension, data));
    }

    static void refreshOverlay(ServerPlayer player) {
        if (player.getServer().getPlayerList().getPlayer(player.getUUID()) == player) overlay(player, session(player));
    }

    static void saveReward(CompoundTag data, StationSalvage.Reward reward, net.minecraft.core.HolderLookup.Provider registries) {
        var items = new net.minecraft.nbt.ListTag();
        for (var stack : reward.stacks()) if (!stack.isEmpty()) items.add(stack.save(registries));
        data.put("Reward", items);
        if (reward.lootTable() != null) data.putString("Loot", reward.lootTable().toString());
        else data.remove("Loot");
    }

    private static StationSalvage.Reward loadReward(CompoundTag data, net.minecraft.core.HolderLookup.Provider registries) {
        var items = data.getList("Reward", Tag.TAG_COMPOUND);
        var stacks = new java.util.ArrayList<ItemStack>();
        for (int i = 0; i < Math.min(items.size(), 24); i++) {
            var stack = ItemStack.parseOptional(registries, items.getCompound(i));
            if (!stack.isEmpty()) stacks.add(stack.copyWithCount(Math.min(64, stack.getCount())));
        }
        var loot = ResourceLocation.tryParse(data.getString("Loot"));
        return new StationSalvage.Reward(java.util.List.copyOf(stacks), loot);
    }

    private static void apply(ServerPlayer player, Save packet) {
        if (!canBuild(player) || (!player.getMainHandItem().is(WAND.get()) && !player.getOffhandItem().is(WAND.get()))) return;
        var session = session(player);
        if (!packet.token().equals(session.editor)) return;
        if (session.editingLoot) {
            handleLoot(player, session, packet.data());
            return;
        }
        session.editor = null;
        if (session.editingAssembly) {
            session.editingAssembly = false;
            if (packet.data().getString("AssemblyOp").equals("tools")) {
                open(player, session, null);
                return;
            }
            if (packet.data().getString("AssemblyOp").equals("pick")) {
                session.mode = Mode.PICK_ASSEMBLY;
                player.displayClientMessage(Component.literal(Mode.PICK_ASSEMBLY.label), true);
                return;
            }
            if (packet.data().getString("AssemblyOp").equals("start_new")) {
                var data = packet.data();
                boolean started = data.contains("SaveDraft", Tag.TAG_BYTE)
                    && StationAssemblyEditor.startNew(player, data.getBoolean("SaveDraft"),
                        ResourceLocation.tryParse(data.getString("DraftId"))) == 1;
                openAssembly(player, session(player), started);
                return;
            }
            StationAssemblyEditor.apply(player, packet.data());
            if (packet.data().getString("AssemblyOp").equals("inspect")
                    || packet.data().getString("AssemblyOp").equals("preview_pose")) overlay(player, session);
            else openAssembly(player, session);
            return;
        }
        var tile = session.editing;
        session.editing = null;
        if (tile == null) {
            if (packet.data().getBoolean("OpenAssembly")) {
                openAssembly(player, session);
                return;
            }
            if (packet.data().getString("LootOp").equals("open")) {
                openLoot(player, session, null);
                return;
            }
            if (packet.data().contains("PlaceTemplate", Tag.TAG_STRING)) {
                var id = ResourceLocation.tryParse(packet.data().getString("PlaceTemplate"));
                if (id == null || StationWorkshop.findTemplate(player.serverLevel(), id).isEmpty()) {
                    player.sendSystemMessage(Component.literal("No saved structure with that template ID."));
                    return;
                }
                session.draftToPlace = id;
                session.mode = Mode.PLACE_DRAFT;
                player.displayClientMessage(Component.literal(Mode.PLACE_DRAFT.label + " " + id), true);
                return;
            }
            for (var mode : Mode.values()) if (mode != Mode.PLACE_DRAFT && mode != Mode.PICK_ASSEMBLY
                    && mode.name().equals(packet.data().getString("Mode"))) {
                session.draftToPlace = null;
                session.mode = mode;
                player.displayClientMessage(Component.literal(mode.label), true);
                break;
            }
            overlay(player, session);
            return;
        }
        var level = player.serverLevel();
        var pos = tile.getBlockPos();
        if (level.getBlockEntity(pos) != tile || player.getEyePosition().distanceToSqr(StationTrigger.worldPoint(level, pos)) > 144) {
            player.sendSystemMessage(Component.literal("The edited block moved out of reach or was replaced."));
            return;
        }
        if (tile instanceof StationTrigger.Tile trigger) {
            var rules = StationTrigger.readRules(packet.data());
            for (var rule : rules) for (var action : rule.actions()) {
                if (action.type() == StationAction.Type.DESTRUCTIVE && !action.validDestruction()) {
                    player.sendSystemMessage(Component.literal("Choose an available effect and variant for the destructive event."));
                    return;
                }
                if (!action.data().contains("target")) continue;
                var target = action.offset();
                long reach = Math.abs((long)target.getX()) + Math.abs((long)target.getY()) + Math.abs((long)target.getZ());
                if (reach > 512 || !sameFrame(level, pos,
                    pos.offset(StationTrigger.transform(trigger.getBlockState(), target)))) {
                    player.sendSystemMessage(Component.literal("An action target must be within this structure's coordinate frame."));
                    return;
                }
            }
            if (packet.data().getBoolean("ChangeDisguise")) {
                var disguise = packet.data().contains("Disguise", Tag.TAG_COMPOUND)
                    ? NbtUtils.readBlockState(player.registryAccess().lookupOrThrow(Registries.BLOCK), packet.data().getCompound("Disguise")) : null;
                if (!trigger.setAppearance(disguise, packet.data().getBoolean("InvisibleOnStructures"))) {
                    player.sendSystemMessage(Component.literal("Choose a model block without a block entity or fluid as a disguise."));
                    return;
                }
            }
            trigger.configure(rules, packet.data().getBoolean("Draft"));
        } else if (tile instanceof StationSalvage.Tile salvage) {
            salvage.configure(loadReward(packet.data(), player.registryAccess()),
                ItemStack.parseOptional(player.registryAccess(), packet.data().getCompound("Display")));
        }
        player.displayClientMessage(Component.literal("Station toolkit settings saved"), true);
        overlay(player, session);
    }

    private static void openLoot(ServerPlayer player, Session session, BlockEntity container) {
        session.editor = UUID.randomUUID();
        session.editing = container;
        session.editingLoot = true;
        session.editingAssembly = false;
        var current = container == null ? null : StationLootContainers.table(container);
        lootEditor(player, session, current);
    }

    private static void openAssembly(ServerPlayer player, Session session) {
        openAssembly(player, session, false);
    }

    private static void openAssembly(ServerPlayer player, Session session, boolean startedNew) {
        session.editor = UUID.randomUUID();
        session.editing = null;
        session.editingLoot = false;
        session.editingAssembly = true;
        var data = StationAssemblyEditor.screen(player);
        data.putBoolean("StartedNew", startedNew);
        var assemblies = new ListTag();
        try (var ids = StationWorkshop.listAssemblies(player.serverLevel())) {
            ids.map(ResourceLocation::toString).filter(id -> id.length() <= 128).distinct().sorted().limit(2500)
                .forEach(id -> assemblies.add(StringTag.valueOf(id)));
        }
        data.put("Assemblies", assemblies);
        overlay(player, session);
        PacketDistributor.sendToPlayer(player, new Open(session.editor, Open.ASSEMBLY, data));
    }

    private static void lootEditor(ServerPlayer player, Session session, ResourceLocation id) {
        var data = new CompoundTag();
        data.putBoolean("Container", session.editing != null);
        var ids = new ListTag();
        for (var draftId : StationLootTables.ids(player.serverLevel())) ids.add(StringTag.valueOf(draftId.toString()));
        data.put("Ids", ids);
        data.put("AvailableLoot", availableLoot(player.serverLevel()));
        if (id != null) {
            data.putString("Id", id.toString());
            var draft = StationLootTables.get(player.serverLevel(), id);
            if (draft != null) data.put("Draft", draft.write(player.registryAccess()));
        }
        PacketDistributor.sendToPlayer(player, new Open(session.editor, Open.LOOT, data));
    }

    private static ListTag availableLoot(ServerLevel level) {
        var ids = new java.util.TreeSet<>(StationLootTables.ids(level));
        var registries = level.getServer().reloadableRegistries();
        for (var id : registries.getKeys(Registries.LOOT_TABLE)) {
            var table = registries.getLootTable(net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, id));
            if (table.getParamSet() == net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST) ids.add(id);
        }
        var encoded = new ListTag();
        for (var id : ids.stream().limit(2000).toList()) encoded.add(StringTag.valueOf(id.toString()));
        return encoded;
    }

    private static void handleLoot(ServerPlayer player, Session session, CompoundTag request) {
        var level = player.serverLevel();
        var parsedId = ResourceLocation.tryParse(request.getString("Id").strip());
        var id = parsedId == null || parsedId.getPath().isEmpty() ? null : parsedId;
        var reply = new CompoundTag();
        var operation = request.getString("LootOp");
        var messages = new ListTag();
        if (operation.equals("load") && id != null) {
            lootEditor(player, session, id);
            return;
        }
        if (operation.equals("sample")) {
            var draft = request.contains("Draft") ? StationLootTables.Draft.read(request.getCompound("Draft"), player.registryAccess()) : null;
            StationLootTables.Scenario scenario = StationLootTables.Scenario.CURRENT;
            for (var option : StationLootTables.Scenario.values()) {
                if (option.name().equals(request.getString("Scenario"))) scenario = option;
            }
            var sample = draft == null && scenario == StationLootTables.Scenario.CURRENT
                ? StationLootTables.sample(level, id, player, request.getInt("Trials"))
                : StationLootTables.sample(level, id, draft, player, request.getInt("Trials"), scenario);
            sample.errors().forEach(message -> messages.add(StringTag.valueOf(message)));
            var rows = new ListTag();
            for (var row : sample.rows().stream().limit(128).toList()) {
                var stack = new CompoundTag();
                stack.put("Stack", row.stack().save(player.registryAccess()));
                stack.putInt("Hits", row.hits());
                stack.putLong("Total", row.total());
                rows.add(stack);
            }
            reply.put("Rows", rows);
            reply.putInt("Rolls", sample.rolls());
            reply.putInt("Empty", sample.emptyRolls());
        } else if (id == null) {
            messages.add(StringTag.valueOf("Enter a valid loot table ID."));
        } else if (operation.equals("save")) {
            var draft = StationLootTables.Draft.read(request.getCompound("Draft"), player.registryAccess());
            var errors = StationLootTables.save(level, id, draft);
            errors.forEach(message -> messages.add(StringTag.valueOf(message)));
            if (errors.isEmpty()) {
                messages.add(StringTag.valueOf("Saved " + id + " in the world datapack. Run /reload to apply changes in game."));
                reply.putString("Saved", id.toString());
            }
        } else if (operation.equals("assign")) {
            var tile = session.editing;
            if (tile == null || level.getBlockEntity(tile.getBlockPos()) != tile
                || player.getEyePosition().distanceToSqr(StationTrigger.worldPoint(level, tile.getBlockPos())) > 144) {
                messages.add(StringTag.valueOf("The container moved out of reach or was replaced."));
            } else if (StationLootContainers.configure(level, tile, id)) {
                messages.add(StringTag.valueOf("Assigned " + id + " to this container"));
            } else messages.add(StringTag.valueOf("Choose an existing loot table or save this draft first."));
        }
        reply.put("Messages", messages);
        PacketDistributor.sendToPlayer(player, new Open(session.editor, Open.LOOT_REPLY, reply));
    }

    record Open(UUID token, int editor, CompoundTag data) implements CustomPacketPayload {
        static final int WORKSHOP = 0;
        static final int TRIGGER = 1;
        static final int SALVAGE = 2;
        static final int LOOT = 3;
        static final int ASSEMBLY = 4;
        static final int LOOT_REPLY = 5;

        private static final Type<Open> TYPE = new Type<>(id("workshop_open"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.of((buf, value) -> {
            buf.writeUUID(value.token); buf.writeVarInt(value.editor); buf.writeNbt(value.data);
        }, buf -> new Open(buf.readUUID(), buf.readVarInt(), readTag(buf)));
        @Override public Type<Open> type() { return TYPE; }
    }

    record Save(UUID token, CompoundTag data) implements CustomPacketPayload {
        private static final Type<Save> TYPE = new Type<>(id("workshop_save"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Save> CODEC = StreamCodec.of((buf, value) -> {
            buf.writeUUID(value.token); buf.writeNbt(value.data);
        }, buf -> new Save(buf.readUUID(), readTag(buf)));
        @Override public Type<Save> type() { return TYPE; }
    }

    record Overlay(ResourceLocation dimension, CompoundTag data) implements CustomPacketPayload {
        private static final Type<Overlay> TYPE = new Type<>(id("workshop_overlay"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Overlay> CODEC = StreamCodec.of((buf, value) -> {
            buf.writeResourceLocation(value.dimension); buf.writeNbt(value.data);
        }, buf -> new Overlay(buf.readResourceLocation(), readTag(buf)));
        @Override public Type<Overlay> type() { return TYPE; }
    }

    private static CompoundTag readTag(RegistryFriendlyByteBuf buffer) {
        var tag = buffer.readNbt(NbtAccounter.create(256 * 1024));
        return tag instanceof CompoundTag compound ? compound : new CompoundTag();
    }

    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("sableorbits", path); }

    private static void network(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Open.TYPE, Open.CODEC, (packet, context) -> StationBuilderScreen.open(packet))
            .playToClient(Overlay.TYPE, Overlay.CODEC, (packet, context) -> StationBuilderOverlay.receive(packet))
            .playToServer(Save.TYPE, Save.CODEC, (packet, context) -> {
                if (context.player() instanceof ServerPlayer player) apply(player, packet);
            });
    }
}
