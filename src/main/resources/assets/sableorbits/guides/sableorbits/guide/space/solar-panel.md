---
navigation:
  title: Solar Panel
  parent: sableorbits:space/index.md
  position: 170
item_ids:
  - ntmspace:machine_solar
---

> Notice: This item isn't documented on wiki. It's usage have been extrapolated from code by an AI. Information can be incorrect. This entry will be rewritten by a human in the future.

# Solar Panel

The panel generates HE from available sunlight. Install it with open sky above the collector and connect a power load or storage to its power connections. Battery storage can keep equipment running when generation falls.

On a Sable station, available sunlight comes from the current orbit. Generation drops during an eclipse, and the panel still needs a clear column above it in the hull’s own blocks. Mount it where another room or deck will not shade it.

## Crafting

<MachineRecipe id="ntmspace:assembly_machine/solarpanel" />

Implementation in NTM Space 1.0.4 `TileEntityMachineSolarPanel` and Sable Orbits `OrbitSunlight`.
