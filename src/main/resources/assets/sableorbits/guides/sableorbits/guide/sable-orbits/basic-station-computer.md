---
navigation:
  title: Basic Station Computer
  parent: sableorbits:sable-orbits/index.md
  position: 20
item_ids:
  - sableorbits:basic_station_computer
---

# Basic Station Computer

Note: This item doesn't have an official wiki article. It's usage have been extrapolated from code by an AI. Information can be incorrect.

The Basic Station Computer is a starter console for a [physical launch](orbital-stations.md). It can manage a ship in orbit, write its station disk, and navigate within one planetary system.

## Crafting

<MachineRecipe id="sableorbits:assembly_machine/basicstationcomputer" />

## Launch and operation

1. Mount the computer on the ship and right-click with an empty hand. The first placer claims the ship and can set the initial PIN. Set the four-digit PIN before takeoff to keep the ship from entering emergency reentry in orbit.
2. Assemble and ride the ship up to Y 2,000. Open **Flight** in orbit and use **Write station disk** with one Empty Hard Drive to record your new station address.
3. Use **Stations** for nearby contacts, **Rendezvous** for current visits, **Team** for crew invitations, and **Access** to rename the ship or manage its PIN. Use a processed surface drive for **Land at disk**.

The Basic Station Computer can transfer within one planetary system. For example, Kerbin, the Mun and Minmus are in range of one another. Fit the full [Orbital Station Computer](station-computers.md) before travelling between planetary systems or to enable public rendezvous on a claimed ship.

## Troubleshooting

- **The transfer button refuses a route.** Check that the destination and current body share the same parent planetary system, and that the drive has been processed. If the route is in range, inspect the propulsion and fuel quote in Flight.
- **The countdown appears in orbit.** Make sure the computer works and its owner has configured a four-digit PIN. Without those conditions, the ship is subject to emergency reentry.
- **A crew member cannot open the controls.** Invite them through **Team**, or give them the current ship PIN. A PIN grant applies to the menu they opened.
