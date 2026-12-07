---
navigation:
  title: NTM station thrusters
  parent: sableorbits:space/index.md
  position: 150
item_ids:
  - hbm:machine_lpw2
  - ntmspace:machine_xenon_thruster
  - ntmspace:machine_htr3
---
# NTM station thrusters

Native NTM station thrusters provide propulsion for [station computer](../sable-orbits/station-computers.md) transfers. Mount the installed engines so their nozzles point in the same physical direction. If thrusters disagree, Sable Orbits uses the largest aligned group. Take care when mounting them on separately rotated sections of the hull.

![Xenon Station Thruster](../figures/slot_xenon_station_thruster.png)

![LPW-2 Station Thruster](../figures/slot_lpw-2_station_thruster.png)

## Xenon Station Thruster

Xenon propulsion exchanges thrust for propellant economy. Supply xenon and HE. Several aligned thrusters may be needed for a heavy station. Sable Orbits lets a landed xenon unit accept its native HE and gas feeds.

<MachineRecipe id="ntmspace:arc_welder/machine_xenon_thruster" />

## LPW-2 Station Thruster

The LPW-2 provides high thrust at comparatively high propellant cost. Feed jet fuel and liquid oxygen.

<MachineRecipe id="ntmspace:assembly_machine/lpw2" />

## LPW-3N Station Thruster

The LPW-3N needs superheated hydrogen. Feed liquid hydrogen to a compatible pressurized-water reactor cooling loop, then pipe the hot output to the engine.

<MachineRecipe id="ntmspace:assembly_machine/htr3" />

## HTR-F4 NEO Station Thruster

The [HTR-F4 NEO](htr-f4-neo.md) uses fusion plasma, coolant and HE. NTM Space 1.0.4 removes the older HTR-F4, including ones placed in existing worlds.

## Prepare a station transfer

Put a processed planetary drive into the computer’s Flight tab to check the route’s fuel quote. Verify the fuel split and any missing supplies before committing the transfer.

[Orbital Station thrusters on HBM’s Nuclear Tech Wiki](https://nucleartech.wiki/wiki/Orbital_Station_%28NTM%3A_Space%29#Transporting).

Wiki image credits · [Xenon Station Thruster, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Slot_Xenon_Station_Thruster.png) · [LPW-2 Station Thruster, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Slot_LPW-2_Station_Thruster.png)
