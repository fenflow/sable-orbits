---
navigation:
  title: "Furnaces"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:furnace_iron
  - hbm:furnace_steel
  - hbm:machine_electric_furnace_off
  - hbm:machine_furnace_brick_off
---

# Furnaces

**Furnaces** are the most simple, yet important machines in the mod. They come in many varieties.

## Bricked Furnace

<WikiImage file="RnVybmFjZV9icmlja2VkLnBuZw" />

The bricked furnace.

<WikiImage file="QnJpY2tlZF9mdXJuYWNlX29uLnBuZw" />

On

The bricked furnace is the simplest of the 7 furnaces. It is able to smelt specific items faster.

It is made in the crafting table:

 Crafting Table

The bricked furnace is almost the same as the vanilla furnace, but it can smelt construction materials faster, such as sand and cobblestone being smelted at double the speed. Clay and fire clay can be smelted at quadruple the speed, which means that making a full brick block can be done within a vanilla furnace operation. It can also make charcoal at double the speed.

Like the [wood burner](early-generators.md), it can collect ashes from burnt fuel.

## Iron Furnace

<WikiImage file="SXJvbi1mdXJuYWNlLnBuZw" />

The iron furnace.

<WikiImage file="R3VpX2Z1cm5hY2VfaXJvbi5wbmc" />

Example GUI for the Iron furnace.

The iron furnace is one of the two pseudo-multiblock furnaces. It has the base smelting speed 20% faster than the vanilla furnace, which means it can complete an operation within 8 seconds instead of 10 seconds.

It is made in the crafting table:

<Recipe id="hbm:furnace_iron" />

Besides being able to smelt faster, the iron furnace consumes fuel only during operation, so the fuel is never wasted.

It also has burn time bonuses for various kinds of fuel, ranging from +25% for  [lignite](lignite.md) to +100% for  [solid fuel](solid-fuel.md).

The iron furnace also supports upgrades, so with a Mk.III speed upgrade it can smelt at double the speed, cutting the time to 4 seconds.

## Steel Furnace

<WikiImage file="U3RlZWwtZnVybmFjZS5wbmc" />

The steel furnace.

<WikiImage file="R3VpX2Z1cm5hY2Vfc3RlZWwucG5n" />

Example GUI for the steel furnace.

The steel furnace is the most useful out of the three furnaces, even throughout progression. Unlike the other furnaces however, it runs off of TU, like the  [boiler](steam.md). It is the other pseudo-multiblock furnace.

The steel furnace is made in the anvil:

 [Anvil](anvils.md) ([Steel](steel.md) or above)

<MachineRecipe id="hbm:anvil_construction/furnace_steel" />

The steel furnace is powered by TU, with a heat transfer rate of ΔT \* 0.05 TU/t, which means that it can increase its heat beyond the lower limit only by 5% every tick.

It can also process up to 3 items at a time, but each slot consumes more TU, which makes it slow without a strong heat source

The steel furnace also has a bonus output for ores and wood, where every smelted item gives 25% to the bonus output meter, which means every 4 items give an extra 5th item for free.

Due to it being able to smelt very fast, it can also be used later in the game, such as for automation.

## Electric Furnace

<WikiImage file="RWxlY3RyaWNfZnVybmFjZV9yZW5kZXIucG5n" />

The electric furnace

<WikiImage file="RWxlY3RyaWNfZnVybmFjZV9yZW5kZXJfb24ucG5n" />

On

The electric furnace is a furnace that is powered by electricity. it is slightly faster than the vanilla furnace without upgrades. it consumes from 1 kHE/s without upgrades up to 4 kHE/s

It is made in the crafting table:

<Recipe id="hbm:machine_electric_furnace_off" />

Due to it only being slightly faster than the vanilla furnace, it isn't used much beyond early game, but it can be used in automation, if speed isn't the main objective.

## Deprecated Furnaces

### Nuclear Furnace

<WikiImage file="QmxvY2tfTnVjbGVhcl9GdXJuYWNlLnBuZw" />

The nuclear furnace.

