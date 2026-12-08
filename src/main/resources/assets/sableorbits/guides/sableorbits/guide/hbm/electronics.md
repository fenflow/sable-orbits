---
navigation:
  title: "Circuits"
  parent: sableorbits:hbm/index.md
  position: 120
item_ids:
  - hbm:circuit_advanced
  - hbm:circuit_analog
  - hbm:circuit_atomic_clock
  - hbm:circuit_basic
  - hbm:circuit_bismoid
  - hbm:circuit_capacitor
  - hbm:circuit_capacitor_board
  - hbm:circuit_chip
  - hbm:circuit_chip_bismoid
  - hbm:circuit_chip_quantum
  - hbm:circuit_controller
  - hbm:circuit_controller_advanced
  - hbm:circuit_controller_chassis
  - hbm:circuit_controller_quantum
  - hbm:circuit_pcb
  - hbm:circuit_quantum
  - hbm:circuit_silicon
  - hbm:circuit_vacuum_tube
  - hbm:crt_display
---

# Circuits

<WikiImage file="SW50ZWdyYXRlZF9DaXJjdWl0X0JvYXJkLnBuZw" />

An integrated circuit board.

**Circuits** are an essential assembled component in NTM that are used a vast array of machines, items, tools, and more. Each successive tier of circuit will require more complex and a greater amount of resources in order to craft, necessitating an increasing quantity of available resources to meet their new costs. As well as this, certain machines will require circuits in very large quantities, encouraging the automation of certain types.

## Production

*Note: Soldering Station recipes are position sensitive and will not work if components are placed in the improper place.*

Circuit production is contained nearly entirely in the  [soldering station](soldering-station.md) except for the most basic of circuits. This machine behaves very similarly to the arc welder and consumes a moderate to a large amount of power in order to craft the circuit. As well as this, the soldering station accepts fluid inputs as some circuits require acid to produce.

