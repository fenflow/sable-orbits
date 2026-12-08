---
navigation:
  title: "Steam Turbines"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:machine_chungus
  - hbm:machine_industrial_turbine
  - hbm:machine_large_turbine
  - hbm:machine_steam_engine
---

# Steam Turbines

**Steam turbines** are one of the primary ways to generate  [electricity](power.md) in HBM's Nuclear Tech Mod. There are multiple tiers of steam turbines for each stage of progression, all of which behave in a similar manner however vary in how much they can process or how efficient they are.

<WikiImage file="Wmlybm94X3R1cmJpbmVzLnBuZw" />

An image of a line of industrial steam turbines.

## Usage

Steam turbines function by running  [steam](../fluids/steam.md) through a  turbine, which generates electricity and outputs  [low-pressure steam](../fluids/steam.md), or a lower compression of steam. **100 mB** of steam is processed to **200 HE** of electricity at 100% efficiency, and **1 mB** of low-pressure steam which can be condensed back to water using a  [steam condenser or cooling tower](cooling-towers-and-condenser.md).

<WikiImage file="U3RlYW1fbGV2ZXIucG5n" />

The lever on the leviathan steam turbine.

Steam turbines do not have a GUI, as steam turbines use a lever which cycles between the different stages of compression.

- [Steam](../fluids/steam.md)
- [Dense Steam](../fluids/steam.md)
- [Super Dense Steam](../fluids/steam.md)
- [Ultra Dense Steam](../fluids/steam.md)

## Steam Turbine Types

### Steam Engine

<WikiImage file="TWFjaGluZV9TdGVhbV9FbmdpbmUucG5n" />

A steam engine.

The **steam engine** is an early game steam turbine with an efficiency of 85%. It cannot process any higher tier of compression than steam.

| Compression | Input (mB/t) | Output (mB/t) | Maximum Power (HE/s) |
| --- | --- | --- | --- |
| <WikiCellImage file="U2xvdF9TdGVhbS5wbmc" width="20" height="20" /> **Steam** | 2,000 mB/t | 20 mB/t | 68 kHE/s |

#### Crafting

It can be crafted in a tier 2 [anvil](anvils.md):

[Tier 2 Anvil](anvils.md)

<MachineRecipe id="hbm:anvil_construction/machine_steam_engine" />

### Industrial Steam Turbine

<WikiImage file="TWFjaGluZV9JbmR1c3RyaWFsX1N0ZWFtX1R1cmJpbmUucG5n" />

The industrial steam turbine.

The **industrial steam turbine** is a mid-game steam turbine with an efficiency of 100%, making it the most efficient steam turbine. It can handle all levels of steam compression. The output of the previous stage matches the next stage's input 1 to 1, meaning they can be chained without issues. It has a ramp up period when first starting up and a decay period when shutting down.

| Compression | Input (mB/t) | Output (mB/t) | Maximum Power (HE/s) |
| --- | --- | --- | --- |
| <WikiCellImage file="U2xvdF9TdGVhbS5wbmc" width="20" height="20" /> **Steam** | 150,000 mB/t | 1,500 mB/t | 6 MHE/s |
| <WikiCellImage file="U2xvdF9EZW5zZV9TdGVhbS5wbmc" width="20" height="20" /> **Dense Steam** | 15,000 mB/t | 150,000 mB/t | 600 kHE/s |
| <WikiCellImage file="U2xvdF9TdXBlcl9EZW5zZV9TdGVhbS5wbmc" width="20" height="20" /> **Super Dense Steam** | 1,500 mB/t | 15,000 mB/t | 540 kHE/s |
| <WikiCellImage file="U2xvdF9VbHRyYV9EZW5zZV9TdGVhbS5wbmc" width="20" height="20" /> **Ultra Dense Steam** | 150 mB/t | 1,500 mB/t | 360 kHE/s |

A full line of industrial steam turbines outputs 7.5 MHE/s, or 375 kHE/t.

#### Crafting

The industrial steam turbine can be made in an [assembly machine](assembly.md) with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/iturbine" />

### Leviathan Steam Turbine

<WikiImage file="TWFjaGluZV9MZXZpYXRoYW5fU3RlYW1fVHVyYmluZS5wbmc" />

The leviathan steam turbine.

The leviathan steam turbine is the largest and most powerful steam turbine in the game, having practically infinite throughput at 85% efficiency.

| Compression | Input (mB/t) | Output (mB/t) | Maximum Power (HE/s) |
| --- | --- | --- | --- |
| <WikiCellImage file="U2xvdF9TdGVhbS5wbmc" width="20" height="20" /> **Steam** | 109 mB/t | 107 mB/t | 34 GHE/s |
| <WikiCellImage file="U2xvdF9EZW5zZV9TdGVhbS5wbmc" width="20" height="20" /> **Dense Steam** | 109 mB/t | 1010 mB/t | 34 GHE/s |
| <WikiCellImage file="U2xvdF9TdXBlcl9EZW5zZV9TdGVhbS5wbmc" width="20" height="20" /> **Super Dense Steam** | 109 mB/t | 1010 mB/t | 306 GHE/s |
| <WikiCellImage file="U2xvdF9VbHRyYV9EZW5zZV9TdGVhbS5wbmc" width="20" height="20" /> **Ultra Dense Steam** | 109 mB/t | 1010 mB/t | 3.06 THE/s |

#### Crafting

The leviathan steam turbine can be made in an assembly machine with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/leviturbine" />

## Wiki attribution

[Steam Turbines](https://nucleartech.wiki/wiki/Steam_Turbines) · [Revision 24016](https://nucleartech.wiki/w/index.php?oldid=24016) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Steam_Turbines&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Zirnox turbines.png](https://nucleartech.wiki/wiki/File:Zirnox_turbines.png) · Purpl3xity · CC BY-SA 4.0
- [Steam lever.png](https://nucleartech.wiki/wiki/File:Steam_lever.png) · Purpl3xity · CC BY-SA 4.0
- [Machine Steam Engine.png](https://nucleartech.wiki/wiki/File:Machine_Steam_Engine.png) · Mellow · CC BY-SA 4.0
- [Slot Steam.png](https://nucleartech.wiki/wiki/File:Slot_Steam.png) · Mellow · CC BY-SA 4.0
- [Machine Industrial Steam Turbine.png](https://nucleartech.wiki/wiki/File:Machine_Industrial_Steam_Turbine.png) · Mellow · CC BY-SA 4.0
- [Slot Dense Steam.png](https://nucleartech.wiki/wiki/File:Slot_Dense_Steam.png) · Mellow · CC BY-SA 4.0
- [Slot Super Dense Steam.png](https://nucleartech.wiki/wiki/File:Slot_Super_Dense_Steam.png) · Mellow · CC BY-SA 4.0
- [Slot Ultra Dense Steam.png](https://nucleartech.wiki/wiki/File:Slot_Ultra_Dense_Steam.png) · Mellow · CC BY-SA 4.0
- [Machine Leviathan Steam Turbine.png](https://nucleartech.wiki/wiki/File:Machine_Leviathan_Steam_Turbine.png) · Mellow · CC BY-SA 4.0
