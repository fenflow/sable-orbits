package space.sableorbit.guide.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import guideme.PageAnchor;
import guideme.indices.ItemIndex;
import guideme.internal.MutableGuide;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.sableorbit.guide.WikiFluidArticles;

import java.util.Objects;

@Pseudo
@Mixin(targets = "guideme.internal.hotkey.OpenGuideHotkey", remap = false)
abstract class GuideFluidLookupMixin {
    @Unique private static final ResourceLocation SABLE_ORBITS_GUIDE =
        ResourceLocation.fromNamespaceAndPath("sableorbits", "guide");
    @Shadow private static ResourceLocation previousItemId;
    @Unique private static ResourceLocation sableorbits$fluidPage;

    @Inject(method = "update", at = @At("HEAD"))
    private static void sableorbits$distinguishFluid(ItemStack stack, CallbackInfo callback) {
        var page = WikiFluidArticles.page(stack);
        if (!Objects.equals(page, sableorbits$fluidPage)) {
            sableorbits$fluidPage = page;
            // Fluid icons and filled containers share item IDs even when their contents differ.
            previousItemId = null;
        }
    }

    @WrapOperation(method = "update", at = @At(value = "INVOKE",
        target = "Lguideme/indices/ItemIndex;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object sableorbits$lookupFluid(ItemIndex index, Object item, Operation<Object> original,
                                                  @Local MutableGuide guide) {
        var page = sableorbits$fluidPage;
        if (page != null && guide.getId().equals(SABLE_ORBITS_GUIDE)
            && guide.getParsedPage(page) != null) {
            return new PageAnchor(page, null);
        }
        return original.call(index, item);
    }
}
