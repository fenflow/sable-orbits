package space.sableorbit.guide.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import guideme.GuideBuilder;
import guideme.compiler.TagCompiler;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import space.sableorbit.guide.GuideMachineRecipeTag;
import space.sableorbit.guide.GuideWikiImageTag;

@Pseudo
@Mixin(targets = "guideme.internal.GuideReloadListener", remap = false)
abstract class GuideRecipeReloadMixin {
    @WrapOperation(method = "loadDataDrivenGuides", at = @At(value = "INVOKE",
            target = "Lguideme/Guide;builder(Lnet/minecraft/resources/ResourceLocation;)Lguideme/GuideBuilder;"))
    private static GuideBuilder addMachineRecipes(ResourceLocation guideId, Operation<GuideBuilder> original) {
        var builder = original.call(guideId);
        if (guideId.getNamespace().equals("sableorbits") && guideId.getPath().equals("guide")) {
            builder.extension(TagCompiler.EXTENSION_POINT, new GuideMachineRecipeTag());
            builder.extension(TagCompiler.EXTENSION_POINT, new GuideWikiImageTag());
        }
        return builder;
    }
}
