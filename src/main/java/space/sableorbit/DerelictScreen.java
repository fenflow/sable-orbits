package space.sableorbit;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class DerelictScreen extends AbstractContainerScreen<DerelictMenu> {
    DerelictScreen(DerelictMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 252;
        imageHeight = 62;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff15222b);
        graphics.renderOutline(leftPos, topPos, imageWidth, imageHeight, 0xffa56437);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawCenteredString(font, Component.translatable("screen.sableorbits.derelict.unrecoverable"),
            imageWidth / 2, 16, 0xffffad64);
        var time = DerelictStatus.formatTime(Math.max(0, menu.remaining()));
        graphics.drawCenteredString(font, Component.translatable("screen.sableorbits.derelict.burn", time),
            imageWidth / 2, 34, 0xffeff4f7);
    }
}
