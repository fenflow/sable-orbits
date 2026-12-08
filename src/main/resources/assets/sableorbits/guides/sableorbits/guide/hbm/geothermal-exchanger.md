---
navigation:
  title: "Geothermal Heat Exchanger"
  parent: sableorbits:hbm/index.md
  position: 390
item_ids:
  - hbm:machine_hephaestus
  - hbm:ore_volcano
---

# Geothermal Heat Exchanger

<WikiImage file="TWFjaGluZV9HZW90aGVybWFsX0hlYXRfRXhjaGFuZ2VyLnBuZw" />

The geothermal heat exchanger as it appears in a world.

The **Geothermal Heat Exchanger** is a 3x12x3 pseudo-multiblock machine that uses the heat from lava, volcanic lava, or [geothermal vents](https://nucleartech.wiki/w/index.php?title=Geothermal_Vent&action=edit&redlink=1) below it to heat up anything a normal [boiler](steam.md) can, such as [water](../fluids/water.md), and [oil](../fluids/crude-oil.md). When the machine is heating or boiling a fluid, the central column's cobblestone texture will be replaced with lava, and flow upwards. The three slanted cylinders will additionally rotate, both along their axis and around the central column.

## Crafting

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/hephaestus" />

## Operation

The geothermal heat exchanger operates on a 15x15x10 box below it, centered right under the middle of the machine. Every "hot block" in its operational area contributes some heat to the exchanger, and if at least one geothermal vent is present, the total heat output is tripled. Only 3 blocks are hot enough to contribute heat to the heat exchanger:

- Lava (source or flowing blocks): 5 TU
- Volcanic lava (both standard and radioactive): 150 TU
- Geothermal vents: 300 TU (effectively always 900)

The most optimal way to run the geothermal heat exchanger is to place it at Y level 9, above a [geothermal vent](https://nucleartech.wiki/w/index.php?title=Geothermal_Vent&action=edit&redlink=1), and then filling in the rest of its operational range with lava. Given that the average [bedrock ore](bedrock-ore.md) vein contains around 5 bedrock ore blocks, the geothermal heat exchanger can theoretically generate 34,875TU, but in practice the thermal output varies because the geothermal vents can generate volcanic lava passively, which could raise or lower the total heat if the volcanic lava solidifies into basalt.

## Wiki attribution

[Geothermal Heat Exchanger](https://nucleartech.wiki/wiki/Geothermal_Heat_Exchanger) · [Revision 25446](https://nucleartech.wiki/w/index.php?oldid=25446) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Geothermal_Heat_Exchanger&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Geothermal Heat Exchanger.png](https://nucleartech.wiki/wiki/File:Machine_Geothermal_Heat_Exchanger.png) · Mellow · CC BY-SA 4.0
