---
navigation:
  title: "Heat, boilers and steam"
  parent: sableorbits:hbm/index.md
  position: 170
item_ids:
  - hbm:heater_firebox
  - hbm:heater_oven
  - hbm:heater_oilburner
  - hbm:heater_electric
  - hbm:heater_heatex
  - hbm:heat_boiler
  - hbm:machine_industrial_boiler
  - hbm:machine_steam_engine
  - hbm:machine_large_turbine
  - hbm:machine_industrial_turbine
  - hbm:machine_chungus
  - hbm:machine_condenser
  - hbm:machine_condenser_powered
  - hbm:machine_tower_small
  - hbm:machine_tower_large
---

# Heat, boilers and steam

Heat is measured in thermal units (TU). A Firebox or Heating Oven burns solid fuel, a Fluid Burner consumes a compatible fuel, and an Electric Heater runs from HE. A Heat Exchanging Heater accepts hot fluids and passes their heat to the machine above. Match the exposed heating faces before filling either side.

![Boiler](../figures/machine_boiler.png)

## Boiler and industrial boiler

The basic Heat Boiler has a 16,000 mB input tank. The Industrial Boiler extends it to 64,000 mB and can stop when the output is full. Output capacity depends on how much the fluid expands during heating.

Place the boiler over an active heat source and configure the input with a Fluid Identifier. It can boil water for steam, heat crude oil for the [refinery](petroleum.md), or increase steam density using the appropriate recipe. Connect an output duct and a receiver before starting. The basic boiler can burst if its output backs up. The industrial model avoids that overpressure failure.

<MachineRecipe id="hbm:anvil_construction/heat_boiler" />

<MachineRecipe id="hbm:anvil_construction/machine_industrial_boiler" />

## Production and types of steam

The basic water-to-steam conversion expands 1 mB of water into 100 mB of steam. More heating compresses the fluid into denser grades. Fluid Identifiers matter because each grade is a separate fluid.

| Grade | How to obtain or use it |
| --- | --- |
| Steam | Boil water, then feed it to an engine or turbine |
| Dense Steam | Heat 10 mB of steam for 1 mB of dense steam |
| Super Dense Steam | Heat 10 mB of dense steam for 1 mB of super dense steam. Also available as direct output of some reactors |
| Ultra Dense Steam | Heat 10 mB of super dense steam for 1 mB of ultra dense steam |
| Low-Pressure Steam | Final turbine exhaust. Send it to a condenser or cooling tower |

## Steam engines and turbines

Use the capacity and compression setting that matches the feed. The early Steam Engine accepts regular steam and is rated at 85% efficiency.

Industrial turbines use a lever to select a grade. They can step high-grade steam down through several machines, producing HE at each expansion. The volume available to the next stage is larger, so match the ports and use a sufficiently large exhaust path. The Leviathan handles much larger throughput at lower efficiency.

<MachineRecipe id="hbm:anvil_construction/machine_steam_engine" />

<MachineRecipe id="hbm:assembly_machine/iturbine" />

## Condensers and cooling towers

Pipe only the final low-pressure exhaust into a condenser or cooling tower. In that stage, 1 mB of low-pressure steam gives 1 mB of water. Adjacent cooling towers can share their inputs and outputs. Auxiliary and large cooling towers improve throughput when a single condenser cannot keep up. A powered condenser may need makeup water for losses.

<Recipe id="hbm:machine_condenser" fallbackText="" />

For orbital use, check the [NTM Space radiators](../space/steam-radiator.md) before relying on a surface cooling setup.

[HBM's Nuclear Tech Wiki · Boiler](https://nucleartech.wiki/wiki/Boiler) · [Steam](https://nucleartech.wiki/wiki/Steam) · [Steam Turbines](https://nucleartech.wiki/wiki/Steam_Turbines) · [Cooling Towers and Condenser](https://nucleartech.wiki/wiki/Cooling_Towers_and_Condenser)

Wiki image credits · [Boiler, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Machine_Boiler.png)
