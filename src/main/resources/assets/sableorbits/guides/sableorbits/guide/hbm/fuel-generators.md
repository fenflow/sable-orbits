---
navigation:
  title: "Combustion engines and gas turbines"
  parent: sableorbits:hbm/index.md
  position: 190
item_ids:
  - hbm:machine_combustion_engine
  - hbm:machine_turbine_gas
  - hbm:piston_set_desh
  - hbm:piston_set_dura
  - hbm:piston_set_starmetal
  - hbm:piston_set_steel
---

# Combustion engines and gas turbines

![combustion](../figures/gui_combustion.png)

## Industrial Combustion Engine

The Industrial Combustion Engine burns fluids directly for HE. The wiki lists a fuel buffer of 24,000 mB and an electrical buffer of 2.5 MHE.

### Recipe

<MachineRecipe id="hbm:assembly_machine/combustiongen" />

### Usage

Configure the tank with a Fluid Identifier and add the fuel through a duct or container. Install a compatible piston set under the GUI slider, and set the burn rate. The slider steps through rates from zero to 6 mB/t in 0.2 mB/t increments. Switch the engine on only after providing an outlet for the generated HE.

| Piston set | Low | Medium | High | Aviation | Gaseous |
| --- | --- | --- | --- | --- | --- |
| Steel | 100% | 75% | 25% | 0% | 0% |
| High-Speed Steel | 50% | 100% | 90% | 50% | 0% |
| Desh | 0% | 50% | 100% | 75% | 0% |
| Starmetal | 50% | 75% | 100% | 90% | 50% |

### Power generation

Actual production combines the fuel's energy value, the slider setting and the piston efficiency. Choose a set for a supply that is already stable. A higher-tier piston set does not necessarily make low-grade fuel more effective.

## Combined Cycle Gas Turbine

### Crafting

<MachineRecipe id="hbm:assembly_machine/gasturbine" />

### Usage

The wiki documents a 100,000 mB fuel buffer and a separate 16,000 mB engine-lubricant buffer. Connect lubricant before startup. Select a manual throttle or enable **AUTO** to vary output with the network's energy demand and available fuel. The generator takes time to warm up.

The gas turbine handles gaseous fuel at 100% efficiency. Petroleum gas and reformate gas are good candidates from [oil processing](petroleum.md). An optional water feed lets the turbine produce Dense Steam as an extra output. Pipe that steam to a [suitable industrial turbine](steam.md) and provide a route for its exhaust. Mufflers can make the turbine easier to work around.

[HBM's Nuclear Tech Wiki · Industrial Combustion Engine](https://nucleartech.wiki/wiki/Industrial_Combustion_Engine) · [Combined Cycle Gas Turbine](https://nucleartech.wiki/wiki/Combined_Cycle_Gas_Turbine)

Wiki image credits · [combustion, uploaded by Systemcombine](https://nucleartech.wiki/wiki/File:Gui_combustion.png)
