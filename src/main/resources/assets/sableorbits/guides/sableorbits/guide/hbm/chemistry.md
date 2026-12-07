---
navigation:
  title: "Chemical Plant and electrolyser"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:machine_chemical_plant
  - hbm:machine_mixer
  - hbm:machine_electrolyser
---

# Chemical Plant and electrolyser

The Chemical Plant converts items and fluids into compounds used throughout processing and manufacturing. Its three fluid-input tanks take up to 24,000 mB each, with three separate spaces for solid ingredients.

![Chemical Plant](../figures/machine_chemical_plant.png)

## Chemical Plant

### Crafting

<MachineRecipe id="hbm:assembly_machine/chemplant" />

### Usage

1. Connect the [plant to power](power.md) and choose the recipe in its GUI. For discovery recipes, install the corresponding blueprint before looking for the recipe.
2. Match each fluid's port or container to the fluid and amount in the preview. Fill the item-input positions or connect an [item carrier](automation.md).
3. Give the resulting items and fluids separate clear routes. If a recipe stalls with all inputs present, inspect the output buffers and confirm the recipe, power, and fluid filter.
4. Fit power-saving, speed, or overdrive [upgrades](upgrades.md) supported by the machine when the rest of the line can supply them.

### Example process

<MachineRecipe id="hbm:chemical_plant/polymer" />

## Industrial Mixer

<Recipe id="hbm:machine_mixer" fallbackText="" />

Set the desired output using a Fluid Identifier in the output-side configuration slot. Provide either one item and one or two liquids, or the combination specified in the recipe. The alternate-recipe button switches between recipes that produce the same liquid. Useful products include fracking solution, biofuel made with a suitable plant or fish oil, and engine lubricant. Check the selected route before assigning feeder tanks.

## Electrolysis Machine

### Crafting

<MachineRecipe id="ntmspace:assembly_machine/electrolyzer" />

### Usage

- **Fluid separation** takes a compatible liquid and produces two fluid outputs. Keep the hydrogen and oxygen channels separate if using a recipe that splits water.
- **Ore recovery** uses nitric acid to process crystals from ores or the [Ore Acidizer](ore-processing.md). The green outlet carries the main molten product and the red outlet carries a secondary molten product to [foundry equipment](foundry.md). A third byproduct can appear as an item, often a small amount of lithium.

[HBM's Nuclear Tech Wiki · Chemical Plant](https://nucleartech.wiki/wiki/Chemical_Plant) · [Industrial Mixer](https://nucleartech.wiki/wiki/Industrial_Mixer) · [Electrolysis Machine](https://nucleartech.wiki/wiki/Electrolysis_Machine)

Wiki image credits · [Chemical Plant, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Machine_Chemical_Plant.png)