The nuclear furnace is similar to the vanilla furnace, but takes in nuclear fuel instead of regular solid fuel. It can accept the fuels within single, dual, or quad rods. The nuclear furnace is also much faster than the vanilla furnace. It was removed because it was simply incredibly inefficient and outdated in terms of machine function philosophy.

It was made in the crafting table:

The nuclear fuel can provide a certain number of operations. For example, a nuclear waste quad rod can provide 80 operations in the nuclear furnace.

### RTG Furnace

<WikiImage file="RnVybmFjZV9ydGcucG5n" />

The RTG furnace.

<WikiImage file="UnRnX2Z1cm5hY2Vfb24ucG5n" />

On

The RTG furnace has a similar theme to the nuclear furnace, but behaves quite differently. Instead of accepting nuclear fuel rods, it accepts RTG pellets which provide a certain heat level. It was removed because it was easy to exploit free, fast smelting with high heat RTG pellets and the decay function disabled.

It was made in the assembly machine:

The RTG furnace has three slots for RTG pellets. Any heat level works, from very slow, with the radium-226 RTG pellet, to insanely fast, with the lead-209 RTG pellet.

However, despite it being very fast with the right pellets, it is incompatible with the [conveyor inserters](automation.md), but vanilla hoppers still work with it.

### Arc Furnace

|  |  |
| --- | --- |
| <WikiCellImage file="U2NocmFiaWRpdW1fVHJhbnNtdXRhdGlvbl9EZXZpY2UucG5n" width="35" height="35" /> | **This page describes a feature that has been completely removed from the mod**. As such, it is only documented here for archival purposes. *Removed because Replaced by new feature.* |

<WikiImage file="QXJjX2Z1cm5hY2VfKG9mZl9hbmRfd2l0aF9lbGVjdHJvZGVzKS5wbmc" />

The arc furnace.

The arc furnace was an enhanced version of the electric furnace, being able to smelt fast via electrodes. It has since been **replaced** by a new version that has significantly more features and uses, see [arc furnace](arc-furnace.md) for more information.

## Wiki attribution

[Furnaces](https://nucleartech.wiki/wiki/Furnaces) · [Revision 19550](https://nucleartech.wiki/w/index.php?oldid=19550) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Furnaces&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Furnace bricked.png](https://nucleartech.wiki/wiki/File:Furnace_bricked.png) · UFFR · CC BY-SA 4.0
- [Iron-furnace.png](https://nucleartech.wiki/wiki/File:Iron-furnace.png) · Systemcombine · CC BY-SA 4.0
- [Gui furnace iron.png](https://nucleartech.wiki/wiki/File:Gui_furnace_iron.png) · Systemcombine · CC BY-SA 4.0
- [Steel-furnace.png](https://nucleartech.wiki/wiki/File:Steel-furnace.png) · Systemcombine · CC BY-SA 4.0
- [Gui furnace steel.png](https://nucleartech.wiki/wiki/File:Gui_furnace_steel.png) · Systemcombine · CC BY-SA 4.0
- [Block Nuclear Furnace.png](https://nucleartech.wiki/wiki/File:Block_Nuclear_Furnace.png) · Systemcombine · CC BY-SA 4.0
- [Furnace rtg.png](https://nucleartech.wiki/wiki/File:Furnace_rtg.png) · UFFR · CC BY-SA 4.0
- [Schrabidium Transmutation Device.png](https://nucleartech.wiki/wiki/File:Schrabidium_Transmutation_Device.png) · Mellow · CC BY-SA 4.0
- [Bricked furnace on.png](https://nucleartech.wiki/wiki/File:Bricked_furnace_on.png) · UFFR
- [Electric furnace render.png](https://nucleartech.wiki/wiki/File:Electric_furnace_render.png) · UFFR
- [Electric furnace render on.png](https://nucleartech.wiki/wiki/File:Electric_furnace_render_on.png) · UFFR
- [Rtg furnace on.png](https://nucleartech.wiki/wiki/File:Rtg_furnace_on.png) · UFFR
- [Arc furnace (off and with electrodes).png](https://nucleartech.wiki/wiki/File:Arc_furnace_%28off_and_with_electrodes%29.png) · UFFR
