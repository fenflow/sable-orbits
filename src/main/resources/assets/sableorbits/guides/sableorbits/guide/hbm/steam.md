---
navigation:
  title: "Boiler"
  parent: sableorbits:hbm/index.md
  position: 170
item_ids:
  - hbm:heat_boiler
  - hbm:machine_industrial_boiler
---

# Boiler

| Boiler |  |
| --- | --- |
| <WikiCellImage file="TWFjaGluZV9Cb2lsZXIucG5n" width="96" height="96" /> |  |
| Information |  |
| Category | [Fundamental](https://nucleartech.wiki/wiki/Category:Fundamental_machines) |
| Dimensions | TBA |
| Progression Tier | [Earlygame](https://nucleartech.wiki/wiki/Earlygame) |
| Relative Effort | Low |

The **Boiler** is an [essential](https://nucleartech.wiki/wiki/Category:Fundamental_machines) machine, required for oil refining. It requires an external heat source like the [firebox](firebox-heating-oven.md). It has a 16,000 mB input tank, and an output tank of corresponding size, depending on how much the fluid expands when heated. It's heat transfer rate is ΔT⋅0.01TU/t.

## Industrial Boiler

| Industrial Boiler |  |
| --- | --- |
| <WikiCellImage file="TWFjaGluZV9JbmR1c3RyaWFsX0JvaWxlci5wbmc" width="96" height="96" /> |  |
| Information |  |
| Category | [Fundamental](https://nucleartech.wiki/wiki/Category:Fundamental_machines) |
| Dimensions | TBA |
| Progression Tier | [Earlygame](https://nucleartech.wiki/wiki/Earlygame#Oil_Processing) |
| Relative Effort | High |

The **Industrial Boiler** is a more durable version of the boiler that has a 64,000 mB input tank and an output tank of the corresponding size, depending on how much the fluid expands when heated (usually 1:1, except for steam which is 1:10).

It does not explode when the output is full, and its heat transfer rate is ΔT⋅0.01TU/t. Otherwise, it functions identically to the copper boiler.

## Crafting

 [Anvil](anvils.md) ([Steel](steel.md) or above)

 [Anvil](anvils.md) ([Desh](desh.md) or above)

<MachineRecipe id="hbm:anvil_construction/machine_industrial_boiler" />

## Operation

<WikiImage file="Qm9pbGVyX2J1cnN0LnBuZw" />

Exploded boiler

Place a [firebox](firebox-heating-oven.md) or a similar heat source and position the boiler on top. To change between fluids, use fluid IDs (for example, the [crude oil](../fluids/crude-oil.md) identifier) by right-clicking the boiler with a fluid ID.

The boiler has three ports for universal fluid ducts: one on top, two on either side.

Improper operation can result in an explosion (the boiler will explode if the output tank overflows). The exploded boiler cannot be repaired with materials (unlike the [tank](fluids.md#standard-tank)), but can be mined for 8 [copper](copper.md) plates. The [industrial boiler](steam.md) does not explode.

## Uses

The boiler can be used for several applications:

- Heating [crude oil](../fluids/crude-oil.md), [cracked oil](../fluids/cracked-oil.md) or [desulfurized oil](../fluids/desulfurized-oil.md) for use in an [oil refinery](oil-refinery.md).

- Boiling [water](../fluids/water.md) to produce [steam](../fluids/steam.md).

  - Converting [steam](../fluids/steam.md) into [dense steam](../fluids/steam.md) and other forms of steam, if applicable.

## Trivia

- Copper boilers begin wobbling when operating near their output tank's limit.
- Boilers have a copper heat plate beneath them, which must align with the heat plate on the heat source.

## Wiki attribution

[Boiler](https://nucleartech.wiki/wiki/Boiler) · [Revision 23902](https://nucleartech.wiki/w/index.php?oldid=23902) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Boiler&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Boiler.png](https://nucleartech.wiki/wiki/File:Machine_Boiler.png) · Mellow · CC BY-SA 4.0
- [Machine Industrial Boiler.png](https://nucleartech.wiki/wiki/File:Machine_Industrial_Boiler.png) · Mellow · CC BY-SA 4.0
- [Boiler burst.png](https://nucleartech.wiki/wiki/File:Boiler_burst.png) · UFFR
