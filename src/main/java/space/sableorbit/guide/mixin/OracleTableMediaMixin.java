package space.sableorbit.guide.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rearth.oracle.ui.widgets.ItemWidget;
import rearth.oracle.ui.widgets.UIComponent;
import space.sableorbit.guide.OracleMediaCell;
import space.sableorbit.guide.OracleWikiImageWidget;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Pseudo
@Mixin(targets = "rearth.oracle.util.MarkdownParser$WikiMarkdownVisitor", remap = false)
abstract class OracleTableMediaMixin {
    @Unique private static final Pattern SABLEORBITS_MEDIA = Pattern.compile(
        "<(?:WikiCellImage|WikiIcon) (?:file=\"([a-zA-Z0-9_-]+)\" width=\"([0-9]{1,3})\" height=\"([0-9]{1,3})\"|item=\"([a-z0-9_.-]+:[a-z0-9_./-]+)\")\\s*/>");

    @Shadow @Final private String wikiId;
    @Shadow private List<UIComponent> components;
    @Shadow private void flushBuffer() { throw new AssertionError(); }

    @Unique private Map<Component, List<UIComponent>> sableorbits$tableMedia;
    @Unique private List<UIComponent> sableorbits$cellMedia;

    @Inject(method = "buildTable", at = @At("HEAD"))
    private void sableorbits$beginTable(CallbackInfo callback) {
        if ("sableorbits".equals(wikiId)) sableorbits$tableMedia = new IdentityHashMap<>();
    }

    @Inject(method = "collectInline", at = @At("HEAD"))
    private void sableorbits$beginCell(CallbackInfoReturnable<MutableComponent> callback) {
        if (sableorbits$tableMedia != null) sableorbits$cellMedia = new ArrayList<>();
    }

    @Inject(method = "collectInline", at = @At("RETURN"))
    private void sableorbits$endCell(CallbackInfoReturnable<MutableComponent> callback) {
        if (sableorbits$cellMedia != null) {
            if (!sableorbits$cellMedia.isEmpty()) sableorbits$tableMedia.put(callback.getReturnValue(), sableorbits$cellMedia);
            sableorbits$cellMedia = null;
        }
    }

    @Inject(method = "visitRawHtml", at = @At("HEAD"), cancellable = true)
    private void sableorbits$collectMedia(String html, CallbackInfo callback) {
        if (!"sableorbits".equals(wikiId)) return;
        var match = SABLEORBITS_MEDIA.matcher(html.strip());
        if (!match.matches()) return;
        UIComponent widget;
        if (match.group(4) != null) {
            var id = ResourceLocation.parse(match.group(4));
            if (!BuiltInRegistries.ITEM.containsKey(id)) return;
            var item = new ItemWidget(new ItemStack(BuiltInRegistries.ITEM.get(id)));
            item.size(16, 16);
            widget = item;
        } else {
            int width = Math.clamp(Integer.parseInt(match.group(2)), 1, 128);
            int height = Math.clamp(Integer.parseInt(match.group(3)), 1, 128);
            widget = new OracleWikiImageWidget(match.group(1), width, height);
        }
        if (sableorbits$cellMedia != null) {
            sableorbits$cellMedia.add(widget);
        } else {
            flushBuffer();
            components.add(widget);
        }
        callback.cancel();
    }

    @Inject(method = "buildTable", at = @At("RETURN"))
    private void sableorbits$attachMedia(CallbackInfo callback) {
        var cellMedia = sableorbits$tableMedia;
        sableorbits$tableMedia = null;
        if (cellMedia == null || cellMedia.isEmpty() || components.isEmpty()
            || !(components.getLast() instanceof OracleTableRowsAccess table)) return;
        for (var row : table.sableorbits$tableRows()) {
            for (int i = 0; i < row.size(); i++) {
                var label = row.get(i);
                var media = cellMedia.get(label.text());
                if (media != null) row.set(i, new OracleMediaCell(label, media));
            }
        }
    }
}
