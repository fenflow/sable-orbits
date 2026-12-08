package space.sableorbit.guide;

import java.text.NumberFormat;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public record MachineGuideRecipe(ItemStack machine, List<Input> inputs, List<Output> outputs,
    List<Fluid> inputFluids, List<Fluid> outputFluids, int ticks, long power, List<Component> details) {

    public record Input(List<ItemStack> options) {}
    public record Output(ItemStack stack, @Nullable Float chance) {
        public String chanceLabel() {
            return chance == null ? "" : formatChance(chance);
        }

        static String formatChance(float chance) {
            var percentage = NumberFormat.getPercentInstance();
            percentage.setMaximumFractionDigits(2);
            return percentage.format(chance);
        }
    }


    public record Fluid(String name, long amount, String unit, ItemStack icon) {
        public String label() {
            return amount > 0 ? String.format(java.util.Locale.ROOT, "%,d %s %s", amount, unit, name) : name;
        }
    }
}
