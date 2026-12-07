---
navigation:
  title: "Fusion Reactor"
  parent: sableorbits:hbm/index.md
  position: 360
item_ids:
  - hbm:fusion_boiler
  - hbm:fusion_breeder
  - hbm:fusion_collector
  - hbm:fusion_component
  - hbm:fusion_component_blanket
  - hbm:fusion_component_bscco_welded
  - hbm:fusion_component_motor
  - hbm:fusion_core_block
  - hbm:fusion_coupler
  - hbm:fusion_heater
  - hbm:fusion_klystron
  - hbm:fusion_mhdt
  - hbm:fusion_torus
---

# Fusion Reactor

A fusion reactor produces plasma for power, irradiation and specialized crafting. The starter setup consists of a cooled reactor vessel, a Klystron, and a machine that consumes the plasma. Later installations can couple tori together for reactions that require more startup energy.

![Fusion Reactor Example](../figures/fusion_reactor_example.png)

## Components

### Fusion Reactor Vessel

Build the torus around its core using compatible casing, shielding, and vessel components. The vessel consumes electricity and a perfluoromethyl cooling supply in addition to the selected fuel. The machine display shows Klystron input, predicted plasma output, and fuel consumption.

The vessel has several connection ports. Attaching more plasma consumers can increase the total energy drawn from the vessel while reducing the share reaching a particular consumer. Check the minimum plasma requirement of each attached machine before splitting the output.

### Klystron

The Klystron uses electricity and compressed air to energize the torus. Set its target for the selected recipe and watch delivery under load. When an input buffer falls low and the Klystron throttles, its output can fall below what the reaction needs. Supply both services continuously.

| Attached component | What it does |
| --- | --- |
| Collector Chamber | Recovers byproducts from supported plasma recipes. |
| Breeding Chamber | Processes eligible materials with neutrons from the plasma. |
| Fusion Reactor Boiler | Produces steam for a turbine loop. |
| MHD Turbine | Makes HE from the plasma stream. |
| Plasma Coupler | Sends energy to another torus. |
| [Plasma Forge](plasma-forge.md) | Spends plasma energy on high-tier recipes. |

## Plasma Types

The selected fuel mixture determines the plasma. Recipes can require several feeds, emit different amounts of energy and give different byproducts. Some plasmas work better as heat or power sources, while others are selected for breeding or to make a particular material. Check the in-game recipe before plumbing the torus.

## Advantages and Limitations

Fusion can power large machines and provide a plasma source for new recipes. It takes substantial materials and startup electricity. Coolant, compressed air, and fuel all need to stay available as the vessel runs. Add downstream machines one at a time while monitoring how much plasma energy each receives.

[HBM's Nuclear Tech Wiki — Fusion Reactor](https://nucleartech.wiki/wiki/Fusion_Reactor) · [Lategame Guide](https://nucleartech.wiki/wiki/Guide%3A_Lategame)

Wiki image credits · [Fusion Reactor Example, uploaded by Halaybasi](https://nucleartech.wiki/wiki/File:Fusion_Reactor_Example.png)
