---
navigation:
  title: Orbital Station Computer
  parent: sableorbits:sable-orbits/index.md
  position: 30
item_ids:
  - ntmspace:orbital_station_computer
---

# Orbital Station Computer

The Orbital Station Computer is a full-range navigation and access console for an [assembled orbital station](orbital-stations.md). It plans interplanetary transfers, writes station addresses onto drives, and controls which visiting ships may approach. For a starter ship that will stay within one system, see the [Basic Station Computer](basic-station-computer.md).

![Orbital Station Computer](../figures/slot_orbital_station_computer.png)

## Crafting

<MachineRecipe id="ntmspace:assembly_machine/orbitalstationcomputer" />

## Set up the console

The first player to place a station computer on the hull claims it. Right-click the computer with an empty hand and set a four-digit PIN. Before launch or after landing, the owner can use sneak-right-click with an empty hand to manage access. In orbit, open **Access** to rename the station, change the PIN, or toggle **Public rendezvous**. The toggle admits visiting ships. Visitors still need the PIN to open the console unless they belong to the station team.

## Fly and manage the station

- **Flight** accepts one drive in the navigation slot. Insert an Empty Hard Drive and select **Write station disk** to label it with the station's current name and address.
- **Transfer to planet** starts the route on a processed planetary drive. Read the fuel quote and supply the aligned thrusters before launching. **Land at disk** uses the landing coordinates on a processed surface drive for the body you currently orbit. [Planetary transfers and landing](planetary-flight.md)
- **Stations** shows contacts around the current body. Select a station to see its orbit marker and the available rendezvous action. **Rendezvous** shows the stations linked to yours. [Rendezvous and separation](rendezvous.md)
- Use **Team** to invite another player aboard. That player can accept or decline in their Team tab. The owner and team can operate the computer directly. Other pilots can unlock their open menu with the ship's PIN.

Renaming changes the station directory. A previously written drive retains its printed label and still points to the same station.

## Route selection

The kind of drive in the Flight slot determines what the computer can do. A [Drive Processor](../space/drive-processor.md) prepares the drives programmed at StarDar for navigation.

| Drive | Use at this computer |
| --- | --- |
| Empty Hard Drive | Write this station's address onto the drive. |
| Processed planetary drive | Start a transfer to orbit another body. Read required and available propellant in Flight first. |
| Processed surface drive | Land the station at the recorded position on the body it currently orbits. |

If the fuel shown as available is lower than the amount stored aboard, check the direction of the nozzles and the feed path to each engine. Missiles placed as ship engines draw from their own buffers and the connected supply. A common tank can only pay for the propellant it actually contains.

[HBM's Nuclear Tech Wiki — Orbital Station (NTM: Space)](https://nucleartech.wiki/wiki/Orbital_Station_%28NTM%3A_Space%29)

Wiki image credits · [Orbital Station Computer, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Slot_Orbital_Station_Computer.png)
