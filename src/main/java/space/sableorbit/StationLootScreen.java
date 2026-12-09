package space.sableorbit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

final class StationLootScreen extends Screen {
    private static final int MAX_RESULTS = 8;
    private static final int LABEL = 0xFFC5D4E2;
    private record Text(String value, int x, int y) {}

    private static final class Pool {
        StationLootTables.Mode mode = StationLootTables.Mode.WEIGHTED;
        StationLootTables.Condition condition = StationLootTables.Condition.ALWAYS;
        int minRolls = 1;
        int maxRolls = 1;
        final List<Entry> entries = new ArrayList<>();

        Pool() {}

        Pool(StationLootTables.Pool pool) {
            mode = pool.mode();
            condition = pool.condition();
            minRolls = pool.minRolls();
            maxRolls = pool.maxRolls();
            for (var entry : pool.entries()) entries.add(new Entry(entry));
        }

        StationLootTables.Pool draft() {
            return new StationLootTables.Pool(mode, minRolls, maxRolls, condition, entries.stream().map(Entry::draft).toList());
        }
    }

    private static final class Entry {
        final ItemStack stack;
        StationLootTables.Condition condition = StationLootTables.Condition.ALWAYS;
        int weight = 10;
        int min = 1;
        int max = 1;
        double chance = 100;

        Entry(ItemStack stack) {
            this.stack = stack.copyWithCount(1);
            min = max = Math.min(stack.getCount(), stack.getMaxStackSize());
        }

        Entry(StationLootTables.Entry entry) {
            stack = entry.stack();
            condition = entry.condition();
            weight = entry.weight();
            min = entry.minCount();
            max = entry.maxCount();
            chance = entry.chance();
        }

        StationLootTables.Entry draft() { return new StationLootTables.Entry(stack, weight, min, max, chance, condition); }
    }

    private final UUID token;
    private final boolean container;
    private final List<String> ids = new ArrayList<>();
    private final List<StationBuilderScreen.Choice> available;
    private final List<Pool> pools = new ArrayList<>();
    private final List<Text> labels = new ArrayList<>();
    private String id;
    private int chosenPool;
    private int chosenEntry;
    private int trials = 200;
    private StationLootTables.Scenario scenario = StationLootTables.Scenario.CURRENT;
    private CompoundTag sample;
    private int resultPage;
    private String status = "";
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private int footer;

    private StationLootScreen(StationBuilder.Open packet) {
        super(Component.literal(packet.data().getBoolean("Container") ? "Container loot table" : "Loot table workshop"));
        token = packet.token();
        container = packet.data().getBoolean("Container");
        var data = packet.data();
        available = new ArrayList<>(StationBuilderScreen.lootOptions(data));
        id = data.contains("Id") ? data.getString("Id") : "workshop:chests/wreck";
        var available = data.getList("Ids", Tag.TAG_STRING);
        for (int i = 0; i < available.size(); i++) ids.add(available.getString(i));
        var level = Minecraft.getInstance().level;
        if (level != null && data.contains("Draft")) {
            var draft = StationLootTables.Draft.read(data.getCompound("Draft"), level.registryAccess());
            for (var pool : draft.pools()) pools.add(new Pool(pool));
        }
    }

    static void receive(StationBuilder.Open packet) {
        var client = Minecraft.getInstance();
        if (packet.editor() == StationBuilder.Open.LOOT) {
            client.setScreen(new StationLootScreen(packet));
        } else if (client.screen instanceof StationLootScreen screen && packet.token().equals(screen.token)) {
            screen.reply(packet.data());
        }
    }

    private void reply(CompoundTag data) {
        var messages = data.getList("Messages", Tag.TAG_STRING);
        status = messages.isEmpty() ? "" : messages.getString(0);
        for (int i = 1; i < messages.size(); i++) {
            if (minecraft.player != null) minecraft.player.sendSystemMessage(Component.literal(messages.getString(i)));
        }
        if (data.contains("Saved") && !ids.contains(data.getString("Saved"))) {
            var saved = data.getString("Saved");
            ids.add(saved);
            available.add(new StationBuilderScreen.Choice(saved, saved));
        }
        if (data.getInt("Rolls") > 0) {
            sample = data;
            resultPage = 0;
        }
        init();
    }

