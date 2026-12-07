package space.sableorbit.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import space.sableorbit.TriggerDisguise;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class TriggerDisguiseHardnessMixin {
    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void sableorbits$disguisedHardness(BlockGetter world, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        var disguise = TriggerDisguise.at((BlockState)(Object)this, world, pos);
        if (disguise != null) cir.setReturnValue(disguise.getDestroySpeed(world, pos));
    }
}
