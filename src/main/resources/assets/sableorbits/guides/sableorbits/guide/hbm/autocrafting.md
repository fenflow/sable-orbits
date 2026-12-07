---
navigation:
  title: "Automatic Crafting Table"
  parent: sableorbits:hbm/index.md
  position: 430
item_ids:
  - hbm:machine_autocrafter
---

# Automatic Crafting Table

The Automatic Crafting Table uses HE to repeat a crafting-table recipe. The template grid defines the recipe and the production grid supplies ingredients.

![Automatic Crafting Table](../figures/block_automatic_crafting_table.png)

## Crafting

The workbench recipe takes four Steel Plates, two Vacuum Tubes, two Motors, and one Crafting Table.

<Recipe id="hbm:machine_autocrafter" fallbackText="" />

## Usage

1. Connect HE and open the machine. Lay out the intended recipe in the colored template grid. Check its preview to verify the grid shape and ingredient variants.
2. Add working ingredients to the second grid or feed them through [automation](automation.md). Ingredients in that grid are consumed. The product goes to the working output slot.
3. Connect extraction to the output. If production stops, check power, the output slot, and whether the working input matches the recipe, including any item variant or condition.

In the original wiki version, the machine costs 100 HE per craft and can perform a craft every tick when fully supplied. Automatic input limits have changed between NTM versions. Check the slot capacity shown by Continuum before sizing an input line.

For simple square recipes using the same item in every slot, see the [Combinator Funnel](combinator-funnel.md).

[HBM's Nuclear Tech Wiki — Automatic Crafting Table](https://nucleartech.wiki/wiki/Automatic_Crafting_Table)

Wiki image credits · [Automatic Crafting Table, uploaded by IdkAName](https://nucleartech.wiki/wiki/File:Block_Automatic_Crafting_Table.png)
