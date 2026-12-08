---
navigation:
  title: "Industrial Combustion Engine"
  parent: sableorbits:hbm/index.md
  position: 190
item_ids:
  - hbm:machine_combustion_engine
  - hbm:piston_set_desh
  - hbm:piston_set_dura
  - hbm:piston_set_starmetal
  - hbm:piston_set_steel
---

# Industrial Combustion Engine

<ItemImage id="hbm:machine_combustion_engine" />

An industrial combustion engine.

The **industrial combustion engine** is a pseudo-multiblock machine that can burn combustible fuels directly for power. It has a 2.5 MHE internal power buffer and a 24,000 mB fuel input buffer. It can be considered an upgrade to the [diesel generator](diesel-generator.md) due to its higher efficiency, throughput and customizability. This machine requires a piston set to be usable, but provides different efficiency values for each of the sets.

## Recipe

The industrial combustion engine can be made in an [assembly machine](assembly.md) with the following recipe (note that the recipe requires 8 dense gold wires, not 3):

Assembly Machine

Recipe: **Industrial Combustion Engine**

Duration: 15.0 seconds Consumption: 100 HE/t

<MachineRecipe id="hbm:assembly_machine/combustiongen" />

## Usage

<WikiImage file="R3VpX2NvbWJ1c3Rpb24ucG5n" />

The GUI of the industrial combustion engine.

This generator accepts combustible fluids provided through a universal fluid duct after designating the fuel with a fluid ID, or by using barrels/tanks. The GUI has an on-off switch that can be used to turn the generator on or off on demand, and it also has a slider element that allows a fixed fuel consumption rate, between 0.0 mB/t and 6.0 mB/t, in increments of 0.2 mB/t. When active, it will consume the fuel supplied to it at the specified rate and generate power based on the rate of consumption, the fuel's energy value and the efficiency for the fuel type.

The efficiency for each combustible fuel type is decided by the piston set added to the machine. One piston set is required for it to run, and it is input in the middle slot in the GUI, under the fuel rate slider and the piston icon. There are four piston sets available, in increasing cost: [steel](steel.md), [high-speed steel](high-speed-steel.md), [desh](desh.md) and [starmetal](starmetal.md). The more expensive sets favor higher-quality fuels, with more efficiency for them, while the cheaper sets favor lower-quality fuels, with the exception of starmetal which retains some efficiency for all fuels. The efficiency values for each piston set and fuel type are as follows:

| Piston Set | Low | Medium | High | Aviation | Gaseous |
| --- | --- | --- | --- | --- | --- |
| Steel | 100% | 75% | 25% | 0% | 0% |
| High-Speed Steel | 50% | 100% | 90% | 50% | 0% |
| Desh | 0% | 50% | 100% | 75% | 0% |
| Starmetal | 50% | 75% | 100% | 90% | 50% |

## Power Generation

The industrial combustion engine can generate power at 100% efficiency with all low, medium and high fuel grades, depending on the piston set, and a maximum of 90% for aviation and 50% for gaseous, which makes it useful for all fuels except for gaseous, where the [combined cycle gas turbine](combined-cycle-gas-turbine.md) can burn at 100% instead of the ICE's 50%. The rate of fuel consumption is adjustable, up to a maximum of 6mB/t, regardless of fuel, and the energy generation rate goes as high as that consumption rate can sustain it. For fuels with very high values, such as [NITAN© 100 Octane Super Fuel](../fluids/nitan-100-octane-super-fuel.md), at 6 mB/t, the ICE can generate as high as 19.2 MHE/s.

## Wiki attribution

[Industrial Combustion Engine](https://nucleartech.wiki/wiki/Industrial_Combustion_Engine) · [Revision 22005](https://nucleartech.wiki/w/index.php?oldid=22005) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Industrial_Combustion_Engine&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Slot Industrial Combustion Engine.png](https://nucleartech.wiki/wiki/File:Slot_Industrial_Combustion_Engine.png) · Systemcombine · CC BY-SA 4.0
- [Gui combustion.png](https://nucleartech.wiki/wiki/File:Gui_combustion.png) · Systemcombine · CC BY-SA 4.0
