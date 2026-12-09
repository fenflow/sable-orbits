package space.sableorbit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.FileUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

final class StationAssemblyScreen extends Screen {
    private static final int PANEL_HEIGHT = 211;
    private static final int SUBTITLE_COLOR = 0xFFC9DCE2;
    private static String lastId = "workshop:assembly";
    private static CompoundTag catalog = new CompoundTag();

    private final StationBuilder.Open packet;
    private final List<StationBuilderScreen.Choice> drafts;
    private final boolean editing;
    private final boolean frozen;
    private final boolean hasDraft;
    private final boolean playtest;
    private String status;
    private EditBox id;
    private boolean focusId;
    private int left;
    private int top;
    private int panelWidth;
    private int scroll;

    private StationAssemblyScreen(StationBuilder.Open packet) {
        super(Component.literal("Station Builder · Assembly"));
        this.packet = packet;
        var data = packet.data();
        if (data.getBoolean("StartedNew")) lastId = "";
        else if (data.contains("DraftId", Tag.TAG_STRING)) lastId = data.getString("DraftId");
        var saved = data.getList("Assemblies", Tag.TAG_STRING);
        drafts = new ArrayList<>(saved.size());
        for (int i = 0; i < saved.size(); i++) {
            String name = saved.getString(i);
            drafts.add(new StationBuilderScreen.Choice(name, name));
        }
        editing = data.getBoolean("Editing");
        frozen = data.getBoolean("Frozen");
        hasDraft = data.getBoolean("HasDraft");
        playtest = data.getBoolean("Playtest");
        status = data.getString("Notice");
    }

    static Screen create(StationBuilder.Open packet) {
        var data = packet.data();
        if (data.hasUUID("CatalogRevision")) {
            if (data.contains("Assemblies") && data.contains("Templates")) {
                catalog = new CompoundTag();
                catalog.putUUID("CatalogRevision", data.getUUID("CatalogRevision"));
                catalog.put("Assemblies", data.getList("Assemblies", Tag.TAG_STRING));
                catalog.put("Templates", data.getList("Templates", Tag.TAG_STRING));
            } else if (catalog.hasUUID("CatalogRevision") && catalog.getUUID("CatalogRevision").equals(data.getUUID("CatalogRevision"))) {
                data.put("Assemblies", catalog.getList("Assemblies", Tag.TAG_STRING));
                data.put("Templates", catalog.getList("Templates", Tag.TAG_STRING));
            }
        }
        var assembly = new StationAssemblyScreen(packet);
        var name = identifier(packet.data().getString("ConfirmOverwrite"));
        if (name != null) {
            String operation = packet.data().getString("ConfirmOperation");
            Screen previous = operation.equals("start_new") ? new StartAssemblyPrompt(assembly, name.toString()) : assembly;
            return new OverwritePrompt(assembly, previous, operation, name);
        }
        return packet.data().getBoolean("ShowHullTools") ? new HullTools(assembly) : assembly;
    }

