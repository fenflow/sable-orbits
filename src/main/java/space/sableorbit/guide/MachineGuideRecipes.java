package space.sableorbit.guide;

import com.hbm.config.GeneralConfig;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.TagStack;
import com.hbm.inventory.fluid.FluidStack;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.inventory.recipes.ArcWelderRecipes;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.inventory.recipes.CyclotronRecipes;
import com.hbm.inventory.recipes.LiquefactionRecipes;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.inventory.recipes.SILEXRecipes;
import com.hbm.inventory.recipes.SolderingRecipes;
import com.hbm.inventory.recipes.SolidificationRecipes;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.inventory.recipes.loader.DataGenericRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipeCodec;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.items.machine.ItemScraps;
import com.hbm.items.machine.ItemStamp;
import com.mojang.datafixers.util.Either;
import com.ntmspace.recipe.VacuumCircuitRecipes;
import dev.golem.core.world.RecipeTables;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import org.jetbrains.annotations.Nullable;

/** Read the recipe rows received from the current server. This class is used only by the client viewers. */
public final class MachineGuideRecipes {
    private static final Map<String, String> MACHINES = Map.ofEntries(
        Map.entry("hbm:assembly_machine", "hbm:machine_assembly_machine"),
        Map.entry("hbm:anvil_construction", "hbm:anvil_iron"),
        Map.entry("hbm:anvil_smithing", "hbm:anvil_iron"),
        Map.entry("hbm:arc_furnace", "hbm:machine_arc_furnace"),
        Map.entry("hbm:arc_welder", "hbm:machine_arc_welder"),
        Map.entry("hbm:blast_furnace", "hbm:machine_blast_furnace"),
        Map.entry("hbm:centrifuge", "hbm:machine_centrifuge"),
        Map.entry("hbm:chemical_plant", "hbm:machine_chemical_plant"),
        Map.entry("hbm:crystallizer", "hbm:machine_crystallizer"),
        Map.entry("hbm:cyclotron", "hbm:machine_cyclotron"),
        Map.entry("hbm:liquefaction", "hbm:machine_liquefactor"),
        Map.entry("hbm:mixer", "hbm:machine_mixer"),
        Map.entry("hbm:plasma_forge", "hbm:fusion_plasma_forge"),
        Map.entry("hbm:precision_assembler", "hbm:machine_precass"),
        Map.entry("hbm:press", "hbm:machine_press"),
        Map.entry("hbm:purex", "hbm:machine_purex"),
        Map.entry("hbm:shredder", "hbm:machine_shredder"),
        Map.entry("hbm:silex", "hbm:machine_silex"),
        Map.entry("hbm:soldering", "hbm:machine_soldering_station"),
        Map.entry("hbm:solidification", "hbm:machine_solidifier"),
        Map.entry("ntmspace:vacuum_circuit", "ntmspace:machine_vacuum_circuit"),
        Map.entry("minecraft:smelting", "minecraft:furnace"),
        Map.entry("minecraft:blasting", "minecraft:blast_furnace")
    );

    private MachineGuideRecipes() {}

    public static @Nullable MachineGuideRecipe find(ResourceLocation id) {
        var client = Minecraft.getInstance();
        var connection = client.getConnection();
        if (client.level == null || connection == null) return null;
        var recipes = connection.getRecipeManager();
        var holder = recipes.byKey(id).orElse(null);
        if (GeneralConfig.enableExpensiveMode && id.getNamespace().equals("hbm")) {
            String path = id.getPath();
            if (path.equals("anvil_construction/machine_assembly_machine")) {
                holder = recipes.byKey(id.withSuffix("_expensive")).orElse(null);
            } else if (path.startsWith("precision_assembler/")) {
                holder = recipes.byKey(id.withSuffix(".enable_528.expensive_mode"))
                    .or(() -> recipes.byKey(id.withSuffix(".expensive_mode"))).orElse(holder);
            }
        }
        if (holder == null) return null;
        var type = BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType());
        var machineId = type == null ? null : MACHINES.get(type.toString());
        if (machineId == null) return null;
        var machine = BuiltInRegistries.ITEM.get(ResourceLocation.parse(machineId)).getDefaultInstance();
        if (machine.isEmpty()) return null;

