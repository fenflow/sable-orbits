package space.sableorbit.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.ryanhcode.sable.network.client.ClientSubLevelPunchHelper;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import space.sableorbit.EvaPunch;

@Mixin(value = ClientSubLevelPunchHelper.class, remap = false)
abstract class EvaPunchClientMixin {
    // An EVA pilot can push off the very hull Sable currently considers underfoot.
    @ModifyExpressionValue(method = "clientTryPunch", at = @At(value = "INVOKE",
        target = "Ldev/ryanhcode/sable/mixinterface/entity/entity_sublevel_collision/EntityMovementExtension;sable$getTrackingSubLevel()Ldev/ryanhcode/sable/sublevel/SubLevel;"))
    private static SubLevel sableorbits$unbraced(SubLevel tracked) {
        return tracked != null && EvaPunch.active(Minecraft.getInstance().player) ? null : tracked;
    }
}
