---
navigation:
  title: Liquid and Adjustable Fuselages
  parent: sableorbits:sable-orbits/index.md
  position: 70
item_ids:
  - hbm:mp_fuselage_10_kerosene
  - hbm:mp_fuselage_10_kerosene_camo
  - hbm:mp_fuselage_10_kerosene_desert
  - hbm:mp_fuselage_10_kerosene_sky
  - hbm:mp_fuselage_10_kerosene_insulation
  - hbm:mp_fuselage_10_kerosene_flames
  - hbm:mp_fuselage_10_kerosene_sleek
  - hbm:mp_fuselage_10_kerosene_metal
  - hbm:mp_fuselage_10_kerosene_taint
  - ntmspace:mp_fuselage_10_hydrazine
  - hbm:mp_fuselage_10_xenon
  - hbm:mp_fuselage_10_xenon_bhole
  - hbm:mp_fuselage_10_long_kerosene
  - hbm:mp_fuselage_10_long_kerosene_camo
  - hbm:mp_fuselage_10_long_kerosene_desert
  - hbm:mp_fuselage_10_long_kerosene_sky
  - hbm:mp_fuselage_10_long_kerosene_flames
  - hbm:mp_fuselage_10_long_kerosene_insulation
  - hbm:mp_fuselage_10_long_kerosene_sleek
  - hbm:mp_fuselage_10_long_kerosene_metal
  - hbm:mp_fuselage_10_long_kerosene_dash
  - hbm:mp_fuselage_10_long_kerosene_taint
  - hbm:mp_fuselage_10_long_kerosene_vap
  - hbm:mp_fuselage_10_15_kerosene
  - hbm:mp_fuselage_10_15_hydrogen
  - hbm:mp_fuselage_10_15_balefire
  - hbm:mp_fuselage_15_kerosene
  - hbm:mp_fuselage_15_kerosene_camo
  - hbm:mp_fuselage_15_kerosene_desert
  - hbm:mp_fuselage_15_kerosene_sky
  - hbm:mp_fuselage_15_kerosene_insulation
  - hbm:mp_fuselage_15_kerosene_metal
  - hbm:mp_fuselage_15_kerosene_decorated
  - hbm:mp_fuselage_15_kerosene_steampunk
  - hbm:mp_fuselage_15_kerosene_polite
  - hbm:mp_fuselage_15_kerosene_blackjack
  - hbm:mp_fuselage_15_kerosene_lambda
  - hbm:mp_fuselage_15_kerosene_minuteman
  - hbm:mp_fuselage_15_kerosene_pip
  - hbm:mp_fuselage_15_kerosene_taint
  - hbm:mp_fuselage_15_kerosene_yuck
  - hbm:mp_fuselage_15_hydrogen
  - hbm:mp_fuselage_15_hydrogen_cathedral
  - hbm:mp_fuselage_15_balefire
  - hbm:mp_fuselage_15_20_kerosene
  - hbm:mp_fuselage_15_20_kerosene_magnusson
  - ntmspace:rp_f_20_12
  - ntmspace:rp_f_20_6
  - ntmspace:rp_f_20_3
  - ntmspace:rp_f_20_1
  - ntmspace:mp_fuselage_20_hydrazine
---

> Notice: This item isn't documented on wiki. It's usage have been extrapolated from code by an AI. Information can be incorrect. This entry will be rewritten by a human in the future.

# Liquid and Adjustable Fuselages

Place an NTM Space-compatible liquid fuselage on the hull to use it as a fuel tank. Check the item tooltip for its placed capacity in millibuckets. Leave the full placement outline clear of blocks and entities.

## Fueling and plumbing

Open the placed fuselage to fill or drain it with HBM fluid containers. Fixed fuselages retain the propellant types specified by the part. Dual-propellant models store their fuel and oxidizer in separate tanks. Adjustable Size 20 tanks have two compartments. An unfiltered compartment adopts the first fluid inserted and clears that choice when drained. Use a Fluid Identifier in the tank menu to set a persistent filter.

Attach fluid ducts or a compatible engine inlet to the **end faces**. End-to-end placement also lets one fuselage feed another. Treat each end as a port and leave the long sides clear for the rest of the hull.

- **Input only** receives fluid and holds it in the fuselage.
- **Input + export** allows both filling and supplying connected destinations.
- **Export only** supplies connected destinations and blocks incoming fill.

Use **Input + export** on an in-line tank that you want to refuel and use for a burn without switching modes. For a failed transfer, check that the fuel and oxidizer each have a path to their [engine's rear inlet](physical-engines.md).

[HBM's Nuclear Tech Wiki — Vehicle Assembly Base (NTM: Space)](https://nucleartech.wiki/wiki/Vehicle_Assembly_Base_%28NTM%3A_Space%29)
