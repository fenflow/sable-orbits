---
navigation:
  title: "Petroleum processing"
  parent: sableorbits:hbm/index.md
  position: 230
item_ids:
  - hbm:machine_well
  - hbm:machine_pumpjack
  - hbm:machine_fracking_tower
  - hbm:oil_detector
  - hbm:ore_oil
  - hbm:ore_bedrock_oil
  - hbm:ore_oil_sand
  - hbm:machine_refinery
  - hbm:machine_fraction_tower
  - hbm:machine_vacuum_distill
  - hbm:machine_compressor
  - hbm:machine_compressor_compact
  - hbm:machine_catalytic_cracker
  - hbm:machine_catalytic_reformer
  - hbm:machine_hydrotreater
  - hbm:machine_coker
  - hbm:machine_flare
  - hbm:machine_pyrooven
  - hbm:machine_furnace_combination
---

# Petroleum processing

A refinery begins with crude oil, then makes fuels and chemical feedstock for larger machines. Design the plant as a sequence of separations, with storage or a useful destination for every product.

![Vacuum Oil Refinery](../figures/vacuum_oil_refinery.png)

## Finding oil

Right-click an Oil Reservoir Detector to check below your position. If it reports nearby oil, walk a tighter search pattern until it signals that a deposit is directly below you. Oily sand or dirt marks a different resource: bedrock oil, which requires a Fracking Tower. Mark those sites for later.

## Extracting oil

An Oil Derrick is the cheapest extractor for ordinary deposits. A Pumpjack is a more expensive replacement that draws oil faster and uses the deposit more efficiently. Set either machine over the reservoir and connect power and separate output paths for crude oil and natural gas. Keep the gas in storage for later processing, or burn it with a Flare Stack if it backs up the well.

A duct pipeline lets you move crude to the workshop while the source and destination are loaded. Carrying filled barrels or refining beside the well are practical alternatives at small scale.

<MachineRecipe id="hbm:assembly_machine/derrick" />

<MachineRecipe id="hbm:assembly_machine/pumpjack" />

## Basic refining

1. Put a [Heat Boiler](steam.md) on a heater and configure it with the identifier for the chosen crude. Route the hot feed to the Oil Refinery.
2. Power the refinery. Its four fluid outlets separate the feed into products such as light oil, naphtha, and petroleum gas. Crude processing can also generate sulfur in the solid output. Collect it manually or extract it at the central bottom block.
3. Set each Fractioning Tower with the identifier for one oil fraction. It splits the selected feed without HE or an extra reactant. Stacked towers share a vertical route: feed rises and the resulting fractions flow down.
4. Buffer all fluids before using them. Put early petroleum gas, oil tar and polymer aside for the chemical processes that expand the refinery.

<MachineRecipe id="hbm:assembly_machine/refinery" />

<Recipe id="hbm:machine_fraction_tower" fallbackText="" />

## Intermediate refining

### Catalytic Cracking Tower

Supply the input hydrocarbon and steam. Pipe the low-pressure exhaust into a [Cooling Tower or Condenser](steam.md) and return the resulting water to a boiler. The tower can break down natural gas into petroleum gas and other hydrocarbons, or process oil into cracked oil for another refining route. Save kerosene for [rocket operations](../space/launch-pad.md) and use other fractions for rubber, plastics, or power.

<MachineRecipe id="hbm:assembly_machine/crackingtower" />

### Hydraulic Fracking Tower

An indefinitely productive bedrock oil well uses this tower, fracking solution from the [Industrial Mixer](chemistry.md), and continual power. Compared with a Pumpjack, it runs more slowly and needs the additional input, so place a buffer between the extractor and the refinery.

<MachineRecipe id="hbm:assembly_machine/fracker" />

## Advanced refining

### Vacuum Refinery

Compress the suitable feed to **2 PU** with compressors and connect it to the Vacuum Refinery. Upstream recipes split the pressurized feed into four fluids without a solid byproduct. The wiki gives a 1 MHE buffer and a 200 kHE/s operating requirement. NTM Space also documents a route for Tektonic Crude.

<MachineRecipe id="hbm:assembly_machine/vaccumrefinery" />

<MachineRecipe id="hbm:assembly_machine/compressor" />

### Catalytic Reformer

Feed the reformer the fluid for the selected reaction and connect HE. Reformer routes help obtain reformate, reformate gas, and sulfuric acid from sour gas. Route the products to their own tanks. The sulfuric acid feeds the [Ore Acidizer](ore-processing.md) as well as further [chemistry](chemistry.md).

## Other processing pathways

The Hydrotreater opens desulfurized feed and high-grade fuel routes such as aviation fuel. A Coker Unit makes petroleum coke and coproducts from compatible oil streams using heat. Compare how many millibuckets each version needs per item. Your oil can deliver more value when split and consumed by several machines than when the unsplit stream is sent to a single burner.

[HBM's Nuclear Tech Wiki · Guide to Petroleum Processing](https://nucleartech.wiki/wiki/Guide%3A_Petroleum_Processing) · [Oil Refinery](https://nucleartech.wiki/wiki/Oil_Refinery) · [Fractioning Tower](https://nucleartech.wiki/wiki/Fractioning_Tower) · [Vacuum Refinery](https://nucleartech.wiki/wiki/Vacuum_Refinery)

Wiki image credits · [Vacuum Oil Refinery, uploaded by InstantNootles](https://nucleartech.wiki/wiki/File:Vacuum_Oil_Refinery.png)
