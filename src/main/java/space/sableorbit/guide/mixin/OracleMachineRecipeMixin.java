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
import space.sableorbit.guide.OracleWikiImageWidget;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import rearth.oracle.ui.widgets.ItemWidget;

import java.util.List;
import java.util.regex.Pattern;

@Pseudo
@Mixin(targets = "rearth.oracle.util.MarkdownParser$WikiMarkdownVisitor", remap = false)
abstract class OracleMachineRecipeMixin {
    @Unique
    private static final Pattern SABLEORBITS_MACHINE_RECIPE =
        Pattern.compile("<MachineRecipe\\s+id=\"([a-z0-9_.-]+:[a-z0-9_./-]+)\"\\s*/>");

    @Unique
    private static final Pattern SABLEORBITS_CARD =
        Pattern.compile("<(WikiImage|ItemImage|Recipe)\\s+(?:file|id)=\"([^\"]+)\"(?: fallbackText=\"[^\"]*\")?\\s*/>");

    @Shadow @Final private String wikiId;
    @Shadow @Final private int contentWidthPx;
    @Shadow private List<UIComponent> components;

    @Shadow private void flushBuffer() {
        throw new AssertionError();
    }

    @Inject(method = "visitRawHtml", at = @At("HEAD"), cancellable = true)
    private void sableorbits$visitMachineRecipe(String html, CallbackInfo callback) {
        if (!"sableorbits".equals(wikiId)) return;
        var source = html.strip();
        var machine = SABLEORBITS_MACHINE_RECIPE.matcher(source);
        var card = SABLEORBITS_CARD.matcher(source);
        UIComponent recipe;
        if (machine.matches()) {
            recipe = OracleMachineRecipeWidget.create(ResourceLocation.parse(machine.group(1)), contentWidthPx);
        } else if (card.matches()) {
            recipe = switch (card.group(1)) {
                case "WikiImage" -> new OracleWikiImageWidget(card.group(2), contentWidthPx);
                case "ItemImage" -> new ItemWidget(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(card.group(2)))));
                default -> OracleMachineRecipeWidget.crafting(ResourceLocation.parse(card.group(2)));
            };
        } else {
            return;
        }
        flushBuffer();
        if (recipe != null) components.add(recipe);
        callback.cancel();
    }

}
