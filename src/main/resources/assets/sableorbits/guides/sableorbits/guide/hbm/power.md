---
navigation:
  title: "Electricity"
  parent: sableorbits:hbm/index.md
  position: 140
item_ids:
  - hbm:cable_detector
  - hbm:cable_diode
  - hbm:cable_switch
  - hbm:power_net_tool
  - hbm:red_cable_box_0
  - hbm:red_cable_box_1
  - hbm:red_cable_box_2
  - hbm:red_cable_box_3
  - hbm:red_cable_box_4
  - hbm:red_cable_gauge
  - hbm:red_connector
  - hbm:red_connector_super
  - hbm:red_pylon
  - hbm:red_pylon_large
  - hbm:red_pylon_medium_steel
  - hbm:red_pylon_medium_steel_transformer
  - hbm:red_pylon_medium_wood
  - hbm:red_pylon_medium_wood_transformer
  - hbm:red_pylon_steel
---

# Electricity

|  |  |
| --- | --- |
| <WikiCellImage file="Tm9fcGhvdG9fKDIwNjc5NjMpXy1fVGhlX05vdW5fUHJvamVjdC5zdmc" width="35" height="35" /> | This page has links to images/files that don't exist yet. [Click here to upload files.](https://nucleartech.wiki/wiki/Special:Upload) |

Generating **electricity** is key to almost all progress within Nuclear Tech Mod. From the simple self-contained [wood-burning generator](early-generators.md), all the way to the powerful custom multiblock design of the [PWR](pwr.md), electricity generation is deeply tied to progression within the mod. As the mod progresses, machines often use more power, requiring more power generation and better distribution of said power.