    @Override protected void init() {
        clearWidgets();
        panelWidth = Math.min(440, width - 12);
        scroll = Math.clamp(scroll, 0, Math.max(0, PANEL_HEIGHT + 4 - height));
        left = (width - panelWidth) / 2;
        top = Math.max(2, (height - PANEL_HEIGHT) / 2) - scroll;
        int x = left + 12;
        int span = panelWidth - 24;
        int y = top + 25;

        id = new EditBox(font, x, y, span - 158, 20, Component.literal("Assembly ID"));
        id.setMaxLength(128);
        id.setHint(Component.literal("workshop:assembly"));
        id.setValue(lastId);
        id.setResponder(value -> {
            lastId = value;
            status = "";
        });
        addRenderableWidget(id);
        button("Browse", x + span - 154, y, 46, this::browse);
        button("Save draft", x + span - 104, y, 64, () -> withId(name -> save("save_draft", name, this))).active = hasDraft;
        button("Load", x + span - 36, y, 36, () -> withId(name -> sendNamed("load", name))).active = !playtest;

        int rightWidth = Math.max(117, span * 2 / 5);
        int leftWidth = span - rightWidth - 12;
        int right = x + span - rightWidth;
        button("Add empty sublevel", x, top + 50, leftWidth, () -> send("new_part")).active = editing;
        button("Load .nbt as a sublevel", x, top + 74, leftWidth, this::browseTemplates).active = editing;
        button(editing && !frozen ? "Freeze physics" : "Run physics", x, top + 98, leftWidth,
            () -> send("physics")).active = editing;

        button("Start new assembly", right, top + 50, rightWidth, () -> {
            if (hasDraft) minecraft.setScreen(new StartAssemblyPrompt(this, lastId));
            else send("start_new", null, newDraftRequest(false, false));
        }).active = !playtest;
        button("Validate", right, top + 78, rightWidth, () -> send("validate")).active = hasDraft;
        if (playtest) {
            button("Reset test", right, top + 102, rightWidth, () -> send("reset_test"));
            button("Leave test", right, top + 130, rightWidth, () -> send("leave_test"));
        } else {
            button("Test in orbit", right, top + 102, rightWidth, () -> send("test")).active = hasDraft;
            button(editing ? "Leave assembly" : "Enter assembly", right, top + 130, rightWidth,
                () -> send(editing ? "leave" : "enter"));
        }

        button("Tools", x, top + 130, 48, () -> send("tools"));
        button(packet.data().getBoolean("PendingPose") ? "Hull move preview" : "Hull tools",
            x + 52, top + 130, leftWidth - 52,
            () -> minecraft.setScreen(new HullTools(this)));

        button("Export assembly to the orbital pack", x, top + 174, span,
            () -> withId(name -> sendNamed("export_menu", name)));
        if (focusId) {
            setInitialFocus(id);
            focusId = false;
        }
    }

    private void browse() {
        minecraft.setScreen(new StationBuilderScreen.Picker(this, "Saved assemblies", drafts, choice -> lastId = choice.value()));
    }

    private void browseTemplates() {
        minecraft.setScreen(new StationBuilderScreen.Picker(this, "Load a structure as a sublevel",
            StationBuilderScreen.templateChoices(packet.data()), choice -> {
                var request = new CompoundTag();
                request.putString("TemplateId", choice.value());
                send("load_template", null, request);
            }, false));
    }

    private void withId(Consumer<ResourceLocation> action) {
        var name = identifier(id.getValue());
        if (name != null) action.accept(name);
        else {
            status = "Enter a valid assembly ID.";
            setFocused(id);
        }
    }

    private static ResourceLocation identifier(String value) {
        var id = value.isBlank() ? null : ResourceLocation.tryParse(value.strip());
        return id != null && id.toString().length() <= 128 && FileUtil.decomposePath(id.getPath()).result().isPresent() ? id : null;
    }

    private void save(String operation, ResourceLocation name, Screen previous) {
        if (drafts.stream().anyMatch(choice -> choice.value().equals(name.toString()))) {
            minecraft.setScreen(new OverwritePrompt(this, previous, operation, name));
        } else sendSave(operation, name, false);
    }

    private void sendSave(String operation, ResourceLocation name, boolean overwrite) {
        var request = newDraftRequest(true, overwrite);
        request.putString("DraftId", name.toString());
        send(operation, null, request);
    }

    private static CompoundTag newDraftRequest(boolean save, boolean overwrite) {
        var request = new CompoundTag();
        request.putBoolean("SaveDraft", save);
        request.putBoolean("Overwrite", overwrite);
        return request;
    }

    private void sendNamed(String operation, ResourceLocation name) {
        var request = new CompoundTag();
        request.putString("DraftId", name.toString());
        send(operation, null, request);
    }

    private void send(String operation) {
        send(operation, null, new CompoundTag());
    }

