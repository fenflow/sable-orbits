package space.sableorbit.guide;

import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.compiler.tags.MdxAttrs;
import guideme.document.DefaultStyles;
import guideme.document.LytSize;
import guideme.document.block.AlignItems;
import guideme.document.block.LytBlock;
import guideme.document.block.LytBlockContainer;
import guideme.document.block.LytGuiSprite;
import guideme.document.block.LytHBox;
import guideme.document.block.LytParagraph;
import guideme.document.block.LytSlot;
import guideme.document.block.LytSlotGrid;
import guideme.document.block.LytVBox;
import guideme.libs.mdast.model.MdAstNode;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.render.GuiAssets;
import guideme.render.RenderContext;
import guideme.scene.LytItemImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

public final class GuideMachineRecipeTag extends BlockTagCompiler {
    private static final int GRID_COLUMNS = 4;

    @Override
    public Set<String> getTagNames() {
        return Set.of("MachineRecipe");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields element) {
        var id = MdxAttrs.getRequiredId(compiler, parent, element, "id");
        if (id == null) return;

        var recipe = MachineGuideRecipes.find(id);
        if (recipe == null) {
            var fallback = element.getAttributeString("fallbackText", "Machine recipe unavailable.");
            if (!fallback.isEmpty()) parent.append(LytParagraph.of(fallback));
            return;
        }

        var card = new RecipePanel();
        card.setSourceNode((MdAstNode) element);
        card.setPadding(5);
        card.setGap(3);

        var header = new LytHBox();
        header.setAlignItems(AlignItems.CENTER);
        header.setGap(3);
        var icon = new LytItemImage();
        icon.setScale(0.75f);
        icon.setItem(recipe.machine());
        header.append(icon);
        header.append(panelText(recipe.machine().getHoverName().getString()));
        card.append(header);

        var statistics = new ArrayList<String>(2);
        if (recipe.ticks() > 0) {
            var seconds = BigDecimal.valueOf(recipe.ticks() * 5L, 2).stripTrailingZeros();
            statistics.add(seconds.toPlainString() + " s");
        }
        if (recipe.power() > 0) statistics.add(String.format(Locale.ROOT, "%,d HE/t", recipe.power()));
        if (!statistics.isEmpty()) card.append(panelText(String.join(" · ", statistics)));

        var inputs = new ArrayList<Ingredient>();
        for (var input : recipe.inputs()) inputs.add(Ingredient.of(input.options().stream()));
        appendFluidSlots(inputs, recipe.inputFluids());

        var outputs = outputSlots(recipe);
        if (!inputs.isEmpty() || outputs != null) {
            var slots = new LytHBox();
            slots.setAlignItems(AlignItems.CENTER);
            slots.setGap(3);
            if (!inputs.isEmpty()) slots.append(grid(inputs));
            slots.append(new LytGuiSprite(GuiAssets.ARROW, new LytSize(24, 17)));
            if (outputs != null) slots.append(outputs);
            card.append(slots);
        }

        appendFluidAmounts(card, "Fluid inputs", recipe.inputFluids());
        appendFluidAmounts(card, "Fluid outputs", recipe.outputFluids());
        for (var detail : recipe.details()) card.append(panelText(detail.getString()));
        parent.append(card);
    }

    private static @Nullable LytBlock outputSlots(MachineGuideRecipe recipe) {
        var ingredients = new ArrayList<Ingredient>();
        if (recipe.outputs().stream().noneMatch(output -> output.chance() != null)) {
            for (var output : recipe.outputs()) ingredients.add(Ingredient.of(output.stack()));
            appendFluidSlots(ingredients, recipe.outputFluids());
            return ingredients.isEmpty() ? null : grid(ingredients);
        }

        var results = new LytVBox();
        results.setGap(2);
        for (var output : recipe.outputs()) {
            var row = new LytHBox();
            row.setGap(3);
            row.setAlignItems(AlignItems.CENTER);
            row.append(new LytSlot(output.stack()));
            if (output.chance() != null) row.append(panelText(output.chanceLabel()));
            results.append(row);
        }
        appendFluidSlots(ingredients, recipe.outputFluids());
        if (!ingredients.isEmpty()) results.append(grid(ingredients));
        return results;
    }

    private static LytParagraph panelText(String text) {
        var paragraph = LytParagraph.of(text);
        paragraph.setStyle(DefaultStyles.CRAFTING_RECIPE_TYPE);
        return paragraph;
    }

    private static LytSlotGrid grid(List<Ingredient> items) {
        int columns = Math.min(GRID_COLUMNS, items.size());
        var grid = new LytSlotGrid(columns, Math.ceilDiv(items.size(), columns));
        for (int index = 0; index < items.size(); index++) {
            grid.setIngredient(index % columns, index / columns, items.get(index));
        }
        grid.setRenderEmptySlots(false);
        return grid;
    }

    private static void appendFluidSlots(List<Ingredient> slots, List<MachineGuideRecipe.Fluid> fluids) {
        for (var fluid : fluids) {
            if (!fluid.icon().isEmpty()) slots.add(Ingredient.of(fluid.icon()));
        }
    }

    private static void appendFluidAmounts(LytVBox card, String label, List<MachineGuideRecipe.Fluid> fluids) {
        if (fluids.isEmpty()) return;
        var amounts = fluids.stream()
                .map(MachineGuideRecipe.Fluid::label)
                .collect(Collectors.joining(", "));
        card.append(panelText(label + " · " + amounts));
    }

    private static final class RecipePanel extends LytVBox {
        @Override
        public void render(RenderContext context) {
            context.renderPanel(getBounds());
            super.render(context);
        }
    }
}
