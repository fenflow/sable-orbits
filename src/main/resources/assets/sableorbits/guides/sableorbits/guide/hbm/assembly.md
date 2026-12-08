---
navigation:
  title: "Assembly Machine"
  parent: sableorbits:hbm/index.md
  position: 50
item_ids:
  - hbm:blueprint_plate
  - hbm:blueprints
  - hbm:machine_assembly_factory
  - hbm:machine_assembly_machine
---

# Assembly Machine

| Assembly Machine |  |
| --- | --- |
| <WikiCellImage file="TWFjaGluZV9Bc3NlbWJseV9NYWNoaW5lLnBuZw" width="96" height="96" /> |  |
| Information |  |
| Category | Manufacturer |
| Dimensions | 3x3x3 |
| Consumption | Depends on recipe |
| Progression Tier | [Fundamental](https://nucleartech.wiki/wiki/Category:Fundamental_machines) |
| Relative Effort | Easy |

The **Assembly Machine** (also referred to as the **assembler**) is a pseudo-multiblock machine that is used in [every stage](https://nucleartech.wiki/wiki/Category:Fundamental_machines) of the game, with it being used to manufacture nearly every other complex [machine](https://nucleartech.wiki/wiki/Machines). The assembly machine selects a recipe to designate the item it will produce, it will then assemble the product within a specified period of time indicated on the recipe. If there is a solid block placed on top, a frame appears.

## Crafting

It is made with a tier 2 anvil and higher from components that do not require an assembly machine:

[Anvil](anvils.md) ([Steel](steel.md) or above)

<MachineRecipe id="hbm:anvil_construction/machine_assembly_machine" />

It can also be made with another assembly machine, though the assembly recipe slightly differs from the anvil one:

Assembly Machine

<MachineRecipe id="hbm:assembly_machine/assembler" />

## Usage

<WikiImage file="TmV3X0Fzc2VtYmx5X01hY2hpbmVfR1VJLnBuZw" />

The GUI of an assembly machine.

The GUI of the assembly machine can be accessed by right clicking it. All ports can be used to insert and eject fluids and items, and insert power.

Recipes can be selected using the button with the blue template folder icon on it. When selected, it will show a preview of the items needed to complete the recipe. Some recipes require [blueprints](blueprint-booklet.md) to appear in the recipe selector.

 Assembly Machine Sounds

| Audio | Name | Context |
| --- | --- | --- |
| https://nucleartech.wiki/wiki/File:AssemblerStart.ogg | `assemblerStart.ogg` | Startup sound. |
| https://nucleartech.wiki/wiki/File:AssemblerStrike1.ogg | `assemblerStrike1.ogg` | Striking sound. |
| https://nucleartech.wiki/wiki/File:AssemblerOperate.ogg | `assemblerOperate.ogg` | Ongoing operation. |
| https://nucleartech.wiki/wiki/File:AssemblerCut.ogg | `assemblerCut.ogg` | Sawing sound of the assembler factory. |
| https://nucleartech.wiki/wiki/File:AssemblerStrike2.ogg | `assemblerStrike2.ogg` | Striking sound variant. |
| https://nucleartech.wiki/wiki/File:AssemblerStop.ogg | `assemblerStop.ogg` | Shutdown sound. |

## Upgrades

| Upgrades/Levels | 1 | 2 | 3 |
| --- | --- | --- | --- |
| <WikiCellImage item="hbm:upgrade_speed_3" /> **[Speed Upgrade](upgrades.md#types)** | Process speed +33% Consumption +50% | Process speed +66% Consumption +100% | Process speed +100% Consumption +150% |
| <WikiCellImage item="hbm:upgrade_power_3" /> **[Power Saving Upgrade](upgrades.md#types)** | Consumption -25% | Consumption -50% | Consumption -75% |
| <WikiCellImage item="hbm:upgrade_overdrive_3" /> **[Overdrive Upgrade](upgrades.md#types)** | YES |  |  |

## Trivia

- Upon crafting an assembly machine, the player will be rewarded with the  [Bobmazon](bobmazon.md) fabrication [achievement](https://nucleartech.wiki/wiki/Guide:_Achievements) when crafted.
- Most recipes only consume 2.0 k[HE](power.md)/s (100 HE/t), except for [expensive mode](expensive-mode.md) recipes.

## History

- [1.0.27\_X5751](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5751)

  - Added [RoR](radio-controls.md) support.

- [1.0.27\_X5453](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5453)

  - Reworked assembly factory.
  - Assembly machines can now be made with the assembly machine.

- [1.0.27\_X5412](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5412)

  - Removed assembly factory recipe in preparation for its rework.
  - Added auto switch groups.

- [1.0.27\_X5397](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5397)

  - Added new animated model.
  - Added new GUI.
  - Now uses the new recipe selection system instead of templates.

- [1.0.27X4837](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4837)

  - Updated assembly machine recipe config to use the same system as all other recipe configs.

- [1.0.27X4242](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4242)

  - Assembly factory introduced.

- [1.0.27X3745](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3745)

  - Added animations for the assembly machine glass dome.

- [1.0.27X3106](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3106)

  - Added new texture and model for the assembly machine.

- [1.0.26](https://www.curseforge.com/minecraft/mc-mods/hbms-nuclear-tech-mod/files/2500380)

  - Introduced.

## Wiki attribution

[Assembly Machine](https://nucleartech.wiki/wiki/Assembly_Machine) · [Revision 25516](https://nucleartech.wiki/w/index.php?oldid=25516) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Assembly_Machine&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Assembly Machine.png](https://nucleartech.wiki/wiki/File:Machine_Assembly_Machine.png) · IdkAName · CC BY-SA 4.0
- [New Assembly Machine GUI.png](https://nucleartech.wiki/wiki/File:New_Assembly_Machine_GUI.png) · IdkAName · CC BY-SA 4.0
- [Slot Overdrive Upgrade Mk.III.png](https://nucleartech.wiki/wiki/File:Slot_Overdrive_Upgrade_Mk.III.png)
- [Slot Power Saving Upgrade Mk.III.png](https://nucleartech.wiki/wiki/File:Slot_Power_Saving_Upgrade_Mk.III.png)
- [Slot Speed Upgrade Mk.III.png](https://nucleartech.wiki/wiki/File:Slot_Speed_Upgrade_Mk.III.png) · Mellow · CC BY-SA 4.0
