---
navigation:
  title: "RT Generator"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:machine_minirtg
  - hbm:machine_rtg_grey
  - hbm:pellet_rtg
  - hbm:pellet_rtg_actinium
  - hbm:pellet_rtg_americium
  - hbm:pellet_rtg_balefire
  - hbm:pellet_rtg_cobalt
  - hbm:pellet_rtg_gold
  - hbm:pellet_rtg_lead
  - hbm:pellet_rtg_polonium
  - hbm:pellet_rtg_radium
  - hbm:pellet_rtg_strontium
  - hbm:pellet_rtg_weak
  - hbm:rtg_unit
---

# RT Generator

|  |  |
| --- | --- |
| <WikiCellImage file="SW5nb3RfYWR2YW5jZWRfYWxsb3kucG5n" width="35" height="35" /> | **This page contains outdated information, specifically *outdated images*.** It should be updated and/or refactored as soon as possible; click here to do so. |

| RT Generator |  |
| --- | --- |
| <WikiCellImage item="hbm:machine_rtg_grey" /> |  |
| Information |  |
| Category | [Power generator](https://nucleartech.wiki/wiki/Category:Power_generating_machines) |
| Dimensions | 1x1x1 |
| Buffers | Energy: **100.0 kHE** |
| Progression Tier | [Pre-nuclear](pre-nuclear.md) |
| Relative Effort | Medium |

The **Radioisotope Thermoelectric (RT) Generator** is a small generator powered by RTG pellets, which can vary in [HE](power.md) outputs. It doesn't produce a lot of power, but it is consistent and safe so long as you are wearing radiation-resistant [armor](https://nucleartech.wiki/wiki/Armors) while handling the RTG pellets.

## Recipe

The RT generator can be assembled in the assembly machine with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/rtg" />

## Usage

<WikiImage file="UlRHX0hlYXRfQ2FwLnBuZw" />

Even though there are two Lead-209 RTG Pellets, the Heat Level does not exceed 600.

The heat/energy output of each pellet inserted accumulates to a maximum heat level of 600, resulting in the maximum power generation being 60 kHE/s. It has no battery slot, so it must be put adjacent to a [battery socket](batteries.md) or put directly on your power grid to be utilized.

### Available Pellets

|  |  |
| --- | --- |
| <WikiCellImage item="hbm:stone_keyhole" /> | **This section is lacking information about its topic, specifically *some lifespan and total energy values*.** It should be refactored/updated as soon as possible to include all relevant information. Click here to do so. |

| Type | Provided Heat | Decays To | Lifespan | Rads | Provided Energy | Total Energy |
| --- | --- | --- | --- | --- | --- | --- |
| <WikiCellImage item="hbm:pellet_rtg_radium" /> [Radium-226](radium-226.md) | Power Level: 3 | <WikiCellImage item="hbm:pellet_rtg_depleted_lead" /> [Lead](lead.md) |  | 11.25RAD/s | 15 HE/t 300 HE/s |  |
| <WikiCellImage item="hbm:pellet_rtg_weak" /> [Weak Uranium](uranium-238.md) | Power Level: 5 | <WikiCellImage item="hbm:pellet_rtg_depleted_lead" /> [Lead](lead.md) |  | 5.25RAD/s | 25 HE/t 500 HE/s |  |
| <WikiCellImage item="hbm:pellet_rtg" /> [Plutonium-238](plutonium-238.md) | Power Level: 10 | <WikiCellImage item="hbm:pellet_rtg_depleted_lead" /> [Lead](lead.md) | ~1.1 years | 15.0RAD/s | 25 HE/t 500 HE/s | ~6.3 GHE |
| <WikiCellImage item="hbm:pellet_rtg_strontium" /> [Strontium-90](strontium-90.md) | Power Level: 15 | <WikiCellImage item="hbm:pellet_rtg_depleted_zirconium" /> [Zirconium](zirconium.md) | ~4 months | 22.5RAD/s | 75 HE/t 1.5k HE/s | ~3.1 GHE |
| <WikiCellImage item="hbm:pellet_rtg_cobalt" /> [Cobalt-60](cobalt-60.md) | Power Level: 15 | <WikiCellImage item="hbm:pellet_rtg_depleted_nickel" /> [Nickel](../space/nickel.md) |  | 45.0RAD/s | 75 HE/t 1.5k HE/s |  |
| <WikiCellImage item="hbm:pellet_rtg_actinium" /> [Actinium-227](actinium-227.md) | Power Level: 20 | <WikiCellImage item="hbm:pellet_rtg_depleted_lead" /> [Lead](lead.md) | ~3 months | 45.0RAD/s | 100 HE/t 2.0k HE/s | ~3.1 GHE |
| <WikiCellImage item="hbm:pellet_rtg_polonium" /> [Polonium-210](polonium-210.md) | Power Level: 50 | <WikiCellImage item="hbm:pellet_rtg_depleted_lead" /> [Lead](lead.md) | ~6 days | 125.0RAD/s | 250 HE/t 5.0k HE/s | ~347.8 MHE |
| <WikiCellImage item="hbm:pellet_rtg_americium" /> [Americium-241](americium-241.md) | Power Level: 20 | <WikiCellImage item="hbm:pellet_rtg_depleted_neptunium" /> [Neptunium](neptunium-237.md) | ~5.5 years | 12.75RAD/s | 100 HE/t 2.0k HE/s | ~67.7 GHE |
| <WikiCellImage item="hbm:pellet_rtg_gold" /> [Gold-198](gold-198.md) | Power Level: 200 | <WikiCellImage item="hbm:pellet_rtg_depleted_mercury" /> [Mercury](../fluids/mercury.md) |  | 750.0RAD/s | 1.0k HE/t 20.0k HE/s |  |
| <WikiCellImage item="hbm:pellet_rtg_lead" /> [Lead-209](lead-209.md) | Power Level: 600 | <WikiCellImage item="hbm:pellet_rtg_depleted_bismuth" /> [Bismuth](bismuth.md) |  | 15000.0RAD/s | 3.0 kHE/t 60.0 kHE/s |  |

## Radioactive Decay

If enabled in the config, each of the RTG pellets decay into lighter elements after a certain amount of time. Most common ones like [plutonium-238](plutonium-238.md) or [actinium-227](actinium-227.md) have *very* long half-lives and may last virtually indefinitely, even when constantly running. More radioactive RTG pellets have shorter half-lives and thus decay faster while the even less radioactive variants decay even slower. While most of the decayed RTG pellet variants are not useful, simply decaying into [lead](lead.md), there are two exceptions: [lead-209](lead-209.md) pellets decay into [bismuth](bismuth.md), which can be recycled and turned into three bismuth billets and the less common [strontium-90](strontium-90.md) pellets decay into [zirconium](zirconium.md) pellets, which can recycled into three zirconium billets. The resulting bismuth or zirconium can be used for various items and tools.

## Other Variants (DEPRECATED)

**Notice: As of 1.0\_27\_X5685, RT generator variants can't be crafted anymore.**

There were two other versions of the RT Generator and they worked in a unique way compared to the normal version. The PT isotope cell and the radio isotope cell did not use RTG pellets to produce energy. In fact, they didn't have an UI at all. Instead, these versions used the radioactive materials used to craft them to produce energy.

### Radio Isotope Cell

The **Radio-Isotope Cell** generated a relatively small amount of energy forever. It was a weaker, but more mobile version of the RT Generator, as it did not need RTG pellets to be moved around when relocating this generator, as it had no GUI to swap out fuel. Since it had 3 Pu-238 billets, it produced the same amount of power as 1 Pu-238 RTG pellet. However, it had the advantage of not having a decay mechanic, so it never ran out of energy.

### PT Isotope Cell

The **[Polonium](polonium-210.md)-[Tennessine](tennessine.md) Isotope Cell** was similar to the radio-isotope cell in that its fuel was self-contained, haf no GUI, and never decayed despite the very low half-lives of the fuel.

It would consistently and constantly produce 2,500 HE/t. It produced substantially more power than either the main RTG, which will eventually run out of its fuel and as a fairly low heat capacity, and the radio-isotope cell, which was just a much weaker but portable version of the former.

## Wiki attribution

[RT Generator](https://nucleartech.wiki/wiki/RT_Generator) · [Revision 25064](https://nucleartech.wiki/w/index.php?oldid=25064) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=RT_Generator&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block RT Generator.png](https://nucleartech.wiki/wiki/File:Block_RT_Generator.png) · Mellow · CC BY-SA 4.0
- [RTG Heat Cap.png](https://nucleartech.wiki/wiki/File:RTG_Heat_Cap.png) · Mellow · CC BY-SA 4.0
- [Block Strange Stone.png](https://nucleartech.wiki/wiki/File:Block_Strange_Stone.png) · Mellow · CC BY-SA 4.0
- [Ingot advanced alloy.png](https://nucleartech.wiki/wiki/File:Ingot_advanced_alloy.png)
- [Slot Actinium-227 RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Actinium-227_RTG_Pellet.png)
- [Slot Americium-241 RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Americium-241_RTG_Pellet.png)
- [Slot Cobalt-60 RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Cobalt-60_RTG_Pellet.png)
- [Slot Decayed Bismuth RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Decayed_Bismuth_RTG_Pellet.png)
- [Slot Decayed Lead RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Decayed_Lead_RTG_Pellet.png)
- [Slot Decayed Mercury RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Decayed_Mercury_RTG_Pellet.png)
- [Slot Decayed Neptunium RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Decayed_Neptunium_RTG_Pellet.png)
- [Slot Decayed Nickel RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Decayed_Nickel_RTG_Pellet.png)
- [Slot Decayed Zirconium RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Decayed_Zirconium_RTG_Pellet.png)
- [Slot Gold-198 RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Gold-198_RTG_Pellet.png)
- [Slot Lead-209 RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Lead-209_RTG_Pellet.png)
- [Slot Plutonium-238 RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Plutonium-238_RTG_Pellet.png)
- [Slot Polonium-210 RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Polonium-210_RTG_Pellet.png)
- [Slot Radium-226 RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Radium-226_RTG_Pellet.png)
- [Slot Strontium-90 RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Strontium-90_RTG_Pellet.png)
- [Slot Weak Uranium RTG Pellet.png](https://nucleartech.wiki/wiki/File:Slot_Weak_Uranium_RTG_Pellet.png)