    @Override protected void init() {
        clearWidgets();
        labels.clear();
        panelWidth = Math.min(448, width - 12);
        panelHeight = Math.min(250, height - 12);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        footer = top + panelHeight - 29;
        if (sample != null) {
            results();
            return;
        }
        int x = left + 10;
        int y = top + 23;
        int right = left + panelWidth - 10;
        label("Loot table ID", x, y);
        input(id, x, y + 10, panelWidth - 20, 128, value -> id = value);
        y += 34;
        button("Load table", x, y, 81, () -> request("load"));
        button("Browse tables", x + 86, y, 88, this::loadPicker).active = !available.isEmpty();
        button("Add pool", right - 77, y, 77, () -> {
            pools.add(new Pool());
            chosenPool = pools.size() - 1;
            chosenEntry = 0;
            init();
        }).active = pools.size() < StationLootTables.MAX_POOLS;
        if (pools.isEmpty()) {
            label("Add a pool to author loot, or enter an existing table ID.", x, y + 31);
        } else {
            poolEditor(x, y + 23, right);
        }
        int saveSize = container ? 55 : 65;
        button("Save table", x, footer, saveSize, () -> request("save")).active = !pools.isEmpty();
        int next = x + saveSize + 4;
        if (container) {
            button("Assign table", next, footer, 77, () -> request("assign"));
            next += 81;
        }
        button("Sample", next, footer, 58, () -> request("sample"));
        input(Integer.toString(trials), next + 63, footer, 39, 4, value -> integer(value, v -> trials = v));
        button(caption(scenario), right - 95, footer - 24, 95, () -> {
            var choices = new ArrayList<StationBuilderScreen.Choice>();
            for (var option : StationLootTables.Scenario.values()) {
                choices.add(new StationBuilderScreen.Choice(caption(option), option.name()));
            }
            minecraft.setScreen(new StationBuilderScreen.Picker(this, "Sample conditions", choices,
                choice -> scenario = StationLootTables.Scenario.valueOf(choice.value())));
        }).setTooltip(Tooltip.create(Component.literal("Weather and time to use for the sample")));
        button("Close", right - 48, footer, 48, this::onClose);
    }

