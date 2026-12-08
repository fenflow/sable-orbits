package space.sableorbit;

import com.google.common.primitives.Ints;
import com.hbm.blocks.generic.BlockLoot.LootItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

final class StationBuilderScreen extends Screen {
    private static final int ACTION_ROW_HEIGHT = 21;
    private static final int ACTION_SCROLL_GUTTER = 9;
    private static final int WORKSHOP_HEIGHT = 252;
    private static String lastTemplate;

    private record Label(String text, int x, int y, int color) {}
    record Choice(String title, String value, ItemStack icon) {
        Choice(String title, String value) { this(title, value, ItemStack.EMPTY); }
    }

    private record RadiusEditor(CompoundTag settings, List<StationAction> actions) {
        RadiusEditor(StationTrigger.Rule rule) { this(rule.write(), new ArrayList<>(rule.actions())); }

        StationTrigger.Rule rule() {
            var fields = StationTrigger.Rule.read(settings);
            return new StationTrigger.Rule(fields.radius(), fields.lineOfSight(), fields.repeat(), fields.cooldown(), fields.enabled(),
                List.copyOf(actions));
        }
    }

    private final StationBuilder.Open packet;
    private final CompoundTag data;
    private final boolean nativePile;
    private final List<RadiusEditor> radii = new ArrayList<>();
    private final List<ItemStack> reward = new ArrayList<>();
    private final List<LootItem> pileItems = new ArrayList<>();
    private final List<EditBox> pileOffsetInputs = new ArrayList<>(3);
    private final List<Label> labels = new ArrayList<>();
    private final List<Button> actionButtons = new ArrayList<>();
    private int selected;
    private int firstAction;
    private int actionRows;
    private int radiusIndex;
    private int fieldPage;
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private int footer;
    private int workshopScroll;
    private int workshopLayoutHeight;
    private int noticeHeight;
    private String template;
    private ItemStack display = ItemStack.EMPTY;

    private StationBuilderScreen(StationBuilder.Open packet) {
        super(Component.literal(switch (packet.editor()) {
            case StationBuilder.Open.TRIGGER -> "Proximity trigger";
            case StationBuilder.Open.SALVAGE -> packet.data().getBoolean("NativePile") ? "HBM loot pile" : "Salvage and loot";
            default -> "Station workshop";
        }));
        this.packet = packet;
        data = packet.data().copy();
        nativePile = data.getBoolean("NativePile");
        template = lastTemplate;
        if (template == null) template = data.contains("TemplateId", Tag.TAG_STRING) ? data.getString("TemplateId") : "workshop:template";
        if (packet.editor() == StationBuilder.Open.TRIGGER) StationTrigger.readRules(data).forEach(rule -> radii.add(new RadiusEditor(rule)));
        if (packet.editor() == StationBuilder.Open.SALVAGE && Minecraft.getInstance().level != null) {
            var registries = Minecraft.getInstance().level.registryAccess();
            if (nativePile) {
                pileItems.addAll(StationLootPiles.readItems(data, registries));
            } else {
                for (var item : data.getList("Reward", Tag.TAG_COMPOUND)) {
                    if (item instanceof CompoundTag stack) reward.add(ItemStack.parseOptional(registries, stack));
                }
                display = ItemStack.parseOptional(registries, data.getCompound("Display"));
            }
        }
    }

    static void open(StationBuilder.Open packet) {
        switch (packet.editor()) {
            case StationBuilder.Open.ASSEMBLY -> Minecraft.getInstance().setScreen(StationAssemblyScreen.create(packet));
            case StationBuilder.Open.EXPORT -> Minecraft.getInstance().setScreen(new StationExportScreen(packet));
            case StationBuilder.Open.LOOT, StationBuilder.Open.LOOT_REPLY -> StationLootScreen.receive(packet);
            case StationBuilder.Open.WORKSHOP, StationBuilder.Open.TRIGGER, StationBuilder.Open.SALVAGE ->
                Minecraft.getInstance().setScreen(new StationBuilderScreen(packet));
            default -> {}
        }
    }

    @Override protected void init() {
        clearWidgets();
        labels.clear();
        actionButtons.clear();
        pileOffsetInputs.clear();
        panelWidth = Math.min(464, width - 12);
        panelHeight = Math.min(260, height - 12);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        footer = top + panelHeight - 29;
        if (packet.editor() == StationBuilder.Open.TRIGGER) trigger();
        else if (packet.editor() == StationBuilder.Open.SALVAGE) salvage();
        else workshop();
    }