        if (holder.value() instanceof AbstractCookingRecipe cooking) {
            var display = new Display(machine);
            for (var ingredient : cooking.getIngredients()) {
                var options = ingredient.getItems();
                if (options.length > 0) display.inputs.add(new MachineGuideRecipe.Input(Arrays.asList(options)));
            }
            display.output(cooking.getResultItem(client.level.registryAccess()), 1);
            display.ticks = cooking.getCookingTime();
            return display.finish();
        }
        // Global HBM tables can still contain the previous world's row until their own sync packet arrives.
        return holder.value() instanceof RecipeTables.TableRecipe<?> recipe ? describe(machine, recipe.value()) : null;
    }

    private static @Nullable MachineGuideRecipe describe(ItemStack machine, Object row) {
        var display = new Display(machine);
        switch (row) {
            case GenericRecipe recipe -> {
                if (!DataGenericRecipes.present(recipe)) return null;
                if (recipe.outputItem == null && recipe.outputChoices == null) recipe.bindStacks();
                display.generic(recipe);
            }
            case ArcWelderRecipes.Row recipe -> {
                display.inputs(recipe.ingredients());
                display.output(recipe.output().stack(), 1);
                recipe.fluid().ifPresent(fluid -> display.inputFluids.add(fluid(fluid)));
                display.ticks = recipe.duration();
                display.power = recipe.consumption();
            }
            case AnvilRecipes.ConstructionRow recipe -> {
                display.inputs(recipe.inputs());
                recipe.outputs().forEach(output -> display.output(output.stack().stack(), output.chance()));
                display.anvilTier(recipe.tier(), recipe.tierUpper().orElse(0));
            }
            case AnvilRecipes.SmithingRow recipe -> {
                display.inputs(List.of(recipe.left(), recipe.right()));
                display.output(recipe.output().stack(), 1);
                display.anvilTier(recipe.tier(), 0);
                if (recipe.hot()) display.detail("One ingredient must be hot.");
                if (!recipe.shapeless()) display.detail("Place the inputs in the displayed order.");
            }
            case SolderingRecipes.Row recipe -> {
                display.inputs(recipe.toppings());
                display.inputs(recipe.pcb());
                display.inputs(recipe.solder());
                display.output(recipe.output().stack(), 1);
                recipe.fluid().ifPresent(fluid -> display.inputFluids.add(fluid(fluid)));
                display.ticks = recipe.duration();
                display.power = recipe.consumption();
                display.detail("Insert toppings first, then the circuit board and solder.");
            }
            case ArcFurnaceRecipes.Row recipe -> {
                display.inputs(List.of(recipe.input()));
                recipe.solidOutput().map(GenericRecipeCodec.ItemOut::stack).ifPresent(stack -> display.output(stack, 1));
                if (!recipe.moltenOutputs().isEmpty()) {
                    if (!display.outputs.isEmpty()) display.detail("The item output is for Solid mode.");
                    for (var molten : recipe.moltenOutputs()) {
                        display.outputFluids.add(new MachineGuideRecipe.Fluid(molten.material.getDisplayName(),
                            molten.amount, "casting units", ItemScraps.create(molten.copy(), true)));
                    }
                }
            }
            case PressRecipes.Row recipe -> {
                display.inputs(List.of(recipe.input()));
                var stamps = BuiltInRegistries.ITEM.stream()
                    .filter(item -> item instanceof ItemStamp stamp && stamp.getStampType() == recipe.stamp())
                    .map(Item::getDefaultInstance).toList();
                if (!stamps.isEmpty()) display.inputs.add(new MachineGuideRecipe.Input(stamps));
                display.output(recipe.output().stack(), 1);
                display.detail("Required stamp shape · " + recipe.stamp().name().toLowerCase(java.util.Locale.ROOT).replace('_', ' '));
            }
            case CentrifugeRecipes.Row recipe -> {
                display.inputs(List.of(recipe.input()));
                recipe.outputs().forEach(output -> display.output(output.stack(), output.chance()));
            }
            case CrystallizerRecipes.Row recipe -> {
                display.inputs(List.of(recipe.input()));
                recipe.requires().ifPresent(tag -> display.inputs(List.of(new TagStack(tag))));
                display.inputFluids.add(fluid(recipe.acid()));
                display.output(recipe.output().stack(), recipe.output().chance());
                display.ticks = recipe.duration();
            }
            case CyclotronRecipes.Row recipe -> {
                display.inputs(List.of(recipe.input()));
                display.input(Either.right(recipe.particle()));
                display.output(recipe.output().stack(), 1);
                if (recipe.antimatter() > 0) display.detail("Antimatter produced · " + recipe.antimatter() + " mB");
            }
            case ShredderRecipes.Row recipe -> {
                display.input(recipe.input());
                display.output(recipe.output().stack(), recipe.chance());
            }
            case SILEXRecipes.Row recipe -> {
                display.inputs(List.of(recipe.input()));
                var laser = recipe.laserStrength();
                if (laser != com.hbm.items.machine.ItemFELCrystal.EnumWavelengths.NULL) {
                    display.details.add(Component.translatable(laser.name).withStyle(laser.textColor));
                }
                int weight = recipe.outputs().stream().mapToInt(SILEXRecipes.WeightedOut::weight).sum();
                if (weight > 0) {
                    for (var output : recipe.outputs()) display.outputWithChance(output.data().stack(), (float) output.weight() / weight);
                }
                if (recipe.fluidConsumed() > 0) display.detail("Fluid consumed · " + recipe.fluidConsumed() + " mB");
                if (recipe.fluidProduced() > 0) display.detail("Fluid produced · " + recipe.fluidProduced() + " mB");
            }
            case LiquefactionRecipes.Row recipe -> {
                display.input(recipe.input());
                display.outputFluids.add(fluid(recipe.output()));
            }
            case SolidificationRecipes.Row recipe -> {
                display.inputFluids.add(fluid(new FluidStack(recipe.input(), recipe.amount().orElse(0))));
                recipe.solidFuelEnergy().ifPresent(energy -> display.detail(energy + " fuel energy per batch"));
                display.output(recipe.output().stack(), 1);
            }
            default -> { return null; }
        }
        return display.finish();
    }

    private static MachineGuideRecipe.Fluid fluid(FluidStack fluid) {
        var icon = fluid.fill > 0 ? ItemFluidIcon.make(fluid.copy()) : ItemFluidIcon.make(fluid.type);
        return new MachineGuideRecipe.Fluid(fluid.type.getDisplayNameString(), fluid.fill, "mB", icon);
    }

    private static final class Display {
        private final ItemStack machine;
        private final List<MachineGuideRecipe.Input> inputs = new ArrayList<>();
        private final List<MachineGuideRecipe.Output> outputs = new ArrayList<>();
        private final List<MachineGuideRecipe.Fluid> inputFluids = new ArrayList<>();
        private final List<MachineGuideRecipe.Fluid> outputFluids = new ArrayList<>();
        private final List<Component> details = new ArrayList<>();
        private int ticks;
        private long power;

        private Display(ItemStack machine) {
            this.machine = machine;
        }

        private void generic(GenericRecipe recipe) {
            var itemInputs = GeneralConfig.enableExpensiveMode && recipe.inputItemEx != null
                ? recipe.inputItemEx : recipe.normalInputItems();
            var fluidInputs = GeneralConfig.enableExpensiveMode && recipe.inputFluidEx != null
                ? recipe.inputFluidEx : recipe.normalInputFluids();
            if (itemInputs != null) inputs(Arrays.asList(itemInputs));
            appendFluids(inputFluids, fluidInputs);
            appendFluids(outputFluids, recipe.outputFluid);
            if (recipe instanceof VacuumCircuitRecipes.VacuumCircuitRecipe solderer) {
                detail(solderer.wafers == 1 ? "Use the first ingredient slot for the wafer."
                    : "Use the first " + solderer.wafers + " ingredient slots for wafers.");
            }
            if (recipe.outputItem != null) {
                for (int index = 0; index < recipe.outputItem.length; index++) {
                    output(recipe.outputItem[index], recipe.getChance(index));
                }
            }
            if (recipe.outputChoices != null && recipe.outputChoices.length > 0) {
                float total = 0;
                for (var choice : recipe.outputChoices) total += choice.weight();
                if (total > 0) {
                    detail("The machine chooses one of the weighted outputs.");
                    for (var choice : recipe.outputChoices) output(choice.stack(), choice.weight() / total);
                }
            }
            ticks = recipe.duration;
            power = recipe.power;
            var extra = recipe.describeExtra();
            if (!extra.isBlank()) detail(extra);
        }

        private void inputs(List<AStack> stacks) {
            for (var stack : stacks) {
                if (stack == null) continue;
                var options = stack.getDisplayStacks().stream().filter(item -> !item.isEmpty()).map(ItemStack::copy).toList();
                if (!options.isEmpty()) inputs.add(new MachineGuideRecipe.Input(options));
            }
        }

        private void input(Either<TagKey<Item>, Item> stack) {
            stack.ifLeft(tag -> inputs(List.of(new TagStack(tag))))
                .ifRight(item -> inputs.add(new MachineGuideRecipe.Input(List.of(item.getDefaultInstance()))));
        }

        private void output(ItemStack stack, float chance) {
            if (stack == null || stack.isEmpty()) return;
            outputs.add(new MachineGuideRecipe.Output(stack.copy(), null));
            if (chance < 1) {
                details.add(stack.getHoverName().copy().append(" • " + MachineGuideRecipe.Output.formatChance(chance)));
            }
        }

        private void outputWithChance(ItemStack stack, float chance) {
            if (stack == null || stack.isEmpty()) return;
            outputs.add(new MachineGuideRecipe.Output(stack.copy(), chance));
        }

        private static void appendFluids(List<MachineGuideRecipe.Fluid> target, FluidStack[] fluids) {
            if (fluids == null) return;
            Stream.of(fluids).filter(Objects::nonNull).map(MachineGuideRecipes::fluid).forEach(target::add);
        }

        private void anvilTier(int minimum, int maximum) {
            detail(maximum > 0 && maximum < Integer.MAX_VALUE
                ? "Anvil tier " + minimum + "–" + maximum : "Minimum anvil tier " + minimum);
        }

        private void detail(String text) {
            details.add(Component.literal(text));
        }

        private MachineGuideRecipe finish() {
            return new MachineGuideRecipe(machine, List.copyOf(inputs), List.copyOf(outputs),
                List.copyOf(inputFluids), List.copyOf(outputFluids), ticks, power, List.copyOf(details));
        }
    }
}
