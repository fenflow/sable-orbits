---
navigation:
  title: Watz Powerplant
  parent: sableorbits:hbm/index.md
  position: 690
item_ids:
  - hbm:struct_watz_core
  - hbm:watz_casing
  - hbm:watz_casing_tooled
  - hbm:watz_cooler
  - hbm:watz_element
  - hbm:watz_pump
  - hbm:watz_pellet_boron
  - hbm:watz_pellet_du
  - hbm:watz_pellet_hen
  - hbm:watz_pellet_hes
  - hbm:watz_pellet_lead
  - hbm:watz_pellet_les
  - hbm:watz_pellet_mep
  - hbm:watz_pellet_mes
  - hbm:watz_pellet_meu
  - hbm:watz_pellet_schrabidium
---

# Watz Power Plant

The Watz is a pellet reactor whose useful outputs are hot coolant and poisonous mud. Mud is a progression ingredient for Combine Steel. A separate heat exchanger converts heat from its coolant into steam. Compared with earlier reactors, a Watz takes more materials to build and uses pellets slowly. Multiple Watz reactors can also be stacked under a common pressure pump.

![Watz](../figures/watz.png)

## Production

| Part | Quantity for one documented reactor |
| --- | ---: |
| Watz Powerplant Core Component | 1 |
| Watz Reactor Supercooler | 26 |
| Watz Reaction Chamber | 36 |
| Watz Stability Element | 48 |
| High-Speed Steel Bolt | 192 |
| Pneumatic Rivet Gun | 1 |
| Watz Pressure Pump | 1 |

The supercoolers, chambers, and stability elements are processed in the [Assembly Machine](assembly.md). Craft the core and pump at a workbench. Fit the stability elements to the multiblock and rivet them with the Pneumatic Rivet Gun, which uses four bolts per element in the wiki build.

<Recipe id="hbm:struct_watz_core" fallbackText="" />

<Recipe id="hbm:watz_pump" fallbackText="" />

## GUI and Operation

1. Put a Watz Pressure Pump on top of the completed reactor. Leave the pump off while connecting the coolant and waste lines.
2. Feed cold coolant through the top connections. Take hot coolant and poisonous mud from the bottom, using separate ducts and destinations.
3. Load compatible Watz pellets. Fuel and absorber pellets have separate effects on flux and mud production. The pellet configuration lock can keep automation from changing the selected arrangement when exchanging spent pellets.
4. Apply redstone to the pump. Watch the coolant, hot coolant, and mud gauges, then verify that all three fluids move through their expected outputs. The heat and flux gauges report the reaction inside.

## Fuel Reprocessing

Remove used pellets manually or with an item extractor. The recipe depends on the pellet. Look up [PUREX](spent-fuel.md) for supported recycling paths and allow space for the resulting byproducts. Slow depletion makes the Watz a poor choice when the goal is quick isotope production.

## Meltdown

Remove mud as fast as the reactor creates it. Saturating the mud buffer can trigger a meltdown and scatter corrosive, radioactive material over the area. A storage tank delays saturation. A working processing or disposal line keeps the reactor running.

## Pros and Cons

The controls are simple and the pressure pump can control a stack of reactors. The practical advantages are sustained mud production and slowly consumed fuel. The costs are a large multiblock, a separate heat exchange loop, and continuous handling for corrosive waste.

[HBM's Nuclear Tech Wiki — Watz Power Plant](https://nucleartech.wiki/wiki/Watz_Power_Plant) · [Poisonous Mud](https://nucleartech.wiki/wiki/Poisonous_Mud)

Wiki image credits · [Watz, uploaded by InstantNootles](https://nucleartech.wiki/wiki/File:Watz.png)
