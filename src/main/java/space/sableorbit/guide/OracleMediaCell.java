package space.sableorbit.guide;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import rearth.oracle.ui.widgets.LabelWidget;
import rearth.oracle.ui.widgets.UIComponent;

import java.util.List;

/** Keeps Oracle's wrapping, styling and link handling for the text beside leading cell media. */
public final class OracleMediaCell extends LabelWidget {
    private static final int GAP = 4;
    private final LabelWidget label;
    private final List<UIComponent> media;
    private final boolean hasText;
    private final int mediaWidth;

    public OracleMediaCell(LabelWidget label, List<UIComponent> media) {
        super(label.text());
        this.label = label;
        this.media = List.copyOf(media);
        this.hasText = !label.text().getString().isBlank();
        int total = (media.size() - 1) * GAP;
        for (var component : media) total += component.getPreferredWidth(-1);
        mediaWidth = Math.max(1, total);
    }

    private int fittedMediaWidth(int width) {
        int remaining = width;
        if (hasText) remaining -= Math.min(32, width / 2) + GAP;
        return Math.max(1, Math.min(mediaWidth, remaining));
    }

    @Override
    public int getPreferredWidth(int widthHint) {
        return mediaWidth + (hasText ? GAP + label.getPreferredWidth(widthHint) : 0);
    }

    @Override
    public int getPreferredHeight(int widthHint) {
        int available = widthHint > 0 ? widthHint : getPreferredWidth(-1);
        int fitted = fittedMediaWidth(available);
        int height = 0;
        for (var component : media) {
            height = Math.max(height, Math.max(1, component.getPreferredHeight(-1) * fitted / mediaWidth));
        }
        if (hasText) height = Math.max(height, label.getPreferredHeight(Math.max(1, available - fitted - GAP)));
        return height;
    }

    @Override
    public void layout(int parentWidthHint, int parentHeightHint) {
        int fitted = fittedMediaWidth(width);
        int left = hasText ? x : x + Math.max(0, width - fitted) / 2;
        for (var component : media) {
            int fittedWidth = Math.max(1, component.getPreferredWidth(-1) * fitted / mediaWidth);
            int fittedHeight = Math.max(1, component.getPreferredHeight(-1) * fitted / mediaWidth);
            component.setPosition(left, y + Math.max(0, height - fittedHeight) / 2);
            component.setLayoutSize(fittedWidth, fittedHeight);
            component.layout(fittedWidth, fittedHeight);
            left += fittedWidth + GAP * fitted / mediaWidth;
        }
        if (hasText) {
            int remaining = Math.max(1, width - fitted - GAP);
            int textHeight = label.getPreferredHeight(remaining);
            label.setPosition(x + fitted + GAP, y + Math.max(0, height - textHeight) / 2);
            label.setLayoutSize(remaining, textHeight);
            label.layout(remaining, textHeight);
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        for (var component : media) component.render(graphics, mouseX, mouseY, delta);
        if (hasText) label.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean handleClick(double mouseX, double mouseY, int button) {
        return hasText && label.isInBounds(mouseX, mouseY) && label.handleClick(mouseX, mouseY, button);
    }

    @Override
    public List<Component> tooltip(int mouseX, int mouseY) {
        for (var component : media) {
            if (component.isInBounds(mouseX, mouseY)) return component.tooltip(mouseX, mouseY);
        }
        return hasText && label.isInBounds(mouseX, mouseY) ? label.tooltip(mouseX, mouseY) : List.of();
    }
}
