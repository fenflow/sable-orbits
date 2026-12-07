---
navigation:
  title: Orbital Station Launching Port
  parent: sableorbits:space/index.md
  position: 250
item_ids:
  - ntmspace:orbital_station_launcher
---
# Orbital Station Launching Port

Note: This item doesn't have an official wiki article. It's usage have been extrapolated from code by an AI. Information can be incorrect.

The Orbital Station Launching Port builds and launches a native departure rocket from the station. Its controls provide a payload, stages, a flight program and fuel slots. Design the rocket for the destination, provide the programmed drive, and fill the displayed propellant tanks. The launch check validates the rocket design, destination reachability and fuel.

For a capsule arriving at a station, install a native Orbital Station Port as the [receiving berth](station-berths.md). To relocate the station itself, use its [station computer](../sable-orbits/station-computers.md) or the Sable hull’s physical propulsion.

## Crafting

<MachineRecipe id="ntmspace:assembly_machine/orbitalstationlauncher" />

Implementation in NTM Space 1.0.2 `TileEntityOrbitalStationLauncher`.
