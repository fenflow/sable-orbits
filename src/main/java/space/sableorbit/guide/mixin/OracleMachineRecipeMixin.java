package space.sableorbit.guide.mixin;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rearth.oracle.ui.widgets.UIComponent;
import space.sableorbit.guide.OracleMachineRecipeWidget;

import java.util.List;
import java.util.regex.Pattern;

@Pseudo
@Mixin(targets = "rearth.oracle.util.MarkdownParser$WikiMarkdownVisitor", remap = false)
abstract class OracleMachineRecipeMixin {
    @Unique
    private static final Pattern SABLEORBITS_MACHINE_RECIPE =
        Pattern.compile("<MachineRecipe\\s+id=\"([a-z0-9_.-]+:[a-z0-9_./-]+)\"\\s*/>");

    @Shadow @Final private String wikiId;
    @Shadow @Final private int contentWidthPx;
    @Shadow private List<UIComponent> components;

    @Shadow private void flushBuffer() {
        throw new AssertionError();
    }

    @Inject(method = "visitRawHtml", at = @At("HEAD"), cancellable = true)
    private void sableorbits$visitMachineRecipe(String html, CallbackInfo callback) {
        if (!"sableorbits".equals(wikiId)) return;
        var tag = SABLEORBITS_MACHINE_RECIPE.matcher(html.strip());
        if (!tag.matches()) return;
        flushBuffer();
        components.add(OracleMachineRecipeWidget.create(ResourceLocation.parse(tag.group(1)), contentWidthPx));
        callback.cancel();
    }
}
