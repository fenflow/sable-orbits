---
navigation:
  title: Drive Processor and programmed drives
  parent: sableorbits:space/index.md
  position: 40
item_ids:
  - ntmspace:machine_drive_processor
  - ntmspace:hard_drive_full_orbit
  - ntmspace:hard_drive_full_kerbin
  - ntmspace:hard_drive_full_mun
  - ntmspace:hard_drive_full_minmus
  - ntmspace:hard_drive_full_duna
  - ntmspace:hard_drive_full_moho
  - ntmspace:hard_drive_full_dres
  - ntmspace:hard_drive_full_eve
  - ntmspace:hard_drive_full_ike
  - ntmspace:hard_drive_full_laythe
  - ntmspace:hard_drive_full_tekto
---
# Drive Processor and programmed drives

The powered Drive Processor prepares [StarDar](stardar.md) drives for flight and makes copies of existing drives. A programmed drive stores a target. Processing prepares that information for the flight computer.

![Drive processor render](../figures/drive_processor_render.png)

## Crafting

<MachineRecipe id="ntmspace:assembly_machine/driveprocessor" />

## Usage

The screen has a battery slot, a processor chip slot, two drive slots and an operation display. Supply HE and fit an upgraded chip for destinations that require one. Starter routes in the Kerbin system use the basic processor. The [Vacuum Solderer](vacuum-solderer.md) makes higher tiers.

- **STR** processes a drive in either drive slot. Wait for the progress display and transfer the prepared drive to the launch pad, rocket or station computer.
- **CLN** copies an existing drive. Place the source in the upper slot and an Empty Hard Drive in the lower one. Before launching a station payload, keep a duplicate of its drive for the crewed arrival.

Planetary drives identify a body and a programmed destination. Station drives identify a station address. With Sable Orbits, this address follows the station if its hull moves or its owner renames it. A station drive can target a working [orbital berth](station-berths.md), and an orbital computer can use a matching planetary drive to begin the station’s return to the surface.

[Drive Processor on HBM’s Nuclear Tech Wiki](https://nucleartech.wiki/wiki/Drive_Processor_%28NTM%3A_Space%29).

Wiki image credits · [Drive processor render, uploaded by Iamnotmega](https://nucleartech.wiki/wiki/File:Drive_processor_render.png)
