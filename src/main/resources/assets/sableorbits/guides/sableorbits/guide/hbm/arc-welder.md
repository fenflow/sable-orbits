---
navigation:
  title: "Arc Welder and stronger metals"
  parent: sableorbits:hbm/index.md
  position: 370
item_ids:
  - hbm:machine_arc_welder
  - hbm:furnace_steel
  - hbm:ingot_tungsten
  - hbm:ingot_titanium
  - hbm:ingot_lead
  - hbm:ingot_graphite
  - hbm:ingot_desh
  - hbm:powder_desh_mix
  - hbm:ingot_tantalium
  - hbm:ingot_osmiridium
  - hbm:ingot_schrabidium
  - hbm:ingot_dura_steel
---

# Arc Welder and stronger metals

The Arc Welder joins cast metal parts into components that advanced machines require. Unlike a heat furnace, it runs on HE and its demand varies substantially with the job.

![Arc Welder GUI](../figures/arc_welder_gui.png)

## Crafting

Build the welder at a tier-2 [anvil](anvils.md).

<MachineRecipe id="hbm:anvil_construction/machine_arc_welder" />

## Usage and I/O

The interface has three item positions and a fluid input. Follow the selected recipe's layout. The item positions are red, yellow and green, matching four red ports, two yellow ports, and four green ports on the machine. Supply a required fluid through any port.

The recipe shows HE per tick and how long the operation takes. Size the [electricity supply](power.md) for the rate while the welder is active. A [capacitor bank](batteries.md) can handle a higher draw for a short operation and recover its charge afterward.

## Uses

A welded plate combines a pair of cast plates. Each cast plate accounts for three ingots of the metal, so a welded plate takes six ingots' worth of cast stock. Oil refining and later reactor machinery use these parts. The welder also offers some recipes for commonly made circuits and motors. If an operation needs an advanced metal, use the listed material and form instead of feeding a pressed plate where it calls for a casting.

<MachineRecipe id="hbm:arc_welder/plate_welded_steel" />

## Related metal progression

The Steel Furnace runs on external heat and can improve yields on supported ores. To make Desh, prepare the blend from rare-earth products and feed it through the [Ore Acidizer](ore-processing.md). Check the manufacturing step that will consume a metal before choosing whether to press, cast, or weld it. The upstream history lists Overdrive support as a later addition to the welder.

[HBM's Nuclear Tech Wiki · Arc Welder](https://nucleartech.wiki/wiki/Arc_Welder) · [Furnaces](https://nucleartech.wiki/wiki/Furnaces) · [Desh](https://nucleartech.wiki/wiki/Desh)

Wiki image credits · [Arc Welder GUI, uploaded by Systemcombine](https://nucleartech.wiki/wiki/File:Arc_Welder_GUI.png)