    private void workshop() {
        panelWidth = Math.min(440, width - 12);
        workshopLayoutHeight = Math.min(WORKSHOP_HEIGHT, Math.max(232, height - 10));
        String notice = data.getString("Notice");
        noticeHeight = notice.isBlank() ? 0 : font.split(Component.literal(notice), panelWidth - 24).size() * font.lineHeight + 6;
        panelHeight = workshopLayoutHeight + noticeHeight;
        left = (width - panelWidth) / 2;
        workshopScroll = Math.clamp(workshopScroll, 0, Math.max(0, panelHeight + 8 - height));
        top = Math.max(4, (height - panelHeight) / 2) - workshopScroll;
        int x = left + 12;
        int span = panelWidth - 24;
        int edge = x + span;
        int corners = span * 2 / 5;
        int tools = span * 3 / 5;
        int actionsX = x + tools + 8;
        int actionsWidth = edge - actionsX;
        boolean editing = data.getBoolean("Editing");
        boolean playtest = data.getBoolean("Playtest");

        button("Assembly", edge - 75, top + 5, 75, () -> workshopRequest("OpenAssembly", true))
            .setTooltip(tip("Open the assembly editor"));
        section("Templates", x, workshopRow(28));
        int templateY = workshopRow(40);
        var name = input(template, x, templateY, span - 174, 128, this::setTemplate);
        name.setMessage(Component.literal("Template ID"));
        name.setHint(Component.literal("workshop:template"));
        name.setTooltip(tip("Template ID"));
        button("Browse", edge - 170, templateY, 49, this::browseTemplates);
        button("Save .nbt", edge - 117, templateY, 54, () -> workshopOperation("save", true))
            .setTooltip(tip("Save the two-corner selection under this template ID"));
        button("Place .nbt", edge - 59, templateY, 59, this::placeTemplate)
            .setTooltip(tip("Click a block face to place the saved template. Blocks and fluids inside its bounds will be replaced."));

        tool("Select 1st corner", x, workshopRow(62), corners, StationBuilder.Mode.FIRST, "Click a block to start the selection");
        tool("Select 2nd corner", x, workshopRow(84), corners, StationBuilder.Mode.SECOND, "Click a block to finish the selection");
        button("Add .nbt to an assembly", x + corners + 8, workshopRow(62), span - corners - 8,
            () -> workshopOperation("add_template", true))
            .setTooltip(tip("Add the saved template as a separate hull in the active assembly"));

        button("Validate", actionsX, workshopRow(84), actionsWidth, () -> workshopOperation("validate", false))
            .setTooltip(tip("Check the saved template, or the current selection if the ID has no saved template"));
        if (playtest) {
            button("Leave test", actionsX, workshopRow(106), actionsWidth, () -> workshopOperation("leave_test", false));
            button("Reset test", actionsX, workshopRow(128), actionsWidth, () -> workshopOperation("reset_test", false));
        } else {
            var testHelp = tip("Test the saved template, or the current selection if the ID has no saved template");
            button("Test in orbit", actionsX, workshopRow(106), actionsWidth, () -> workshopOperation("test_orbit", false)).setTooltip(testHelp);
            button("Test falling", actionsX, workshopRow(128), actionsWidth, () -> workshopOperation("test_falling", false)).setTooltip(testHelp);
        }
        button(editing ? "Leave assembly" : "Enter assembly", actionsX, workshopRow(153), actionsWidth,
            () -> workshopOperation(editing ? "leave" : "enter", false));

        section("Tools", x, workshopRow(109));
        tool("Convert block or multiblock", x, workshopRow(120), tools, StationBuilder.Mode.PROP,
            "Click a block or multiblock to convert it to salvage and set its reward");
        tool("Place loot pile", x, workshopRow(142), tools, StationBuilder.Mode.PILE,
            "Click a block face to choose items for an HBM loot pile");
        tool("Place floating-item salvage", x, workshopRow(164), tools, StationBuilder.Mode.ITEM_PROP,
            "Hold the display item in your off hand, then click a block face and set its reward");
        int markWidth = 68;
        tool("Edit or mark", x, workshopRow(186), markWidth, StationBuilder.Mode.EDIT,
            "Click an authoring block to edit it, or sneak-click to mark a target");
        button("Create loot table", x + markWidth + 4, workshopRow(186), tools - markWidth - 4,
            () -> workshopRequest("LootOp", "open"));

        section("Final export", x, workshopRow(212));
        button("Export .nbt to the orbital pack", x, workshopRow(224), Math.min(span, 204),
            () -> workshopOperation("export_menu", true));
    }

    private int workshopRow(int y) { return top + noticeHeight + y * workshopLayoutHeight / WORKSHOP_HEIGHT; }

    private void section(String text, int x, int y) { labels.add(new Label(text, x, y, 0xFFFFFFFF)); }

    private void tool(String label, int x, int y, int width, StationBuilder.Mode mode, String help) {
        var tool = button(label, x, y, width, () -> workshopRequest("Mode", mode.name()));
        tool.setTooltip(tip(help));
        tool.setTooltipDelay(java.time.Duration.ofMillis(600));
    }

    private static Tooltip tip(String text) { return Tooltip.create(Component.literal(text)); }

    private void setTemplate(String value) { template = lastTemplate = value; }

    static List<Choice> templateChoices(CompoundTag data) {
        var entries = data.getList("Templates", Tag.TAG_STRING);
        var choices = new ArrayList<Choice>(entries.size());
        for (int i = 0; i < entries.size(); i++) {
            var id = entries.getString(i);
            choices.add(new Choice(id, id));
        }
        return choices;
    }

    private void browseTemplates() {
        choose("Saved templates", templateChoices(data), choice -> setTemplate(choice.value()));
    }

    private void placeTemplate() {
        var id = templateId();
        if (id != null) workshopRequest("PlaceTemplate", id.toString());
    }

