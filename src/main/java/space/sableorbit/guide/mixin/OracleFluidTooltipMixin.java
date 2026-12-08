package space.sableorbit.guide.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import org.spongepowered.asm.mixin.Mixin;
import space.sableorbit.guide.OracleFluidLookup;

import java.util.List;

@Mixin(GuiGraphics.class)
abstract class OracleFluidTooltipMixin {
    @WrapMethod(method = "renderTooltipInternal")
    private void sableorbits$routeHoveredFluid(Font font, List<ClientTooltipComponent> components, int x, int y,
                                               ClientTooltipPositioner positioner, Operation<Void> original) {
        var previous = OracleFluidLookup.enterTooltip();
        try {
            original.call(font, components, x, y, positioner);
        } finally {
            OracleFluidLookup.leaveTooltip(previous);
        }
    }
}
