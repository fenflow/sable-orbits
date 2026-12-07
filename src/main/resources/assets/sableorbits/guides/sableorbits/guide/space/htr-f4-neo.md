---
navigation:
  title: HTR-F4 NEO Station Thruster
  parent: sableorbits:space/index.md
  position: 155
item_ids:
  - ntmspace:machine_htrf4neo
---
# HTR-F4 NEO Station Thruster

Note: This item doesn't have an official wiki article. It's usage have been extrapolated from code by an AI. Information can be incorrect.

The NEO thruster takes energy from a running Fusion Reactor Torus and exchanges coolant while running. Connect the plasma delivery point and plumb the cooling circuit. A station transfer needs sufficient plasma input for the thruster's assigned work. Use the station computer's diagnostics while commissioning it.

Install it in line with the rest of your [station thrusters](station-thrusters.md). Sable Orbits evaluates their physical nozzle alignment even when they are distributed across moving plots.

## Crafting

<MachineRecipe id="ntmspace:assembly_machine/htrf4neo" />

Implementation in NTM Space 1.0.4 `TileEntityMachineHTRNeo`.
