---
navigation:
  title: "Circuits and soldering"
  parent: sableorbits:hbm/index.md
  position: 120
item_ids:
  - hbm:machine_soldering_station
  - hbm:circuit_vacuum_tube
  - hbm:circuit_analog
  - hbm:circuit_basic
  - hbm:circuit_pcb
  - hbm:circuit_advanced
  - hbm:circuit_bismoid
  - hbm:circuit_chip
  - hbm:circuit_chip_bismoid
  - hbm:circuit_chip_quantum
  - hbm:circuit_controller
  - hbm:circuit_controller_advanced
  - hbm:circuit_controller_chassis
  - hbm:circuit_controller_quantum
  - hbm:circuit_quantum
  - hbm:circuit_silicon
  - hbm:circuit_capacitor
  - hbm:circuit_capacitor_board
---

# Circuits and soldering

Circuits are a family of manufacturing ingredients rather than interchangeable upgrades. Check the machine recipe for the exact board or component it needs.

![Integrated Circuit Board](../figures/integrated_circuit_board.png)

## Production

Most circuit boards are made in a Soldering Station. Connect HE, select a recipe, and feed any acids or other liquids to the fluid input.

<MachineRecipe id="hbm:anvil_construction/machine_soldering_station" />

## Circuit components

Set aside Printed Circuit Boards, capacitors, lead wires, and microchips for repeated jobs. Higher board recipes reuse several of these components, so you can feed them from separate production lines. Silicon for wafers comes from the [Electric Arc Furnace](arc-furnace.md). Use a circuit stamp in a [press](presses.md) to pattern the wafer where required by the recipe. Advanced control units also call for specialized processors or an atomic clock.

## General-purpose circuits

| Component | Progression and uses |
| --- | --- |
| Vacuum Tube | Early electronic component using tungsten wire, glass and insulation. Used to build the first Assembly Machine and Soldering Station |
| Incandescent Seven Segment Display | Numeric display component for redstone-over-radio panels |
| Cathode Ray Tube | Screen component in control hardware and other devices |
| Analog Circuit Board | First assembled board, made with vacuum tubes, capacitors, lead wire, and printed boards. Used in the Chemical Plant and Electric Arc Furnace |
| Integrated Circuit Board | Uses silicon components and enters midgame machinery, sorters and lab equipment |
| Military Grade Circuit Board | Uses materials from a developed rubber and sulfuric acid line. Used in reactor and accelerator hardware |
| Versatile Circuit Board | Uses advanced plastics and bismuth, reaching heavy refinery and fusion manufacturing |

<MachineRecipe id="hbm:soldering/circuit_analog" />

<MachineRecipe id="hbm:soldering/circuit_basic" />

<MachineRecipe id="hbm:soldering/circuit_advanced" />

## Specialized circuits and control units

Capacitor Boards appear in a small number of later machines and upgrades. Quantum Processing Units are used in particle accelerators and advanced fusion equipment. Control units start from a casing, then take their own tier-specific components. Use the full recipe to identify the variant before ordering a large batch.

The wiki also documents Crystal Circuit Board fabrication in zero gravity. If your machines or [satellites](../space/satellites.md) request one, check your pack's orbital manufacturing and return-payload recipes.

[HBM's Nuclear Tech Wiki · Circuits](https://nucleartech.wiki/wiki/Circuits) · [Getting Started](https://nucleartech.wiki/wiki/Getting_Started)

Wiki image credits · [Integrated Circuit Board, uploaded by InstantNootles](https://nucleartech.wiki/wiki/File:Integrated_Circuit_Board.png)
