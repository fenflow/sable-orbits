---
navigation:
  title: "Batteries and capacitors"
  parent: sableorbits:hbm/index.md
  position: 150
item_ids:
  - hbm:machine_battery_socket
  - hbm:machine_battery_redd
  - hbm:battery_redstone
  - hbm:battery_lead
  - hbm:battery_lithium
  - hbm:battery_sodium
  - hbm:battery_schrabidium
  - hbm:battery_quantum
  - hbm:battery_spark
  - hbm:battery_trixite
  - hbm:capacitor_bismuth
  - hbm:capacitor_copper
  - hbm:capacitor_gold
  - hbm:capacitor_niobium
  - hbm:capacitor_schrabidate
  - hbm:capacitor_spark
  - hbm:capacitor_tantalium
  - hbm:capacitor_tantalum
---

# Batteries and capacitors

Batteries and capacitors are portable HE storage. Batteries favor charge capacity for a sustained load. Capacitors can handle a higher charge or discharge rate for short power peaks. Either may also fit directly into a compatible machine slot.

![Redstone Battery](../figures/block_redstone_battery.png)

## Connecting storage to the grid

Put the item into a Battery Socket and wire the socket to the [power network](power.md). A socket can also charge powered tools or armor that support HE item charging.

<Recipe id="hbm:machine_battery_socket" fallbackText="" />

<Recipe id="hbm:machine_battery_socket_1" fallbackText="" />

| Socket mode | Behavior |
| --- | --- |
| Input | Charges the item from the network |
| Buffer | Stores surplus HE and releases it when there is demand |
| Output | Releases the stored HE without charging it |
| Disabled | Holds its current charge |

Configure a second mode if the socket should change with redstone. Higher priority lets a socket receive HE before lower-priority storage and ordinary consumers, so set priorities to match the intended flow.

## Batteries

The main tiers are Redstone, Lead-Acid, Lithium-Ion, Sodium-Iron, Schrabidium and Quantum. As the tiers advance, more total energy fits in the item. Check the tooltip for discharge per tick as well as charge capacity. A high-capacity battery can still be too slow for the machine connected to it.

<Recipe id="hbm:battery_redstone" fallbackText="" />

## Capacitors

Copper is the entry capacitor. The larger Gold, Niobium, Tantalum, Bismuth and Spark types provide alternative higher-tier storage. Select a capacitor whose output matches the peak draw of a device like an [Arc Welder](arc-welder.md), and keep enough sustained generation to replenish it between jobs.

<Recipe id="hbm:capacitor_copper" fallbackText="" />

## Self-charging batteries and FEnSU

A self-charging cell provides energy from its built-in source. The wiki warns about static discharges with these cells in Battery Sockets and recommends their use in compatible direct machine slots. Its endgame alternative, the Ferriswheel Electronium Storage Unit, is a very high-capacity multiblock fabricated in a Plasma Forge.

[HBM's Nuclear Tech Wiki · Batteries and Capacitors](https://nucleartech.wiki/wiki/Batteries_%26_Capacitors) · [Electricity](https://nucleartech.wiki/wiki/Electricity)

Wiki image credits · [Redstone Battery, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Block_Redstone_Battery.png)