    private void send(String operation, UUID part, CompoundTag request) {
        request.putString("AssemblyOp", operation);
        if (packet.data().hasUUID("CatalogRevision") && packet.data().contains("Assemblies"))
            request.putUUID("CatalogRevision", packet.data().getUUID("CatalogRevision"));
        if (!request.contains("DraftId", Tag.TAG_STRING)) {
            var current = identifier(lastId);
            if (current != null) request.putString("DraftId", current.toString());
        }
        if (part != null) request.putUUID("Part", part);
        PacketDistributor.sendToServer(new StationBuilder.Save(packet.token(), request));
        onClose();
    }

    private Button button(String label, int x, int y, int width, Runnable click) {
        String visible = font.plainSubstrByWidth(label, width - 8);
        var button = addRenderableWidget(Button.builder(Component.literal(visible), ignored -> click.run()).bounds(x, y, width, 20).build());
        if (!visible.equals(label)) button.setTooltip(Tooltip.create(Component.literal(label)));
        return button;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (height >= PANEL_HEIGHT + 4 || vertical == 0) return super.mouseScrolled(x, y, horizontal, vertical);
        scroll -= (int)Math.round(vertical * 28);
        init();
        return true;
    }

    @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB0000000);
        paintPanel(graphics, left, top, panelWidth, PANEL_HEIGHT);
        graphics.drawString(font, "Assembly", left + 12, top + 9, 0xFFFFFFFF);
        graphics.drawString(font, "Final export", left + 12, top + 161, 0xFFFFFFFF);
        if (!status.isEmpty()) graphics.drawString(font, font.plainSubstrByWidth(status, panelWidth - 24),
            left + 12, top + 198, SUBTITLE_COLOR);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private static void paintPanel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xF01A2B33);
        graphics.renderOutline(x, y, width, height, 0xFF4B6872);
    }

    private static final class StartAssemblyPrompt extends Screen {
        private final StationAssemblyScreen parent;
        private String draftId;

        StartAssemblyPrompt(StationAssemblyScreen parent, String draftId) {
            super(Component.literal("Save draft of the current assembly?"));
            this.parent = parent;
            this.draftId = draftId;
        }

        @Override protected void init() {
            int w = Math.min(width - 24, 300);
            int x = (width - w) / 2;
            int y = height / 2 - 13;
            int column = (w - 8) / 3;
            var name = new EditBox(font, x, y, w, 20, Component.literal("Assembly ID"));
            name.setHint(Component.literal("Assembly ID"));
            name.setMaxLength(128);
            name.setValue(draftId);
            addRenderableWidget(name);
            var yes = addRenderableWidget(Button.builder(Component.literal("Yes"), ignored -> {
                var selected = identifier(draftId);
                if (selected != null) parent.save("start_new", selected, this);
            }).bounds(x, y + 27, column, 20).build());
            yes.active = identifier(draftId) != null;
            name.setResponder(value -> {
                draftId = value;
                yes.active = identifier(value) != null;
            });
            addRenderableWidget(Button.builder(Component.literal("No"), ignored ->
                parent.send("start_new", null, newDraftRequest(false, false)))
                .bounds(x + column + 4, y + 27, column, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Cancel"), ignored -> onClose())
                .bounds(x + 2 * (column + 4), y + 27, column, 20).build());
            setInitialFocus(name);
        }

        @Override public void onClose() { minecraft.setScreen(parent); }
        @Override public boolean isPauseScreen() { return false; }

        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            super.render(graphics, mouseX, mouseY, partialTick);
            graphics.drawCenteredString(font, title, width / 2, height / 2 - 31, 0xFFFFFFFF);
        }
    }

    private static final class OverwritePrompt extends Screen {
        private final StationAssemblyScreen parent;
        private final Screen previous;
        private final String operation;
        private final ResourceLocation name;

        OverwritePrompt(StationAssemblyScreen parent, Screen previous, String operation, ResourceLocation name) {
            super(Component.literal("Confirm overwrite?"));
            this.parent = parent;
            this.previous = previous;
            this.operation = operation;
            this.name = name;
        }

        @Override protected void init() {
            int w = Math.min(width - 24, 300);
            int x = (width - w) / 2;
            int y = height / 2 + 9;
            int column = (w - 8) / 3;
            addRenderableWidget(Button.builder(Component.literal("Yes"), ignored -> parent.sendSave(operation, name, true))
                .bounds(x, y, column, 20).build());
            addRenderableWidget(Button.builder(Component.literal("No"), ignored -> {
                if (previous == parent) parent.focusId = true;
                minecraft.setScreen(previous);
            }).bounds(x + column + 4, y, column, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Cancel"), ignored -> onClose())
                .bounds(x + 2 * (column + 4), y, column, 20).build());
        }

        @Override public void onClose() { minecraft.setScreen(parent); }
        @Override public boolean isPauseScreen() { return false; }

        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            super.render(graphics, mouseX, mouseY, partialTick);
            graphics.drawCenteredString(font, title, width / 2, height / 2 - 27, 0xFFFFFFFF);
            graphics.drawCenteredString(font, font.plainSubstrByWidth(name.toString(), width - 24),
                width / 2, height / 2 - 10, SUBTITLE_COLOR);
        }
    }

    private static final class HullTools extends Screen {
        private static final String[] TRANSFORMS = {"X", "Y", "Z", "Yaw", "Pitch", "Roll"};
        private static final int HEIGHT = 160;
        private final StationAssemblyScreen parent;
        private final List<CompoundTag> parts = new ArrayList<>();
        private final List<EditBox> deltas = new ArrayList<>();
        private final UUID focus;
        private int left;
        private int top;
        private int panelWidth;
        private String status = "";

        HullTools(StationAssemblyScreen parent) {
            super(Component.literal("Hull tools"));
            this.parent = parent;
            var data = parent.packet.data();
            var rows = data.getList("Parts", Tag.TAG_COMPOUND);
            for (int i = 0; i < rows.size(); i++) parts.add(rows.getCompound(i));
            focus = data.hasUUID("Focus") ? data.getUUID("Focus") : parts.isEmpty() ? null : parts.getFirst().getUUID("Id");
        }

        @Override protected void init() {
            clearWidgets();
            deltas.clear();
            panelWidth = Math.min(440, width - 12);
            left = (width - panelWidth) / 2;
            top = (height - HEIGHT) / 2;
            int x = left + 12;
            int span = panelWidth - 24;
            int half = (span - 4) / 2;
            var selected = parts.stream().filter(part -> part.getUUID("Id").equals(focus)).findFirst().orElse(null);
            button(selected == null ? "Parts (0)" : selected.getString("Name"), x, top + 25, half, this::showParts)
                .active = !parts.isEmpty();
            var links = parent.packet.data().getList("Links", Tag.TAG_COMPOUND);
            button("Connections (" + links.size() + ")", x + half + 4, top + 25, half, this::showConnections)
                .active = !links.isEmpty();

            button(parent.editing ? "Pick part" : "Add existing part", x, top + 49, half, () -> parent.send("pick"));
            button("Set main", x + half + 4, top + 49, half, () -> send("main"))
                .active = selected != null && !selected.getBoolean("Main");
            if (parent.editing) {
                if (parent.packet.data().getBoolean("PendingPose")) {
                    button("Apply previewed move", x, top + 79, half, () -> send("apply_pose"));
                    button("Cancel preview", x + half + 4, top + 79, half, () -> send("cancel_pose"));
                } else addMoveFields(x, span, selected != null && !selected.getBoolean("Main") && parent.frozen);
                button("Add two-corner selection", x, top + 109, half, () -> {
                    if (minecraft.getConnection() != null)
                        minecraft.getConnection().sendCommand("sableorbits station workshop assembly add_selection");
                    minecraft.setScreen(null);
                });
            } else {
                button("Remove from selection", x, top + 79, half, () -> send("remove")).active = selected != null;
            }
            button("Back", x + span - 54, top + 126, 54, this::onClose);
        }

        private void addMoveFields(int x, int span, boolean editable) {
            int step = (span - 62) / TRANSFORMS.length;
            for (int i = 0; i < TRANSFORMS.length; i++) {
                var box = new EditBox(font, x + i * step, top + 79, step - 4, 20, Component.literal(TRANSFORMS[i]));
                box.setValue("0");
                box.setMaxLength(9);
                box.setEditable(editable);
                box.setTooltip(Tooltip.create(Component.literal(TRANSFORMS[i] + " relative to the main hull")));
                deltas.add(addRenderableWidget(box));
            }
            button("Preview", x + span - 62, top + 79, 62, this::move).active = editable;
        }

        private void showParts() {
            var choices = parts.stream().map(part -> new StationBuilderScreen.Choice(
                part.getString("Name") + (part.getBoolean("Main") ? " (main)" : ""), part.getUUID("Id").toString())).toList();
            minecraft.setScreen(new StationBuilderScreen.Picker(this, "Assembly parts", choices,
                choice -> parent.send("focus", UUID.fromString(choice.value()), new CompoundTag()), false));
        }

        private void showConnections() {
            var links = parent.packet.data().getList("Links", Tag.TAG_COMPOUND);
            var choices = new ArrayList<StationBuilderScreen.Choice>(links.size());
            for (int i = 0; i < links.size(); i++) {
                var link = links.getCompound(i);
                String name = switch (link.getString("Kind")) {
                    case "DOCK" -> "Dock";
                    case "STEEL_TETHER" -> "Steel tether";
                    default -> "Simulated rope";
                };
                if (link.getDouble("Length") > 0) name += " (" + String.format(Locale.ROOT, "%.1f", link.getDouble("Length")) + " blocks)";
                choices.add(new StationBuilderScreen.Choice(name + " " + (i + 1), Integer.toString(i)));
            }
            minecraft.setScreen(new StationBuilderScreen.Picker(this, "Highlight a connection", choices, choice -> {
                var link = links.getCompound(Integer.parseInt(choice.value()));
                var request = new CompoundTag();
                request.putLong("First", link.getLong("First"));
                request.putLong("Second", link.getLong("Second"));
                parent.send("inspect", null, request);
            }, false));
        }

        private void move() {
            var request = new CompoundTag();
            try {
                for (int i = 0; i < TRANSFORMS.length; i++)
                    request.putDouble(TRANSFORMS[i], Double.parseDouble(deltas.get(i).getValue()));
            } catch (NumberFormatException invalid) {
                status = "Enter numeric movement and rotation values.";
                return;
            }
            parent.send("preview_pose", focus, request);
        }

        private void send(String operation) {
            parent.send(operation, focus, new CompoundTag());
        }

        private Button button(String label, int x, int y, int width, Runnable click) {
            String visible = font.plainSubstrByWidth(label, width - 8);
            var button = addRenderableWidget(Button.builder(Component.literal(visible), ignored -> click.run()).bounds(x, y, width, 20).build());
            if (!visible.equals(label)) button.setTooltip(Tooltip.create(Component.literal(label)));
            return button;
        }

        @Override public void onClose() { minecraft.setScreen(parent); }
        @Override public boolean isPauseScreen() { return false; }
        @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.fill(0, 0, width, height, 0xB0000000);
            paintPanel(graphics, left, top, panelWidth, HEIGHT);
            graphics.drawString(font, title, left + 12, top + 9, 0xFFFFFFFF);
            for (int i = 0; i < deltas.size(); i++) graphics.drawString(font, TRANSFORMS[i],
                deltas.get(i).getX() + 2, top + 69, SUBTITLE_COLOR);
            if (!status.isEmpty()) graphics.drawString(font, status, left + 12, top + 136, SUBTITLE_COLOR);
            super.render(graphics, mouseX, mouseY, partialTick);
        }
    }
}
