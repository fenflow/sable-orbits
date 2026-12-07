---
navigation:
  title: "Early generators"
  parent: sableorbits:hbm/index.md
  position: 160
item_ids:
  - hbm:machine_wood_burner
  - hbm:machine_stirling
  - hbm:machine_stirling_steel
  - hbm:machine_diesel
---

# Early generators

Wood burning, Stirling generation and diesel generation are three practical starter routes to [HE](power.md). Choose based on the energy input you already produce and the average load the workshop needs.

![Wood-Burning Generator](../figures/machine_wood-burning_generator.png)

## Wood-Burning Generator

### Production

<Recipe id="hbm:machine_wood_burner" fallbackText="" />

### Usage

Load an accepted furnace fuel into the upper slot and turn on the generator. It converts fuel time into electrical energy and can collect ashes in the lower slot. Clear the ashes for continuous operation. Its 100 kHE internal buffer pauses additional burning when it fills. Logs last four times as long as their ordinary fuel value and wood lasts twice as long in the upstream reference.

Toggle the arrow below the switch for fluid burning. In that mode it can accept flammable factory byproducts directly. The wiki documents reduced efficiency for this cheaper fluid burner, making a dedicated liquid-fuel generator worthwhile for a large supply.

## Stirling Engine

Place the engine immediately above a Firebox, Heating Oven or Fluid Burner. The regular and heavy variants convert heat at 50% efficiency. Excess heat brings on an audible warning and can eject the large gear. Remove the heat source when it overspeeds and use lower-power fuel before reinstalling the retrieved gear.

| Model | Documented heat limit | HE at the limit |
| --- | --- | --- |
| Stirling Engine | 300 TU/t | 150 HE/t |
| Heavy Stirling Engine | 1,500 TU/t | 750 HE/t |
| Creative Stirling Engine | Uncapped | Converts heat at 100% |

Build both survival types at a tier-2 anvil.

<MachineRecipe id="hbm:anvil_construction/machine_stirling" />

<MachineRecipe id="hbm:anvil_construction/machine_stirling_steel" />

## Diesel Generator

### Crafting and usage

<MachineRecipe id="hbm:assembly_machine/dieselgen" />

Set a combustible liquid with a Fluid Identifier, fill from a duct or container, then enable the machine in its GUI or by redstone. It has a 16,000 mB fuel tank and a 50 kHE energy buffer. Switch it off when the network cannot accept more power, since the fuel burn can continue after the buffer fills.

| Fuel grade | Wiki conversion efficiency |
| --- | --- |
| Low | Unaccepted |
| Medium | 50% |
| High | 75% |
| Aviation | 10% |
| Gaseous | Unaccepted |

For larger assignments, see [Combustion Engines and Gas Turbines](fuel-generators.md).

[HBM's Nuclear Tech Wiki · Wood-Burning Generator](https://nucleartech.wiki/wiki/Wood-Burning_Generator) · [Stirling Engine](https://nucleartech.wiki/wiki/Stirling_Engine) · [Diesel Generator](https://nucleartech.wiki/wiki/Diesel_Generator)

Wiki image credits · [Wood-Burning Generator, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Machine_Wood-Burning_Generator.png)
