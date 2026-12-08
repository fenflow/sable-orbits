---
navigation:
  title: "Diesel Generator"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:machine_diesel
---

# Diesel Generator

<WikiImage file="RGllc2VsX2dlbmVyYXRvcl9yZW5kZXIucG5n" />

The diesel generator

The **Diesel Generator** is a simple single-block generator that burns [liquid](https://nucleartech.wiki/wiki/Liquids) fuels to produce energy. Its small size and decent efficiency with many byproducts of [oil processing](petroleum.md) makes it very useful in the early and mid-game.

## Crafting

The diesel generator can be crafted in an assembly machine:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/dieselgen" />

## Usage

<WikiImage file="RGllc2VsX0dlbmVyYXRvcl9HVUkucG5n" />

Example with generator consuming NITAN Superfuel

The generator contains a 16B internal fluid tank, which is drained at a constant rate of 20 mB/s if the generator is turned on, which can be toggled in its GUI or with a redstone signal. It also has a small 50 kHE energy buffer; however, fuel combustion does not halt if that buffer is full, leading to a waste of fuel. Fuel can be inputted either by fluid ducts, or via the internal item slots. a fluid identifier can be given to change the type of fuel used.

Unlike what its name suggests, the diesel generator burns any [combustible](https://nucleartech.wiki/wiki/Combustibles) fuels, including  [diesel](../fluids/diesel.md), with varying efficiency depending on the fuel's grade:

| Fuel grade | Effectiveness |
| --- | --- |
| Low | 0% |
| Medium | 50% |
| High | 75% |
| Aviation | 10% |
| Gaseous | 0% |

At an efficiency of 0%, the generator will not accept low-grade or [gaseous](https://nucleartech.wiki/wiki/Gases) fuels in its tank.

## Trivia

- The diesel generator resembles a civilian engine-generator or backup generator. Additionally, it achieves maximum efficiency with high-grade hydrocarbons, which include many civilian fuels :  [diesel](../fluids/diesel.md),  [gasoline](../fluids/gasoline.md),  [biofuel](../fluids/biofuel.md),  [LPG](../fluids/liquid-petroleum-gas.md), etc.

## Wiki attribution

[Diesel Generator](https://nucleartech.wiki/wiki/Diesel_Generator) · [Revision 23702](https://nucleartech.wiki/w/index.php?oldid=23702) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Diesel_Generator&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Diesel Generator GUI.png](https://nucleartech.wiki/wiki/File:Diesel_Generator_GUI.png) · Halaybasi · CC BY-SA 4.0
- [Diesel generator render.png](https://nucleartech.wiki/wiki/File:Diesel_generator_render.png) · UFFR