    private ResourceLocation templateId() {
        var id = ResourceLocation.tryParse(template.strip());
        if (id != null && !id.getPath().isEmpty()) return id;
        notice("Enter a valid template ID.");
        return null;
    }

    private void workshopOperation(String operation, boolean requiresId) {
        var id = requiresId ? templateId() : null;
        if (requiresId && id == null) return;
        var request = new CompoundTag();
        request.putString("WorkshopOp", operation);
        request.putString("TemplateId", id == null ? template.strip() : id.toString());
        sendWorkshop(request);
    }

    private void workshopRequest(String key, String value) {
        var request = new CompoundTag();
        request.putString(key, value);
        sendWorkshop(request);
    }

    private void workshopRequest(String key, boolean value) {
        var request = new CompoundTag();
        request.putBoolean(key, value);
        sendWorkshop(request);
    }

    private void sendWorkshop(CompoundTag request) {
        PacketDistributor.sendToServer(new StationBuilder.Save(packet.token(), request));
        onClose();
    }

    private void trigger() {
        int x = left + 12;
        int y = top + 25;
        var section = radii.get(radiusIndex);
        var values = section.settings();
        var actions = section.actions();
        var rule = StationTrigger.Rule.read(values);
        button("‹", x, y, 20, () -> selectRadius(radiusIndex - 1)).active = radiusIndex > 0;
        label("Radius " + (radiusIndex + 1) + " / " + radii.size(), x + 25, y + 6);
        button("›", x + 94, y, 20, () -> selectRadius(radiusIndex + 1)).active = radiusIndex + 1 < radii.size();
        button("Add radius", x + 118, y, 64, () -> {
            radii.add(new RadiusEditor(StationTrigger.Rule.read(new CompoundTag())));
            selectRadius(radii.size() - 1);
        }).active = radii.size() < StationTrigger.MAX_RULES;
        button("×", x + 186, y, 20, () -> {
            radii.remove(radiusIndex);
            selectRadius(Math.min(radiusIndex, radii.size() - 1));
        }).active = radii.size() > 1;
        int right = left + panelWidth - 12;
        button("Disguise…", right - 72, y, 72, this::chooseDisguise)
            .setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(data.getBoolean("InvisibleOnStructures")
                ? "Invisible on structures" : disguiseName(data.getCompound("Disguise")))));
        y += 24;
        label("Radius", x, y + 5);
        input(Integer.toString(rule.radius()), x + 36, y, 32, 3,
            value -> number(value, n -> values.putInt("Radius", Math.clamp(n, 1, StationTrigger.MAX_RADIUS))));
        button(rule.lineOfSight() ? "Sight required" : "Through walls", x + 76, y, 86, () -> {
            values.putBoolean("LineOfSight", !rule.lineOfSight()); init();
        });
        button(rule.repeat().label, x + 168, y, 106, () -> {
            var options = StationTrigger.Repeat.values();
            values.putString("Repeat", options[(rule.repeat().ordinal() + 1) % options.length].name());
            init();
        });
        y += 23;
        button(data.getBoolean("Draft") ? "Draft inactive" : "Live in build area", x, y, 104, () -> {
            data.putBoolean("Draft", !data.getBoolean("Draft")); init();
        });
        button(rule.enabled() ? "Starts enabled" : "Starts disabled", x + 109, y, 100, () -> {
            values.putBoolean("Enabled", !rule.enabled()); init();
        });
        if (rule.repeat() == StationTrigger.Repeat.ENTRY) {
            label("Cooldown", x + 214, y + 5);
            input(Integer.toString(rule.cooldown()), x + 265, y, 29, 4,
                value -> number(value, n -> values.putInt("Cooldown", Math.clamp(n, 0, 3600))));
        }
        y += 28;
        int column = Math.min(153, panelWidth * 2 / 5);
        actionRows = Math.max(2, Math.min(5, (footer - y - 45) / ACTION_ROW_HEIGHT));
        button("Add action", x, y, column, () -> {
            var choices = new ArrayList<Choice>();
            for (var type : StationAction.Type.values()) choices.add(new Choice(type.label(), type.name()));
            choose("Add action", choices, choice -> {
                if (actions.size() >= StationTrigger.MAX_ACTIONS) return;
                var type = StationAction.Type.valueOf(choice.value());
                actions.add(new StationAction(type, type.defaults()));
                selectAction(actions.size() - 1);
            });
        }).active = actions.size() < StationTrigger.MAX_ACTIONS;
        if (actions.isEmpty()) {
            label("Add an action for this radius.", x, y + 29);
            finishButtons();
            return;
        }
        selected = Math.clamp(selected, 0, actions.size() - 1);
        firstAction = Math.clamp(firstAction, 0, Math.max(0, actions.size() - actionRows));
        int rowWidth = actions.size() > actionRows ? column - ACTION_SCROLL_GUTTER : column;
        for (int row = 0; row < Math.min(actionRows, actions.size()); row++) {
            int index = row;
            actionButtons.add(button("", x, y + 22 + row * ACTION_ROW_HEIGHT, rowWidth, () -> {
                selectAction(firstAction + index);
                init();
            }));
        }
        refreshActionLabels(actions);
        int controls = y + 22 + actionRows * ACTION_ROW_HEIGHT;
        button("↑", x, controls, 23, () -> move(-1)).active = selected > 0;
        button("↓", x + 25, controls, 23, () -> move(1)).active = selected + 1 < actions.size();
        button("×", x + 51, controls, 20, () -> {
            actions.remove(selected);
            selectAction(Math.min(selected, Math.max(0, actions.size() - 1)));
            init();
        }).setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Remove action")));
        button("‹", x + column - 46, controls, 21, () -> { selectAction(selected - 1); init(); }).active = selected > 0;
        button("›", x + column - 21, controls, 21, () -> { selectAction(selected + 1); init(); }).active = selected + 1 < actions.size();
        actionFields(actions.get(selected), x + column + 12, y, panelWidth - column - 36);
        finishButtons();
    }

    private void refreshActionLabels(List<StationAction> actions) {
        for (int row = 0; row < actionButtons.size(); row++) {
            int index = firstAction + row;
            var action = actions.get(index);
            var button = actionButtons.get(row);
            String caption = (index == selected ? "› " : "") + (index + 1) + ". " + action.type().label();
            String visible = font.plainSubstrByWidth(caption, button.getWidth() - 6);
            button.setMessage(Component.literal(visible));
            button.setTooltip(visible.equals(caption) ? null : Tooltip.create(Component.literal(caption)));
        }
    }

    private void selectAction(int index) {
        selected = index;
        fieldPage = 0;
        revealSelectedAction();
    }

    private void revealSelectedAction() {
        firstAction = Math.clamp(firstAction, Math.max(0, selected - actionRows + 1), selected);
    }

    private void selectRadius(int index) {
        radiusIndex = index;
        firstAction = 0;
        selected = 0;
        fieldPage = 0;
        init();
    }

    private String disguiseName(CompoundTag encoded) {
        if (encoded.isEmpty() || minecraft.level == null) return "No disguise";
        var state = NbtUtils.readBlockState(minecraft.level.registryAccess().lookupOrThrow(Registries.BLOCK), encoded);
        return state.getBlock().getName().getString();
    }

    private void chooseDisguise() {
        var choices = new ArrayList<Choice>();
        choices.add(new Choice("Show the trigger block", "clear"));
        choices.add(new Choice("Invisible on structures", "invisible"));
        if (data.contains("MarkedDisguise", Tag.TAG_COMPOUND)) {
            choices.add(new Choice("Use marked " + disguiseName(data.getCompound("MarkedDisguise")), "marked"));
        }
        BuiltInRegistries.BLOCK.entrySet().forEach(entry -> {
            var block = entry.getValue();
            if (StationTrigger.canDisguise(block.defaultBlockState())) {
                choices.add(new Choice(block.getName().getString(), entry.getKey().location().toString(), new ItemStack(block)));
            }
        });
        choose("Choose disguise", choices, choice -> {
            data.putBoolean("InvisibleOnStructures", choice.value().equals("invisible"));
            switch (choice.value()) {
                case "clear", "invisible" -> data.remove("Disguise");
                case "marked" -> data.put("Disguise", data.getCompound("MarkedDisguise").copy());
                default -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(choice.value())).ifPresent(block ->
                    data.put("Disguise", NbtUtils.writeBlockState(block.defaultBlockState())));
            }
            data.putBoolean("ChangeDisguise", true);
        });
    }

    private void move(int delta) {
        var actions = radii.get(radiusIndex).actions();
        var action = actions.remove(selected);
        selected += delta;
        actions.add(selected, action);
        revealSelectedAction();
        init();
    }

    private void actionFields(StationAction action, int x, int y, int size) {
        label(action.type().label(), x, y + 3);
        y += 16;
        var fields = action.type().fields();
        var effect = action.type() == StationAction.Type.DESTRUCTIVE ? action.destructionKind() : null;
        var presets = effect == null ? List.<StationDestruction.Preset>of() : StationDestruction.presets(effect);
        if (action.type() == StationAction.Type.SKY_TRAIT) {
            var trait = action.data().getString("trait");
            fields = fields.stream().filter(field -> switch (field) {
                case CLEAR_TRAIT -> trait.equals("clear");
                case LIGHTS -> trait.equals("lights");
                case TARGET, RADIUS -> trait.equals("nuke");
                default -> true;
            }).toList();
        } else if (action.type() == StationAction.Type.DESTRUCTIVE) {
            fields = fields.stream().filter(field -> switch (field) {
                case DESTRUCTION_PRESET -> !presets.isEmpty();
                case BLAST_POWER -> effect == StationDestruction.Kind.EXPLOSION;
                default -> true;
            }).toList();
        }
        int perPage = Math.max(1, (footer - y - 22) / 33);
        int pages = (fields.size() + perPage - 1) / perPage;
        fieldPage = Math.clamp(fieldPage, 0, Math.max(0, pages - 1));
        for (int i = fieldPage * perPage; i < Math.min((fieldPage + 1) * perPage, fields.size()); i++) {
            var field = fields.get(i);
            var key = field.key();
            var values = action.data();
            label(field.label(), x, y);
            y += 10;
            switch (field.kind()) {
                case TARGET -> {
                    var current = action.offset();
                    String destination = current.equals(BlockPos.ZERO) ? "This trigger" : current.toShortString();
                    button(destination, x, y, Math.max(44, size - 104), () -> { values.remove(key); init(); });
                    button("Use marked block", x + size - 100, y, 100, () -> {
                        StationTrigger.writeOffset(values, BlockPos.of(data.getLong("Mark"))); init();
                    }).active = data.contains("Mark");
                }
                case BOOLEAN -> button(values.getBoolean(key) ? "Yes" : "No", x, y, 66, () -> {
                    values.putBoolean(key, !values.getBoolean(key)); init();
                });
                case DESTRUCTION -> {
                    var choices = new ArrayList<Choice>();
                    for (var option : StationDestruction.Kind.values()) choices.add(new Choice(option.label(), option.id()));
                    choiceButton(field.label(), effect == null ? "Choose effect" : effect.label(), choices, x, y, size, choice -> {
                        values.putString(key, choice.value());
                        var options = StationDestruction.presets(StationDestruction.Kind.byId(choice.value()));
                        var presetKey = StationAction.Field.DESTRUCTION_PRESET.key();
                        if (options.isEmpty()) values.remove(presetKey);
                        else if (options.stream().noneMatch(option -> option.id().equals(action.destructionPreset()))) {
                            values.putString(presetKey, options.getFirst().id());
                        }
                    });
                }
                case DESTRUCTION_PRESET -> {
                    var choices = presets.stream().map(preset -> new Choice(preset.label(), preset.id())).toList();
                    var selectedPreset = choices.stream().filter(choice -> choice.value().equals(action.destructionPreset()))
                        .findFirst().map(Choice::title).orElse("Choose variant");
                    choiceButton(field.label(), selectedPreset, choices, x, y, size,
                        choice -> values.putString(key, choice.value()));
                }
                case ITEM_ID, BLOCK_ID, SOUND_ID, PARTICLE_ID, ENTITY_ID, SKY_TRAIT, AUDIENCE, BODY, LOOT_ID -> {
                    var raw = fieldValue(values, key);
                    input(raw, x, y, size - 56, 128, value -> values.putString(key, value));
                    button("Choose", x + size - 52, y, 52, () -> choose(field.label(), field.kind() == StationAction.Kind.LOOT_ID
                        ? lootOptions(data) : options(field.kind().name()), choice -> {
                        values.putString(key, choice.value());
                    }));
                }
                default -> input(fieldValue(values, key), x, y, size, field.kind().name().equals("TEXT") ? 240 : 128,
                    value -> values.putString(key, value));
            }
            y += 23;
        }
        if (pages > 1) {
            button("‹", x, footer - 23, 24, () -> { fieldPage--; init(); }).active = fieldPage > 0;
            label((fieldPage + 1) + " / " + pages, x + 31, footer - 17);
            button("›", x + 68, footer - 23, 24, () -> { fieldPage++; init(); }).active = fieldPage + 1 < pages;
        }
    }

    private void choiceButton(String title, String current, List<Choice> choices, int x, int y, int width, Consumer<Choice> onPick) {
        button(font.plainSubstrByWidth(current, width - 10), x, y, width, () -> choose(title, choices, onPick))
            .setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(current)));
    }

    private static String fieldValue(CompoundTag values, String key) {
        var tag = values.get(key);
        return tag == null ? "" : tag.getAsString();
    }

    static List<Choice> options(String kind) {
        var choices = new ArrayList<Choice>();
        switch (kind) {
            case "ITEM_ID" -> BuiltInRegistries.ITEM.entrySet().forEach(entry -> {
                var stack = new ItemStack(entry.getValue());
                if (!stack.isEmpty()) choices.add(new Choice(stack.getHoverName().getString(), entry.getKey().location().toString(), stack));
            });
            case "BLOCK_ID" -> BuiltInRegistries.BLOCK.entrySet().forEach(entry -> choices.add(new Choice(
                entry.getValue().getName().getString(), entry.getKey().location().toString(), new ItemStack(entry.getValue()))));
            case "SOUND_ID" -> BuiltInRegistries.SOUND_EVENT.keySet().forEach(id -> choices.add(new Choice(id.toString(), id.toString())));
            case "PARTICLE_ID" -> BuiltInRegistries.PARTICLE_TYPE.keySet().forEach(id -> choices.add(new Choice(id.toString(), id.toString())));
            case "ENTITY_ID" -> BuiltInRegistries.ENTITY_TYPE.entrySet().forEach(entry -> choices.add(new Choice(
                entry.getValue().getDescription().getString(), entry.getKey().location().toString())));
            case "SKY_TRAIT" -> {
                for (String value : List.of("lights", "impact", "destroyed", "infected", "battle", "nuke", "clear")) choices.add(new Choice(title(value), value));
            }
            case "AUDIENCE" -> {
                choices.add(new Choice("Triggering player", "activator"));
                choices.add(new Choice("Nearby players", "nearby"));
                choices.add(new Choice("Everyone in this dimension", "dimension"));
            }
            case "BODY" -> {
                choices.add(new Choice("Current body", "current"));
                bodyOptions(com.ntmspace.world.SolarSystem.KERBOL, choices);
            }
            default -> {}
        }
        return choices;
    }

    private static void bodyOptions(com.ntmspace.world.SolarSystem.Body body, List<Choice> choices) {
        choices.add(new Choice(title(body.name), body.name));
        for (var moon : body.satellites) bodyOptions(moon, choices);
    }

    static List<Choice> lootOptions(CompoundTag data) {
        var choices = new ArrayList<Choice>();
        var available = data.getList("AvailableLoot", Tag.TAG_STRING);
        for (int i = 0; i < available.size(); i++) choices.add(new Choice(available.getString(i), available.getString(i)));
        return choices;
    }

    private void salvage() {
        int x = left + 12;
        int y = top + 25;
        int available = panelWidth - 24;
        if (!nativePile) {
            label("Loot table (optional)", x, y);
            input(data.getString("Loot"), x, y + 11, available - 60, 128, value -> data.putString("Loot", value));
            button("Choose", x + available - 55, y + 11, 55,
                () -> choose("Loot tables", lootOptions(data), choice -> data.putString("Loot", choice.value())));
            y += 38;
        }
        int maxStacks = nativePile ? StationLootPiles.MAX_STACKS : 24;
        int stackCount = nativePile ? pileItems.size() : reward.size();
        int addWidth = (available - 4) / 2;
        button(nativePile ? "Choose item" : "Choose reward item", x, y, addWidth,
            () -> choose(nativePile ? "Pile item" : "Reward item", options("ITEM_ID"), choice -> addStack(choice.icon())))
            .active = stackCount < maxStacks;
        button("Copy off-hand stack", x + addWidth + 4, y, available - addWidth - 4, () -> {
            if (minecraft.player != null && !minecraft.player.getOffhandItem().isEmpty()) {
                addStack(minecraft.player.getOffhandItem());
                init();
            } else notice("Hold an item stack in your off hand before opening the editor.");
        }).active = stackCount < maxStacks;
        y += nativePile ? 37 : 26;
        int rows = Math.max(1, (footer - y - (nativePile ? 58 : 26)) / 21);
        if (stackCount > 0) {
            if (nativePile) label("Count", x + available - 96, y - 11);
            selected = Math.clamp(selected, 0, stackCount - 1);
            int first = Math.max(0, Math.min(selected, stackCount - rows));
            for (int i = first; i < Math.min(first + rows, stackCount); i++) {
                int row = y + (i - first) * 21;
                var stack = nativePile ? pileItems.get(i).stack() : reward.get(i);
                int index = i;
                String name = (i == selected ? "› " : "") + stack.getHoverName().getString();
                String visibleName = font.plainSubstrByWidth(name, available - 106);
                var item = button(visibleName, x, row, available - 100, () -> { selected = index; init(); });
                if (!name.equals(visibleName)) item.setTooltip(tip(stack.getHoverName().getString()));
                int maxCount = nativePile ? stack.getMaxStackSize() : 64;
                var count = input(Integer.toString(stack.getCount()), x + available - 96, row, 30, Integer.toString(maxCount).length(),
                    value -> number(nativePile && value.isEmpty() ? "1" : value,
                        amount -> setStack(index, stack.copyWithCount(Math.clamp(amount, 1, maxCount)))));
                count.setMessage(Component.literal("Item count"));
                if (nativePile) {
                    count.setFilter(value -> {
                        if (value.isEmpty()) return true;
                        var amount = Ints.tryParse(value);
                        return amount != null && amount >= 1 && amount <= maxCount;
                    });
                    count.setTooltip(tip("1 to " + maxCount + " per stack"));
                }
                button("Remove", x + available - 62, row, 62, () -> {
                    if (nativePile) pileItems.remove(index);
                    else reward.remove(index);
                    init();
                });
            }
            if (first > 0) button("‹", x, footer - 22, 24, () -> { selected--; init(); });
            if (first + rows < stackCount) button("›", x + 28, footer - 22, 24, () -> { selected++; init(); });
        } else label(nativePile ? "Add at least one item stack." : "Add item stacks, a loot table, or both.", x, y);
        if (nativePile) {
            if (!pileItems.isEmpty()) pilePositions(x, footer - 47, available);
            button("Randomize positions", x + available - 116, footer - 22, 116, () -> {
                var random = RandomSource.create();
                pileItems.replaceAll(item -> StationLootPiles.scatter(item.stack(), random));
                init();
            }).active = !pileItems.isEmpty();
        } else if (!display.isEmpty()) {
            button("Change displayed item", left + panelWidth - 149, footer - 22, 137,
                () -> choose("Displayed item", options("ITEM_ID"), choice -> display = choice.icon().copy()));
        }
        finishButtons();
    }

    private void addStack(ItemStack stack) {
        if (nativePile) {
            pileItems.add(StationLootPiles.scatter(stack, RandomSource.create()));
            selected = pileItems.size() - 1;
        } else {
            reward.add(stack.copy());
            selected = reward.size() - 1;
        }
    }

    private void setStack(int index, ItemStack stack) {
        if (nativePile) {
            var item = pileItems.get(index);
            pileItems.set(index, new LootItem(stack, item.x(), item.y(), item.z()));
        } else reward.set(index, stack);
    }

    private void pilePositions(int x, int y, int available) {
        int itemIndex = selected;
        var item = pileItems.get(itemIndex);
        int column = (available + 8) / 3;
        for (var axis : Direction.Axis.values()) {
            int fieldX = x + axis.ordinal() * column;
            double value = switch (axis) {
                case X -> item.x();
                case Y -> item.y();
                case Z -> item.z();
            };
            label(axis.name() + " offset", fieldX, y - 11);
            var field = input(Double.toString(value), fieldX, y, column - 8, 32, null);
            field.setMessage(Component.literal(axis.name()));
            field.setTooltip(tip(axis == Direction.Axis.Y ? "Height from the base in blocks" : "Distance from the center in blocks"));
            if (!StationLootPiles.validOffset(value)) field.setTextColor(0xFFC49C);
            field.setResponder(text -> {
                double offset = parsePileOffset(text);
                boolean valid = StationLootPiles.validOffset(offset);
                field.setTextColor(valid ? 0xE0E0E0 : 0xFFC49C);
                if (!valid) return;
                var current = pileItems.get(itemIndex);
                pileItems.set(itemIndex, switch (axis) {
                    case X -> new LootItem(current.stack(), offset, current.y(), current.z());
                    case Y -> new LootItem(current.stack(), current.x(), offset, current.z());
                    case Z -> new LootItem(current.stack(), current.x(), current.y(), offset);
                });
            });
            pileOffsetInputs.add(field);
        }
    }

    private static double parsePileOffset(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ignored) {
            return Double.NaN;
        }
    }

    private void finishButtons() {
        button("Save", left + panelWidth - 152, footer, 66, this::save).active = !nativePile || !pileItems.isEmpty();
        button("Cancel", left + panelWidth - 82, footer, 70, this::onClose);
    }

    private void save() {
        if (packet.editor() == StationBuilder.Open.TRIGGER) {
            data.merge(StationTrigger.writeRules(radii.stream().map(RadiusEditor::rule).toList()));
        }
        if (packet.editor() == StationBuilder.Open.SALVAGE && minecraft.level != null) {
            var registries = minecraft.level.registryAccess();
            if (nativePile) {
                if (pileOffsetInputs.stream().anyMatch(field -> !StationLootPiles.validOffset(parsePileOffset(field.getValue())))) {
                    notice("Enter a valid number for each position offset.");
                    return;
                }
                StationLootPiles.writeItems(data, pileItems, registries);
            } else {
                var table = data.getString("Loot").strip();
                var loot = table.isEmpty() ? null : ResourceLocation.tryParse(table);
                if (!table.isEmpty() && (loot == null || loot.getPath().isEmpty())) {
                    notice("Enter a valid loot table ID.");
                    return;
                }
                StationBuilder.saveReward(data, new StationSalvage.Reward(reward, loot), registries);
                if (!display.isEmpty()) data.put("Display", display.save(registries));
            }
        }
        var settings = data.copy();
        settings.remove("AvailableLoot");
        settings.remove("Mark");
        settings.remove("MarkedDisguise");
        settings.remove("Templates");
        PacketDistributor.sendToServer(new StationBuilder.Save(packet.token(), settings));
        onClose();
    }

    private void choose(String title, List<Choice> choices, Consumer<Choice> onPick) {
        minecraft.setScreen(new Picker(this, title, choices, onPick));
    }

    private void notice(String message) {
        if (minecraft.player != null) minecraft.player.displayClientMessage(Component.literal(message), false);
    }

    private Button button(String value, int x, int y, int width, Runnable onPress) {
        return addRenderableWidget(Button.builder(Component.literal(value), ignored -> onPress.run()).bounds(x, y, width, 20).build());
    }

    private EditBox input(String value, int x, int y, int width, int length, Consumer<String> onEdit) {
        var box = new EditBox(font, x, y, width, 20, Component.empty());
        box.setMaxLength(length);
        box.setValue(value);
        box.setResponder(onEdit);
        return addRenderableWidget(box);
    }

    private static void number(String value, java.util.function.IntConsumer onEdit) {
        try { onEdit.accept(Integer.parseInt(value)); } catch (NumberFormatException ignored) {}
    }

    private void label(String value, int x, int y) { labels.add(new Label(value, x, y, 0xFFD2DFEA)); }

    private static String title(String name) {
        var words = name.toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (packet.editor() == StationBuilder.Open.WORKSHOP && panelHeight + 8 > height && vertical != 0
                && x >= left && x < left + panelWidth) {
            workshopScroll -= (int)Math.round(vertical * 24);
            init();
            return true;
        }
        if (vertical == 0 || actionButtons.isEmpty()) return super.mouseScrolled(x, y, horizontal, vertical);
        var actions = radii.get(radiusIndex).actions();
        var firstRow = actionButtons.getFirst();
        var lastRow = actionButtons.getLast();
        int maxScroll = actions.size() - actionRows;
        if (maxScroll <= 0 || x < firstRow.getX() || x >= firstRow.getX() + firstRow.getWidth() + ACTION_SCROLL_GUTTER
                || y < firstRow.getY() || y >= lastRow.getY() + lastRow.getHeight()) {
            return super.mouseScrolled(x, y, horizontal, vertical);
        }
        int rows = (int)Math.max(1, Math.abs(vertical));
        int scroll = Math.clamp(firstAction + (vertical > 0 ? -rows : rows), 0, maxScroll);
        if (scroll != firstAction) {
            firstAction = scroll;
            refreshActionLabels(actions);
        }
        return true;
    }

    @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB0000000);
        boolean workshop = packet.editor() == StationBuilder.Open.WORKSHOP;
        graphics.fill(left, top, left + panelWidth, top + panelHeight, workshop ? 0xF01A2B33 : 0xF022303D);
        graphics.renderOutline(left, top, panelWidth, panelHeight, workshop ? 0xFF4B6872 : 0xFF5B7891);
        graphics.drawString(font, title, left + 12, top + 8, 0xFFFFFFFF);
        if (workshop && noticeHeight != 0) {
            graphics.drawWordWrap(font, Component.literal(data.getString("Notice")), left + 12, top + 30, panelWidth - 24, 0xFFFFC49C);
        }
        for (var label : labels) graphics.drawString(font, label.text(), label.x(), label.y(), label.color());
        if (!actionButtons.isEmpty()) renderActionScrollBar(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderActionScrollBar(GuiGraphics graphics) {
        int actionCount = radii.get(radiusIndex).actions().size();
        if (actionCount <= actionRows) return;
        var firstRow = actionButtons.getFirst();
        var lastRow = actionButtons.getLast();
        int barX = firstRow.getX() + firstRow.getWidth() + 3;
        int barY = firstRow.getY();
        int barHeight = lastRow.getY() + lastRow.getHeight() - barY;
        int thumbHeight = Math.max(8, barHeight * actionRows / actionCount);
        int thumbY = barY + (barHeight - thumbHeight) * firstAction / (actionCount - actionRows);
        graphics.fill(barX, barY, barX + 4, barY + barHeight, 0xFF18232D);
        graphics.fill(barX, thumbY, barX + 4, thumbY + thumbHeight, 0xFF7895AC);
    }

    static final class Picker extends Screen {
        private final Screen parent;
        private final List<Choice> choices;
        private final Consumer<Choice> onPick;
        private final boolean returnToParent;
        private final List<Choice> visible = new ArrayList<>();
        private EditBox search;
        private int left;
        private int top;
        private int panelWidth;
        private int rows;
        private int page;

        Picker(Screen parent, String title, List<Choice> choices, Consumer<Choice> onPick) {
            this(parent, title, choices, onPick, true);
        }

        Picker(Screen parent, String title, List<Choice> choices, Consumer<Choice> onPick, boolean returnToParent) {
            super(Component.literal(title));
            this.parent = parent;
            this.choices = choices;
            this.onPick = onPick;
            this.returnToParent = returnToParent;
        }

        @Override protected void init() {
            panelWidth = Math.min(400, width - 12);
            left = (width - panelWidth) / 2;
            top = Math.max(6, (height - 240) / 2);
            rows = Math.max(2, Math.min(8, (height - 78) / 21));
            search = new EditBox(font, left + 10, top + 22, panelWidth - 20, 20, Component.literal("Search"));
            search.setHint(Component.literal("Search by name or ID"));
            search.setResponder(ignored -> { page = 0; refresh(); });
            refresh();
            setInitialFocus(search);
        }

        private void refresh() {
            clearWidgets();
            addRenderableWidget(search);
            visible.clear();
            var query = search.getValue().strip().toLowerCase(Locale.ROOT);
            Predicate<Choice> matches = choice -> choice.title().toLowerCase(Locale.ROOT).contains(query)
                || choice.value().toLowerCase(Locale.ROOT).contains(query);
            var filtered = choices.stream().filter(matches).toList();
            for (int i = page * rows; i < Math.min((page + 1) * rows, filtered.size()); i++) {
                var choice = filtered.get(i);
                var caption = font.plainSubstrByWidth(choice.title(), panelWidth - 72);
                addRenderableWidget(Button.builder(Component.literal(caption), ignored -> {
                    onPick.accept(choice);
                    if (returnToParent) minecraft.setScreen(parent);
                }).bounds(left + 32, top + 46 + visible.size() * 21, panelWidth - 42, 20)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(choice.value()))).build());
                visible.add(choice);
            }
            int y = top + 48 + rows * 21;
            addRenderableWidget(Button.builder(Component.literal("Previous"), ignored -> { page--; refresh(); }).bounds(left + 10, y, 64, 20).build())
                .active = page > 0;
            addRenderableWidget(Button.builder(Component.literal("Next"), ignored -> { page++; refresh(); }).bounds(left + 79, y, 56, 20).build())
                .active = (page + 1) * rows < filtered.size();
            addRenderableWidget(Button.builder(Component.literal("Back"), ignored -> onClose()).bounds(left + panelWidth - 68, y, 58, 20).build());
            setFocused(search);
        }

        @Override public void onClose() { minecraft.setScreen(parent); }
        @Override public boolean isPauseScreen() { return false; }
        @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.fill(0, 0, width, height, 0xCC121C26);
            graphics.drawString(font, title, left + 10, top + 7, 0xFFFFFFFF);
            super.render(graphics, mouseX, mouseY, partialTick);
            for (int i = 0; i < visible.size(); i++) if (!visible.get(i).icon().isEmpty()) {
                graphics.renderItem(visible.get(i).icon(), left + 12, top + 48 + i * 21);
            }
        }
    }
}
