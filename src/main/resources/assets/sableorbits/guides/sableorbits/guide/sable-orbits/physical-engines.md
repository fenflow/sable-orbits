---
navigation:
  title: Placeable Rocket Engines
  parent: sableorbits:sable-orbits/index.md
  position: 60
item_ids:
  - hbm:mp_thruster_10_kerosene
  - hbm:mp_thruster_10_solid
  - ntmspace:mp_thruster_10_hydrazine
  - hbm:mp_thruster_10_xenon
  - hbm:mp_thruster_15_kerosene
  - hbm:mp_thruster_15_kerosene_dual
  - hbm:mp_thruster_15_kerosene_triple
  - hbm:mp_thruster_15_solid
  - hbm:mp_thruster_15_solid_hexdecuple
  - hbm:mp_thruster_15_hydrogen
  - hbm:mp_thruster_15_hydrogen_dual
  - hbm:mp_thruster_15_balefire_short
  - hbm:mp_thruster_15_balefire
  - hbm:mp_thruster_15_balefire_large
  - hbm:mp_thruster_15_balefire_large_rad
  - hbm:mp_thruster_20_kerosene
  - hbm:mp_thruster_20_kerosene_dual
  - hbm:mp_thruster_20_kerosene_triple
  - ntmspace:mp_thruster_20_methalox
  - ntmspace:mp_thruster_20_methalox_dual
  - ntmspace:mp_thruster_20_methalox_triple
  - ntmspace:mp_thruster_20_hydrogen
  - ntmspace:mp_thruster_20_hydrogen_dual
  - ntmspace:mp_thruster_20_hydrogen_triple
  - hbm:mp_thruster_20_solid
  - hbm:mp_thruster_20_solid_multi
  - hbm:mp_thruster_20_solid_multier
  - ntmspace:mp_thruster_20_hydrazine
---

> Notice: This item isn't documented on wiki. It's usage have been extrapolated from code by an AI. Information can be incorrect. This entry will be rewritten by a human in the future.

# Placeable Rocket Engines

Sable Orbits lets you place native HBM and NTM Space rocket thrusters as engines on a physical ship. The same thruster items can also go into a [Vehicle Assembly Base](../space/rockets.md) to build conventional staged rockets.

## Mount the nozzle and controls

Right-click a block with the thruster item to point its nozzle toward the clicked face. Sneak-right-click to point the nozzle out from that face. Use the placement outline to leave room for wider engines, their inlets, and the exhaust. The engine pushes opposite its nozzle. Mount upward thrust near the hull's center of mass and keep the exhaust clear of the deck and nearby ships.

Feed liquid propellant into the face opposite the nozzle. Each rear section of a wide engine reaches the same tanks. Connect automation to the rear of a solid engine or right-click its rear with compatible solid fuel. A matching [fuselage](liquid-fuselages.md) can feed a liquid engine, and a [solid magazine](solid-fuselages.md) can feed a solid engine.

Apply redstone beside any section to fire. The strongest signal sets liquid thrust and fuel use. A strength of 5 gives one-third power and 15 gives full power. Solid engines always burn at full power while the signal is on. Both halves of a dual-fluid engine must have enough propellant. Put the signal on a toggle you can reach so you can coast and stop spending fuel once the ship reaches orbit.

## Match each engine to its propellant

- Kerosene engines use **Kerosene** and **Hydrogen Peroxide**. Balefire engines use **BF Rocket Fuel** and **Hydrogen Peroxide**.
- Hydrolox uses **Liquid Hydrogen** and **Liquid Oxygen**. Methalox uses **Natural Gas** and **Liquid Oxygen**.
- Hydrazine and xenon rocket engines each accept the single fluid named in their tooltip.
- Solid engines take charge from Solid Fuel items. See [Solid Propellant Fuselages](solid-fuselages.md) for the three supported items and charge values.

The rocket engine turns thrust into physical motion when it is part of an assembled ship. These engines can also be counted for [station transfers](planetary-flight.md), where the computer checks aligned thrust and draws from eligible fuel supplies at departure.

[HBM's Nuclear Tech Wiki — NTM: Space](https://nucleartech.wiki/wiki/NTM%3A_Space)
