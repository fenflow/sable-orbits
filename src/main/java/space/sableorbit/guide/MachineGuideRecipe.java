package space.sableorbit.guide;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public record MachineGuideRecipe(ItemStack machine, List<Input> inputs, List<ItemStack> outputs,
    List<Fluid> inputFluids, List<Fluid> outputFluids, int ticks, long power, List<Component> details) {

    public record Input(List<ItemStack> options) {}

    public record Fluid(String name, long amount, String unit, ItemStack icon) {
        public String label() {
            return amount > 0 ? String.format(java.util.Locale.ROOT, "%,d %s %s", amount, unit, name) : name;
        }
    }
}
