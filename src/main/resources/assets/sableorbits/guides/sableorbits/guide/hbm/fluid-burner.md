---
navigation:
  title: "Fluid Burner"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:heater_oilburner
---

# Fluid Burner

| Fluid Burner |  |
| --- | --- |
| <WikiCellImage file="TWFjaGluZV9GbHVpZF9CdXJuZXIucG5n" width="96" height="96" /> |  |
| Information |  |
| Category | [Heat generator](https://nucleartech.wiki/wiki/Category:Heat_generating_machines) |
| Dimensions | 3x3x2 |
| Buffers | Input fluid: **16,000 [mB](https://nucleartech.wiki/wiki/Units#Volume_%28mB%29)** Heat: **500,000 [TU](https://nucleartech.wiki/wiki/TU)** |
| Progression Tier | [Earlygame](https://nucleartech.wiki/wiki/Earlygame) |
| Relative Effort | Low |

The **Fluid Burner** is a [heat generating machine](https://nucleartech.wiki/wiki/Category:Heat_generating_machines) that is capable of generating [TU](https://nucleartech.wiki/wiki/Units#TU) from [flammable fluids](https://nucleartech.wiki/wiki/Category:Flammable_fluids), and transferring it to machines that require heat to operate, e.g. a [crucible](foundry.md).

## Crafting

 [Anvil](anvils.md) ([Steel](steel.md) or above)

<MachineRecipe id="hbm:anvil_construction/heater_oilburner" />

## Usage

<WikiImage file="Rmx1aWRfQnVybmVyX0dVSS5wbmc" />

GUI for the fluid burner. On the left: the buffer for fluids. On the right, the buffer for TU.

As with other [heat generating machines](https://nucleartech.wiki/wiki/Category:Heat_generating_machines), the fluid burner is meant to be placed below a heat receiving machine, making sure to align the visual copper plates of both.

It can hold up to 16,000 mB of any [flammable](https://nucleartech.wiki/wiki/Category:Flammable_fluids) fluid, and, without [upgrades](upgrades.md), up to 500,000 TU in its heat buffer. Fluids can be inserted using the container slots, or by using one of the four ports located on the lower part of the machine. The fluid type can be changed using the fluid identifier slot, located right below the fluid buffer.

Its active state and burn rate can be configured through its GUI, using the red button and slider respectively, or via [redstone-over-radio](radio-controls.md) commands (see [compatibility section](fluid-burner.md#ror-compatibility)).

Once enabled, it will burn the the configured amount of fluid per tick, feed its heat buffer based on the fluid's flammability trait, and emit [pollution](pollution.md) based on the fluid's polluting trait for burning. The pollution can be routed to [smokestacks](smokestacks.md) using [exhaust pipes](exhaust-pipe.md) to reduce environmental impact.

When disabled while the heat buffer is not maxed out, the fluid burner's heat dissipates every tick by a thousandth of its currently stored heat (but at least 1 TU). If the heat buffer is full, the fluid burner will retain its heat even if disabled or devoid of fluid input.

## Upgrades

The fluid burner is compatible with only the overdrive [machine upgrade](upgrades.md), which acts as a direct multiplier on top of the base stats. Depending on the upgrade level, its capacities change according to the following table:

Overdrive upgrade stats

|  | No upgrade | <WikiCellImage item="hbm:upgrade_overdrive_1" /> Overdrive 1 | <WikiCellImage item="hbm:upgrade_overdrive_2" /> Overdrive 2 | <WikiCellImage item="hbm:upgrade_overdrive_3" /> Overdrive 3 |
| --- | --- | --- | --- | --- |
| Heat capacity | 500 kTU | 1 MTU | 1.5 MTU | 2 MTU |
| Max burn rate | 10 mB/t | 20 mB/t | 30 mB/t | 40 mB/t |

## RoR compatibility

Using the [redstone-over-radio controller](radio-controls.md#controller) and [reader](radio-controls.md#reader) torches, the fluid burner's state can be written and read. The following commands and parameters are available:

Controller commands

| Command | Description | Example |
| --- | --- | --- |
| `setstate!active` | Enable/disable the burner. Parameter is either 1 or 0 respectively. | `setstate!1` |
| `setburnrate!rate` | Sets the burner's burn rate in mB/t. Parameter ranges between 1 and the current max burn rate. | `setburnrate!5` |

Reader queries

| Query | Description | Value range |
| --- | --- | --- |
| `heat` | Heat buffer's fill level, measured in TU. | 0 to heat capacity (upgrade dependent) |
| `fuel` | Fluid buffer's fill level, measured in mB. | 0 to 16,000 |
| `burnRate` | Current burn rate, measured in mB/t. | 0 to max burn rate (upgrade dependent) |
| `state` | Active or inactive state. | 0 (off) or 1 (on) |

## Notes

- The fluid burner is compatible with the [settings tool](https://nucleartech.wiki/w/index.php?title=Settings_Tool&action=edit&redlink=1).

## History

- [1.0.27\_X5860](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5860)

  - Burn rate configuration now via GUI instead of [screwdriver](screwdriver.md) interaction. *(by Xpl0itR)*
  - [Overdrive upgrade](upgrades.md#types) compatibility added. *(by Xpl0itR)*
  - Base heat capacity increased from 100 kTU to 500 kTU. *(by Xpl0itR)*
- [1.0.27\_X5808](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5808)

  - Fixed crashes stemming from sending [redstone-over-radio](radio-controls.md) commands without supplying parameters. *(by gjhhjb vhjgv)*
- [1.0.27\_X5751](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5751)

  - Changed redstone-over-radio command names:

    - `setState` to `setstate`
    - `setBurnRate` to `setburnrate`
- [1.0.27\_X5685](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5685)

  - Added redstone-over-radio compatibility. *(by DTK-MrRaccoon)*
- [1.0.27\_X5089](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5089)

  - Added settings tool compatibility. *(by 70000hp)*
- [1.0.27\_X4914](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4914)

  - [Pollution](pollution.md) emissions now depend on the fuel's fluid trait, and happen every five game ticks.
- [1.0.27\_X4704](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4704)

  - Fluid burner no longer emits pollution while the fuel tank is empty. *(by BallOfEnergy)*
- [1.0.27\_X4648](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4648)

  - [Exhaust pipe](exhaust-pipe.md) compatibility.
  - Internal pollution buffers of 100 per pollution type.
- MEMEPACK-10

  - Leaded fuels emit an additional `burnRate / 50` per second of heavy metal pollution.
- [1.0.27\_X4627](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4627)

  - Pollution emission added. No internal buffer, only soot, independent of fluid type or fill, rate at `burnRate / 50` emitted every second.
- MAIDLADS-1

  - Configurable burn rate by right-click use of a screwdriver.
- [1.0.27\_X4312](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4312)

  - Introduced. Fixed burn rate of 10 mB/t, heat capacity of 100 kTU.

## Wiki attribution

[Fluid Burner](https://nucleartech.wiki/wiki/Fluid_Burner) · [Revision 24995](https://nucleartech.wiki/w/index.php?oldid=24995) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Fluid_Burner&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Fluid Burner.png](https://nucleartech.wiki/wiki/File:Machine_Fluid_Burner.png) · Mellow · CC BY-SA 4.0
- [Fluid Burner GUI.png](https://nucleartech.wiki/wiki/File:Fluid_Burner_GUI.png) · MartinTheDragon · CC BY-SA 4.0
- [Slot Overdrive Upgrade Mk.I.png](https://nucleartech.wiki/wiki/File:Slot_Overdrive_Upgrade_Mk.I.png)
- [Slot Overdrive Upgrade Mk.II.png](https://nucleartech.wiki/wiki/File:Slot_Overdrive_Upgrade_Mk.II.png)
- [Slot Overdrive Upgrade Mk.III.png](https://nucleartech.wiki/wiki/File:Slot_Overdrive_Upgrade_Mk.III.png)
