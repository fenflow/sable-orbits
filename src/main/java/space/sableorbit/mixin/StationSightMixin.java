package space.sableorbit.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import space.sableorbit.StationSight;

@Mixin(ClipContext.class)
abstract class StationSightMixin {
    @Shadow @Final private CollisionContext collisionContext;

    @Inject(method = "getBlockShape", at = @At("HEAD"), cancellable = true)
    private void seeThroughGlass(BlockState state, BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> result) {
        // Sable copies the collision context when it projects the ray into a moving plot.
        if (collisionContext instanceof StationSight sight && sight.seesThrough(state, level, pos)) {
            result.setReturnValue(Shapes.empty());
        }
    }
}
