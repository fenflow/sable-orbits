package space.sableorbit;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class DockingPortScreen extends AbstractContainerScreen<DockingPortMenu> {
    private Button rotation;

    DockingPortScreen(DockingPortMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 210;
        imageHeight = 76;
    }

    @SubscribeEvent public static void register(RegisterMenuScreensEvent event) {
        event.register(DockingPortMenu.TYPE.get(), DockingPortScreen::new);
    }

    @Override protected void init() {
        super.init();
        rotation = addRenderableWidget(Button.builder(rotationLabel(), button -> {
            if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId,
                menu.rotationLocked() ? DockingPortMenu.UNLOCK : DockingPortMenu.LOCK);
        }).bounds(leftPos + 15, topPos + 45, imageWidth - 30, 20).build());
    }

    @Override protected void containerTick() { rotation.setMessage(rotationLabel()); }

    private Component rotationLabel() {
        return Component.translatable(menu.rotationLocked()
            ? "screen.sableorbits.docking_port.unlock" : "screen.sableorbits.docking_port.lock");
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff15222b);
        graphics.renderOutline(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff596c77);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawCenteredString(font, title, imageWidth / 2, 10, 0xffeff4f7);
        var status = Component.translatable(switch (menu.latch()) {
            case 1 -> "screen.sableorbits.docking_port.swivel";
            case 2 -> "screen.sableorbits.docking_port.fixed";
            default -> "screen.sableorbits.docking_port.open";
        });
        graphics.drawCenteredString(font, status, imageWidth / 2, 27, 0xffadc0ca);
    }
}