In general, circuit recipes are based upon being made of common components in varying ratios with the inclusion of certain small extra items to act as progression gating and encourage automation of external systems, such as [plastic](hard-plastic.md)/[PVC](hard-plastic.md#pvc) in the  versatile circuit board and [rubber](rubber.md) in the  military grade circuit.

## Circuit Components

### Common Components

PCBs (Printed Circuit Boards), capacitors, microchips, and [lead wires](lead.md) are components that are shared between many circuit recipes and as such are usually worth automating separately. Some of these components are used in other machines or tools but their primary use is in circuit manufacturing.

 Crafting Table

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/chip" />

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/chipbismoid" />

 Crafting Table

### Advanced Components

Atomic clocks and solid state quantum processor components are used for special circuits and control units.

[Assembly Machine](assembly.md)

Atomic Clock

Duration: 10.0s
 Consumption: 20.0kHE/s
 **Total:** 200.0KHE

<MachineRecipe id="hbm:assembly_machine/atomicclock" />

Solid State Quantum Processor

<MachineRecipe id="hbm:assembly_machine/chipquantum" />

Alternatively, atomic clocks can be crafted using caesium-137 with the following recipe (requires a [blueprint](blueprint-booklet.md)):

[Assembly Machine](assembly.md)

Atomic Clock

Duration: 15.0s
 Consumption: 20.0kHE/s
 **Total:** 300.0KHE

<MachineRecipe id="hbm:assembly_machine/atomicclockalt" />

## General Purpose Circuits

These circuits are found commonly in machine recipes, batch crafting large amounts or automating the production of these circuits is advisable.

### Vacuum Tube

Though not technically a circuit, it fills a similar role to all other circuits as an early game electronic component that is not dependent on complex infrastructure to assemble. Used in crafting essential components like the  [assembly machine](assembly.md),  [oil refineries](oil-refinery.md),  [centrifuges](centrifuge.md), and even the soldering station itself.

 Crafting Table

Vacuum tubes can additionally be harvested from recycling IBM PCs and satellite dishes found at [abandoned buildings](https://nucleartech.wiki/wiki/Category:Structures) scattered around the world.

### Incandescent Seven Segment Display

Also not really a circuit. It is used in the the [redstone-over-radio numeric display](radio-controls.md#panels).

<Recipe id="hbm:circuit_numitron" />

### Cathode Ray Tube

Also not quite a circuit, functioning as a display projector for devices that have screens and GUIs. Used in control circuits, linkers, and almost all [turrets](https://nucleartech.wiki/wiki/Category:Turrets).

<Recipe id="hbm:crt_display" />

Cathode ray tubes can also be harvested from IBM PCs and CRT displays.

### Analog Circuit Board

The first true circuit board, establishing the general form of all successive circuit recipes (lead wire, common components like capacitors and PCBs) minus the inclusion of the tier of circuit below it (vacuum tubes) as no other later circuits necessitate circuits from the previous tier to craft. Used in crafting certain essential machines and tools such as the  [oil reservoir detector](petroleum.md),  [chemical plant](chemistry.md), and the  [electric arc furnace](arc-furnace.md) which is necessary to create components needed by later tiers of circuit board.

[Soldering Station](soldering-station.md)

<MachineRecipe id="hbm:soldering/circuit_analog" />

### Integrated Circuit Board

The first circuit board to require silicon which requires an [arc furnace](arc-furnace.md) in order to create. Used extensively in mid game machines, [automation devices](automation.md),  [missiles](https://nucleartech.wiki/wiki/Missiles), and various small tools such as the  [geiger counter](geiger-counter.md).

[Soldering Station](soldering-station.md)

<MachineRecipe id="hbm:soldering/circuit_basic" />

### Military Grade Circuit Board

The first circuit board to include a liquid ( [sulfuric acid](../fluids/sulfuric-acid.md)) in its recipe along with  [rubber](rubber.md), necessitating the automation of more complex oil and chemical setups in order to fully automate this circuit. Used the most out of all other circuits with recipes across [particle accelerator components](particle-accelerator.md), [nuclear warheads](https://nucleartech.wiki/w/index.php?title=Nuclear_Missile&action=edit&redlink=1), advanced reactor components, and more.

[Soldering Station](soldering-station.md)

### Versatile Circuit Board

The final tier of circuit board, requiring  [bismuth](bismuth.md) as well as  [hard plastic](hard-plastic.md) which necessitates a post-bismuth oil refinery. As well as this, it is by far the most expensive circuit board, requiring nearly 55 insulators to craft a single one. Used rarely but in small amounts in advanced machines like the  [fusion reactor](fusion.md) and  [hydrotreater](hydrotreater.md) and in large amounts in components for the  [inertial confinement fusion reactor](inertial-confinement-fusion-reactor.md).

[Soldering Station](soldering-station.md)

## Specialized Circuits

These circuits are used in certain machines that require highly specialized computational hardware.

### Capacitor Board

A circuit board only used in four high tier items with the most important being the tectonic warhead and overdrive upgrade.

[Soldering Station](soldering-station.md)

### Quantum Processing Unit

A processing unit used for the  [inertial confinement fusion reactor core component](inertial-confinement-fusion-reactor.md), and the [particle accelerator's](particle-accelerator.md) particle detector and particle source.

[Soldering Station](soldering-station.md)

### Crystal Circuit Board

A special circuit board used only in [Gerald](../space/satellites.md) and the [DFC emitter](dark-fusion-core.md). These are made as packages in the [precision assembly machine](precision-assembly-machine.md) and are then launched into space with the same frequency as a [space lab with a 0G assembler](../space/satellites.md). They eventually come back to earth with the cargo landing pad.

[Precision Assembly Machine](precision-assembly-machine.md)

Orbital Assembly: Crystal Circuit Board

Duration: 30.0s
 Consumption: 400.0kHE/s
 **Total:** 12.0MHE
 **Chances**:
 Successful (50.0%/25.0%)
 Broken (50.0%/75.0%)

[Expensive Mode](expensive-mode.md) Recipe

[Space Laboratory - 0G Assembler](../space/satellites.md)

## Control Units

Control units are expensive processing units that are used for manufacturing nuclear weapons and late-game machinery.

### Control Unit Casing

A casing that must be used to craft both types of control units.

<Recipe id="hbm:circuit_controller_chassis" />

### Control Unit

The first tier of control unit, used for mid-late game nuclear weapons such as  [the gadget](the-gadget.md).

[Soldering Station](soldering-station.md)

### Advanced Control Unit

The second tier of control unit, used for late game nuclear weapons such as the  [Ivy Mike](ivy-mike.md).

[Soldering Station](soldering-station.md)

### Quantum Computer

A control unit that is currently used to build  [Gerald the construction android](../space/satellites.md#gerald-the-construction-android) and the [dark fusion core](dark-fusion-core.md) reactor parts.

[Soldering Station](soldering-station.md)

## NTM: Space

|  |  |
| --- | --- |
| <WikiCellImage item="ntmspace:crystal_cleaned" /> | **This section is about a topic/feature from the [NTM: Space](../space/ntm-space.md) [fork](https://en.wikipedia.org/wiki/Fork_%28software_development%29) of the mod.** |

[NTM: Space](../space/ntm-space.md) contains various new electrical components that are used for alternate recipes, replaced recipes or new circuits.

### Lanthanium Capacitor

Lanthanium capacitors are made with the following recipe:

 Crafting Table

They are used for an alternate recipe for capacitor boards intended for [the martian](https://nucleartech.wiki/w/index.php?title=The_Martian_%28NTM:_Space%29&action=edit&redlink=1)[\[1\]](electronics.md), as well as to make the advanced control unit recipe harder:

[Soldering Station](soldering-station.md)

<MachineRecipe id="ntmspace:soldering/circuit_capacitor_board_lanthanium" />

Advanced Control Unit

They are also used for the SAS Module in [expensive mode](expensive-mode.md) and the tier 3 [drive processor chip](../space/drive-processor-chip.md).

### Microchips

NTM: Space has 3 new microchips, being GaAs microchips, hafnium microchips and molysite-etched microchips. GaAs microchips are made by turning [gallium arsenide](https://nucleartech.wiki/w/index.php?title=Gallium_Arsenide_%28NTM:_Space%29&action=edit&redlink=1) into billets, pressing them to make printed billets, and using them in the assembly machine. Hafnium microchips are made with the same billets, and molysite-etched microchips use [red copper](red-copper.md) billets.

<MachineRecipe id="ntmspace:assembly_machine/gaschip" />

Hafnium Microchip

<MachineRecipe id="ntmspace:assembly_machine/hfchip" />

Molysite-Etched Microchip

<MachineRecipe id="ntmspace:assembly_machine/molychip" />

GaAs microchips are used for the following alternate recipes. These require [polyethylene](https://nucleartech.wiki/w/index.php?title=Polyethylene_%28NTM:_Space%29&action=edit&redlink=1), and therefore [tektonic crude](../fluids/tektonic-crude.md).

[Soldering Station](soldering-station.md)

<MachineRecipe id="ntmspace:soldering/circuit_advanced_gaschip" />

GaAs Versatile Circuit Board

<MachineRecipe id="ntmspace:soldering/circuit_bismoid_gaschip" />

GaAs microchips are also used for the [HTR-F4 NEO](../space/native-orbital-station.md), the [magma drill](../space/magma-drill.md), the tier 2 and 3 drive processor chips, and the expensive mode astronavigation unit. Hafnium microchips are used for the tier 3 drive processor chip and the [dyson swarm members](../space/dyson-swarm.md). Molysite etched microchips are used for the orbital station computer, and, in expensive mode, the astronavigation unit.

### Avionics Circuit Board

The avionics circuit board is crafted with the following recipe:

<MachineRecipe id="ntmspace:soldering/circuit_aero" />

It is used for various space-related machines such as the [rocket transporter](../space/rocket-transporter.md) and the [rocket launch pad](https://nucleartech.wiki/w/index.php?title=Rocket_Launch_Pad_%28NTM:_Space%29&action=edit&redlink=1).

### Astrionics Unit

The astrionics unit is crafted with the following recipe:

[Arc Welder](arc-welder.md)

<MachineRecipe id="ntmspace:arc_welder/circuit_avionics" />

It is used for more advanced space components such as the [orbital station](../space/native-orbital-station.md). It is also used for the expensive mode SAS module.

### Drive Processor Chips

Drive processor chips are split into 3 tiers, and they allow for higher tiers of processing in the [drive processor](../space/drive-processor.md) and are therefore the basis of space progression. They are made in a [vacuum solderer](../space/vacuum-solderer.md), which must be placed in a place without an atmosphere in order to work.

[Vacuum Solderer](../space/vacuum-solderer.md)

<MachineRecipe id="ntmspace:vacuum_circuit/processt1" />

Drive Processor (Tier 2)

<MachineRecipe id="ntmspace:vacuum_circuit/processt2" />

Drive Processor (Tier 3)

<MachineRecipe id="ntmspace:vacuum_circuit/processt3" />

## Notes

- Originally, each circuit required the previous circuit tier in order to assemble, resulting in a rapidly accumulating web of materials that would be necessary for full automation. As such, they were substantially reworked in release `1.0.27_X4977` to make full scale automation simpler and to concentrate material requirements into smaller categories.
- The correspondence of existing circuits to their previous tiers is as follows

  - Basic Circuit -\> Vacuum Tube
  - Enhanced Circuit -\> Analog Circuit
  - Advanced Circuit -\> Integrated Circuit Board
  - Overclocked Circuit -\> Military Grade Circuit Board
  - High Performance Circuit -\> Versatile Circuit Board

## Trivia

- Acid is a commonly used component in real life circuit manufacturing to embed complex metallic patterns in a material from a template.
- The progression from vacuum tubes to microchips is also a realistic component of real life circuits with most early computers using vacuum tubes for performing digital logic.
- Control units were added in release `1.0.27_X4991` solely to make nuclear bombs harder to manufacture.

## References

1. [↑](electronics.md) [https://github.com/JameH2/Hbm-s-Nuclear-Tech-GIT/blob/8b0378001f12594ce275e2ca63b3cce0cf110dd0/src/main/java/com/hbm/inventory/recipes/SolderingRecipes.java#L188](https://github.com/JameH2/Hbm-s-Nuclear-Tech-GIT/blob/8b0378001f12594ce275e2ca63b3cce0cf110dd0/src/main/java/com/hbm/inventory/recipes/SolderingRecipes.java#L188)

## Wiki attribution

[Circuits](https://nucleartech.wiki/wiki/Circuits) · [Revision 25484](https://nucleartech.wiki/w/index.php?oldid=25484) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Circuits&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Integrated Circuit Board.png](https://nucleartech.wiki/wiki/File:Integrated_Circuit_Board.png) · InstantNootles · CC BY-SA 4.0
- [Slot Cleaned Mineral Crystals.png](https://nucleartech.wiki/wiki/File:Slot_Cleaned_Mineral_Crystals.png)
