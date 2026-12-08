---
navigation:
  title: "Presses"
  parent: sableorbits:hbm/index.md
  position: 30
item_ids:
  - hbm:machine_conveyor_press
  - hbm:machine_epress
  - hbm:machine_press
  - hbm:press_preheater
  - hbm:stamp_desh_circuit
  - hbm:stamp_desh_flat
  - hbm:stamp_desh_plate
  - hbm:stamp_desh_wire
  - hbm:stamp_iron_circuit
  - hbm:stamp_iron_flat
  - hbm:stamp_iron_plate
  - hbm:stamp_iron_wire
  - hbm:stamp_obsidian_circuit
  - hbm:stamp_obsidian_flat
  - hbm:stamp_obsidian_plate
  - hbm:stamp_obsidian_wire
  - hbm:stamp_steel_circuit
  - hbm:stamp_steel_flat
  - hbm:stamp_steel_plate
  - hbm:stamp_steel_wire
  - hbm:stamp_stone_circuit
  - hbm:stamp_stone_flat
  - hbm:stamp_stone_plate
  - hbm:stamp_stone_wire
  - hbm:stamp_titanium_circuit
  - hbm:stamp_titanium_flat
  - hbm:stamp_titanium_plate
  - hbm:stamp_titanium_wire
---

# Presses

<WikiImage file="UHJlc3NfRmFtaWx5LnBuZw" />

The burner press, electric press, and conveyor press.

**Presses** are machines used to make plates, wires, or circuits as well as compressing non-smeltable powders back into their normal form and the production of certain types of bullets. In the mod there are three different presses available all with similar functionality but deriving power from different sources.

## Stamps

All burner presses have similar steps in operation, the first of which being the production of various stamps to use in the presses.

A flat stamp can be made in a [crafting table](https://minecraft.wiki/w/Crafting_Table) like so:

 Crafting Table

An indestructible [desh](desh.md) stamp can also be crafted once some better materials are obtained:

<Recipe id="hbm:stamp_desh_flat" />

An [anvil](anvils.md) can then be used to craft a stamp shape, these stamp shapes come in many varieties to produce various material components:

Stamp Types

Stamp Type

Recipes

Plate Stamp

Wire Stamp

Circuit Stamp

<MachineRecipe id="hbm:press/circuit_silicon" />

## Burner Press

<WikiImage file="TWFjaGluZV9CdXJuZXJfUHJlc3MucG5n" />

A burner press.

Formerly known as the steam press, it is powered by flammable materials like wood, coal/charcoal, lignite, or solid fuel.

Once fuel has been placed in the press, it'll be consumed, and a number of operations stored. The press will await in standby until a valid stamp and material combo is supplied.

The press will run until it has processed everything supplied to it, increasing in speed over time. This encourages batching pressing, as running the press for individual items will cause it to lose speed and increase waiting time.

The burner press is crafted in a regular crafting table with the following recipe:

<Recipe id="hbm:machine_press" />

### Burner Press Preheater

The preheater is a block that drastically lowers the time it takes for the press to reach full speed. It must be placed adjacent to the lower block of the press.

The preheater is also crafted in a crafting table with the following recipe:

 Crafting Table

### Trivia

- A burner press' top two block hitboxes can be removed by shift-clicking it with a hand drill.

## Electric Press

<WikiImage file="TWFjaGluZV9FbGVjdHJpY19QcmVzcy5wbmc" />

An electric press.

Works in the exact same way as the burner press, the only difference is, this one is powered by electricity, and operates faster. The electric press is created in an [assembly machine](assembly.md) with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/epress" />

## Conveyor Press

<WikiImage file="TWFjaGluZV9Db252ZXlvcl9QcmVzcy5wbmc" />

A conveyor press.

A conveyor press works like the electric press, in that it must be provided power to operate. However, this press doesn't have a GUI, meaning the stamps must be inserted directly into the machine, and retrieved using a [screwdriver](screwdriver.md).

The conveyor press processes all items that are currently in its belt, which means that it can be made faster by using a conveyor speed upgrade. It will not process stacks that contain multiple items.

The conveyor press is crafted with the following recipe:

<Recipe id="hbm:machine_conveyor_press" />

## Use in Compressing Powders

Some materials when placed in the shredder cannot be turned back into their normal solid form. Using a flat stamp (the base stamp) and placing the powder in, they can be re-solidified.

- Lapis lazuli powder -\> Lapis lazuli

<MachineRecipe id="hbm:press/lapis_lazuli" />

- Quartz powder -\> Nether Quartz

<MachineRecipe id="hbm:press/quartz" />

- Diamond powder -\> Diamond

<MachineRecipe id="hbm:press/diamond" />

- Emerald powder -\> Emerald

<MachineRecipe id="hbm:press/emerald" />

This is useful for applications such as the asteroid mining ship that only delivers the powdered form of items.

## Wiki attribution

[Presses](https://nucleartech.wiki/wiki/Presses) · [Revision 24046](https://nucleartech.wiki/w/index.php?oldid=24046) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Presses&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Press Family.png](https://nucleartech.wiki/wiki/File:Press_Family.png) · Mellow · CC BY-SA 4.0
- [Machine Burner Press.png](https://nucleartech.wiki/wiki/File:Machine_Burner_Press.png) · Mellow · CC BY-SA 4.0
- [Machine Electric Press.png](https://nucleartech.wiki/wiki/File:Machine_Electric_Press.png) · Mellow · CC BY-SA 4.0
- [Machine Conveyor Press.png](https://nucleartech.wiki/wiki/File:Machine_Conveyor_Press.png) · Mellow · CC BY-SA 4.0
