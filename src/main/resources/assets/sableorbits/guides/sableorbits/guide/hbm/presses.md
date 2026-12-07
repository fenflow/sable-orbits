---
navigation:
  title: "Presses and stamps"
  parent: sableorbits:hbm/index.md
  position: 30
item_ids:
  - hbm:machine_press
  - hbm:machine_epress
  - hbm:press_preheater
  - hbm:machine_conveyor_press
  - hbm:stamp_desh_circuit
  - hbm:stamp_desh_flat
  - hbm:stamp_desh_plate
  - hbm:stamp_desh_wire
  - hbm:stamp_iron_circuit
  - hbm:stamp_iron_flat
  - hbm:stamp_iron_plate
  - hbm:stamp_iron_wire
  - hbm:stamp_obsidian_circuit
  - hbm:stamp_obsidian_flat
  - hbm:stamp_obsidian_plate
  - hbm:stamp_obsidian_wire
  - hbm:stamp_steel_circuit
  - hbm:stamp_steel_flat
  - hbm:stamp_steel_plate
  - hbm:stamp_steel_wire
  - hbm:stamp_stone_circuit
  - hbm:stamp_stone_flat
  - hbm:stamp_stone_plate
  - hbm:stamp_stone_wire
  - hbm:stamp_titanium_circuit
  - hbm:stamp_titanium_flat
  - hbm:stamp_titanium_plate
  - hbm:stamp_titanium_wire
---

# Presses and stamps

Presses work stock into plates, wires and silicon patterns. Three versions perform these jobs using solid fuel, HE, or a powered conveyor.

![Press Family](../figures/press_family.png)

## Stamps

Craft a flat stamp with a brick row above a row of stone, iron, steel, titanium, or obsidian. The high-tier Desh stamp surrounds a Ferrouranium Ingot with four Desh Ingots and four bricks in opposite corners. Use a flat stamp with an [anvil or Machine Template Folder](anvils.md) to make its working shape. Check the stamp's tier, shape, and remaining durability before loading the press.

| Shape | Example stock | Product |
| --- | --- | --- |
| Plate | Iron, copper, steel, titanium, aluminium or lead ingot | Matching pressed plate |
| Wire | Gold, copper, tungsten, aluminium or graphite stock | Matching wire, usually in lots of eight |
| Circuit | Silicon Wafer | Printed Silicon Wafer |
| Flat | Lapis, quartz, diamond or emerald powder | Reconsolidated raw item |

<MachineRecipe id="hbm:anvil_construction/stamp_iron_plate" />

<MachineRecipe id="hbm:press/plate_iron" />

## Burner Press

<Recipe id="hbm:machine_press" fallbackText="" />

Add coal, charcoal, wood, lignite or another accepted solid fuel to charge the press with operations. It waits for a matching stamp and item. It accelerates during production, so processing a stack at once is faster than waiting between individual items.

### Preheater

Place a Burner Press Preheater alongside the lower part of the press to reach full speed sooner. Its recipe uses three copper plates, three stone, two tungsten ingots and a container supplying 1,000 mB of lava.

## Electric Press

The Electric Press replaces the fuel slot with a power input and runs faster. It still needs the stamp and material for the job.

<MachineRecipe id="hbm:assembly_machine/epress" />

## Conveyor Press

<Recipe id="hbm:machine_conveyor_press" fallbackText="" />

Provide HE, then right-click the press with a stamp to mount it directly. Use a [Screwdriver](mining-tools.md) to remove the stamp. Run single items past the tool head because it does not press stacked items on the belt. Increase the belt's speed only after confirming the item feed spaces stock correctly.

## Compressing powders

Keep an unshaped stamp for re-forming powders from the [Shredder](ore-processing.md). Diamonds, emeralds, lapis, and nether quartz can be recovered through flat-stamp recipes that would be unavailable in a normal furnace.

[HBM's Nuclear Tech Wiki · Presses](https://nucleartech.wiki/wiki/Presses)

Wiki image credits · [Press Family, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Press_Family.png)
