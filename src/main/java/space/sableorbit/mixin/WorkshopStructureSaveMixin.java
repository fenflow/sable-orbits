package space.sableorbit.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import space.sableorbit.StationBuilder;

@Mixin(StructureTemplateManager.class)
abstract class WorkshopStructureSaveMixin {
    @Inject(method = "save", at = @At("RETURN"))
    private void sableorbits$refreshWorkshopCatalog(ResourceLocation id, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ()) StationBuilder.invalidateCatalogs();
    }
}
