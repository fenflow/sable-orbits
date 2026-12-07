---
navigation:
  title: "Assembly Machine and blueprints"
  parent: sableorbits:hbm/index.md
  position: 50
item_ids:
  - hbm:machine_assembly_machine
  - hbm:blueprints
  - hbm:blueprint_folder
  - hbm:blueprint_folder_discover
  - hbm:blueprint_plate
---

# Assembly Machine and blueprints

The Assembly Machine is a 3 × 3 × 3 manufacturing multiblock. Its recipe selector turns the same machine into an electronics, component, or machine assembly line, with a cycle time and power demand set by the selected recipe.

![New Assembly Machine GUI](../figures/new_assembly_machine_gui.png)

## Crafting

Use a tier-2 [anvil](anvils.md) for the first assembler. An existing assembler can manufacture another one using its own recipe.

### Anvil

<MachineRecipe id="hbm:anvil_construction/machine_assembly_machine" />

<MachineRecipe id="hbm:anvil_construction/machine_assembly_machine_expensive" />

### Assembly Machine

<MachineRecipe id="hbm:assembly_machine/assembler" />

## Usage

1. Place the machine with access to its ports and connect an [HE supply](power.md). You can pipe fluids, transfer items, and provide HE through the ports.
2. Right-click the machine and open the button showing a blue template folder. Select the product to display the required inputs. The preview is a reference and does not contain the items.
3. Supply the displayed item and fluid ingredients. The progress indicator advances until the ingredients have been assembled into the output.
4. Keep the output clear before automating more jobs. For recipes that are missing from the selector, check whether they require a blueprint learned from a Blueprint Booklet.

## Upgrades

| Upgrade | Level I | Level II | Level III |
| --- | --- | --- | --- |
| Speed | +33% speed, +50% power | +66% speed, +100% power | +100% speed, +150% power |
| Power Saving | −25% power | −50% power | −75% power |
| Overdrive | Available | Available | Available |

Check the selected recipe before sizing the [power buffer](batteries.md). A routine component recipe can need much less power than the highest-demand recipe the machine can run. For concurrent jobs, see [Assembly and Chemical Factories](factories.md).

## Trivia and history

The wiki records the old paper-template system, a later switch to the recipe selector and the animated machine model, and the addition of self-manufacturing in a newer upstream build. The **Bobmazon** fabrication achievement marks assembly-machine progression upstream.

[HBM's Nuclear Tech Wiki · Assembly Machine](https://nucleartech.wiki/wiki/Assembly_Machine)

Wiki image credits · [New Assembly Machine GUI, uploaded by IdkAName](https://nucleartech.wiki/wiki/File:New_Assembly_Machine_GUI.png)
