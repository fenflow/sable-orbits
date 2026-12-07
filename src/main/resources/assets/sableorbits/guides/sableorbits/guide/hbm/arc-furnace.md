---
navigation:
  title: "Electric Arc Furnace"
  parent: sableorbits:hbm/index.md
  position: 90
item_ids:
  - hbm:machine_arc_furnace
  - hbm:ingot_silicon
  - hbm:arc_electrode
  - hbm:arc_electrode_lanthanium
  - hbm:arc_electrode_desh
  - hbm:arc_electrode_saturnite
  - hbm:arc_electrode_burnt
  - hbm:arc_electrode_burnt_lanthanium
  - hbm:arc_electrode_burnt_desh
  - hbm:arc_electrode_burnt_saturnite
---

# Electric Arc Furnace

The **Electric Arc Furnace** is a powered multiblock for bulk smelting. It acts as an automated furnace in **Solid** mode and feeds a [foundry](foundry.md) in **Liquid** mode. It is a major source of silicon for advanced [circuit production](electronics.md), with recipes for materials a regular furnace cannot turn into silicon. Ore processing lines can shred and centrifuge ore first, then use the furnace's molten output for casting. An operating furnace produces soot [pollution](pollution.md).

![Electric Arc Furnace](../figures/machine_electric_arc_furnace.png)

## Crafting

Make the furnace in the [Assembly Machine](assembly.md). The concrete and plastic inputs accept their respective material tags.

<MachineRecipe id="hbm:assembly_machine/arcfurnace" />

## Operation

![Electric Arc Furnace interface](../figures/gui_electric_arc_furnace.png)

1. Place the multiblock where its energy and casting connections will remain accessible. Connect [HE power](power.md). The internal buffer holds **2.5 MHE** and normal draw while processing is **1,000 HE/t**.
2. Install three electrodes in the machine's electrode positions. The powered machine lowers them for operation. Replace a depleted electrode before continuing.
3. Put a supported material into the input and select the output mode. Use the item output for solids or route the casting outlet before enabling liquid production.

### Electrodes

Each processing cycle wears the installed electrodes. A depleted electrode can be smelted back into one ingot of its material, and can be routed separately from the new electrodes in an automated setup.

| Electrode | Operations |
| --- | ---: |
| Graphite | 10 |
| Lanthanium | 100 |
| Desh | 500 |
| Saturnite | 1,500 |

<Recipe id="hbm:arc_electrode_graphite" fallbackText="" />

<Recipe id="hbm:arc_electrode_graphite_coke" fallbackText="" />

<Recipe id="hbm:arc_electrode_lanthanium" fallbackText="" />

<Recipe id="hbm:arc_electrode_desh" fallbackText="" />

<Recipe id="hbm:arc_electrode_desh_1" fallbackText="" />

<Recipe id="hbm:arc_electrode_saturnite" fallbackText="" />

## Output types

**Solid mode** places the nuggets or other finished items into the furnace inventory. It is the simplest setup for producing the first batches of silicon.

**Liquid mode** sends molten material through the casting outlet. Run it into a compatible channel or basin and fit the mold for the shape you want. Several inputs gain a small yield bonus only in this mode. Eight casting units, or quanta, equal one nugget of silicon.

<MachineRecipe id="hbm:arc_furnace/tag_sands" />

<MachineRecipe id="hbm:arc_furnace/tag_gems_quartz" />

<MachineRecipe id="hbm:arc_furnace/tag_dusts_quartz" />

<MachineRecipe id="hbm:arc_furnace/tag_ingots_asbestos" />

<MachineRecipe id="hbm:arc_furnace/tag_dusts_asbestos" />

<MachineRecipe id="hbm:arc_furnace/tag_ingots_fiberglass" />

<MachineRecipe id="hbm:arc_furnace/minecraft_flint" />

<MachineRecipe id="hbm:arc_furnace/tag_storage_blocks_quartz" />

<MachineRecipe id="hbm:arc_furnace/tag_storage_blocks_asbestos" />

<MachineRecipe id="hbm:arc_furnace/tag_storage_blocks_fiberglass" />

[HBM Wiki · Electric Arc Furnace](https://nucleartech.wiki/wiki/Electric_Arc_Furnace)

Wiki image credits · [Electric Arc Furnace, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Machine_Electric_Arc_Furnace.png) · [Electric Arc Furnace interface, uploaded by Mellow](https://nucleartech.wiki/wiki/File:GUI_Electric_Arc_Furnace.png)