    private void poolEditor(int x, int y, int right) {
        chosenPool = Math.clamp(chosenPool, 0, pools.size() - 1);
        var pool = pools.get(chosenPool);
        button("‹", x, y, 19, () -> selectPool(-1)).active = chosenPool > 0;
        label("Pool " + (chosenPool + 1) + "/" + pools.size(), x + 23, y + 6);
        button("›", x + 75, y, 19, () -> selectPool(1)).active = chosenPool + 1 < pools.size();
        button(pool.mode == StationLootTables.Mode.WEIGHTED ? "Weighted" : "Independent", x + 98, y, 84, () -> {
            pool.mode = next(pool.mode, StationLootTables.Mode.values()); init();
        }).setTooltip(Tooltip.create(Component.literal(pool.mode == StationLootTables.Mode.WEIGHTED
            ? "Each roll picks one eligible entry using its weight." : "Each entry rolls separately using its chance.")));
        button("Remove pool", right - 78, y, 78, () -> { pools.remove(chosenPool); chosenEntry = 0; init(); });
        y += 23;
        label("Rolls", x, y + 6);
        input(Integer.toString(pool.minRolls), x + 29, y, 28, 3, value -> integer(value, n -> pool.minRolls = n));
        label("to", x + 61, y + 6);
        input(Integer.toString(pool.maxRolls), x + 75, y, 28, 3, value -> integer(value, n -> pool.maxRolls = n));
        button("Pool " + caption(pool.condition), x + 109, y, 85, () -> {
            pool.condition = next(pool.condition, StationLootTables.Condition.values()); init();
        });
        button("Off-hand stack", right - 87, y, 87, () -> addHeld(pool)).active = pool.entries.size() < StationLootTables.MAX_ENTRIES;
        y += 23;
        button("Add item", x, y, 63, () -> minecraft.setScreen(new StationBuilderScreen.Picker(this, "Add loot item",
            StationBuilderScreen.options("ITEM_ID"), choice -> addEntry(pool, choice.icon()))))
            .active = pool.entries.size() < StationLootTables.MAX_ENTRIES;
        if (pool.entries.isEmpty()) {
            label("Choose an item or copy an off-hand stack.", x + 68, y + 6);
            return;
        }
        chosenEntry = Math.clamp(chosenEntry, 0, pool.entries.size() - 1);
        var entry = pool.entries.get(chosenEntry);
        button("‹", x + 67, y, 19, () -> { chosenEntry--; init(); }).active = chosenEntry > 0;
        int entryWidth = right - x - 161;
        var name = (chosenEntry + 1) + ". " + entry.stack.getHoverName().getString();
        button(font.plainSubstrByWidth(name, entryWidth - 6), x + 90, y, entryWidth, () -> entryPicker(pool));
        button("›", right - 68, y, 19, () -> { chosenEntry++; init(); }).active = chosenEntry + 1 < pool.entries.size();
        button("×", right - 22, y, 22, () -> { pool.entries.remove(chosenEntry); init(); });
        y += 23;
        label("Count", x, y + 6);
        input(Integer.toString(entry.min), x + 34, y, 27, 2, value -> integer(value, n -> entry.min = n));
        label("to", x + 64, y + 6);
        input(Integer.toString(entry.max), x + 78, y, 27, 2, value -> integer(value, n -> entry.max = n));
        label("%", x + 110, y + 6);
        input(Double.toString(entry.chance), x + 122, y, 41, 6, value -> decimal(value, n -> entry.chance = n));
        button(caption(entry.condition), right - 61, y, 61, () -> {
            entry.condition = next(entry.condition, StationLootTables.Condition.values()); init();
        });
        if (pool.mode == StationLootTables.Mode.WEIGHTED) {
            var text = "Weight";
            int at = x + 168;
            if (panelWidth >= 351) {
                label(text, at, y + 6);
                input(Integer.toString(entry.weight), at + 36, y, 34, 4, value -> integer(value, n -> entry.weight = n));
            } else {
                button("Wt " + entry.weight, at, y, 48, () -> weightPicker(entry));
            }
        }
    }

    private void loadPicker() {
        var choices = available.stream().sorted(java.util.Comparator.comparing(choice -> !ids.contains(choice.value()))).toList();
        minecraft.setScreen(new StationBuilderScreen.Picker(this, "Loot tables", choices, choice -> {
            id = choice.value();
            request("load");
        }));
    }

    private void entryPicker(Pool pool) {
        var choices = new ArrayList<StationBuilderScreen.Choice>();
        for (int i = 0; i < pool.entries.size(); i++) {
            var entry = pool.entries.get(i);
            choices.add(new StationBuilderScreen.Choice((i + 1) + ". " + entry.stack.getHoverName().getString(),
                Integer.toString(i), entry.stack));
        }
        minecraft.setScreen(new StationBuilderScreen.Picker(this, "Loot pool entries", choices,
            choice -> chosenEntry = Integer.parseInt(choice.value())));
    }

    private void weightPicker(Entry entry) {
        var choices = List.of(new StationBuilderScreen.Choice("Common", "25"), new StationBuilderScreen.Choice("Uncommon", "10"),
            new StationBuilderScreen.Choice("Rare", "3"), new StationBuilderScreen.Choice("Very rare", "1"));
        minecraft.setScreen(new StationBuilderScreen.Picker(this, "Relative weight", choices,
            choice -> entry.weight = Integer.parseInt(choice.value())));
    }

    private void addHeld(Pool pool) {
        if (minecraft.player != null && !minecraft.player.getOffhandItem().isEmpty()) {
            addEntry(pool, minecraft.player.getOffhandItem());
            init();
        } else {
            status = "Hold a stack in your off hand before opening the editor.";
        }
    }

    private void addEntry(Pool pool, ItemStack stack) {
        if (stack.isEmpty() || pool.entries.size() >= StationLootTables.MAX_ENTRIES) return;
        pool.entries.add(new Entry(stack));
        chosenEntry = pool.entries.size() - 1;
    }

