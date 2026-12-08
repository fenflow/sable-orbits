---
navigation:
  title: "Orbital Station (NTM: Space)"
  parent: sableorbits:space/index.md
  position: 100
item_ids:
  - hbm:machine_lpw2
  - ntmspace:machine_htr3
  - ntmspace:machine_htrf4neo
  - ntmspace:machine_xenon_thruster
  - ntmspace:orbital_station
  - ntmspace:orbital_station_launcher
  - ntmspace:orbital_station_port
  - ntmspace:rp_c_20
  - ntmspace:rp_pod_20
  - ntmspace:rp_sc_20
---

# Orbital Station (NTM: Space)

> Notice: Sable Orbits adds its own way of launching and using orbital stations, see [Physical Launch](../sable-orbits/orbital-stations.md). While the information on this guide is correct and you can launch a station this way, you can also do it via Sable Contraptions earlier in the game.

|  |  |
| --- | --- |
| <WikiCellImage file="QnJva2VuX2xpbmsucG5n" width="35" height="35" /> | This page has links to one or more pages that either don't exist yet, or are improperly linked on this page. Click on red links to create a new page (if no page exists yet), or click here to fix the link(s) if the page(s) exist. |

|  |  |
| --- | --- |
| <WikiCellImage item="ntmspace:crystal_cleaned" /> | **This page is about a topic/feature from the [NTM: Space](ntm-space.md) [fork](https://en.wikipedia.org/wiki/Fork_%28software_development%29) of the mod.** |

<WikiImage file="T3JiaXRhbF9TdGF0aW9uLnBuZw" />

An orbital station designed by Bombadil

**Orbital stations** in [NTM: Space](ntm-space.md) are an incredibly valuable mode of fast and cheap transport which provide a large blank space in orbit where factories, workshops and bases can be built.

Orbital stations can also be used to launch [satellites](satellites.md) into orbit. Satellites can be launched from a station by right-clicking into empty space while on the station. This will launch the satellite into orbit around the currently orbited body, saving on the cost of a full launch vehicle. Only satellites that are 16 000 kg and lighter can be hand-launched.

## Launching

To use an orbital station, a station root port must first be launched. In order to do so, a port must be crafted and loaded into a fairing, and then a sufficiently strong rocket must lift it into orbit from a [rocket launch pad](https://nucleartech.wiki/w/index.php?title=Rocket_Launch_Pad_%28NTM:_Space%29&action=edit&redlink=1). Station ports can also be added onto the station after it is launched. Station ports are crafted in an [assembly machine](../hbm/assembly.md) like so:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/orbitalstationport" />

Loading the station port into a launch ready fairing is also done in an assembly machine:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/rpstationcore20" />

To launch the orbital station, a rocket constructed in a [vehicle assembly base](rockets.md) will be required. It has a mass of 64 000kg, which is heavier than the majority of satellites. Therefore, in order to get this into orbit, either a powerful rocket or a rocket launched from a low-gravity body will be required.

In order to facilitate the launch of the station, and to determine whether or not the rocket can reach orbit, an orbital station drive is needed. This can be made with the [StarDar](stardar.md) by loading an empty drive and clicking ORB (for ORBital station). Make sure to clone the station drive in a [drive processor](drive-processor.md) before launching the rocket, or the station will be unreachable!

## Visiting

To visit a station, a standard landing capsule using the orbital station drive can be used. The capsule will be transported to the station, which will at the start will just be a core station port in orbit around the planet the station was launched from. Blocks and machines can be placed on this port to build out the station. The capsule can be used to return to the orbited planet with no fuel cost, but this can only be done once, requiring another rocket to be built.

In order to save on fuel and make transporting to and from an orbital station a breeze, a reusable **drop pod** is available. It must be fueled with [Hydrazine](../fluids/hydrazine.md) while docked at a station port in order to operate, but will be able to return to the station at will. To insert the drop pod into a station port, simply right-click it in. If there is already a landing capsule in the port, it can be removed by shift-clicking. This drop pod is built in an assembly machine with the following recipe:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/rppod20" />

Please note that: as the station is in the vacuum of space, players must be equipped with a [PLSS](life-support.md) in order to survive, or an [oxygen ventilation system](life-support.md#air-vent) must be installed into fully sealed rooms.

## Transporting

Orbital stations can be more than just stationary, they can be used as a primary mode of transportation around the solar system. To this end, a **station computer** can be constructed, which can receive programmed planet/moon drives to begin a journey, or even toggle gravity in pressurized rooms on the station. A station computer is constructed in an assembly machine with the following recipe:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/orbitalstationcomputer" />

There are thrusters available that work in tandem with the station computer to provide the required thrust to move the station from its orbit in order to perform a given journey.

### Xenon Station Thruster

This station thruster runs on quite cheap fuel, requiring only [xenon gas](../fluids/xenon-gas.md) and a large amount of power to run. In most cases, more than one will need to be installed in order to travel without limitation. It is crafted in an [arc welder](../hbm/arc-welder.md) like so:

[Arc Welder](../hbm/arc-welder.md)

Xenon Station Thruster

Duration: 10.0s
 Consumption: 1.0 MHE/s
 **Total:** 10.0MHE

<MachineRecipe id="ntmspace:arc_welder/machine_xenon_thruster" />

Argon gas can be found in the atmosphere of [Duna](solar-system.md#duna).

### LPW-2 Station Thruster

The LPW-2 thruster runs on [jet fuel](../fluids/jet-fuel.md) and [oxygen](../fluids/liquid-oxygen.md), it has high thrust, but poor ISP, requiring large amounts of fuel to operate. It is crafted in an assembly machine like so:

[Assembly Machine](../hbm/assembly.md)

### LPW-3N Station Thruster

The LPW-3N thruster is designed to be connected directly to an access port on a [PWR](../hbm/pwr.md). By default it runs on superheated hydrogen produced from running liquid hydrogen through aforementioned PWR, but it can also be run on:

- Uranium Bromide
- Plutonium Bromide
- Thorium Bromide
- [Poisonous Mud](../fluids/poisonous-mud.md)
- [Liquid Nuclear Waste](../fluids/liquid-nuclear-waste.md)

This thruster is crafted in an assembly machine like so:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/htr3" />

### HTR-F4 Station Thruster

|  |  |
| --- | --- |
| <WikiCellImage file="U2NocmFiaWRpdW1fVHJhbnNtdXRhdGlvbl9EZXZpY2UucG5n" width="35" height="35" /> | **This section describes a feature that has been completely removed from the mod**. As such, it is only documented here for archival purposes. *Removed since 1.0.27\_X5852\_H261, because the new fusion reactor was added.* |

The HTR-F4 thruster was designed to be attached directly to a [plasma heater](https://nucleartech.wiki/wiki/Plasma_Heater_%28LEGACY%29) in the place of a [fusion reactor](https://nucleartech.wiki/wiki/Fusion_Reactor_%28LEGACY%29), consuming the searing hot plasma and turning it into insane amounts of thrust with blisteringly high ISP. This thruster was produced in an assembly machine with the following recipe:

[Assembly Machine](../hbm/assembly.md)

### HTR-F4 NEO Station Thruster

The HTR-F4 NEO is designed to be attached directly to a [fusion reactor](../hbm/fusion.md) without using a coupler, turning KyU into TU by itself. It also uses [perfluoromethyl](../fluids/perfluoromethyl.md) cooling and power. It can be made in an assembly machine with the following recipe:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/htrf4neo" />

### Orbital Station Launching Port

The orbital station launching port is a replacement for the VAB and rocket launch pad while in orbit. It is useful for launching heavy satellites or getting cheaper transportation before PVC is available. Its interface is similar to that of the VAB, however it also contains 3 extra slots for the destination hard drive, and manual fueling. It can be made in an assembly machine like so:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/orbitalstationlauncher" />

## Trivia

- It is possible, if cheats are enabled, to warp directly to a station by holding a programmed station drive and using the `/ntmstations tp` command.
- If a player travels too far away from a station, they'll eventually fall from orbit back to the surface of the nearest planet at a random location.

## Wiki attribution

[Orbital Station (NTM: Space)](https://nucleartech.wiki/wiki/Orbital_Station_%28NTM:_Space%29) · [Revision 24259](https://nucleartech.wiki/w/index.php?oldid=24259) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Orbital_Station_%28NTM%3A_Space%29&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Orbital Station.png](https://nucleartech.wiki/wiki/File:Orbital_Station.png) · Mellow · CC BY-SA 4.0
- [Schrabidium Transmutation Device.png](https://nucleartech.wiki/wiki/File:Schrabidium_Transmutation_Device.png) · Mellow · CC BY-SA 4.0
- [Broken link.png](https://nucleartech.wiki/wiki/File:Broken_link.png)
- [Slot Cleaned Mineral Crystals.png](https://nucleartech.wiki/wiki/File:Slot_Cleaned_Mineral_Crystals.png)
