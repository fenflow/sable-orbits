package space.sableorbit.guide;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import rearth.oracle.ui.widgets.UIComponent;

import java.util.List;

public final class OracleWikiImageWidget extends UIComponent {
    private final String file;
    private final boolean compact;
    private WikiImages.Image image;

    public OracleWikiImageWidget(String file, int contentWidth) {
        this(file, Math.min(contentWidth, 320), 160, false);
    }

    public OracleWikiImageWidget(String file, int width, int height) {
        this(file, width, height, true);
    }

    private OracleWikiImageWidget(String file, int width, int height, boolean compact) {
        this.file = file;
        this.compact = compact;
        size(width, height);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Oracle draws every table row under the scroll clip. Keep requests limited to the visible rows.
        if (compact) {
            var pose = graphics.pose().last().pose();
            float centerX = x + width / 2.0f;
            float centerY = y + height / 2.0f;
            int screenX = Math.round(pose.m00() * centerX + pose.m10() * centerY + pose.m30());
            int screenY = Math.round(pose.m01() * centerX + pose.m11() * centerY + pose.m31());
            if (!graphics.containsPointInScissor(screenX, screenY)) return;
        }
        image = WikiImages.request(file);
        if (image == null || image.texture == null) {
            var font = Minecraft.getInstance().font;
            if (compact) {
                if (image != null && !image.pending) {
                    graphics.drawCenteredString(font, "?", x + width / 2, y + (height - font.lineHeight) / 2, 0xffffffff);
                }
            } else {
                graphics.drawWordWrap(font, Component.literal(image != null && !image.pending ? WikiImages.OFFLINE : WikiImages.LOADING),
                    x, y, width, 0xffffffff);
            }
            return;
        }
        float scale = Math.min(1, Math.min((float) width / image.width, (float) height / image.height));
        graphics.blit(image.texture, x, y, Math.max(1, (int) (image.width * scale)),
            Math.max(1, (int) (image.height * scale)), 0, 0, image.width, image.height, image.width, image.height);
    }

    @Override
    public List<Component> tooltip(int mouseX, int mouseY) {
        if (compact && (image == null || image.texture == null)) {
            return List.of(Component.literal(image != null && !image.pending ? WikiImages.OFFLINE : WikiImages.LOADING));
        }
        return super.tooltip(mouseX, mouseY);
    }
}
