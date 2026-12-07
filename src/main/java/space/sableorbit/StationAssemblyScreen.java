package space.sableorbit;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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
    private static String lastId = "workshop:assembly";
    private static String lastBody = "kerbin";
    private static final String[] TRANSFORMS = {"X", "Y", "Z", "Yaw", "Pitch", "Roll"};
    private final StationBuilder.Open packet;
    private final List<CompoundTag> parts = new ArrayList<>();
    private final List<EditBox> deltas = new ArrayList<>();
    private final boolean editing;
    private final boolean frozen;
    private UUID focus;
    private EditBox id;
    private int left;
    private int top;
    private int panelWidth;
    private int scroll;

    StationAssemblyScreen(StationBuilder.Open packet) {
        super(Component.literal("Station Builder · Assembly"));
        this.packet = packet;
        if (packet.data().getBoolean("StartedNew")) lastId = "";
        var rows = packet.data().getList("Parts", Tag.TAG_COMPOUND);
        for (int i = 0; i < rows.size(); i++) parts.add(rows.getCompound(i));
        if (packet.data().hasUUID("Focus")) focus = packet.data().getUUID("Focus");
        else if (!parts.isEmpty()) focus = parts.getFirst().getUUID("Id");
        editing = packet.data().getBoolean("Editing");
        frozen = packet.data().getBoolean("Frozen");
    }

    @Override protected void init() {
        clearWidgets();
        deltas.clear();
        panelWidth = Math.min(420, width - 12);
        left = (width - panelWidth) / 2;
        scroll = Math.clamp(scroll, 0, Math.max(0, panelHeight() + 4 - height));
        top = Math.max(2, (height - panelHeight()) / 2) - scroll;
        int x = left + 10;
        int span = panelWidth - 20;
        int half = (span - 4) / 2;
        id = field(lastId, "Assembly ID", x, top + 23, span - 61, 128);
        id.setResponder(value -> lastId = value);
        button("Browse", x + span - 57, top + 23, 57, this::browse);

        button(editing ? "Pick part" : "Add part", x, top + 47, half, () -> packet("pick", null));
        button(editing ? "New hull" : "Enter edit orbit", x + half + 4, top + 47, half,
            () -> { if (editing) packet("new_part", null); else command("assembly edit"); });
        var selected = selected();
        button(selected == null ? "Parts (0)" : font.plainSubstrByWidth(selected.getString("Name"), half - 16),
            x, top + 71, half, this::showParts).active = !parts.isEmpty();
        button("Connections (" + packet.data().getList("Links", Tag.TAG_COMPOUND).size() + ")",
            x + half + 4, top + 71, half, this::showConnections);

        if (editing) {
            if (packet.data().getBoolean("PendingPose")) {
                button("Apply previewed move", x, top + 100, half, () -> packet("apply_pose", null));
                button("Cancel preview", x + half + 4, top + 100, half, () -> packet("cancel_pose", null));
            } else {
                int step = (span - 68) / TRANSFORMS.length;
                for (int i = 0; i < TRANSFORMS.length; i++) {
                    var box = field("0", TRANSFORMS[i], x + i * step, top + 100, step - 3, 9);
                    box.setTooltip(Tooltip.create(Component.literal(TRANSFORMS[i] + " relative to the main hull")));
                    box.setEditable(selected != null && !selected.getBoolean("Main") && frozen);
                    deltas.add(box);
                }
                button("Preview", x + span - 63, top + 100, 63, this::move).active =
                    selected != null && !selected.getBoolean("Main") && frozen;
            }
        } else {
            button("Remove from selection", x, top + 100, half, () -> packet("remove", focus)).active = selected != null;
            button("Place for editing", x + half + 4, top + 100, half, () -> named("assembly edit"));
        }
        button("Start new Assembly", x, top + (editing ? 226 : 202), span,
            () -> minecraft.setScreen(new StartAssemblyPrompt(this)));
        int quarter = (span - 12) / 4;
        button("Set main", x, top + 125, quarter, () -> packet("main", focus)).active = selected != null && !selected.getBoolean("Main");
        button("Validate", x + quarter + 4, top + 125, quarter, () -> command("assembly validate"));
        button("Save draft", x + (quarter + 4) * 2, top + 125, quarter, () -> named("assembly save"));
        button("Test moving", x + (quarter + 4) * 3, top + 125, quarter, () -> {
            if (hasShiftDown()) named("assembly test"); else command("assembly test");
        }).setTooltip(Tooltip.create(Component.literal("Hold Shift to test the saved assembly ID")));

        var body = field(lastBody, "Body", x, top + 151, span - 132, 64);
        body.setResponder(value -> lastBody = value);
        button("Export orbital pack", x + span - 128, top + 151, 128, () -> {
            var name = identifier();
            if (name != null && lastBody.matches("[a-z0-9_.-]+"))
                command("assembly export " + name + " " + lastBody);
            else notice("Enter an assembly ID and an NTM body name.");
        });
        if (editing) {
            button(frozen ? "Run physics" : "Freeze layout", x, top + 178, quarter + 26, () -> packet("physics", null));
            button("Leave edit orbit", x + quarter + 30, top + 178, quarter + 23, () -> command("assembly leave"));
        } else {
            button("Reset test", x, top + 178, quarter + 26, () -> command("reset"));
            button("Leave test", x + quarter + 30, top + 178, quarter + 23, () -> command("leave"));
        }
        button("Tools", x + span - 58, top + 178, 58, () -> packet("tools", null));
        if (editing) {
            button("Add two-corner selection", x, top + 202, half, () -> command("assembly add_selection"));
            button("Open saved assembly", x + half + 4, top + 202, half, () -> named("assembly edit"));
        }
    }

    private CompoundTag selected() {
        for (var entry : parts) if (entry.getUUID("Id").equals(focus)) return entry;
        return null;
    }

    private void browse() {
        var tags = packet.data().getList("Assemblies", Tag.TAG_STRING);
        var choices = new ArrayList<StationBuilderScreen.Choice>();
        for (int i = 0; i < tags.size(); i++) {
            var value = tags.getString(i);
            choices.add(new StationBuilderScreen.Choice(value, value));
        }
        minecraft.setScreen(new StationBuilderScreen.Picker(this, "Saved assemblies", choices, choice -> lastId = choice.value()));
    }

    private void showParts() {
        var choices = parts.stream().map(part -> new StationBuilderScreen.Choice(
            part.getString("Name") + (part.getBoolean("Main") ? " (main)" : ""), part.getUUID("Id").toString())).toList();
        minecraft.setScreen(new StationBuilderScreen.Picker(this, "Assembly parts", choices, choice -> {
            focus = UUID.fromString(choice.value());
            packet("focus", focus);
        }, false));
    }

    private void showConnections() {
        var tags = packet.data().getList("Links", Tag.TAG_COMPOUND);
        if (tags.isEmpty()) {
            notice("No connections between the selected hulls.");
            return;
        }
        var choices = new ArrayList<StationBuilderScreen.Choice>();
        for (int i = 0; i < tags.size(); i++) {
            var link = tags.getCompound(i);
            String name = switch (link.getString("Kind")) {
                case "DOCK" -> "Dock";
                case "STEEL_TETHER" -> "Steel tether";
                default -> "Simulated rope";
            };
            if (link.getDouble("Length") > 0) name += " (" + String.format(java.util.Locale.ROOT, "%.1f", link.getDouble("Length")) + " blocks)";
            choices.add(new StationBuilderScreen.Choice(name + " " + (i + 1), Integer.toString(i)));
        }
        minecraft.setScreen(new StationBuilderScreen.Picker(this, "Highlight a connection", choices, choice -> {
            var link = tags.getCompound(Integer.parseInt(choice.value()));
            var request = new CompoundTag();
            request.putLong("First", link.getLong("First"));
            request.putLong("Second", link.getLong("Second"));
            send("inspect", null, request);
        }, false));
    }

    private void move() {
        var request = new CompoundTag();
        try {
            for (int i = 0; i < TRANSFORMS.length; i++)
                request.putDouble(TRANSFORMS[i], Double.parseDouble(deltas.get(i).getValue()));
        } catch (NumberFormatException invalid) {
            notice("Enter numeric movement and rotation values.");
            return;
        }
        send("preview_pose", focus, request);
    }

    private void packet(String operation, UUID part) {
        send(operation, part, new CompoundTag());
    }

    private void send(String operation, UUID part, CompoundTag request) {
        request.putString("AssemblyOp", operation);
        if (part != null) request.putUUID("Part", part);
        PacketDistributor.sendToServer(new StationBuilder.Save(packet.token(), request));
        onClose();
    }

    private ResourceLocation identifier() {
        return lastId.isBlank() ? null : ResourceLocation.tryParse(lastId);
    }

    private void named(String command) {
        var name = identifier();
        if (name == null) notice("Enter a valid assembly ID.");
        else command(command + " " + name);
    }

    private void command(String operation) {
        if (minecraft != null && minecraft.getConnection() != null)
            minecraft.getConnection().sendCommand("sableorbits station workshop " + operation);
        onClose();
    }

    private void notice(String text) {
        if (minecraft != null && minecraft.player != null) minecraft.player.displayClientMessage(Component.literal(text), false);
    }

    private EditBox field(String value, String label, int x, int y, int width, int max) {
        var field = new EditBox(font, x, y, width, 20, Component.literal(label));
        field.setMaxLength(max);
        field.setValue(value);
        return addRenderableWidget(field);
    }

    private Button button(String label, int x, int y, int width, Runnable click) {
        return addRenderableWidget(Button.builder(Component.literal(label), ignored -> click.run()).bounds(x, y, width, 20).build());
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (height >= panelHeight() + 4 || vertical == 0) return super.mouseScrolled(x, y, horizontal, vertical);
        scroll -= (int)Math.round(vertical * 28);
        init();
        return true;
    }

    @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelHeight = panelHeight();
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF022303D);
        graphics.renderOutline(left, top, panelWidth, panelHeight, 0xFF5B7891);
        graphics.drawString(font, title, left + 10, top + 7, 0xFFFFFFFF);
        if (editing && !packet.data().getBoolean("PendingPose")) {
            int step = (panelWidth - 88) / TRANSFORMS.length;
            for (int i = 0; i < TRANSFORMS.length; i++) graphics.drawString(font, TRANSFORMS[i],
                left + 12 + i * step, top + 92, 0xFFD2DFEA);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private int panelHeight() { return editing ? 254 : 230; }

    private static final class StartAssemblyPrompt extends Screen {
        private final StationAssemblyScreen parent;
        private EditBox id;

        StartAssemblyPrompt(StationAssemblyScreen parent) {
            super(Component.literal("Save draft of the current assembly?"));
            this.parent = parent;
        }

        @Override protected void init() {
            int w = Math.min(width - 24, 300);
            int x = (width - w) / 2;
            int y = height / 2 - 16;
            id = new EditBox(font, x, y, w, 20, Component.literal("Assembly ID"));
            id.setMaxLength(128);
            id.setValue(lastId);
            id.setHint(Component.literal("Assembly ID"));
            addRenderableWidget(id);
            int column = (w - 8) / 3;
            var yes = addRenderableWidget(Button.builder(Component.literal("Yes"), ignored -> confirm(true))
                .bounds(x, y + 28, column, 20).build());
            yes.active = validDraftId(id.getValue());
            id.setResponder(value -> yes.active = validDraftId(value));
            addRenderableWidget(Button.builder(Component.literal("No"), ignored -> confirm(false))
                .bounds(x + column + 4, y + 28, column, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Cancel"), ignored -> onClose())
                .bounds(x + 2 * (column + 4), y + 28, column, 20).build());
            setInitialFocus(id);
        }

        private static boolean validDraftId(String input) {
            var name = ResourceLocation.tryParse(input);
            return name != null && !name.getPath().isEmpty();
        }

        private void confirm(boolean save) {
            if (save && !validDraftId(id.getValue())) return;
            var request = new CompoundTag();
            request.putBoolean("SaveDraft", save);
            if (save) request.putString("DraftId", id.getValue());
            parent.send("start_new", null, request);
        }

        @Override public void onClose() { minecraft.setScreen(parent); }
        @Override public boolean isPauseScreen() { return false; }

        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            super.render(graphics, mouseX, mouseY, partialTick);
            graphics.drawCenteredString(font, title, width / 2, height / 2 - 37, 0xFFFFFFFF);
        }
    }
}
