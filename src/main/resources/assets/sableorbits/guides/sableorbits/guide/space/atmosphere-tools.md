---
navigation:
  title: Atmosphere Scanner, Compressor and Emitter
  parent: sableorbits:space/index.md
  position: 230
item_ids:
  - ntmspace:atmosphere_scanner
  - ntmspace:machine_atmo_vent
  - ntmspace:machine_atmo_emitter
---
# Atmosphere Scanner, Compressor and Emitter

Note: This item doesn't have an official wiki article. It's usage have been extrapolated from code by an AI. Information can be incorrect.

- **Atmosphere Scanner** reports the gases and pressures around the player while carried. Walk through a cabin or airlock with it to see where the local atmosphere changes.
- **Atmospheric Compressor** captures a selected component of the planet’s atmosphere and sends it out as a fluid. Supply HE, choose a gas the atmosphere actually contains, and connect an output tank. The [Liquefaction Tower](atmospheric-processing.md) is the option for collecting a mixed atmosphere for distillation.
- **Atmospheric Emitter** uses HE to release incoming fluid into the planetary atmosphere. Supply the intended fluid to the inlet and use the scanner to observe the surroundings. For keeping a sealed room breathable, use an [Air Vent](air-vent.md).

## Crafting

<Recipe id="ntmspace:crafting/atmosphere_scanner" fallbackText="" />

<MachineRecipe id="ntmspace:anvil_construction/machine_atmo_vent" />

<MachineRecipe id="ntmspace:anvil_construction/machine_atmo_emitter" />

Implementation in NTM Space 1.0.2 `ItemAtmosphereScanner`, `TileEntityAtmosphericCompressor` and `TileEntityAtmosphericEmitter`.