    private void selectPool(int delta) {
        chosenPool += delta;
        chosenEntry = 0;
        init();
    }

    @Override public void onClose() {
        if (minecraft.getConnection() != null) {
            var request = new CompoundTag();
            request.putString("LootOp", "close");
            PacketDistributor.sendToServer(new StationBuilder.Save(token, request));
        }
        super.onClose();
    }

    private void request(String operation) {
        if (minecraft.level == null) return;
        var request = new CompoundTag();
        request.putString("LootOp", operation);
        request.putString("Id", id.strip());
        request.putInt("Trials", trials);
        request.putString("Scenario", scenario.name());
        if ((operation.equals("save") || operation.equals("sample")) && !pools.isEmpty()) {
            var draft = new StationLootTables.Draft(pools.stream().map(Pool::draft).toList());
            request.put("Draft", draft.write(minecraft.level.registryAccess()));
        }
        status = "Checking loot table…";
        PacketDistributor.sendToServer(new StationBuilder.Save(token, request));
    }

    private void results() {
        int x = left + 10;
        int total = sample.getInt("Rolls");
        label(total + " samples · " + sample.getInt("Empty") + " empty", x, top + 24);
        label("Item", x, top + 41);
        label("Hit rate", left + panelWidth - 116, top + 41);
        label("Items", left + panelWidth - 52, top + 41);
        var rows = sample.getList("Rows", Tag.TAG_COMPOUND);
        int pageSize = Math.max(1, Math.min(MAX_RESULTS, (footer - top - 54) / 18));
        for (int i = resultPage * pageSize; i < Math.min(rows.size(), (resultPage + 1) * pageSize); i++) {
            var row = rows.getCompound(i);
            var stack = ItemStack.parseOptional(minecraft.level.registryAccess(), row.getCompound("Stack"));
            int y = top + 55 + (i % pageSize) * 18;
            label(font.plainSubstrByWidth(stack.getHoverName().getString(), panelWidth - 150), x, y);
            label(String.format(Locale.ROOT, "%.1f%%", 100.0 * row.getInt("Hits") / total), left + panelWidth - 116, y);
            label(Long.toString(row.getLong("Total")), left + panelWidth - 52, y);
        }
        button("Previous", x, footer, 59, () -> { resultPage--; init(); }).active = resultPage > 0;
        button("Next", x + 63, footer, 49, () -> { resultPage++; init(); }).active = (resultPage + 1) * pageSize < rows.size();
        button("Back to editing", left + panelWidth - 119, footer, 109, () -> { sample = null; init(); });
    }

    private void label(String value, int x, int y) { labels.add(new Text(value, x, y)); }

    private Button button(String name, int x, int y, int width, Runnable press) {
        return addRenderableWidget(Button.builder(Component.literal(name), ignored -> press.run()).bounds(x, y, width, 20).build());
    }

    private void input(String initial, int x, int y, int width, int limit, Consumer<String> responder) {
        var box = new EditBox(font, x, y, width, 20, Component.empty());
        box.setMaxLength(limit);
        box.setValue(initial);
        box.setResponder(responder);
        addRenderableWidget(box);
    }

    private static void integer(String value, IntConsumer consumer) {
        try { consumer.accept(Integer.parseInt(value)); } catch (NumberFormatException ignored) {}
    }

    private static void decimal(String value, java.util.function.DoubleConsumer consumer) {
        try { consumer.accept(Double.parseDouble(value)); } catch (NumberFormatException ignored) {}
    }

    private static <T extends Enum<T>> T next(T current, T[] values) { return values[(current.ordinal() + 1) % values.length]; }

    private static String caption(Enum<?> value) {
        var word = value.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB0000000);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF022303D);
        graphics.renderOutline(left, top, panelWidth, panelHeight, 0xFF5B7891);
        graphics.drawString(font, title, left + 10, top + 7, 0xFFFFFFFF);
        for (var label : labels) graphics.drawString(font, label.value, label.x, label.y, LABEL);
        if (sample == null && !status.isEmpty()) {
            graphics.drawString(font, font.plainSubstrByWidth(status, panelWidth - 119), left + 10, footer - 10, 0xFFFFDC91);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
