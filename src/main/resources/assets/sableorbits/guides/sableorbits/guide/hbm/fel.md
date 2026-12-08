---
navigation:
  title: "FEL"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:laser_crystal_bale
  - hbm:laser_crystal_cmb
  - hbm:laser_crystal_co2
  - hbm:laser_crystal_digamma
  - hbm:laser_crystal_dnt
  - hbm:machine_fel
---

# FEL

<WikiImage file="RmVsX3JlbmRlci5wbmc" />

The FEL

The **Free Electron Laser** (commonly referred to as the **FEL**) is a pseudo-multiblock machine utilized with the [SILEX](laser-isotope-separation-chamber.md) to produce various laser wavelengths, needed for laser separation of isotopes within it.

Despite firing a beam of free electrons, the FEL uses a wavelength filter medium (the laser crystal) to tune the oscillation rather than utilizing typical methods, achievable through structural precision in the nanometer range, making it a solid-state laser as well.

## Crafting

The FEL can be made in an [assembly machine](assembly.md), with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fel" />

## Usage

<WikiImage file="RkVMX0dVSS5wbmc" />

The GUI of the FEL.

The FEL's GUI has 2 input slots: one for the laser crystals and one for a [battery](batteries.md). It also has a power switch.

To activate the FEL, the requirements include the laser crystal, a sufficient power supply (the FEL requires 10.0 MHE, power can be supplied either with [batteries](batteries.md) or with [red copper cables](red-copper-cable.md)), and the activation of the switch in the GUI.

The SILEX must be placed at least 2 blocks away from activated FEL, or else it will melt. One FEL can "power" five SILEX machines. To stop the laser, concrete (or any sufficiently durable material) can be used. Glass (excluding reinforced glass and quartz glass) will allow the laser to pass through, making glass effective as touch prevention to block a player accidentally obstructing the way.

## Dangers

There are apparent dangers to the operation of the FEL. One key danger is the actual laser, which can easily burn even a well-protected player. Here is a list of the effects given by different crystal mediums used:

- CO2-Desh sets entities on fire (Infrared)
- Bismuth blinds gives infinite blindess (Visible Light)
- Schrabidate-Antimatter sets entities on fire (Ultraviolet)
- Spark gives entities ~400 RAD/s (Gamma)
- Digamma gives entities ~0.2 DRX/s (Digamma)

## Laser Crystal Crafting Recipes

#### CO2-Desh

#### BiSmUTh

<Recipe id="hbm:laser_crystal_bismuth" />

#### CMB-Schrabidate Antimatter

#### Spark

<Recipe id="ntmspace:crafting/laser_crystal_dnt" />

#### Digamma

<Recipe id="hbm:laser_crystal_digamma" />

## Energy Consumption

This is a table for energy consumption. Note that processing speed gets faster the lower you go in the table.

| Crystal Type | Energy Consumption/s |
| --- | --- |
| CO2-Desh Laser Crystal | 75 KHE/s |
| Bismuth Crystal | 225 KHE/s |
| CMB-Schrabidate-Antimatter Laser Crystal | 675 KHE/s |
| Spark Laser Crystal | 2.03 MHE/s |
| Digamma Laser Crystal | 6.08 MHE/s |

## Trivia

- Bismuth makes a rainbow beam.
- Digamma laser crystal and 2 other things have a very specific number of 1916169, the reason why is unknown.

  - It has a meaning but you should not know why.
- Gamma is very rarely used.

  - Seems like Its only used in 2 recipes: [Digamma fuel](https://nucleartech.wiki/wiki/Digamma_Fuel) processing and [osmiridic solution](osmiridium.md#production) processing.
- Digamma seems to just be a direct upgrade to gamma in terms of speed.
- Ultraviolet is used for [schraranium](schraranium.md) Crystal processing.

## Wiki attribution

[FEL](https://nucleartech.wiki/wiki/FEL) · [Revision 24462](https://nucleartech.wiki/w/index.php?oldid=24462) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=FEL&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [FEL GUI.png](https://nucleartech.wiki/wiki/File:FEL_GUI.png) · Iamnotmega · CC BY-SA 4.0
- [Fel render.png](https://nucleartech.wiki/wiki/File:Fel_render.png) · UFFR
