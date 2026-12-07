package space.sableorbit.guide;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import rearth.oracle.ui.widgets.FlowWidget;
import rearth.oracle.ui.widgets.GridWidget;
import rearth.oracle.ui.widgets.Insets;
import rearth.oracle.ui.widgets.ItemSlotWidget;
import rearth.oracle.ui.widgets.ItemWidget;
import rearth.oracle.ui.widgets.LabelWidget;
import rearth.oracle.ui.widgets.TooltipMode;
import rearth.oracle.ui.widgets.UIComponent;
import rearth.oracle.ui.widgets.WikiSurface;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class OracleMachineRecipeWidget {
    private static final int CARD_PADDING = 8;
    private static final int SLOT_GAP = 2;
    private static final int ROW_GAP = 5;
    private static final int MAX_COLUMNS = 8;

    private OracleMachineRecipeWidget() {}

    public static UIComponent create(ResourceLocation id, int contentWidth) {
        var recipe = MachineGuideRecipes.find(id);
        if (recipe == null) {
            return new LabelWidget(Component.literal("Recipe unavailable · " + id)
                .withStyle(ChatFormatting.GRAY)).fillWidth();
        }

        var card = FlowWidget.vertical().gap(ROW_GAP);
        card.setSurface(WikiSurface.BEDROCK_PANEL_DARK);
        card.setPadding(Insets.of(CARD_PADDING));
        int innerWidth = Math.max(ItemSlotWidget.SLOT_SIZE, contentWidth - CARD_PADDING * 2);

        var machine = recipe.machine();
        var heading = machine.getHoverName().copy().withStyle(ChatFormatting.BOLD);
        card.child(iconRow(new ItemSlotWidget(new ItemWidget(machine)), heading, innerWidth));

        var metrics = new ArrayList<String>(2);
        if (recipe.ticks() > 0) metrics.add(java.math.BigDecimal.valueOf(recipe.ticks() * 5L, 2)
            .stripTrailingZeros().toPlainString() + " s");
        if (recipe.power() > 0) metrics.add(String.format(Locale.ROOT, "%,d HE/t", recipe.power()));
        if (!metrics.isEmpty()) {
            card.child(new LabelWidget(Component.literal(String.join(" · ", metrics))
                .withStyle(ChatFormatting.GRAY)).wrapWidth(innerWidth));
        }
        for (var detail : recipe.details()) {
            card.child(new LabelWidget(detail).wrapWidth(innerWidth));
        }

        var ingredients = recipe.inputs().stream().map(input -> new ItemSlotWidget(item(input.options()))).toList();
        var results = recipe.outputs().stream().map(stack -> new ItemSlotWidget(new ItemWidget(stack))).toList();
        addSection(card, "Inputs", ingredients, recipe.inputFluids(), innerWidth);
        addSection(card, "Outputs", results, recipe.outputFluids(), innerWidth);
        return card;
    }

    private static void addSection(FlowWidget card, String name, List<ItemSlotWidget> slots,
                                   List<MachineGuideRecipe.Fluid> fluids, int width) {
        if (slots.isEmpty() && fluids.isEmpty()) return;
        card.child(new LabelWidget(Component.literal(name).withStyle(ChatFormatting.BOLD)));
        if (!slots.isEmpty()) {
            int slotSize = ItemSlotWidget.SLOT_SIZE;
            int columns = Math.min(slots.size(), Math.clamp((width + SLOT_GAP) / (slotSize + SLOT_GAP), 1, MAX_COLUMNS));
            var grid = new GridWidget(Math.ceilDiv(slots.size(), columns), columns, slotSize, slotSize)
                .gap(SLOT_GAP, SLOT_GAP);
            for (int index = 0; index < slots.size(); index++) {
                grid.set(index / columns, index % columns, slots.get(index));
            }
            card.child(grid);
        }
        for (var fluid : fluids) {
            var tooltip = Component.literal(fluid.label());
            var icon = new ItemWidget(fluid.icon());
            icon.setTooltipMode(TooltipMode.HIDDEN);
            var slot = new ItemSlotWidget(icon);
            slot.withTooltip(tooltip);
            card.child(iconRow(slot, tooltip, width));
        }
    }

    private static FlowWidget iconRow(ItemSlotWidget slot, Component text, int width) {
        return FlowWidget.horizontal().gap(ROW_GAP)
            .verticalAlignment(FlowWidget.VerticalAlignment.CENTER)
            .child(slot)
            .child(new LabelWidget(text).wrapWidth(Math.max(1, width - ItemSlotWidget.SLOT_SIZE - ROW_GAP)));
    }

    private static ItemWidget item(List<ItemStack> options) {
        if (options.isEmpty()) return new ItemWidget(ItemStack.EMPTY);
        return options.size() == 1 ? new ItemWidget(options.getFirst()) : new IngredientWidget(options);
    }

    private static final class IngredientWidget extends ItemWidget {
        private final List<ItemStack> options;
        private int shownIndex = -1;
        private ItemWidget shown;

        IngredientWidget(List<ItemStack> options) {
            super(ItemStack.EMPTY);
            this.options = options;
        }

        private ItemWidget currentOption() {
            int index = Math.floorMod(Util.getMillis() / 1500L, options.size());
            if (index != shownIndex) {
                shown = new ItemWidget(options.get(index));
                shownIndex = index;
            }
            shown.setPosition(x, y);
            shown.setLayoutSize(width, height);
            return shown;
        }

        @Override
        protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            currentOption().render(graphics, mouseX, mouseY, partialTick);
        }

        @Override
        public List<Component> tooltip(int mouseX, int mouseY) {
            var itemTooltip = currentOption().tooltip(mouseX, mouseY);
            var tooltip = new ArrayList<Component>();
            if (itemTooltip != null) tooltip.addAll(itemTooltip);
            tooltip.add(Component.literal(options.size() + " accepted items").withStyle(ChatFormatting.GRAY));
            return tooltip;
        }
    }
}
