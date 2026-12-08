package space.sableorbit;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

final class StationExportScreen extends Screen {
    private static final Component NO_SURFACE = Component.literal("Falling stations require a surface on this body");
    private record BodyOption(String id, String name, boolean falling) {}

    private final StationBuilder.Open packet;
    private final String id;
    private final boolean assembly;
    private final Component notice;
    private final List<BodyOption> bodies = new ArrayList<>();
    private final Set<String> selected = new LinkedHashSet<>();
    private boolean falling;
    private Button export;
    private BodyList bodyList;
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private int columnsY;
    private int bodyX;

    StationExportScreen(StationBuilder.Open packet) {
        super(Component.literal("Export menu"));
        this.packet = packet;
        var data = packet.data();
        assembly = data.getBoolean("Assembly");
        falling = !assembly && data.getString("Kind").equals("FALLING");
        id = data.getString("Id");
        notice = Component.literal(data.getString("Notice"));
        for (Tag entry : data.getList("Bodies", Tag.TAG_COMPOUND)) {
            var body = (CompoundTag)entry;
            bodies.add(new BodyOption(body.getString("Id"), body.getString("Name"), body.getBoolean("Falling")));
        }
        var previous = data.getList("Selected", Tag.TAG_STRING);
        for (int i = 0; i < previous.size(); i++) selected.add(previous.getString(i));
        removeUnavailableSelections();
    }

    @Override protected void init() {
        panelWidth = Math.min(440, width - 12);
        panelHeight = Math.min(224, height - 12);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        int x = left + 12;
        int sectionWidth = (panelWidth - 36) / 2;
        bodyX = x + sectionWidth + 12;
        int noticeHeight = notice.getString().isBlank() ? 0 : font.split(notice, panelWidth - 24).size() * font.lineHeight + 7;
        columnsY = top + 25 + noticeHeight;
        int footer = top + panelHeight - 31;

        var name = new EditBox(font, x, columnsY, sectionWidth, 20, Component.literal("Export ID"));
        name.setMaxLength(128);
        name.setValue(id);
        name.setTextColorUneditable(0xFFDFE8E9);
        name.setEditable(false);
        name.setTooltip(Tooltip.create(Component.literal(id)));
        addRenderableWidget(name);
        var type = button(falling ? "Falling" : "Orbital", x, columnsY + 42, sectionWidth, () -> toggleKind());
        type.active = !assembly;
        type.setTooltip(Tooltip.create(Component.literal(assembly ? "Assembly exports can only be orbital" : "Switch between Orbital and Falling")));

        var previousScroll = bodyList == null ? 0 : bodyList.getScrollAmount();
        bodyList = addRenderableWidget(new BodyList(bodyX, columnsY, sectionWidth, Math.max(40, footer - columnsY - 3)));
        bodyList.setScrollAmount(previousScroll);
        button("Back", x, footer, 48, this::onClose);
        export = button("Export", x + 52, footer, sectionWidth - 52, this::export);
        export.active = !selected.isEmpty();
    }

    private Button button(String label, int x, int y, int width, Runnable onPress) {
        return addRenderableWidget(Button.builder(Component.literal(label), ignored -> onPress.run()).bounds(x, y, width, 20).build());
    }

    private void toggleKind() {
        falling = !falling;
        removeUnavailableSelections();
        rebuildWidgets();
    }

    private boolean available(BodyOption body) { return !falling || body.falling(); }

    private void removeUnavailableSelections() {
        selected.retainAll(bodies.stream().filter(this::available).map(BodyOption::id).toList());
    }

    private boolean toggle(BodyOption body) {
        if (!available(body)) return false;
        if (!selected.remove(body.id())) selected.add(body.id());
        export.active = !selected.isEmpty();
        return true;
    }

    private void export() {
        if (selected.isEmpty()) return;
        var request = new CompoundTag();
        request.putString("ExportOp", "export");
        request.putString("Kind", falling ? "FALLING" : "ORBITAL");
        var entries = new ListTag();
        selected.forEach(body -> entries.add(StringTag.valueOf(body)));
        request.put("Bodies", entries);
        PacketDistributor.sendToServer(new StationBuilder.Save(packet.token(), request));
    }

    @Override public void onClose() {
        var request = new CompoundTag();
        request.putString("ExportOp", "back");
        PacketDistributor.sendToServer(new StationBuilder.Save(packet.token(), request));
        super.onClose();
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB0000000);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF01A2B33);
        graphics.renderOutline(left, top, panelWidth, panelHeight, 0xFF4B6872);
        graphics.drawString(font, title, left + 12, top + 8, 0xFFFFFFFF);
        graphics.drawString(font, "Select spawning planets", bodyX, top + 8, 0xFFFFFFFF);
        if (!notice.getString().isBlank()) graphics.drawWordWrap(font, notice, left + 12, top + 25, panelWidth - 24, 0xFFFFC49C);
        graphics.drawString(font, "Select type", left + 12, columnsY + 29, 0xFFC9DCE2);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, selected.size() + " selected", bodyX, top + panelHeight - 25, 0xFFC9DCE2);
    }

    private final class BodyList extends ObjectSelectionList<BodyList.Row> {
        BodyList(int x, int y, int width, int height) {
            super(StationExportScreen.this.minecraft, width, height, y, 24);
            setX(x);
            bodies.forEach(body -> addEntry(new Row(body)));
        }

        @Override public int getRowWidth() { return getWidth() - 20; }
        @Override protected int getScrollbarPosition() { return getRight() - 8; }
        @Override protected void renderListSeparators(GuiGraphics graphics) {}

        @Override protected void renderListBackground(GuiGraphics graphics) {
            graphics.fill(getX(), getY(), getRight(), getBottom(), 0xFF122128);
        }

        @Override public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(graphics, mouseX, mouseY, partialTick);
            var hovered = getHovered();
            if (hovered != null && !available(hovered.body)) setTooltipForNextRenderPass(NO_SURFACE);
            if (bodies.isEmpty()) graphics.drawCenteredString(font, "No spawning planets", getX() + getWidth() / 2, getY() + 9, 0xFFC9DCE2);
        }

        final class Row extends ObjectSelectionList.Entry<Row> {
            private final BodyOption body;

            Row(BodyOption body) { this.body = body; }

            @Override public Component getNarration() {
                String status = !available(body) ? "unavailable for falling stations"
                    : selected.contains(body.id()) ? "selected" : "unselected";
                return Component.literal(body.name() + ", " + status);
            }

            @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
                if (button != 0) return false;
                toggle(body);
                return true;
            }

            @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
                return CommonInputs.selected(keyCode) && toggle(body);
            }

            @Override public void render(GuiGraphics graphics, int index, int y, int x, int width, int height, int mouseX,
                                         int mouseY, boolean hovered, float partialTick) {
                boolean enabled = available(body);
                boolean checked = selected.contains(body.id());
                int background = !enabled ? 0xFF27363B : checked ? 0xFF263B43 : hovered ? 0xFF607779 : 0xFF4F6568;
                graphics.fill(x, y, x + width, y + height, background);
                if (checked) {
                    graphics.renderOutline(x, y, width, height, 0xFF8CB7BB);
                    graphics.drawString(font, "✓", x + 5, y + 6, 0xFFCBEEEE);
                }
                String caption = font.plainSubstrByWidth(body.name(), width - 34);
                graphics.drawCenteredString(font, caption, x + width / 2, y + 6, enabled ? 0xFFFFFFFF : 0xFF9EABAD);
            }
        }
    }
}
