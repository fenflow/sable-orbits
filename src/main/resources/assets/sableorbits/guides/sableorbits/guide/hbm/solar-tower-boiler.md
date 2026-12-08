---
navigation:
  title: "Solar Tower Boiler"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:machine_solar_boiler
  - hbm:solar_mirror
---

# Solar Tower Boiler

<WikiImage file="U29sYXJfQm9pbGVyLnBuZw" />

A solar boiler.

The **Solar Tower Boiler** is an early-game machine that can use sunlight from heliostat mirrors to boil water.

## Crafting

<Recipe id="hbm:machine_solar_boiler" />

<Recipe id="hbm:solar_mirror" />

<Recipe id="hbm:mirror_tool" />

## Usage

The solar tower boiler gets heat from heliostat mirrors pointed at it. Aiming a mirror at the boiler can be done using the mirror adjustment tool, right-click on the boiler will save its position to the tool, and subsequently clicking on mirrors will aim them at the linked boiler.

The maximum range for mirrors is 100 blocks, mirror efficiency does not degrade with range. Mirrors cannot be rotated more than 45°, meaning the solar boiler can have more linked mirrors the higher up it is. A boiler consumes 1 mB of water for every 12.5 mirrors each tick at full sunlight level, and 100 mB of [steam](../fluids/steam.md) per mB of water consumed. However, the water consumption rate is rounded down to the millibucket. Thus it takes 13 mirrors to produce 100mB/t of steam, 12 mirrors for the next hundred, then 13, 14, and so on. The theoretical maximum rate at which steam can be generated is 10000 mB/t, however in practice this may be limited by the amount of water and steam in the buffers. The exact functions are shown in detail [by this calculator](https://www.desmos.com/calculator/axadkuz0tv).

As the heat provided by each mirror is based on sunlight, mirrors with solid blocks above them will not work, and the amount of heat diminishes with the amount of light in the evening until it produces no heat at night. The resulting steam can be used in a [steam engine](steam-turbines.md) or [turbine](https://nucleartech.wiki/wiki/Steam_Turbine), which produce [low-pressure steam](../fluids/steam.md) that either has to be [condensed](cooling-towers-and-condenser.md) to recycle the [water](../fluids/water.md), or vented.

The solar tower boiler can only produce regular steam, and thus the liquid type cannot be changed using fluid identifiers.

## Wiki attribution

[Solar Tower Boiler](https://nucleartech.wiki/wiki/Solar_Tower_Boiler) · [Revision 18351](https://nucleartech.wiki/w/index.php?oldid=18351) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Solar_Tower_Boiler&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Solar Boiler.png](https://nucleartech.wiki/wiki/File:Solar_Boiler.png) · HbMinecraft · CC BY-SA 4.0
