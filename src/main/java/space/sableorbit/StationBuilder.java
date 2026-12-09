package space.sableorbit;

import com.hbm.blocks.generic.BlockLoot.TileEntityLoot;
import com.ntmspace.orbit.Orbit;
import com.ntmspace.rocket.DriveBody;
import com.ntmspace.world.SolarSystem;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.stream.Stream;
import net.minecraft.FileUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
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
import net.minecraft.server.MinecraftServer;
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
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class StationBuilder {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("sableorbits");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("sableorbits");
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "sableorbits");
    static final net.neoforged.neoforge.registries.DeferredBlock<StationTrigger> TRIGGER = BLOCKS.register("station_trigger", StationTrigger::new);
    static final net.neoforged.neoforge.registries.DeferredItem<Item> WAND = ITEMS.register("station_builder", BuilderWand::new);
    private static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> TRIGGER_ITEM = ITEMS.registerSimpleBlockItem(TRIGGER);
    static final net.neoforged.neoforge.registries.DeferredHolder<BlockEntityType<?>, BlockEntityType<StationTrigger.Tile>> TRIGGER_TILE =
        TILES.register("station_trigger", () -> BlockEntityType.Builder.of(StationTrigger.Tile::new, TRIGGER.get()).build(null));
    private static final Map<ServerPlayer, Session> SESSIONS = new WeakHashMap<>();
    private static final Map<MinecraftServer, ArrayDeque<PendingSample>> SAMPLES = new WeakHashMap<>();
    private record PendingSample(ServerPlayer player, UUID editor, StationLootTables.Sampling sampling) {}
    private static final Map<MinecraftServer, Catalog> CATALOGS = new WeakHashMap<>();
    private record Catalog(UUID revision, ListTag assemblies, ListTag templates) {}

    public static synchronized void invalidateCatalogs() { CATALOGS.clear(); }

    private static synchronized Catalog catalog(ServerLevel level) {
        return CATALOGS.computeIfAbsent(level.getServer(), ignored -> new Catalog(UUID.randomUUID(),
            listIds(StationWorkshop.listAssemblies(level)), listIds(StationWorkshop.listTemplates(level))));
    }

    enum Mode {
        EDIT("Edit or mark a block"), FIRST("Select first corner"), SECOND("Select second corner"),
        PROP("Convert a block or multiblock"), ITEM_PROP("Place floating-item salvage"), PILE("Place loot pile"),
        PLACE_DRAFT("Click a face to place the draft"), PICK_ASSEMBLY("Click a block on the hull to select");

        final String label;

        Mode(String label) { this.label = label; }
    }

    private record ExportTarget(ResourceLocation id, boolean assembly) {}
    private record PilePlacement(BlockPos pos, Direction face, SubLevel plot) {}

    private static final class Session {
        Mode mode = Mode.EDIT;
        ResourceLocation dimension;
        BlockPos mark;
        BlockPos inspected;
        UUID editor;
        BlockEntity editing;
        boolean editingLoot;
        boolean editingAssembly;
        PilePlacement placingPile;
        ResourceLocation draftToPlace;
        ResourceLocation templateId;
        ResourceLocation draftId;
        ExportTarget export;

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
            placingPile = null;
            draftToPlace = null;
            export = null;
            mode = Mode.EDIT;
        }
    }

    private StationBuilder() {}

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> WorkshopExport.recoverAll(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> tickSamples(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> SAMPLES.remove(event.getServer()));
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
                if (StationAssemblyEditor.editing(server) || StationWorkshop.isAssemblyPlaytest(server)) openAssembly(server, session);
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
                if (tile instanceof StationTrigger.Tile || tile instanceof TileEntityLoot) open(player, session, tile);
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
                var state = new CompoundTag();
                state.putBoolean("ShowHullTools", true);
                openAssembly(player, session, state);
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
            case ITEM_PROP -> {
                var display = player.getOffhandItem();
                if (display.isEmpty()) {
                    player.sendSystemMessage(Component.literal("Hold the item to display in your off hand."));
                    return;
                }
                placed(player, session, next, StationSalvage.captureItem(player, next, display, StationSalvage.Reward.EMPTY));
            }
            case PILE -> {
                if (!sameFrame(level, pos, next)) {
                    player.sendSystemMessage(Component.literal("Choose a face with room for the pile on the same hull."));
                    return;
                }
                var error = StationLootPiles.placementError(player, next);
                if (error != null) {
                    player.sendSystemMessage(error);
                    return;
                }
                var placement = new PilePlacement(next, context.getClickedFace(), Sable.HELPER.getContaining(level, next));
                session.mode = Mode.EDIT;
                open(player, session, null, new CompoundTag(), placement);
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
        open(player, session, tile, new CompoundTag());
    }

    private static void open(ServerPlayer player, Session session, BlockEntity tile, CompoundTag data) {
        open(player, session, tile, data, null);
    }

    private static void open(ServerPlayer player, Session session, BlockEntity tile, CompoundTag data, PilePlacement placement) {
        session.editor = UUID.randomUUID();
        session.editing = tile;
        session.editingLoot = false;
        session.editingAssembly = false;
        session.placingPile = placement;
        session.export = null;
        boolean nativePile = placement != null || tile instanceof TileEntityLoot;
        if (nativePile) {
            data.putBoolean("NativePile", true);
            if (tile instanceof TileEntityLoot pile) {
                StationLootPiles.writeItems(data, StationLootPiles.items(pile), player.registryAccess());
            }
        } else if (tile instanceof StationTrigger.Tile trigger) {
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
        if (tile == null && !nativePile) {
            data.put("Templates", catalog(player.serverLevel()).templates());
            if (session.templateId != null) data.putString("TemplateId", session.templateId.toString());
            data.putBoolean("Editing", StationAssemblyEditor.editing(player));
            data.putBoolean("Playtest", StationWorkshop.hasPlaytest(player));
        }
        if (tile != null && !nativePile) data.put("AvailableLoot", availableLoot(player.serverLevel()));
        if (tile != null && !nativePile && session.mark != null && sameFrame(player.serverLevel(), tile.getBlockPos(), session.mark)) {
            var offset = session.mark.subtract(tile.getBlockPos());
            if (tile instanceof StationTrigger.Tile trigger) offset = StationTrigger.toStoredOffset(trigger.getBlockState(), offset);
            data.putLong("Mark", offset.asLong());
        }
        data.putString("Mode", session.mode.name());
        int editor = tile instanceof StationTrigger.Tile ? Open.TRIGGER : tile == null && !nativePile ? Open.WORKSHOP : Open.SALVAGE;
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

    static void saveReward(CompoundTag data, StationSalvage.Reward reward, HolderLookup.Provider registries) {
        var items = new ListTag();
        for (var stack : reward.stacks()) if (!stack.isEmpty()) items.add(stack.save(registries));
        data.put("Reward", items);
        if (reward.lootTable() != null) data.putString("Loot", reward.lootTable().toString());
        else data.remove("Loot");
    }

    private static StationSalvage.Reward loadReward(CompoundTag data, HolderLookup.Provider registries) {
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
        if ("close".equals(packet.data().getString("LootOp"))) {
            var current = SESSIONS.get(player);
            if (current != null && current.editingLoot && packet.token().equals(current.editor)) {
                current.editingLoot = false;
                current.editor = null;
                current.editing = null;
                var pending = SAMPLES.get(player.getServer());
                if (pending != null) pending.removeIf(job -> job.player() == player && job.editor().equals(packet.token()));
            }
            return;
        }
        if (!canBuild(player) || (!player.getMainHandItem().is(WAND.get()) && !player.getOffhandItem().is(WAND.get()))) return;
        var session = session(player);
        if (!packet.token().equals(session.editor)) return;
        if (session.export != null) {
            handleExport(player, session, packet.data());
            return;
        }
        if (session.editingLoot) {
            handleLoot(player, session, packet.data());
            return;
        }
        session.editor = null;
        if (session.editingAssembly) {
            session.editingAssembly = false;
            handleAssembly(player, session, packet.data());
            return;
        }
        var tile = session.editing;
        var placement = session.placingPile;
        session.editing = null;
        session.placingPile = null;
        if (placement != null) {
            var level = player.serverLevel();
            var pos = placement.pos();
            if (Sable.HELPER.getContaining(level, pos) != placement.plot()) {
                player.sendSystemMessage(Component.literal("The selected hull is no longer available."));
                return;
            }
            var items = StationLootPiles.readItems(packet.data(), player.registryAccess());
            var failure = StationLootPiles.place(player, pos, placement.face(), items);
            if (failure != null) player.sendSystemMessage(failure);
            else player.displayClientMessage(Component.literal("HBM loot pile placed"), true);
            return;
        }
        if (tile == null) {
            if (packet.data().contains("WorkshopOp", Tag.TAG_STRING)) {
                handleWorkshop(player, session, packet.data());
                return;
            }
            if (packet.data().getBoolean("OpenAssembly")) {
                openAssembly(player, session);
                return;
            }
            if (packet.data().getString("LootOp").equals("open")) {
                openLoot(player, session, null);
                return;
            }
            if (packet.data().contains("PlaceTemplate", Tag.TAG_STRING)) {
                var id = resourceId(packet.data(), "PlaceTemplate");
                if (id == null || StationWorkshop.findTemplate(player.serverLevel(), id).isEmpty()) {
                    player.sendSystemMessage(Component.literal("No saved structure with that template ID."));
                    return;
                }
                session.templateId = id;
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
        if (!level.hasChunkAt(pos) || level.getBlockEntity(pos) != tile
                || player.getEyePosition().distanceToSqr(StationTrigger.worldPoint(level, pos)) > 144) {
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
        } else if (tile instanceof TileEntityLoot pile) {
            var failure = StationLootPiles.edit(player, pile, StationLootPiles.readItems(packet.data(), player.registryAccess()));
            if (failure != null) {
                player.sendSystemMessage(failure);
                return;
            }
        } else if (tile instanceof StationSalvage.Tile salvage) {
            salvage.configure(loadReward(packet.data(), player.registryAccess()),
                ItemStack.parseOptional(player.registryAccess(), packet.data().getCompound("Display")));
        }
        player.displayClientMessage(Component.literal("Station toolkit settings saved"), true);
        overlay(player, session);
    }

    private static void handleWorkshop(ServerPlayer player, Session session, CompoundTag data) {
        var operation = data.getString("WorkshopOp");
        var id = resourceId(data, "TemplateId");
        if (id != null) session.templateId = id;
        switch (operation) {
            case "save" -> {
                var state = new CompoundTag();
                if (id == null) state.putString("Notice", "Enter a valid template ID.");
                else if (StationWorkshop.save(player, id) == 1) state.putString("Notice", "Saved " + id + ".");
                else state.putString("Notice", "Could not save the selection. See chat for details.");
                open(player, session, null, state);
            }
            case "validate", "test_orbit", "test_falling" -> {
                var template = id != null && StationWorkshop.findTemplate(player.serverLevel(), id).isPresent() ? id : null;
                if (operation.equals("validate")) StationWorkshop.validate(player, template);
                else StationWorkshop.test(player, operation.equals("test_orbit") ? StationStructures.Kind.ORBITAL
                    : StationStructures.Kind.FALLING, template);
            }
            case "add_template" -> {
                if (id != null && StationAssemblyEditor.addTemplate(player, id) == 1) {
                    openAssembly(player, session(player));
                } else {
                    var state = new CompoundTag();
                    state.putString("Notice", id == null ? "Enter a valid template ID." : "Could not add the template. See chat for details.");
                    open(player, session(player), null, state);
                }
            }
            case "enter", "leave" -> {
                int result = operation.equals("enter") ? StationAssemblyEditor.enter(player, null) : StationAssemblyEditor.leave(player);
                if (result == 0) open(player, session(player), null);
            }
            case "reset_test" -> StationWorkshop.reset(player);
            case "leave_test" -> StationWorkshop.leave(player);
            case "export_menu" -> {
                if (id != null) openExport(player, session, new ExportTarget(id, false), new CompoundTag());
                else {
                    var state = new CompoundTag();
                    state.putString("Notice", "Enter a valid template ID.");
                    open(player, session, null, state);
                }
            }
        }
    }

    private static void handleAssembly(ServerPlayer player, Session session, CompoundTag data) {
        var operation = data.getString("AssemblyOp");
        var id = resourceId(data, "DraftId");
        if (id != null) session.draftId = id;
        var state = new CompoundTag();
        if (data.hasUUID("CatalogRevision")) state.putUUID("CatalogRevision", data.getUUID("CatalogRevision"));
        switch (operation) {
            case "tools" -> {
                open(player, session, null);
                return;
            }
            case "pick" -> {
                session.mode = Mode.PICK_ASSEMBLY;
                player.displayClientMessage(Component.literal(Mode.PICK_ASSEMBLY.label), true);
                return;
            }
            case "save_draft", "start_new" -> {
                boolean starting = operation.equals("start_new");
                boolean saving = !starting || data.getBoolean("SaveDraft");
                if (starting && !data.contains("SaveDraft", Tag.TAG_BYTE)) return;
                if (saving && id == null) state.putString("Notice", "Enter a valid assembly ID.");
                else if (saving && !data.getBoolean("Overwrite") && assemblyExists(player.serverLevel(), id)) {
                    state.putString("ConfirmOverwrite", id.toString());
                    state.putString("ConfirmOperation", operation);
                } else if (starting) {
                    boolean started = StationAssemblyEditor.startNew(player, saving, id) == 1;
                    state.putBoolean("StartedNew", started);
                    if (started) session.draftId = null;
                    else state.putString("Notice", "Could not start a new assembly. See chat for details.");
                } else {
                    var captured = StationAssemblyEditor.captureDraft(player);
                    boolean saved = captured.isPresent() && StationWorkshop.saveAssembly(player, id, captured.get()) == 1;
                    state.putString("Notice", saved ? "Saved " + id + "." : "Could not save the assembly. See chat for details.");
                }
            }
            case "load" -> {
                if (id != null && StationAssemblyEditor.load(player, id) == 1) return;
                state.putString("Notice", id == null ? "Enter a valid assembly ID." : "Could not load the assembly. See chat for details.");
            }
            case "load_template" -> {
                var template = resourceId(data, "TemplateId");
                if (template == null || StationAssemblyEditor.addTemplate(player, template) == 0) {
                    state.putString("Notice", "Could not add the template. See chat for details.");
                }
            }
            case "enter" -> { if (StationAssemblyEditor.enter(player, null) == 1) return; }
            case "leave" -> { if (StationAssemblyEditor.leave(player) == 1) return; }
            case "validate" -> {
                StationWorkshop.validateAssembly(player);
                return;
            }
            case "test" -> { if (StationWorkshop.testAssembly(player) == 1) return; }
            case "reset_test" -> { if (StationWorkshop.reset(player) == 1) return; }
            case "leave_test" -> { if (StationWorkshop.leave(player) == 1) return; }
            case "export_menu" -> {
                if (id != null) {
                    openExport(player, session, new ExportTarget(id, true), state);
                    return;
                }
                state.putString("Notice", "Enter a valid assembly ID.");
            }
            case "inspect", "preview_pose" -> {
                StationAssemblyEditor.apply(player, data);
                overlay(player, session);
                return;
            }
            case "focus", "main", "remove", "name", "apply_pose", "cancel_pose" -> {
                StationAssemblyEditor.apply(player, data);
                state.putBoolean("ShowHullTools", true);
            }
            case "new_part", "physics" -> StationAssemblyEditor.apply(player, data);
            default -> { return; }
        }
        openAssembly(player, session(player), state);
    }

    private static boolean assemblyExists(ServerLevel level, ResourceLocation id) {
        // A pack can be edited on disk while a picker is open. Check the actual destination before overwriting.
        try (var ids = StationWorkshop.listAssemblies(level)) {
            return ids.anyMatch(id::equals);
        }
    }

    private static ResourceLocation resourceId(CompoundTag data, String key) {
        var value = data.getString(key).strip();
        var id = value.isEmpty() || value.length() > 128 ? null : ResourceLocation.tryParse(value);
        return id != null && FileUtil.decomposePath(id.getPath()).result().isPresent() ? id : null;
    }

    private static void openLoot(ServerPlayer player, Session session, BlockEntity container) {
        session.editor = UUID.randomUUID();
        session.editing = container;
        session.editingLoot = true;
        session.editingAssembly = false;
        session.placingPile = null;
        session.export = null;
        var current = container == null ? null : StationLootContainers.table(container);
        lootEditor(player, session, current);
    }

    private static void openAssembly(ServerPlayer player, Session session) {
        openAssembly(player, session, new CompoundTag());
    }

    private static void openAssembly(ServerPlayer player, Session session, CompoundTag state) {
        session.editor = UUID.randomUUID();
        session.editing = null;
        session.editingLoot = false;
        session.editingAssembly = true;
        session.placingPile = null;
        session.export = null;
        var data = StationAssemblyEditor.screen(player).merge(state);
        if (session.draftId != null) data.putString("DraftId", session.draftId.toString());
        data.putBoolean("HasDraft", StationAssemblyEditor.hasDraft(player));
        data.putBoolean("Playtest", StationWorkshop.hasPlaytest(player));
        attachCatalog(player.serverLevel(), data);
        overlay(player, session);
        PacketDistributor.sendToPlayer(player, new Open(session.editor, Open.ASSEMBLY, data));
    }

    static void attachCatalog(ServerLevel level, CompoundTag data) {
        var catalog = catalog(level);
        if (!data.hasUUID("CatalogRevision") || !data.getUUID("CatalogRevision").equals(catalog.revision())) {
            data.put("Assemblies", catalog.assemblies());
            data.put("Templates", catalog.templates());
        }
        data.putUUID("CatalogRevision", catalog.revision());
    }

    private static ListTag listIds(Stream<ResourceLocation> ids) {
        var list = new ListTag();
        try (ids) {
            ids.map(ResourceLocation::toString).filter(id -> id.length() <= 128).distinct().sorted().limit(2500)
                .forEach(id -> list.add(StringTag.valueOf(id)));
        }
        return list;
    }

    private static void openExport(ServerPlayer player, Session session, ExportTarget target, CompoundTag data) {
        var bodies = new ListTag();
        var pending = new ArrayDeque<>(SolarSystem.KERBOL.satellites);
        while (!pending.isEmpty()) {
            var body = pending.removeFirst();
            pending.addAll(body.satellites);
            if (DriveBody.of(body) == null) continue;
            var entry = new CompoundTag();
            entry.putString("Id", body.name);
            entry.putString("Name", body.name.substring(0, 1).toUpperCase(Locale.ROOT) + body.name.substring(1));
            entry.putBoolean("Falling", Orbit.isLandable(body));
            bodies.add(entry);
        }
        data.put("Bodies", bodies);
        data.putString("Id", target.id().toString());
        data.putBoolean("Assembly", target.assembly());
        session.editor = UUID.randomUUID();
        session.editing = null;
        session.placingPile = null;
        session.export = target;
        PacketDistributor.sendToPlayer(player, new Open(session.editor, Open.EXPORT, data));
    }

    private static void handleExport(ServerPlayer player, Session session, CompoundTag request) {
        var target = session.export;
        var operation = request.getString("ExportOp");
        if (operation.equals("export")) {
            StationStructures.Kind kind = null;
            var name = request.getString("Kind");
            for (var option : StationStructures.Kind.values()) if (option.name().equals(name)) kind = option;
            var selected = request.getList("Bodies", Tag.TAG_STRING);
            if (kind == null || selected.size() > 128) return;
            var bodies = new LinkedHashSet<String>();
            for (int index = 0; index < selected.size(); index++) bodies.add(selected.getString(index));
            if (StationWorkshop.export(player, target.id(), List.copyOf(bodies), kind, target.assembly()) == 0) {
                var state = new CompoundTag();
                state.putString("Notice", "Export failed. See chat for details.");
                state.putString("Kind", kind.name());
                state.put("Selected", selected);
                openExport(player, session, target, state);
                return;
            }
        } else if (!operation.equals("back")) return;
        var state = new CompoundTag();
        if (operation.equals("export")) state.putString("Notice", "Exported " + target.id() + ". See chat for the datapack path.");
        if (target.assembly()) openAssembly(player, session(player), state);
        else open(player, session(player), null, state);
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
        var pending = SAMPLES.get(player.getServer());
        if (pending != null) pending.removeIf(job -> job.player() == player);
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
            var sampling = StationLootTables.beginSample(level, id, draft, player, request.getInt("Trials"), scenario);
            SAMPLES.computeIfAbsent(player.getServer(), ignored -> new ArrayDeque<>())
                .addLast(new PendingSample(player, session.editor, sampling));
            return;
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

    private static void tickSamples(MinecraftServer server) {
        var pending = SAMPLES.get(server);
        if (pending == null) return;
        long started = System.nanoTime();
        for (int rolls = 0; rolls < 64 && !pending.isEmpty(); rolls++) {
            var job = pending.removeFirst();
            var player = job.player();
            var session = SESSIONS.get(player);
            if (session != null && job.editor().equals(session.editor) && session.editingLoot
                    && player.serverLevel().dimension().location().equals(session.dimension)
                    && server.getPlayerList().getPlayer(player.getUUID()) == player && canBuild(player)) {
                var sampling = job.sampling();
                try { sampling.roll(); }
                catch (RuntimeException error) {
                    com.mojang.logging.LogUtils.getLogger().warn("Could not sample workshop loot", error);
                    sendSample(player, job.editor(), new StationLootTables.Sample(List.of("Could not roll this table. Check the server log."),
                        List.of(), 0, 0));
                    break;
                }
                if (sampling.finished()) sendSample(player, job.editor(), sampling.result());
                else pending.addLast(job);
            }
            if (System.nanoTime() - started >= 1_000_000L) break;
        }
        if (pending.isEmpty()) SAMPLES.remove(server);
    }

    private static void sendSample(ServerPlayer player, UUID editor, StationLootTables.Sample sample) {
        var reply = new CompoundTag();
        var messages = new ListTag();
        sample.errors().forEach(message -> messages.add(StringTag.valueOf(message)));
        reply.put("Messages", messages);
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
        PacketDistributor.sendToPlayer(player, new Open(editor, Open.LOOT_REPLY, reply));
    }

    record Open(UUID token, int editor, CompoundTag data) implements CustomPacketPayload {
        static final int WORKSHOP = 0;
        static final int TRIGGER = 1;
        static final int SALVAGE = 2;
        static final int LOOT = 3;
        static final int ASSEMBLY = 4;
        static final int LOOT_REPLY = 5;
        static final int EXPORT = 6;

        private static final Type<Open> TYPE = new Type<>(id("workshop_open"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.of((buf, value) -> {
            buf.writeUUID(value.token); buf.writeVarInt(value.editor); buf.writeNbt(value.data);
        }, buf -> new Open(buf.readUUID(), buf.readVarInt(), readTag(buf, 2 * 1024 * 1024)));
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
        return readTag(buffer, 256 * 1024);
    }

    private static CompoundTag readTag(RegistryFriendlyByteBuf buffer, int limit) {
        var tag = buffer.readNbt(NbtAccounter.create(limit));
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