Electricity itself is measured in [units](https://nucleartech.wiki/wiki/Units) of HE. Power consumption and generation is measured in HE/s (HE per second) or in HE/t (HE per game tick). This page will describe power over seconds for simplicity, dividing by 20 (the default tickrate) will give the power produced per tick

## Generation

Electricity is produced by a vast array of power generating machines. Typically, the first source of power used is either the simple wood-burning generator, or a combination of a solid fuel heat source such as a [heating oven](firebox-heating-oven.md), with a Stirling engine on top.

Note that for fluid burning/combusting, each fluid provides its own values for heat or power generation, these values can be found on the respective [fluid](https://nucleartech.wiki/wiki/Category:Fluids) pages. We will note the efficiency of conversion and the burn rate, and the power generated for the default fuel of the generator.

For power generation based on steam, steam consumes 200 TU of energy from its heat source per mB (millibucket), and will convert that into HE when sent through a turbine based on the turbines efficiency with a conversion of 100TU -\> % *efficiency* HE. 85% efficiency means that 100TU becomes 85HE

Early game power generation

| Machine | Fuel source | Power generated | Notes |
| --- | --- | --- | --- |
| [Wood-Burning Generator](early-generators.md) | Solid fuels | **2kHE/s** | Has an efficiency bonus to logs and wood |
|  | Fluids *ex. Wood Oil* | 50% TU -\> HE 40mB/s **2.2kHE/s** | Burns slowly and is 50% efficient |
| [Stirling Engine](stirling-engine.md) | Heater *ex. Firebox* | 50% TU -\> HE **2kHE/s** | Has a heat capacity of 300TU/t, exceeding this heat capacity will damage the machine, power generated is based on using a **firebox with coal**, which won't exceed this cap. A heavy variant is available that has a higher heat capacity of 1,500TU. A creative only variant is also available with no maximum heat capacity and 100% efficiency, allowing for testing theoretical zero-loss power generation. |
| [Steam Engine](steam-turbines.md) | Steam | 85% efficiency **3.4kHE/s** | Not as efficient as other [steam turbines](steam-turbines.md) and can only process Steam but does not require [polymer](polymer.md) which requires [petroleum processing](petroleum.md). Values are based on producing steam with the same firebox used for the Stirling engine. |

Over time, more advanced [power generating machines](https://nucleartech.wiki/wiki/Category:Power_generating_machines) will be required, with the most likely next step being generators that combust petroleum fuels like the [diesel generator](diesel-generator.md).

## Consumption

Early on, most machines consume a leisurely amount of power, and can be run on basic power production, supplemented by [batteries and capacitors](batteries.md).

Early game power consumption

| Machine | Power consumed | Notes |
| --- | --- | --- |
| [Assembly Machine](assembly.md) | **2kHE/s** | Used to craft a lot of machines in the mod, and is often the first power consumer. |
| [Chemical Plant](chemistry.md) | **2kHE/s** | Used to craft a fair few chemicals and blocks like Concrete. |
| [Shredder](ore-processing.md) | **100HE/s** | Yields more metals per ore, and can recycle useless materials into burnable [scrap](https://nucleartech.wiki/wiki/Scraps). |
| [Electric Furnace](furnaces.md#electric-furnace) | **1kHE/s** | A faster furnace that uses electricity rather than solid fuels. |
| [Rock Mill](rock-mill.md) | **500HE/s** | Used to crush rocks into more useful products |

However, some machines are soft-gated behind effective power generation. This often results in a slow rise to nuclear power production. Likely, the first machine to truly strain early game power generation will be the [arc welder](arc-welder.md), which can consume **10kHE/s** just for welding [steel plates](steel.md) together, **5MHE/s** for welding [tungsten plates](tungsten.md), and up to a whopping ***400GHE/s*** for welding [osmiridium plates](osmiridium.md).

## Storage

*See: [Batteries & Capacitors](batteries.md)*

### Batteries

Batteries store energy and come with different tiers. They can be put on the battery slots in machines or can be placed via a battery socket. Batteries can be configured in a battery socket with four different modes:

- Input: The default mode, the battery will receive power and store it
- Buffer: The battery will act as a buffer, storing excess energy and outputting it whenever any machine requires it
- Output: The battery will output power from its storage, without replenishing it
- Disabled: The battery will do nothing but hold charge

Batteries have an alternate mode that can be switched to by applying [redstone](https://minecraft.wiki/w/Redstone) power, this has the same modes available.

Batteries in sockets also have a priority option, this changes the order in which batteries are filled when power is available, filling up the higher priority batteries before the low priority ones. High priority batteries will receive power before machines do.

<ItemImage id="hbm:battery_redstone" />

Redstone Battery.
<ItemImage id="hbm:battery_lead" />

Lead-Acid Battery.
<ItemImage id="hbm:battery_lithium" />

Lithium-Ion Battery.
<ItemImage id="hbm:battery_sodium" />

Sodium-Iron Battery
<ItemImage id="hbm:battery_schrabidium" />

Schrabidium Battery.
<ItemImage id="hbm:battery_quantum" />

Quantum Battery.

### Capacitors

Capacitors are Batteries with less *energy storage* but *more throughput*, useful for the Arc Welder as it can consume significant power.

<ItemImage id="hbm:capacitor_copper" />

Copper Capacitor.
<ItemImage id="hbm:capacitor_gold" />

Golden Capacitor.
<ItemImage id="hbm:capacitor_niobium" />

Niobium Capacitor.
<WikiImage file="QmxvY2tfVGFudGFsdW1fQ2FwYWNpdG9yLnBuZw" />

Tantalum Capacitor.
<ItemImage id="hbm:capacitor_bismuth" />

Bismuth Capacitor
<ItemImage id="hbm:capacitor_spark" />

Spark Capacitor.

## Distribution

Powering each machine individually is time-consuming and wasteful. It is often easier to have a grid with several power sources and many machines all using power. Cables are able connect power sources and machines, even over unloaded chunks so long as the source and the destination are both loaded.

### Block based transmission

*See: [Red Copper Cable](red-copper-cable.md)*

The most basic block for transmission is the red copper cable. Red copper cable comes in all shapes and sizes, including full blocks, thick wires, and thin cables. The block form also has a paintable version which can help it blend into designs better.

<ItemImage id="hbm:red_cable" />

Red Copper Cable
- Red Copper Cable (Classic)

  Red Copper Cable (Classic)
<ItemImage id="hbm:red_wire_coated" />

Coated Red Copper Cable
<ItemImage id="hbm:red_cable_paintable" />

Paintable Red Copper Cable
- [Red Copper Boxcable (Very Large)](https://nucleartech.wiki/w/index.php?title=Special:Upload&wpDestFile=Block_Red_Copper_Boxcable_%28Very_Large%29.png)

  Red Copper Boxcable (Very Large)
- [Red Copper Boxcable (Large)](https://nucleartech.wiki/w/index.php?title=Special:Upload&wpDestFile=Block_Red_Copper_Boxcable_%28Large%29.png)

  Red Copper Boxcable (Large)
- [Red Copper Boxcable (Medium)](https://nucleartech.wiki/w/index.php?title=Special:Upload&wpDestFile=Block_Red_Copper_Boxcable_%28Medium%29.png)

  Red Copper Boxcable (Medium)
- [Red Copper Boxcable (Small)](https://nucleartech.wiki/w/index.php?title=Special:Upload&wpDestFile=Block_Red_Copper_Boxcable_%28Small%29.png)

  Red Copper Boxcable (Small)
- [Red Copper Boxcable (Very Small)](https://nucleartech.wiki/w/index.php?title=Special:Upload&wpDestFile=Block_Red_Copper_Boxcable_%28Very_Small%29.png)

  Red Copper Boxcable (Very Small)

### Node based transmission

*See: [Electricity Pylons & Connectors](electricity-pylons.md)*

For longer and neater power transmission, various node-like power distribution blocks exist. All of these nodes require the cable drum item to be connected together, which is created in a [crafting table](https://minecraft.wiki/w/Crafting_Table) like so:

<Recipe id="hbm:wiring_red_copper" />

The electricity connector and two pylons can be connected with no substations or transformers. They and are great for short range distribution and for neater designs than the regular blocks.

For greater distances, and improved aesthetics, three more distribution nodes are available, but usually require transformers and substations to step up/down the voltage that the line carries, increasing the upfront cost of using these node types. These include the medium electricity pylon (in both wooden and steel variants), and the large pylons, which can be spaced a whopping 100 blocks apart. The heavy duty electricity connector can reach these same distances without using a transformer. However, this requires [a resistant alloy](technetium-steel.md) like technetium steel.

<ItemImage id="hbm:red_connector" />

Electricity Connector (10m)
- Heavy Duty Electricity Connector (100m)

  **Heavy Duty Electricity Connector (100m)**
- Wooden Electricity Pylon (25m)

  **Wooden Electricity Pylon (25m)**
- Steel Electricity Pylon (25m)

  **Steel Electricity Pylon (25m)**
<ItemImage id="hbm:red_pylon_medium_wood" />

Medium Wooden Electricity Pylon (45m)
- Medium Steel Electricity Pylon (45m)

  Medium Steel Electricity Pylon (45m)
<ItemImage id="hbm:red_pylon_medium_wood_transformer" />

Medium Wooden Electricity Pylon with Transformer (45m)
- Medium Steel Electricity Pylon with Transformer (45m)

  Medium Steel Electricity Pylon with Transformer (45m)
<ItemImage id="hbm:red_pylon_large" />

Large Electricity Pylon (100m)
<ItemImage id="hbm:substation" />

Substation (20m)

### Network Separator

Network Separators can be used to separate network segments, control electrical consumption, and setting priorities. They also measure the electricity passing through them. The network separator restricts power to only flow in one direction through it.

It is created in a crafting table with the following recipe:

<Recipe id="hbm:network_separator" />

## Wiki attribution

[Electricity](https://nucleartech.wiki/wiki/Electricity) · [Revision 24314](https://nucleartech.wiki/w/index.php?oldid=24314) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Electricity&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Redstone Battery.png](https://nucleartech.wiki/wiki/File:Block_Redstone_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Lead-Acid Battery.png](https://nucleartech.wiki/wiki/File:Block_Lead-Acid_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Lithium-Ion Battery.png](https://nucleartech.wiki/wiki/File:Block_Lithium-Ion_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Sodium-Iron Battery.png](https://nucleartech.wiki/wiki/File:Block_Sodium-Iron_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Schrabidium Battery.png](https://nucleartech.wiki/wiki/File:Block_Schrabidium_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Quantum Battery.png](https://nucleartech.wiki/wiki/File:Block_Quantum_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Copper Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Copper_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Gold Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Gold_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Niobium Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Niobium_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Tantalum Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Tantalum_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Bismuth Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Bismuth_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Spark Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Spark_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Red Copper Cable.png](https://nucleartech.wiki/wiki/File:Block_Red_Copper_Cable.png) · Mellow · CC BY-SA 4.0
- [Block Coated Red Copper Cable.png](https://nucleartech.wiki/wiki/File:Block_Coated_Red_Copper_Cable.png) · Mellow · CC BY-SA 4.0
- [Block Paintable Red Copper Cable.png](https://nucleartech.wiki/wiki/File:Block_Paintable_Red_Copper_Cable.png) · Mellow · CC BY-SA 4.0
- [Block Electricity Connector.png](https://nucleartech.wiki/wiki/File:Block_Electricity_Connector.png) · Mellow · CC BY-SA 4.0
- [Block Medium Wooden Electricity Pylon.png](https://nucleartech.wiki/wiki/File:Block_Medium_Wooden_Electricity_Pylon.png) · Mellow · CC BY-SA 4.0
- [Block Medium Wooden Electricity Pylon with Transformer.png](https://nucleartech.wiki/wiki/File:Block_Medium_Wooden_Electricity_Pylon_with_Transformer.png) · Mellow · CC BY-SA 4.0
- [Block Large Electricity Pylon.png](https://nucleartech.wiki/wiki/File:Block_Large_Electricity_Pylon.png) · Mellow · CC BY-SA 4.0
- [Block Substation.png](https://nucleartech.wiki/wiki/File:Block_Substation.png) · Mellow · CC BY-SA 4.0
- [No photo (2067963) - The Noun Project.svg](https://nucleartech.wiki/wiki/File:No_photo_%282067963%29_-_The_Noun_Project.svg)
