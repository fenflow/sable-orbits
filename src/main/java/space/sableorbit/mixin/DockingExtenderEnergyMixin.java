package space.sableorbit.mixin;

import com.hbm.capability.MachineEnergyExposure;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Arrays;

@Mixin(value = MachineEnergyExposure.class, remap = false)
abstract class DockingExtenderEnergyMixin {
    @Unique private static final ResourceLocation sableorbits$extender =
        ResourceLocation.fromNamespaceAndPath("sableorbits", "docking_port_io_extender");

    @ModifyReturnValue(method = "carriers", at = @At("RETURN"))
    private static Block[] preserveExtenderForgeEnergy(Block[] blocks) {
        // The extender registers its own FE capability backed by a separate saved buffer.
        return Arrays.stream(blocks)
            .filter(block -> !BuiltInRegistries.BLOCK.getKey(block).equals(sableorbits$extender))
            .toArray(Block[]::new);
    }
}
