---
navigation:
  title: Orbital Stations and First Launch
  parent: sableorbits:sable-orbits/index.md
  position: 10
item_ids:
  - ntmspace:rp_sc_20
  - ntmspace:orbital_station
  - ntmspace:orbital_station_port
---

# Orbital Stations and First Launch

A station in Sable Orbits is a physical ship. You can take its deck, machines and crew into orbit around the body you launch from, then move the hull, dock it to other ships, or use it as a base.

![Orbital Station](../figures/orbital_station.png)

## Launching

### Build a launchable hull

1. Build a compact ship with a deck or seat, a [station computer](station-computers.md), and a source of upward thrust. A ship you build yourself needs no Orbital Station Core or launch pad.
2. Prepare for vacuum. Bring a filled [PLSS](../space/life-support.md) and enough oxygen to return. A sealed cabin with an oxygen-fed [Air Vent](../space/air-vent.md) lets you work inside the hull.
3. Assemble the ship into a Sable sublevel. With Create: Aeronautics, join the hull blocks with Super Glue or Honey Glue. Place the Physics Assembler with its sticky face against the hull, then hold right-click on the lever to assemble. Keep terrain and ground support out of the assembly. Operators can also use `/sable assemble area <from> <to>` with the two corners of an isolated hull.
4. Stay aboard while the assembled hull rises to **Y 2,000**. The threshold is the height of the moving hull. An occupied hull enters orbit automatically. An uncrewed hull at that height is pushed down.

For a rocket-powered hull, mount [placeable engines](physical-engines.md) with their nozzles pointing down and their combined thrust close to the center of mass. Supply the specified fuels, wire a redstone cutoff you can reach from the deck, and confirm you can steer before ascending. A powered [Reaction Wheel](reaction-wheels.md) can damp a developing spin.

### Secure your orbit

Set a four-digit PIN at a working computer. A station without a working computer and a configured PIN has five minutes to correct the problem before automatic reentry. Configure the PIN even if you plan to allow public visits. Bring an Empty Hard Drive to the Flight tab and select **Write station disk** to save this station's address.

An orbital hull keeps its momentum. Cut thrust when you arrive and check whether the hull is drifting before stepping off. Plan your first [spacewalk](eva.md) and any [landing or planetary transfer](planetary-flight.md) before leaving the deck.

### Launch a station as a rocket payload

The NTM Space launch route is also available. Build the Orbital Station payload in an Assembly Machine. With Sable Orbits, its recipe includes an Orbital Station Port and a full Orbital Station Computer. Use StarDar to encode an orbital address, and keep a copy of the drive on the surface. Build the payload's [staged launcher](../space/rockets.md) at the Vehicle Assembly Base, then launch from the Rocket Launch Pad. After deployment, Sable Orbits assembles the station into a movable hull.

Prepare a second rocket with a crewed capsule and a copy of the station drive before deploying the payload. The payload flight leaves the station in orbit. Take the capsule to its berth and set the computer PIN before the five-minute emergency timer expires.

The payload recipe includes the computer because the station deploys with one installed.

<MachineRecipe id="ntmspace:assembly_machine/orbitalstationport" />

<MachineRecipe id="ntmspace:assembly_machine/rpstationcore20" />

## Visiting

The **Orbital Station Port** is the receiving berth for native NTM capsules and reusable Drop Pods. Fit one to a self-launched hull if you want those craft to visit. It has a different role from the [Sable Orbits docking ports](docking-ports.md), which latch two physical hulls. Choose a free receiving berth for a rocket visit and take the station's disk with you. [Capsules, Drop Pods and moving berths](../space/station-berths.md)

To visit with another physical station, open its **Stations** directory while orbiting the same body. Supply propulsion for the maneuver and request [rendezvous](rendezvous.md). This brings the two hulls into the same orbital space. Connect physical docking ports only after bringing the ships together at low relative speed.

## Transporting

Fit an [Orbital Station Computer](station-computers.md) for travel between planetary systems or a [Basic Station Computer](basic-station-computer.md) for trips between a planet and its moons. Insert a processed drive, check the fuel quote against your aligned [station thrusters](../space/station-thrusters.md) or [placeable rocket engines](physical-engines.md), then confirm the route. The station carries the crew, hull and onboard machines through the departure, cruise and arrival phases.

To return the station to a surface, use a processed drive for the body you currently orbit. **Land at disk** moves the connected hull into reentry at **Y 800**. Keep the old station disk because the same hull can reclaim its address on relaunch. [Planetary transfers and landing](planetary-flight.md)

[HBM's Nuclear Tech Wiki — Orbital Station (NTM: Space)](https://nucleartech.wiki/wiki/Orbital_Station_%28NTM%3A_Space%29) · [Physics Assembler setup](https://create-france.com/en/wiki/physics-assembler)

Wiki image credits · [Orbital Station, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Orbital_Station.png)
