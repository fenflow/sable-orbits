---
navigation:
  title: "Chicago Pile"
  parent: sableorbits:hbm/index.md
  position: 290
item_ids:
  - hbm:pile_block
  - hbm:pile_brick
  - hbm:pile_control
  - hbm:pile_loader
  - hbm:pile_rod_mk2_nu
  - hbm:pile_rod_mk2_po210be
  - hbm:pile_rod_mk2_pu239
  - hbm:pile_rod_mk2_ra226be
  - hbm:pile_rod_mk2_rgp
  - hbm:pile_rod_mk2_thorium
  - hbm:pile_rod_mk2_thorium_fuel
  - hbm:pile_rod_mk2_waste
  - hbm:pile_rod_mk2_zr
  - hbm:pile_vent
---

# Chicago Pile

|  |  |
| --- | --- |
| <WikiCellImage file="T2lsX3JlZmluZXJ5X2J1cnN0X3JlbmRlci5wbmc" width="19" height="35" /> | **This page/section is severely lacking in information as it is unfinished.** Click here to help with its completion. |

<WikiImage file="NXg1eDVfY2hpY2Fnb19waWxlLnBuZw" />

The smallest possible Chicago pile (5x5x5) with all 3 components attached to it.

The **Chicago Pile** is an early-game modular breeding reactor used to transmute [uranium](uranium.md) into [plutonium](plutonium.md) isotopes. It has no GUI and must therefore be operated manually or via [redstone-over-radio](radio-controls.md).

## Construction

A 'pile' consists of various  Chicago pile graphite bricks arranged in a rectangular prism with minimum side lengths of 5 blocks and maximum side lengths of 15 blocks, meaning that the smallest possible pile is a 5x5x5 cube. The pile itself is formed when a block in a lateral face which isn't in the edges is drilled with a hand drill, at which point the drilled block will become the core.

Drilling the sides will result in different channels appearing, those being straight lines which span across the entire pile:

1. Drilling on faces that follow the core's orientation will result in **fuel channels**, where Chicago pile rods can be inserted; furthermore, a channel can hold as many rods as its total length, meaning that 1 block of length equals 1 rod. Fuel channels consist of an input **fuel loading port** and an output **fuel ejection port**: fuel loading ports use fuel loaders to insert rods into the reactor, while fuel ejection ports eject the last rod if another one is inserted while the channel is full.
2. Drilling on faces perpendicular to the core's orientation will result in **ventilation channels**, which are practically mandatory in order to cool the pile and prevent it from reaching the 800 °C required for it to explode. Ventilation channels consist of an **air inlet**, which accepts [compressed air](../fluids/compressed-air.md) pressurized at 1 PU via a vent; and an **air outlet**, which requires no attachments and just emits air particles to indicate that it it working, it can also be covered with blocks without affecting performance.
3. Drilling on the top or bottom faces will result in **control rod channels**, where control rods can be attached to. Control rods are used to reduce the interaction between channels, which is useful to shutdown and startup piles whenever needed.

Channels may not intersect each other.

### Components

The Chicago pile has 3 different components:

