---
navigation:
  title: Plasma Forge
  parent: sableorbits:hbm/index.md
  position: 720
item_ids:
  - hbm:fusion_plasma_forge
---

# Plasma Forge

The Plasma Forge combines ordinary electrical energy with a supply of [fusion plasma](fusion.md) to craft advanced components. It is used for Dark Fusion Core hardware, high-tier battery components, and variants of late-game reactor parts.

![Example Plasma Forge](../figures/example_plasma_forge.png)

## Crafting

The forge is made in the [Assembly Machine](assembly.md). Give the finished machine enough space to place its full structure and to connect a torus, HE, and any required fluid supplies.

<MachineRecipe id="hbm:assembly_machine/fusionplasmaforge" />

## Usage

1. Use the flow marker when deciding which side to connect to the torus. In the wiki layout plasma flows counterclockwise through the forge, with the marker pointing downstream from its source.
2. Supply HE and select a recipe. Check both the minimum plasma energy and the item requirements. Some recipes add a liquid ingredient, such as stellar flux.
3. Verify that the recipe can start with the torus at its actual output. The forge consumes part of the traversing plasma. Downstream equipment receives less. Inspect the remaining energy before stacking another forge or turbine.
4. Fit the appropriate output collection. A full output inventory can halt production even with all energy inputs present.

### Speed Boosters

The forge can use supported short-lived isotopes or fission fragments as a temporary speed boost. The bonus duration depends on the material and its form. Check the available booster ingredients in the recipe viewer and compare the active timer before leaving it to run unattended.

[HBM's Nuclear Tech Wiki — Plasma Forge](https://nucleartech.wiki/wiki/Plasma_Forge)

Wiki image credits · [Example Plasma Forge, uploaded by Halaybasi](https://nucleartech.wiki/wiki/File:Example_Plasma_Forge.jpg)
