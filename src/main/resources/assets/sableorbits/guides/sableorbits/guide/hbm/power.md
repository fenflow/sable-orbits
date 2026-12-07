---
navigation:
  title: "HE power and wiring"
  parent: sableorbits:hbm/index.md
  position: 140
item_ids:
  - hbm:red_cable
  - hbm:red_cable_classic
  - hbm:red_wire_coated
  - hbm:red_cable_paintable
  - hbm:red_cable_gauge
  - hbm:red_cable_box_0
  - hbm:red_cable_box_1
  - hbm:red_cable_box_2
  - hbm:red_cable_box_3
  - hbm:red_cable_box_4
  - hbm:red_connector
  - hbm:red_connector_super
  - hbm:red_pylon
  - hbm:red_pylon_steel
  - hbm:red_pylon_large
  - hbm:red_pylon_medium_steel
  - hbm:red_pylon_medium_wood
  - hbm:red_pylon_medium_steel_transformer
  - hbm:red_pylon_medium_wood_transformer
  - hbm:power_net_tool
  - hbm:cable_switch
  - hbm:cable_detector
  - hbm:cable_diode
---

# HE power and wiring

HBM measures electrical energy in HE. A machine's consumption is commonly displayed as HE per tick or HE per second. At the usual 20 ticks per second, 100 HE/t is 2 kHE/s. A generator or battery's stored HE is a separate figure from the rate at which it can deliver that energy.

![Red Copper Cable](../figures/block_red_copper_cable.png)

## Generation

Early power usually comes from a [Wood-Burning Generator or Stirling Engine](early-generators.md). A [steam engine](steam.md) generates HE from a boiler's output when supplied with a steady heat and water source. Further choices include [liquid-fuel generators](fuel-generators.md), [radioisotope generators](rtg.md) and [reactors](reactors.md). The chosen fuel grade and the generator determine the energy you receive per unit of fuel.

## Consumption and storage

Typical assembly jobs need a moderate steady supply. An [Arc Welder](arc-welder.md) can draw far more power during short bursts. Use a [Battery Socket](batteries.md) with a high-discharge capacitor for peaks. A battery can hold a large supply when power production and consumption happen at different times.

## Distribution

### Block-based transmission

Connect each machine's HE port to a generator or distribution branch with Red Copper Cable. Standard, coated, paintable and box-cable variants offer different appearances. Use a Power Gauge or network analysis tool to observe whether connected machines are drawing power. Endpoints need to be available when energy is transferred.

### Node-based transmission

A cable drum links nodes. Use it on the first connector, then use it on the second. The drum is reusable. Each connection is limited by the shorter reach of the two endpoints. Node types must match, or a transformer must bridge them.

| Node | Documented reach | Connection |
| --- | --- | --- |
| Electricity Connector | 10 blocks | Single |
| Wooden or Steel Pylon | 25 blocks | Single |
| Heavy Duty Connector | 100 blocks | Single |
| Medium Pylon | 45 blocks | Triple |
| Medium Pylon with Transformer | 45 blocks | Triple and single |
| Large Pylon | 100 blocks | Quadruple |
| Substation | 20 blocks | Quadruple and single |

A medium or large transmission line needs a compatible transformer or substation to connect back to a local single-line segment. Dye applied to a pylon can change cable color when supported.

### Network Separator

Insert a Network Separator to split branches and control power flow in one direction. It can meter throughput and helps give critical loads priority over optional ones. Check its orientation before concluding that the cable on either side is broken.

<Recipe id="hbm:network_separator" fallbackText="" />

[HBM's Nuclear Tech Wiki · Electricity](https://nucleartech.wiki/wiki/Electricity) · [Electricity Pylons and Connectors](https://nucleartech.wiki/wiki/Electricity_Pylons_%26_Connectors)

Wiki image credits · [Red Copper Cable, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Block_Red_Copper_Cable.png)