- The  **Chicago pile fuel loader** is a mandatory component that is used to insert rods into fuel channels. It can be right clicked to insert a fuel rod into the loader, and then right clicked again to load that rod into the pile; this can also be done using a redstone signal. Hovering over it yields information on the temperature of the channel, the fuel rod on the last block of the channel, and the depletion of that rod in percentage.
- The  **Chicago pile vent** is a semi-mandatory component which inserts compressed air at 1 PU in the pile's ventilation channels at a minimum rate of 1 mB/t; this air attempts to cool fuel channels down to 20 °C. When operational, its fan will start spinning and begin to emit air particles. The vent is semi-mandatory because the Chicago pile can passively cool, however it is slow and impossible to use with multiple fuel rods. Vents only affect fuel channels which are 1 block above or below it.
- The  **Chicago pile control rod** is an optional component which is used to reduce reactivity between fuel rods. The amount of reactivity is determined by the extraction level: 0% is fully inserted, and 100% is fully withdrawn; these 2 can be toggled with a redstone signal, or a precise value can be set using [redstone-over-radio controllers](radio-controls.md#controller). A full withdrawl takes 3 seconds.

### Recipes

Chicago Pile Recipes

Item

Recipe

Chicago Pile Graphite Bricks

<MachineRecipe id="hbm:assembly_machine/pileblock" />

Chicago Pile Fuel Loader

Chicago Pile Vent

Chicago Pile Control Rod

## Fuel

The Chicago pile has a total of 7 fuel rods, 2 of which being neutron sources:

Chicago Pile Fuel Rods

| Rod | Lifetime | Heat Multiplier | Turns into | Meta | Tooltip |
| --- | --- | --- | --- | --- | --- |
| <WikiCellImage item="hbm:pile_rod_mk2_ra226be" /> Chicago Pile Ra226Be Neutron source | Infinite | 0 | N/A | 0 | Basic radium-beryllium neutron source for starting the Chicago Pile's reaction. |
| <WikiCellImage item="hbm:pile_rod_mk2_po210be" /> Chicago Pile Po210Be Neutron source | Infinite | 0 | N/A | 1 | Advanced polonium-beryllium neutron source for starting the Chicago Pile's reaction. |
| <WikiCellImage item="hbm:pile_rod_mk2_zr" /> Chicago Pile Zirconium Rod | Infinite | 0 | N/A | 2 | Inert zirconium rod which is transparent to neutrons. Ideal for pushing other rods safely out of the reactor. |
| <WikiCellImage item="hbm:pile_rod_mk2_nu" /> Chicago Pile Natural Uranium Rod | 25000 | 0.25 | <WikiCellImage item="hbm:pile_rod_mk2_pu239" /> Chicago Pile Plutonium-239 Rod | 3 | Basic breeding target for making plutonium-239. |
| <WikiCellImage item="hbm:pile_rod_mk2_pu239" /> Chicago Pile Plutonium-239 Rod | 500 | 0.5 | <WikiCellImage item="hbm:pile_rod_mk2_rgp" /> Chicago Pile RGP Rod | 4 | Plutonium bred from natural uranium, can be bred further into RGP. |
| <WikiCellImage item="hbm:pile_rod_mk2_rgp" /> Chicago Pile RGP Rod | 1000 | 0.5 | <WikiCellImage item="hbm:pile_rod_mk2_waste" /> Chicago Pile Nuclear Waste Rod | 5 | Reactor-grade plutonium rod, mainly plutonium-239 with plutonium-240 impurities. |
| <WikiCellImage item="hbm:pile_rod_mk2_waste" /> Chicago Pile Nuclear Waste Rod | Infinite | 1.5 | N/A | 6 | Highly reactive end product from leaving a Chicago Pile fuel rod in the reactor for too long. |

### Recipes

Four rods are craftable from regularly available materials in order to begin breeding new isotopes.

Chicago Pile Craftable rods

Rod

Production

 Chicago Pile Ra226Be Neutron source

<MachineRecipe id="hbm:assembly_machine/pilepabe" />

 Chicago Pile Po210Be Neutron source

<MachineRecipe id="hbm:assembly_machine/pilepobe" />

 Chicago Pile Zirconium Rod

<MachineRecipe id="hbm:assembly_machine/pilezr" />

 Chicago Pile Natural Uranium Rod

<MachineRecipe id="hbm:assembly_machine/pilenu" />

Natural uranium rods will breed into the other rod types in series, each stage can be recycled in a  [PUREX](purex.md) to get new isotopes.

Chicago Pile PUREX Processing

Rod

Processing

 Chicago Pile Plutonium-239 Rod

 Chicago Pile RGP Rod

<MachineRecipe id="hbm:purex/pilergp" />

 Chicago Pile Nuclear Waste Rod

<MachineRecipe id="hbm:purex/pilewaste" />

## Trivia

- The Chicago Pile is based off of the real [Chicago Pile 1](https://en.wikipedia.org/wiki/Chicago_Pile-1), the world's first artificial nuclear reactor built as part of the [Manhattan Project](https://en.wikipedia.org/wiki/Manhattan_Project).

## Wiki attribution

[Chicago Pile](https://nucleartech.wiki/wiki/Chicago_Pile) · [Revision 23720](https://nucleartech.wiki/w/index.php?oldid=23720) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Chicago_Pile&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [5x5x5 chicago pile.png](https://nucleartech.wiki/wiki/File:5x5x5_chicago_pile.png) · IdkAName · CC BY-SA 4.0
- [Oil refinery burst render.png](https://nucleartech.wiki/wiki/File:Oil_refinery_burst_render.png) · UFFR
- [Slot Chicago Pile Natural Uranium Rod.png](https://nucleartech.wiki/wiki/File:Slot_Chicago_Pile_Natural_Uranium_Rod.png)
- [Slot Chicago Pile Nuclear Waste Rod.png](https://nucleartech.wiki/wiki/File:Slot_Chicago_Pile_Nuclear_Waste_Rod.png)
- [Slot Chicago Pile Plutonium-239 Rod.png](https://nucleartech.wiki/wiki/File:Slot_Chicago_Pile_Plutonium-239_Rod.png)
- [Slot Chicago Pile Po210Be Neutron source.png](https://nucleartech.wiki/wiki/File:Slot_Chicago_Pile_Po210Be_Neutron_source.png)
- [Slot Chicago Pile RGP Rod.png](https://nucleartech.wiki/wiki/File:Slot_Chicago_Pile_RGP_Rod.png)
- [Slot Chicago Pile Ra226Be Neutron source.png](https://nucleartech.wiki/wiki/File:Slot_Chicago_Pile_Ra226Be_Neutron_source.png)
- [Slot Chicago Pile Zirconium Rod.png](https://nucleartech.wiki/wiki/File:Slot_Chicago_Pile_Zirconium_Rod.png)
