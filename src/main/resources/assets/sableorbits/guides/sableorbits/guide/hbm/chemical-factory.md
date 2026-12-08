---
navigation:
  title: "Chemical Factory"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:machine_chemical_factory
---

# Chemical Factory

| Chemical Factory |  |
| --- | --- |
| <WikiCellImage file="TWFjaGluZV9DaGVtaWNhbF9GYWN0b3J5LnBuZw" width="96" height="96" /> |  |
| Information |  |
| Category | Manufacturer |
| Dimensions | 5x5x3 |
| Consumption | Varies, 2x the usage of a standard [chemical plant](chemistry.md), with up to 4 recipes ongoing for up to 8x. |
| Progression Tier | [Nuclear age](reactors.md) |
| Relative Effort | Medium |

The **Chemical Factory** is a machine that merges 4 [chemical plants](chemistry.md) into 1, with a smaller footprint than 4 chemical plants in a similar arrangement. It requires active cooling, but it performs recipes twice as fast.

## Crafting

The chemical factory can be constructed in an [assembly machine](assembly.md) with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/chemfac" />

## Usage

The chemical factory can process 4 chemical plant recipes simultaneously, with output fluids automatically transferred to the inputs of matching recipes, to enable full crafting flow without external piping or storage. It does these recipes at twice the speed, however it consumes twice the power compared to what the recipe says.

It requires [water](../fluids/water.md) to function, which is turned into [low-pressure steam](../fluids/steam.md#low-pressure-steam) during operation. A condenser can be used to create a full coolant loop. Coolant water is added via separate ports to prevent recipes consuming it. Similarly, there are ports that are assigned to individual recipes to prevent conflicts.

Unlike a chemical plant, it has 3 [upgrade slots](upgrades.md), allowing speed, power saving and overdrive to all be used at once. The upgrades do not stack beyond a level of III despite this, so 2 speed III upgrades is equivalent to 1 speed III upgrade.

## Wiki attribution

[Chemical Factory](https://nucleartech.wiki/wiki/Chemical_Factory) · [Revision 24753](https://nucleartech.wiki/w/index.php?oldid=24753) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Chemical_Factory&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Chemical Factory.png](https://nucleartech.wiki/wiki/File:Machine_Chemical_Factory.png) · Mellow · CC BY-SA 4.0
