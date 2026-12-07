package space.sableorbit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

final class StationBuilderScreen extends Screen {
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
    private final List<RadiusEditor> radii = new ArrayList<>();
    private final List<ItemStack> reward = new ArrayList<>();
    private final List<Label> labels = new ArrayList<>();
    private int selected;
    private int radiusIndex;
    private int fieldPage;
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private int footer;
    private boolean exportPreview;
    private static String lastTemplate = "workshop:wreck";
    private static String lastBody = "kerbin";
    private static String lastKind = "loose";
    private static String lastExportPreview;
    private String template = lastTemplate;
    private String body = lastBody;
    private String kind = lastKind;
    private ItemStack display = ItemStack.EMPTY;

    private StationBuilderScreen(StationBuilder.Open packet) {
        super(Component.literal(switch (packet.editor()) {
            case StationBuilder.Open.TRIGGER -> "Proximity trigger";
            case StationBuilder.Open.SALVAGE -> "Salvage and loot";
            default -> "Station workshop";
        }));
        this.packet = packet;
        data = packet.data().copy();
        exportPreview = exportKey().equals(lastExportPreview);
        if (packet.editor() == StationBuilder.Open.TRIGGER) StationTrigger.readRules(data).forEach(rule -> radii.add(new RadiusEditor(rule)));
        if (packet.editor() == StationBuilder.Open.SALVAGE && Minecraft.getInstance().level != null) {
            var registries = Minecraft.getInstance().level.registryAccess();
            for (var item : data.getList("Reward", Tag.TAG_COMPOUND)) {
                if (item instanceof CompoundTag stack) reward.add(ItemStack.parseOptional(registries, stack));
            }
            display = ItemStack.parseOptional(registries, data.getCompound("Display"));
        }
    }

    static void open(StationBuilder.Open packet) {
        switch (packet.editor()) {
            case StationBuilder.Open.ASSEMBLY -> Minecraft.getInstance().setScreen(new StationAssemblyScreen(packet));
            case StationBuilder.Open.LOOT, StationBuilder.Open.LOOT_REPLY -> StationLootScreen.receive(packet);
            case StationBuilder.Open.WORKSHOP, StationBuilder.Open.TRIGGER, StationBuilder.Open.SALVAGE ->
                Minecraft.getInstance().setScreen(new StationBuilderScreen(packet));
            default -> {}
        }
    }

