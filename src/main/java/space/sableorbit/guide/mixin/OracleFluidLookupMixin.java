package space.sableorbit.guide.mixin;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import space.sableorbit.guide.OracleFluidLookup;

@Pseudo
@Mixin(targets = "rearth.oracle.OracleClient", remap = false)
abstract class OracleFluidLookupMixin {
    @ModifyVariable(method = "openScreen", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static ResourceLocation sableorbits$openFluidArticle(ResourceLocation indexed) {
        return OracleFluidLookup.destination(indexed);
    }
}
