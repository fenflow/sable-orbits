---
navigation:
  title: "Anvils and template folder"
  parent: sableorbits:hbm/index.md
  position: 20
item_ids:
  - hbm:anvil_iron
  - hbm:anvil_lead
  - hbm:anvil_steel
  - hbm:anvil_arsenic_bronze
  - hbm:anvil_bismuth_bronze
  - hbm:anvil_desh
  - hbm:anvil_dnt
  - hbm:anvil_ferrouranium
  - hbm:anvil_murky
  - hbm:anvil_osmiridium
  - hbm:anvil_saturnite
  - hbm:anvil_schrabidate
  - hbm:template_folder
---

# Anvils and template folder

HBM anvils are tiered fabrication stations. Anvil tiers unlock recipes for components and machines, while a regular Minecraft anvil is used for repairing and enchanting equipment.

![Tier 1 Anvil GUI](../figures/tier_1_anvil_gui.png)

## Crafting

Place six ingots and a matching central storage block in the crafting grid for an Iron or Lead Anvil. To upgrade a normal anvil, the anvil's interaction recipes pair a starter anvil with ten ingots of the new material. Check the recipe and required station tier before committing the ingots.

<Recipe id="hbm:anvil_iron" fallbackText="" />

<Recipe id="hbm:anvil_lead" fallbackText="" />

### Upgrade to Steel

<MachineRecipe id="hbm:anvil_smithing/anvil_steel" />

<MachineRecipe id="hbm:anvil_smithing/anvil_steel_anvil_lead" />

## Uses

| Control | Purpose |
| --- | --- |
| Two workpiece inputs | Combine specific items such as a blank mold and its pattern, or assemble a higher anvil tier |
| Workpiece output | Take the finished item once a valid pair is present |
| Catalog and search | Browse recipes and search for the product by name |
| Craft button | Pull matching inputs from your inventory and perform the selected catalog recipe |
| Recipe preview | Check component names, amounts, and the item you will receive |

The first [Blast Furnace](blast-furnace.md) is made at tier 1, and an [Assembly Machine](assembly.md) and [Arc Welder](arc-welder.md) are available at tier 2. Later, higher tiers make some common plates or wires directly from stock. Use the catalog to confirm the tier gate on each recipe. Anvils are manual workstations.

## Tiers

| Tier | Materials |
| --- | --- |
| 1 | Iron or lead |
| 2 | Steel |
| 3 | Desh |
| 4 | Ferrouranium |
| 5 | Saturnite, Arsenic Bronze or Bismuth Bronze |
| 6 | Ferric Schrabidate |
| 7 | Dineutronium |
| 8 | Osmiridium |
| Special | Murky Anvil |

## Machine Template Folder

Use the folder's catalog to find templates and stamp shapes, then check the ingredient shown for that entry. You can shape stamp stock with the corresponding recipe and use the finished part in a [press](presses.md). A folder icon also opens the recipe selector inside several powered machines.

[HBM's Nuclear Tech Wiki · Anvils](https://nucleartech.wiki/wiki/Anvils)

Wiki image credits · [Tier 1 Anvil GUI, uploaded by InstantNootles](https://nucleartech.wiki/wiki/File:Tier_1_Anvil_GUI.png)