    @Override protected void init() {
        clearWidgets();
        labels.clear();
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
        label("Choose a tool, then click in the world", left + 12, top + 25);
        int half = panelWidth / 2 - 16;
        int row = 0;
        for (var mode : StationBuilder.Mode.values()) {
            if (mode == StationBuilder.Mode.PLACE_DRAFT || mode == StationBuilder.Mode.PICK_ASSEMBLY) continue;
            int x = left + 12 + (row % 2) * (half + 8);
            int y = top + 38 + (row / 2) * 22;
            button(mode.label, x, y, half, () -> {
                data.putString("Mode", mode.name());
                save();
            });
            row++;
        }
        int x = left + 12;
        int y = top + 112;
        int nameSize = panelWidth - 24;
        label("Template ID", x, y);
        input(template, x, y + 11, nameSize - 161, 128, this::setTemplate);
        button("Browse", x + nameSize - 157, y + 11, 54, this::browseTemplates);
        button("Place for editing", x + nameSize - 99, y + 11, 99, () -> {
            var id = ResourceLocation.tryParse(template);
            if (id == null) { notice("Enter a valid template ID."); return; }
            data.putString("PlaceTemplate", id.toString());
            save();
        }).setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(
            "Click beside the first corner. Blocks and fluids inside the draft bounds will be replaced.")));
        int buttonWidth = (panelWidth - 36) / 4;
        y += 36;
        button("Validate", x, y, buttonWidth, () -> command("validate", true));
        button("Save draft", x + buttonWidth + 4, y, buttonWidth, () -> templateCommand("save", true));
        button("Test moving", x + (buttonWidth + 4) * 2, y, buttonWidth, () -> playtest("loose"))
            .setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Hold Shift to test the saved template ID")));
        button("Test falling", x + (buttonWidth + 4) * 3, y, buttonWidth, () -> playtest("falling"))
            .setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Hold Shift to test the saved template ID")));
        y += 25;
        label("Body", x, y + 5);
        input(body, x + 29, y, Math.max(60, (panelWidth - 282)), 64, value -> { body = value; lastBody = value; exportPreview = false; });
        button(kind.equals("loose") ? "Orbital" : "Falling", left + panelWidth - 202, y, 58, () -> {
            kind = kind.equals("loose") ? "falling" : "loose";
            lastKind = kind;
            exportPreview = false;
            init();
        });
        button(exportPreview ? "Export datapack" : "Preview export", left + panelWidth - 139, y, 127, () -> {
            var id = ResourceLocation.tryParse(template);
            if (id == null || !body.matches("[a-z0-9_.-]+")) {
                notice("Enter a namespaced template ID and an NTM body name.");
                return;
            }
            boolean exporting = exportPreview;
            lastExportPreview = exporting ? null : exportKey();
            command((exporting ? "export " : "preview_export ") + id + " " + body + " " + kind, true);
        });
        button("Reset test", x, footer, 73, () -> command("reset", true));
        button("Leave test", x + 77, footer, 73, () -> command("leave", true));
        button("Loot tables", x + 154, footer, 79, () -> {
            data.putString("LootOp", "open"); save();
        });
        button("Assembly", x + 237, footer, 65, () -> {
            data.putBoolean("OpenAssembly", true); save();
        });
        button("Close", left + panelWidth - 55, footer, 43, this::onClose);
    }

    private void setTemplate(String value) {
        template = value;
        lastTemplate = value;
        exportPreview = false;
    }

    private void browseTemplates() {
        var entries = data.getList("Templates", Tag.TAG_STRING);
        var choices = new ArrayList<Choice>();
        for (int i = 0; i < entries.size(); i++) {
            var id = entries.getString(i);
            choices.add(new Choice(id, id));
        }
        choose("Saved structures", choices, choice -> setTemplate(choice.value()));
    }

    private String exportKey() { return template + " " + body + " " + kind; }

    private void playtest(String kind) {
        if (hasShiftDown()) templateCommand("test " + kind, true);
        else command("test " + kind, true);
    }

    private void templateCommand(String operation, boolean close) {
        var id = ResourceLocation.tryParse(template);
        if (id == null) notice("Enter a valid template ID.");
        else command(operation + " " + id, close);
    }

    private void command(String operation, boolean close) {
        if (minecraft != null && minecraft.getConnection() != null) {
            minecraft.getConnection().sendCommand("sableorbits station workshop " + operation);
        }
        if (close) onClose();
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
        int actionRows = Math.max(2, Math.min(5, (footer - y - 45) / 21));
        button("Add action", x, y, column, () -> {
            var choices = new ArrayList<Choice>();
            for (var type : StationAction.Type.values()) choices.add(new Choice(type.label(), type.name()));
            choose("Add action", choices, choice -> {
                if (actions.size() >= StationTrigger.MAX_ACTIONS) return;
                var type = StationAction.Type.valueOf(choice.value());
                actions.add(new StationAction(type, type.defaults()));
                selected = actions.size() - 1;
                fieldPage = 0;
            });
        }).active = actions.size() < StationTrigger.MAX_ACTIONS;
        if (actions.isEmpty()) {
            label("Add an action for this radius.", x, y + 29);
            finishButtons();
            return;
        }
        selected = Math.clamp(selected, 0, actions.size() - 1);
        int first = Math.max(0, Math.min(selected, actions.size() - actionRows));
        for (int i = first; i < Math.min(first + actionRows, actions.size()); i++) {
            int index = i;
            var text = (i == selected ? "› " : "") + (i + 1) + ". " + actions.get(i).type().label();
            button(font.plainSubstrByWidth(text, column - 6),
                x, y + 22 + (i - first) * 21, column, () -> { selected = index; fieldPage = 0; init(); });
        }
        int controls = y + 22 + actionRows * 21;
        button("↑", x, controls, 23, () -> move(-1)).active = selected > 0;
        button("↓", x + 25, controls, 23, () -> move(1)).active = selected + 1 < actions.size();
        button("×", x + 51, controls, 20, () -> {
            actions.remove(selected); fieldPage = 0; init();
        }).setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Remove action")));
        button("‹", x + column - 46, controls, 21, () -> { selected--; fieldPage = 0; init(); }).active = selected > 0;
        button("›", x + column - 21, controls, 21, () -> { selected++; fieldPage = 0; init(); }).active = selected + 1 < actions.size();
        actionFields(actions.get(selected), x + column + 12, y, panelWidth - column - 36);
        finishButtons();
    }

    private void selectRadius(int index) {
        radiusIndex = index;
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
        label("Loot table (optional)", x, y);
        input(data.getString("Loot"), x, y + 11, available - 60, 128, value -> data.putString("Loot", value));
        button("Choose", x + available - 55, y + 11, 55,
            () -> choose("Loot tables", lootOptions(data), choice -> data.putString("Loot", choice.value())));
        y += 38;
        int addWidth = (available - 4) / 2;
        button("Choose reward item", x, y, addWidth, () -> choose("Reward item", options("ITEM_ID"), choice -> reward.add(choice.icon().copy())))
            .active = reward.size() < 24;
        button("Copy off-hand stack", x + addWidth + 4, y, available - addWidth - 4, () -> {
            if (minecraft.player != null && !minecraft.player.getOffhandItem().isEmpty()) {
                reward.add(minecraft.player.getOffhandItem().copy());
                selected = reward.size() - 1;
                init();
            } else notice("Hold the reward stack in your off hand before opening the editor.");
        }).active = reward.size() < 24;
        y += 26;
        int rows = Math.max(1, (footer - y - 26) / 21);
        if (!reward.isEmpty()) {
            selected = Math.clamp(selected, 0, reward.size() - 1);
            int first = Math.max(0, Math.min(selected, reward.size() - rows));
            for (int i = first; i < Math.min(first + rows, reward.size()); i++) {
                int row = y + (i - first) * 21;
                var stack = reward.get(i);
                int index = i;
                button((i == selected ? "› " : "") + stack.getHoverName().getString(), x, row, available - 100,
                    () -> { selected = index; init(); });
                input(Integer.toString(stack.getCount()), x + available - 96, row, 30, 2,
                    value -> number(value, amount -> reward.set(index, stack.copyWithCount(Math.clamp(amount, 1, 64)))));
                button("Remove", x + available - 62, row, 62, () -> { reward.remove(index); init(); });
            }
            if (first > 0) button("‹", x, footer - 22, 24, () -> { selected--; init(); });
            if (first + rows < reward.size()) button("›", x + 28, footer - 22, 24, () -> { selected++; init(); });
        } else label("Add item stacks, a loot table, or both.", x, y);
        if (!display.isEmpty()) {
            button("Change displayed item", left + panelWidth - 149, footer - 22, 137,
                () -> choose("Displayed item", options("ITEM_ID"), choice -> display = choice.icon().copy()));
        }
        finishButtons();
    }

    private void finishButtons() {
        button("Save", left + panelWidth - 152, footer, 66, this::save);
        button("Cancel", left + panelWidth - 82, footer, 70, this::onClose);
    }

    private void save() {
        if (packet.editor() == StationBuilder.Open.TRIGGER) {
            data.merge(StationTrigger.writeRules(radii.stream().map(RadiusEditor::rule).toList()));
        }
        if (packet.editor() == StationBuilder.Open.SALVAGE && minecraft.level != null) {
            var registries = minecraft.level.registryAccess();
            var table = data.getString("Loot").strip();
            var loot = table.isEmpty() ? null : ResourceLocation.tryParse(table);
            if (!table.isEmpty() && (loot == null || loot.getPath().isEmpty())) {
                notice("Enter a valid loot table ID.");
                return;
            }
            StationBuilder.saveReward(data, new StationSalvage.Reward(reward, loot), registries);
            if (!display.isEmpty()) data.put("Display", display.save(registries));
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

    private void input(String value, int x, int y, int width, int length, Consumer<String> onEdit) {
        var box = new EditBox(font, x, y, width, 20, Component.empty());
        box.setMaxLength(length);
        box.setValue(value);
        box.setResponder(onEdit);
        addRenderableWidget(box);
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

    @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB0000000);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF022303D);
        graphics.renderOutline(left, top, panelWidth, panelHeight, 0xFF5B7891);
        graphics.drawString(font, title, left + 12, top + 8, 0xFFFFFFFF);
        for (var label : labels) graphics.drawString(font, label.text(), label.x(), label.y(), label.color());
        super.render(graphics, mouseX, mouseY, partialTick);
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
