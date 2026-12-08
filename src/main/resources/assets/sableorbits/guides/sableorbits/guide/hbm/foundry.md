---
navigation:
  title: "Crucible"
  parent: sableorbits:hbm/index.md
  position: 60
item_ids:
  - hbm:crucible
  - hbm:foundry_basin
  - hbm:foundry_channel
  - hbm:foundry_mold
  - hbm:foundry_outlet
  - hbm:foundry_slagtap
  - hbm:foundry_tank
  - hbm:machine_crucible
  - hbm:mold_base
  - hbm:mold_billet
  - hbm:mold_blade
  - hbm:mold_blades
  - hbm:mold_block
  - hbm:mold_ingot
  - hbm:mold_ingots
  - hbm:mold_nugget
  - hbm:mold_pipe
  - hbm:mold_pipes
  - hbm:mold_plate
  - hbm:mold_plate_cast
  - hbm:mold_plates
  - hbm:mold_plates_cast
  - hbm:mold_stamp
  - hbm:mold_wire
  - hbm:mold_wire_dense
  - hbm:mold_wires_dense
---

# Crucible

*For the sword, see: [Crucible (Weapon)](https://nucleartech.wiki/wiki/Crucible_%28Weapon%29).*
 *For a tutorial on how to use the crucible, see: [Tutorial: Crucible Smelting](crucible-smelting-tutorial.md).*

<WikiImage file="Q3J1Y2libGVfcmVuZGVyLnBuZw" />

The crucible, red outlet visible

The **Crucible** is an [important](https://nucleartech.wiki/wiki/Category:Fundamental_machines) machine as it is the central component of metallurgy in NTM. It is used as a method of ore processing, alloying (of which some are either more efficient or specific to this machine), and metal casting. It requires an external heat source to melt the inputs into liquids and when filled, it emits a consistent amount of soot that can cause a fair amount of [pollution](pollution.md) that cannot be mitigated. Some alloys, as mentioned before, can be made alternatively using a [blast furnace](blast-furnace.md), however this is generally slower.

The machine requires heat to operate, which can be provided by placing it on top of any [heat generating machine](https://nucleartech.wiki/wiki/Category:Heat_generating_machines). It will operate as long as it has at least 50,000TU provided to it.

The crucible has two outlets, a green **recipe** side, where metals that are valid for the recipe will end up and mix, and a red **waste** side, where other metals will collect. If no recipe is set, all materials will flow into the green side.

## Metallurgy

The crucible utilizes a special molten fluid system that uses various item based units. These units are:

- **Block** - a unit equivalent to a block of metal, it can be divided into **9 ingots**
- **Ingot** - a unit equivalent to an ingot or powder, it can be divided into **9 nuggets**
- **Nugget** - a unit equivalent to a nugget or tiny pile of powder, it can be divided into **8 quanta**
- **Quantum** - the smallest unit, it cannot be further divided

This means that a single quantum of iron is equivalent to 1/72 of an iron ingot.

Foundry scraps can be retrieved from any foundry block or the crucible itself by using a shovel on them. This scrap can be used to filter foundry outlets to only allow certain materials to flow. This scrap can also be remelted in the crucible to return it to a usable state.

## Foundry Blocks

In order to cast the molten material created inside the material, various blocks are used to route the molten material into molds. The molds themselves are shaped in an anvil using the two work-piece slots available in the top of the anvil GUI. These blocks are crafted using firebricks and stone; and the molds themselves also require iron. Foundry basins that create items can be emptied using hoppers and conveyor ejectors.

<ItemImage id="hbm:foundry_channel" />

Foundry Channel

### Foundry Channel

Foundry channels are used to route molten material produced in the crucible to basins that hold molds, they are crafted in a crafting table like so:

<Recipe id="hbm:foundry_channel" />

<ItemImage id="hbm:foundry_mold" />

Shallow Foundry Basin

### Shallow Foundry Basin

Shallow foundry basins receive molten material from channels, either from above via an outlet, or directly from the sides. The foundry basin must be fitted with a mold before it can receive material. Once it has filled up with enough material to satisfy the current mold, it will begin cooling. Hoppers and conveyors can be attached to both basin types to pull the finished products from them, otherwise they must be right-clicked to extract the finished products, and won't accept any more material until they have been emptied. These basins are crafted like so:

<Recipe id="hbm:foundry_mold" />

<ItemImage id="hbm:foundry_basin" />

Foundry Basin

### Foundry Basin

Foundry basins receive molten material from channels, filling up material. Once enough material has flowed into the basin, it will begin cooling the material. Foundry basins require molds to be inserted to function, otherwise they will not receive material. Unlike the shallow foundry basins, **they will not receive material from their sides**, and must be poured into from above with an outlet. These basins are crafted like so:

<Recipe id="hbm:foundry_basin" />

<ItemImage id="hbm:foundry_outlet" />

Foundry Outlet

### Foundry Outlet

Foundry outlets are used to drop material down to lower foundry channels, into foundry basins, or into storage basins. These outlets can be disabled with a redstone signal, and by right-clicking on them that behavior can be inverted (needs redstone to be enabled). They can also be filtered to only drain certain materials by using foundry scraps of the given material, and said filter can be cleared with a [screwdriver](screwdriver.md) or turned into a blacklist with a hand drill (both actions require a sneak+right-click).

<Recipe id="hbm:foundry_outlet" />

<WikiImage file="QmxvY2tfRm91bmRyeV9TbGFnX091dGxldC5wbmc" />

Foundry Spill Outlet

### Foundry Spill Outlet

Foundry spill outlets are almost identical to foundry outlets, except that they can also be placed over empty space, allowing slag and other waste products to be spilled into the world without the need for a basin. Spilled materials are not hot and will expand if large enough, unless they are surrounded from all sides by other blocks.

 Crafting Table

## Foundry Molds

All basins require a foundry mold to be placed in them before they can receive material and create items. These molds can be removed from basins using a screwdriver. To begin, a blank mold is needed, which is crafted like so:

<Recipe id="hbm:mold_base" />

The two foundry basins accept different molds, the shallow basin can be fitted with:

Shallow Basin Molds

Mold

Recipe

Nugget

Billet

Ingot

Plate

Wires x8

Cast Plate

Dense Wire

Blade

Shredder Blades

Press Stamp

Shell

Pipe

S/L Caliber Casings

Weapon Parts

The full sized basin can be fitted with:

Regular Basin Molds

Mold

Recipe

Ingot x9

Plate x9

Dense Wire x9

Block

Steel Pipes


## Wiki attribution

[Crucible](https://nucleartech.wiki/wiki/Crucible) · [Revision 22902](https://nucleartech.wiki/w/index.php?oldid=22902) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Crucible&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Foundry Channel.png](https://nucleartech.wiki/wiki/File:Block_Foundry_Channel.png) · Mellow · CC BY-SA 4.0
- [Block Shallow Foundry Basin.png](https://nucleartech.wiki/wiki/File:Block_Shallow_Foundry_Basin.png) · Mellow · CC BY-SA 4.0
- [Block Foundry Basin.png](https://nucleartech.wiki/wiki/File:Block_Foundry_Basin.png) · Mellow · CC BY-SA 4.0
- [Block Foundry Outlet.png](https://nucleartech.wiki/wiki/File:Block_Foundry_Outlet.png) · Mellow · CC BY-SA 4.0
- [Block Foundry Slag Outlet.png](https://nucleartech.wiki/wiki/File:Block_Foundry_Slag_Outlet.png) · Mellow · CC BY-SA 4.0
- [Crucible render.png](https://nucleartech.wiki/wiki/File:Crucible_render.png) · UFFR
