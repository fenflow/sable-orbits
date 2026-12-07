package space.sableorbit;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

final class PinScreen extends AbstractContainerScreen<PinMenu> {
    private EditBox digits;
    private EditBox stationName;
    private Button accessButton;
    private final boolean setup;
    private final boolean manage;
    private final boolean unlock;

    PinScreen(PinMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        setup = title.getString().equals(PinMenu.SETUP);
        manage = title.getString().equals(PinMenu.MANAGE);
        unlock = title.getString().equals(PinMenu.UNLOCK);
        imageWidth = 290;
        imageHeight = manage ? 172 : 114;
    }

    @Override protected void init() {
        super.init();
        digits = new EditBox(font, leftPos + (manage ? 44 : (imageWidth-86)/2), topPos + (manage ? 92 : 26), 86, 20, Component.literal("Four-digit PIN"));
        if (manage) digits.setHint(Component.literal("New PIN"));
        digits.setMaxLength(4);
        digits.setFilter(value -> value.chars().allMatch(c -> c >= '0' && c <= '9'));
        addRenderableWidget(digits);
        setInitialFocus(digits);
        if (manage) {
            stationName = addRenderableWidget(new EditBox(font, leftPos + 16, topPos + 43, imageWidth - 98, 20, Component.literal("Station name")));
            stationName.setMaxLength(PinMenu.MAX_NAME);
            stationName.setValue(menu.stationName);
            var rename = addRenderableWidget(Button.builder(Component.literal("Rename"), b -> rename())
                .bounds(leftPos + imageWidth - 76, topPos + 43, 60, 20).build());
            rename.active = false;
            stationName.setResponder(name -> rename.active = PinMenu.validName(name));
            accessButton = addRenderableWidget(Button.builder(Component.empty(), b ->
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, menu.publicSetting() == 1 ? 1 : 0))
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Let other ships rendezvous without entering a PIN. Visitors still need the PIN to use a computer.")))
                .bounds(leftPos + (imageWidth-170)/2, topPos + 121, 170, 20).build());
            updatePublicSetting();
        }
        var submit = addRenderableWidget(Button.builder(Component.literal(manage ? "Save PIN" : setup ? "Set PIN" : unlock ? "Unlock" : "Rendezvous"), b -> submit())
            .bounds(leftPos + (manage ? 142 : (imageWidth-104)/2), topPos + (manage ? 92 : imageHeight-29), 104, 20).build());
        submit.active = false;
        digits.setResponder(value -> submit.active = StationAccess.validPin(value));
    }

    @Override protected void containerTick() { if (manage) updatePublicSetting(); }

    private void updatePublicSetting() {
        int setting = menu.publicSetting();
        accessButton.visible = setting != 0;
        accessButton.setMessage(Component.literal(setting == 2 ? "Public rendezvous: On" : "Public rendezvous: Off"));
    }

    private void submit() {
        if (StationAccess.validPin(digits.getValue())) PacketDistributor.sendToServer(new PinMenu.Submit(menu.containerId, digits.getValue()));
    }

    private void rename() {
        if (PinMenu.validName(stationName.getValue()))
            PacketDistributor.sendToServer(new PinMenu.Rename(menu.containerId, stationName.getValue().strip()));
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            if (manage && stationName.isFocused()) rename(); else submit();
            return true;
        }
        if (manage && stationName.isFocused() && key != GLFW.GLFW_KEY_ESCAPE
                && (stationName.keyPressed(key, scan, modifiers) || minecraft.options.keyInventory.matches(key, scan))) return true;
        return super.keyPressed(key, scan, modifiers);
    }

    @Override protected void renderBg(GuiGraphics g, float t, int mx, int my) {
        g.fill(leftPos-1, topPos-1, leftPos+imageWidth+1, topPos+imageHeight+1, 0xff758696);
        g.fill(leftPos, topPos, leftPos+imageWidth, topPos+imageHeight, 0xff202934);
    }

    @Override protected void renderLabels(GuiGraphics g, int x, int y) {
        g.drawCenteredString(font, title, imageWidth/2, 9, 0xffeef4f6);
        if (setup) g.drawCenteredString(font, "Visitors use this PIN for your computer and private visits.", imageWidth/2, 53, 0xffbacbd6);
        if (manage) {
            g.drawString(font, "Station name", 16, 30, 0xffbacbd6, false);
            var current = menu.displayedPin();
            if (menu.legacyPin()) g.drawCenteredString(font, "Earlier PIN is active. Set a new PIN to view it.", imageWidth/2, 77, 0xffbacbd6);
            else if (!current.isEmpty()) g.drawCenteredString(font, "Current PIN   " + current, imageWidth/2, 77, 0xffbacbd6);
        }
        String message = switch (menu.error()) {
            case 1 -> "Enter exactly four digits.";
            case 2 -> unlock ? "Incorrect station PIN." : "Incorrect rendezvous PIN.";
            case 3 -> "Station access has changed.";
            case 4 -> "Wait a second before trying again.";
            case 5 -> "Station name saved.";
            case 6 -> "Rendezvous could not start. See chat.";
            default -> "";
        };
        g.drawCenteredString(font, message, imageWidth/2, imageHeight-(manage ? 19 : 44), menu.error() == 5 ? 0xff9cdbbc : 0xffffbd84);
    }
}
