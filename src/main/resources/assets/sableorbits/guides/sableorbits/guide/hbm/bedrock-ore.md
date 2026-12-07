---
navigation:
  title: "Bedrock ore"
  parent: sableorbits:hbm/index.md
  position: 80
item_ids:
  - hbm:ore_bedrock_block
  - hbm:machine_ore_slopper
---

# Bedrock Ore

Bedrock ore is renewable feedstock extracted from deposits below depth rock. The deposit supplies a mixture of ore families. Surveying two locations can show very different ratios, so sample a deposit before building a line for a particular material.

![Bedrock Ore](../figures/bedrock_ore.png)

## Locating

Use the Survey Scanner to identify the deposit under nearby surface coordinates. Use a Bedrock Ore Density Scanner to check its composition. A depth-scanning satellite can reveal locations from farther away. [Prospecting and the Large Mining Drill](mining-and-bedrock.md) describes the ground equipment.

## Raw Bedrock Ore

### Extraction

Clear any intervening [depth rock](depth-ores.md), then lower the Large Mining Drill until it reaches the deposit. Supply the correct drill bit and any fluid shown for the deposit. The drill can keep extracting without exhausting the bedrock ore.

### Processing

| Step | Machine or material | Purpose |
| --- | --- | --- |
| Slopping | Bedrock Ore Processor, water, and HE | Divide the raw input into light metal, heavy metal, rare earth, actinide, non-metal, and crystalline fractions. |
| Centrifuging | Centrifuge | Separate a fraction into products and a possible feed for further refining. |
| Washing | Ore Acidizer and a listed solvent | Change the output and improve recovery before another processing step. |
| Roasting | Supported thermal machine and matching input | Recover other material by following the recipe for that fraction. |
| Crumbs | Recipe-dependent secondary products | Check each secondary product for later extraction or disposal. |
| Shredding | Shredder | Select it when the tracked material has a useful crushing recipe. |

The Bedrock Ore Processor is also called an ore slopper. Supply water and HE, then route the fractions to separate buffers. The ore slop byproduct is useful on its own. The wiki lists electrolyzer products such as mercury, niter, limestone dust, and sulfur. Use the current recipe viewer to choose the solvent and number of processing stages.

## Individual Bedrock Ores

The wiki also describes a legacy mode with separate ore blocks, tiers, fluids, and processing recipes. Identify the actual material coming from the drill before planning a legacy processing line. Continuum's raw fractions have their own recipes.

[HBM's Nuclear Tech Wiki — Bedrock Ore](https://nucleartech.wiki/wiki/Bedrock_Ore) · [Bedrock Ore Processor](https://nucleartech.wiki/wiki/Bedrock_Ore_Processor)

Wiki image credits · [Bedrock Ore, uploaded by Halaybasi](https://nucleartech.wiki/wiki/File:Bedrock_Ore.png)
