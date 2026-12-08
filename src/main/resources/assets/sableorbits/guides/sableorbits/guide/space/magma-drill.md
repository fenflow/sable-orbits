---
navigation:
  title: "Magma Drill (NTM: Space)"
  parent: sableorbits:space/index.md
  position: 210
item_ids:
  - ntmspace:ingot_magma
  - ntmspace:machine_magma
---

# Magma Drill (NTM: Space)

|  |  |
| --- | --- |
| <WikiCellImage item="ntmspace:crystal_cleaned" /> | **This page is about a topic/feature from the [NTM: Space](ntm-space.md) [fork](https://en.wikipedia.org/wiki/Fork_%28software_development%29) of the mod.** |

| Magma Drill |  |
| --- | --- |
| <WikiCellImage file="TWFjaGluZV9NYWdtYV9EcmlsbC5wbmc" width="96" height="96" /> |  |
| Information |  |
| Category | Mining |
| Dimensions | 7x7x8 |
| Consumption | **200.0 k[HE](../hbm/power.md)/s** (10.0 kHE/t) |
| Progression Tier | [Nuclear age](../hbm/reactors.md) |
| Relative Effort | Medium |
| Exists in Reality | Yes |

The **Magma Drill** is a machine exclusive to [NTM: Space](ntm-space.md) which produces [mineral-rich magma](https://nucleartech.wiki/w/index.php?title=Vulcanite_%28NTM:_Space%29&action=edit&redlink=1). As this name implies, it is molten and therefore must be removed with [foundry channels](../hbm/foundry.md) or other crucible equipment. It only operates on [Moho](solar-system.md#moho).

## Crafting

The magma drill can be produced with an [assembly machine](../hbm/assembly.md). In [528 mode](https://nucleartech.wiki/wiki/528_Mode), it requires a special blueprint from [annihilating](../hbm/annihilator.md) [GaAs microchips](../hbm/electronics.md#microchips).

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/magma" />

## Usage

The magma drill only functions on Moho, it shows a warning elsewhere and does nothing. It also requires [lava](https://minecraft.wiki/w/Lava) under the drill part, and it must be 4 blocks deep. Flowing lava also counts for this requirement.

When powered with the ports on the back, it will generate 1 ingot of molten [slag](https://nucleartech.wiki/wiki/Slag) and 4 quanta of mineral-rich magma every 10 ticks (and therefore, 2 ingots of slag and 1 nugget of mineral-rich magma every second). It will at most store 16 blocks of molten material in total. It will then pour molten fluid at a max rate of 1 ingot per tick, or 2 blocks and 2 ingots every second. Due to the rate at which it makes molten fluid, a [strand caster](../hbm/strand-caster.md) may be useful.

## Trivia

- A cooling requirement may be added in the future[\[1\]](magma-drill.md)

## Gallery

- A magma drill pouring molten fluid into a simple casting setup.

  A magma drill pouring molten fluid into a simple casting setup.

## References

1. [↑](magma-drill.md) [https://github.com/JameH2/Hbm-s-Nuclear-Tech-GIT/blob/8b0378001f12594ce275e2ca63b3cce0cf110dd0/src/main/java/com/hbm/tileentity/machine/TileEntityMachineMagma.java#L41](https://github.com/JameH2/Hbm-s-Nuclear-Tech-GIT/blob/8b0378001f12594ce275e2ca63b3cce0cf110dd0/src/main/java/com/hbm/tileentity/machine/TileEntityMachineMagma.java#L41)

## Wiki attribution

[Magma Drill (NTM: Space)](https://nucleartech.wiki/wiki/Magma_Drill_%28NTM:_Space%29) · [Revision 24743](https://nucleartech.wiki/w/index.php?oldid=24743) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Magma_Drill_%28NTM%3A_Space%29&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Magma Drill.png](https://nucleartech.wiki/wiki/File:Machine_Magma_Drill.png) · Mellow · CC BY-SA 4.0
- [Slot Cleaned Mineral Crystals.png](https://nucleartech.wiki/wiki/File:Slot_Cleaned_Mineral_Crystals.png)
