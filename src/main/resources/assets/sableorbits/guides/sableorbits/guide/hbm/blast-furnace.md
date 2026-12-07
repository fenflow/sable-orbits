---
navigation:
  title: "Blast Furnace and alloys"
  parent: sableorbits:hbm/index.md
  position: 40
item_ids:
  - hbm:machine_blast_furnace
  - hbm:ingot_red_copper
  - hbm:ingot_steel
  - hbm:ingot_arsenic_bronze
  - hbm:ingot_bismuth_bronze
  - hbm:ingot_ferrouranium
---

# Blast Furnace and alloys

The Blast Furnace uses carbon fuel to make binary alloys. It's one of the first ways to obtain steel and the red copper used to wire a workshop.

![Blast Furnace New interface](../figures/gui_blast_furnace_new.png)

## Crafting

Select the Blast Furnace in the Iron or Lead [Anvil](anvils.md) catalog. Keep space around its placement footprint and fluid outlets.

<MachineRecipe id="hbm:anvil_construction/machine_blast_furnace" />

## Usage

1. Put a matching pair of materials into the two input slots in either order. Check the output preview. It accepts eligible ingots and powders.
2. Load carbon fuel to fill the furnace's internal fuel pool. The upstream furnace stores the equivalent of up to 24 coal and uses half a coal per operation.
3. Route the flue gas to a compatible outlet. The wiki documents 100 mB of gas per operation. If the buffer fills, the gas vents and produces soot. A flare stack can burn the collected gas.
4. Supply hot air blast if the alloy line needs more throughput. This increases processing speed, with up to five times the normal speed documented upstream.

### Fuel

Coal, lignite and coke are typical fuels. Fuel blocks count for multiple pieces at a time. If a solid fuel's value exceeds the size of the entire internal fuel pool, the furnace cannot accept it, even with an empty buffer. For an alloy with a powder blending recipe, mix the powders and smelt the blend once if that makes better use of fuel.

## Alloys

Red copper recipes combine copper and redstone. Steel has different routes for ore, dust, and ingots. The ingot route uses sand. The furnace still needs carbon fuel even when carbon is absent from the ingredient slots. Use [foundry casting](foundry.md) for molten alloys and cast shapes.

<MachineRecipe id="hbm:blast_furnace/mingradeingot" />

<MachineRecipe id="hbm:blast_furnace/steelfromingot" />

[HBM's Nuclear Tech Wiki · Blast Furnace](https://nucleartech.wiki/wiki/Blast_Furnace) · [Steel](https://nucleartech.wiki/wiki/Steel)

Wiki image credits · [Blast Furnace New interface, uploaded by Kirby7](https://nucleartech.wiki/wiki/File:GUI_Blast_Furnace_New.png)
