---
navigation:
  title: "Electricity Pylons & Connectors"
  parent: sableorbits:hbm/index.md
  position: 100
---

# Electricity Pylons & Connectors

**Electricity Pylons** are used to simplify the creation of large [power](power.md) distribution networks that would otherwise require the tedious placing of many [red copper cables](red-copper-cable.md). For example, placing just 10 large electricity pylons can transmit power over a distance that would otherwise require 1,000 cable blocks.

## Usage

- Before pylons and connectors can transfer power, they require a cable drum in order to make the connecting cables between the nodes. This cable drum can be crafted like so:

<Recipe id="hbm:wiring_red_copper" />

- This cable drum is not consumed when linking nodes, and therefore can be reused indefinitely.

- Once two nodes have been placed, right click on the first node with the cable drum to begin the linking process. Note the distance measurement in the UI, as this will help indicate if the connections are too far apart. Next, right click on the second node. There is no limit to the number of nodes that can be connected to one another.

  - However, every node has a connection distance and connection type that must be obeyed in order to successfully make a link. The connections between nodes of two different types will always be limited by the shorter of the two connection distances.

- For connection types, single connections can be linked together freely, but triple and quad connections require a substation or transformer of the correct type in order to adequately step up/down the voltage to allow for connection. For example, the large electricity pylon requires a substation to connect to regular grid components. This means that at least two substations is needed to effectively transfer power.

## Node Types

<ItemImage id="hbm:red_connector" />

Electricity Connector

### Electricity Connector

The simplest and smallest of the connectors, this can be connected directly to any machine power ports or cable blocks.

- Range: **10m**
- Type: **Single**

<Recipe id="hbm:red_connector" />

<WikiImage file="QmxvY2tfRWxlY3RyaWNpdHlfUHlsb24ucG5n" />

Outdated image.

### Electricity Pylon

A slightly higher range yet still simple connector, the base can be connected directly to machines and cables.

- Range: **25m**
- Type: **Single**

<ItemImage id="hbm:red_pylon_medium_wood" />

Medium Electricity Pylon

### Medium Electricity Pylon

As a more complex and higher-range node, this pylon can't be connected to regular cables and machines by itself; it requires the use of a medium transformer. There is a wooden and steel variant of this pylon.

- Range: **45m**
- Type: **Triple**

<Recipe id="hbm:red_pylon_medium_steel" />

<ItemImage id="hbm:red_pylon_large" />

Large Electricity Pylon

### Large Electricity Pylon

The largest pylon type, capable of transmitting power great distances easily. This pylon requires the use of a substation in order to be connected to a grid.

- Range: **100m**
- Type: **Quadruple**

<MachineRecipe id="hbm:anvil_construction/red_pylon_large" />

## Transformer Types

<ItemImage id="hbm:red_pylon_medium_wood_transformer" />

Medium Electricity Pylon with Transformer

### Medium Electricity Pylon with Transformer

The transformer for medium pylons is simple to craft, as it requires a regular pole with the transformer added on.

- Range: **45m**
- Type: **Single to Triple**

<ItemImage id="hbm:substation" />

Substation

### Substation

The substation, required for connecting large electricity pylons, does not use a pylon in its crafting. It creates two at a time.

- Range: **20m**
- Type: **Single to Quadruple**

<MachineRecipe id="hbm:anvil_construction/substation" />

## Known Issues

- There is a bug where poles in unloaded chunks will partially disconnect their wires from the tops. This is not just a visual glitch, these poles are actually disconnected; fortunately, the glitched cables shows which ones need to be reconnected.

## Trivia

- In the game files, there are textures for cable drums of all other types of wires (e.g. aluminum, normal copper, gold). Presumably, these wires would have benefits and disadvantages for each, or even serve a different purpose (such as decoration or communications).

  - It is unlikely that these would have been used for tiered power transfer, as the energy system was designed with unlimited throughput in mind.
  - Either this idea was postponed for more important additions or dropped entirely.
- Tired of the orange cables? Wires can have their color changed by right-clicking any pylon with any desired dye.

## Wiki attribution

[Electricity Pylons & Connectors](https://nucleartech.wiki/wiki/Electricity_Pylons_%26_Connectors) · [Revision 21577](https://nucleartech.wiki/w/index.php?oldid=21577) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Electricity_Pylons_%26_Connectors&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Electricity Connector.png](https://nucleartech.wiki/wiki/File:Block_Electricity_Connector.png) · Mellow · CC BY-SA 4.0
- [Block Electricity Pylon.png](https://nucleartech.wiki/wiki/File:Block_Electricity_Pylon.png) · Mellow · CC BY-SA 4.0
- [Block Medium Wooden Electricity Pylon.png](https://nucleartech.wiki/wiki/File:Block_Medium_Wooden_Electricity_Pylon.png) · Mellow · CC BY-SA 4.0
- [Block Large Electricity Pylon.png](https://nucleartech.wiki/wiki/File:Block_Large_Electricity_Pylon.png) · Mellow · CC BY-SA 4.0
- [Block Medium Wooden Electricity Pylon with Transformer.png](https://nucleartech.wiki/wiki/File:Block_Medium_Wooden_Electricity_Pylon_with_Transformer.png) · Mellow · CC BY-SA 4.0
- [Block Substation.png](https://nucleartech.wiki/wiki/File:Block_Substation.png) · Mellow · CC BY-SA 4.0
