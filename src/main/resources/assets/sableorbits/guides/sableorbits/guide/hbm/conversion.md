---
navigation:
  title: "Liquefaction and solidification"
  parent: sableorbits:hbm/index.md
  position: 240
item_ids:
  - hbm:machine_liquefactor
  - hbm:machine_solidifier
  - hbm:ingot_polymer
  - hbm:ingot_bakelite
  - hbm:ingot_rubber
  - hbm:ingot_biorubber
  - hbm:ingot_pvc
---

# Liquefaction and solidification

The Industrial Liquefaction Machine turns an item ingredient into a fluid for pipes and tanks. The Industrial Solidification Machine takes liquid inputs and makes a discrete item.

![Liquefactor render](../figures/liquefactor_render.png)

## Crafting

<MachineRecipe id="hbm:assembly_machine/liquefactor" />

<MachineRecipe id="hbm:assembly_machine/solidifier" />

## Liquefaction

Place the item in the input and connect a tank rated for the fluid in the recipe. Give the machine HE and room for the output to leave. The liquefactor supplies [reactor](reactors.md) coolants such as liquid lead, liquid sodium and MUG Root Beer. Different recipes can make lava from stone, or produce oil products such as coal oil and bitumen. The wiki also documents a lava-to-cobblestone loop using the [Chemical Plant](chemistry.md).

<MachineRecipe id="ntmspace:liquefaction/cobblestone" />

## Solidification

Connect the input fluid to a compatible port, set the relevant filter, and keep the item output available for collection. Use this machine in [petroleum processing](petroleum.md) where a recipe turns a fluid fraction into a solid product. Recipe selection determines the required fluid and quantity, so check the displayed ingredient before sharing an input line between multiple processes.

<MachineRecipe id="hbm:solidification/aromatics" />

[HBM's Nuclear Tech Wiki · Industrial Liquefaction Machine](https://nucleartech.wiki/wiki/Industrial_Liquefaction_Machine) · [Petroleum Processing](https://nucleartech.wiki/wiki/Guide%3A_Petroleum_Processing)

Wiki image credits · [Liquefactor render, uploaded by UFFR](https://nucleartech.wiki/wiki/File:Liquefactor_render.png)
