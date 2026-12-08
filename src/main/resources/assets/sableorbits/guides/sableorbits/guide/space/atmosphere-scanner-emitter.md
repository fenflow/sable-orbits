---
navigation:
  title: "Atmosphere Scanner and Atmospheric Emitter"
  parent: sableorbits:space/index.md
  position: 100
item_ids:
  - ntmspace:atmosphere_scanner
  - ntmspace:machine_atmo_emitter
---

> Notice: This item isn't documented on wiki. It's usage have been extrapolated from code by an AI. Information can be incorrect. This entry will be rewritten by a human in the future.

# Atmosphere Scanner and Atmospheric Emitter

- **Atmosphere Scanner** reports the gases and pressures around the player while carried. Walk through a cabin or airlock with it to see where the local atmosphere changes.
- **Atmospheric Emitter** uses HE to release incoming fluid into the planetary atmosphere. Supply the intended fluid to the inlet and use the scanner to observe the surroundings. For keeping a sealed room breathable, use an [Air Vent](air-vent.md).

## Crafting

<Recipe id="ntmspace:crafting/atmosphere_scanner" fallbackText="" />

<MachineRecipe id="ntmspace:anvil_construction/machine_atmo_emitter" />

Implementation in NTM Space 1.0.4 `ItemAtmosphereScanner` and `TileEntityAtmosphericEmitter`.
