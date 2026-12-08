---
navigation:
  title: Planetary Transfers and Landing
  parent: sableorbits:sable-orbits/index.md
  position: 40
---

# Planetary Transfers and Landing

## Change the body you orbit

1. Encode the destination body with StarDar and process the drive in a [Drive Processor](../space/drive-processor.md). Choose a [computer](station-computers.md) that can reach the destination. The Basic Station Computer serves a planet and its moons.
2. Fit fueled [station thrusters](../space/station-thrusters.md) or [placeable rocket engines](physical-engines.md). Sable Orbits counts the largest group of parallel nozzles, within one degree of each other in the current hull poses. Check for wrong-direction warnings if a thruster is excluded.
3. Insert the drive in **Flight**. The fuel quote shows required and available resources. A shortfall at the thrusters can mean fuel is present elsewhere on the ship but cannot reach the engines that need it. Fuel can only be spent once even if several engines reach the same tank.
4. Select **Transfer to planet**. The station follows NTM Space's departure, cruise and arrival phases. The hull stays in its orbital dimension as the body it orbits changes.

For a [docked rendezvous group](rendezvous.md), the ship that starts the transfer leads and pays the fuel bill. Ships physically latched into that group follow. A follower detached during the trip returns to its own orbit around the departure body.

## Descend to the surface

Use a processed surface drive for the body you currently orbit. End any visit first. In the Flight tab, select **Land at disk**. The whole connected hull enters the atmosphere at **Y 800** over the drive's coordinates. Bring a way to control descent from there.

Keep the station drive after landing. The landed hull reserves its address and uses it again when flown back into orbit. A station that goes five minutes without a working computer or a configured PIN enters emergency descent. The intact hull falls like a meteor near a randomly chosen player on the ground of the current planet or moon. If nobody is on that surface, a crewed station falls at a random site on the same body, with its crew aboard. An empty station disappears from the orbital directory and waits for someone to land.

[HBM's Nuclear Tech Wiki — Orbital Station (NTM: Space)](https://nucleartech.wiki/wiki/Orbital_Station_%28NTM%3A_Space%29)
