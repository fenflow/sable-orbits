package space.sableorbit;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT)
final class DerelictHud {
    private static DerelictStatus.Notice notice;

    static void receive(DerelictStatus.Notice update) {
        notice = update.seconds() < 0 ? null : update;
    }

    static int remainingIn(ClientLevel level) {
        return notice != null && level != null && notice.dimension().equals(level.dimension().location())
            ? notice.seconds() : -1;
    }

    @SubscribeEvent public static void render(RenderGuiEvent.Post event) {
        var client = Minecraft.getInstance();
        if (client.screen instanceof DerelictScreen) return;
        int seconds = remainingIn(client.level);
        if (seconds < 0) return;
        var graphics = event.getGuiGraphics();
        var time = DerelictStatus.formatTime(seconds);
        graphics.drawCenteredString(client.font, Component.translatable("hud.sableorbits.derelict.burn", time),
            graphics.guiWidth() / 2, 9, 0xffffad64);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        notice = null;
        RendezvousSky.clear();
    }
}
