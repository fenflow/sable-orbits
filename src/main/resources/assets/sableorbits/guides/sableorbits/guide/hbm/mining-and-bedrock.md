---
navigation:
  title: Prospecting and the Large Mining Drill
  parent: sableorbits:hbm/index.md
  position: 800
item_ids:
  - hbm:survey_scanner
  - hbm:ore_density_scanner
  - hbm:machine_excavator
  - hbm:bedrock_ore_base
  - hbm:drillbit_steel
  - hbm:drillbit_steel_diamond
  - hbm:drillbit_hss
  - hbm:drillbit_hss_diamond
  - hbm:drillbit_desh
  - hbm:drillbit_desh_diamond
  - hbm:drillbit_tcalloy
  - hbm:drillbit_tcalloy_diamond
  - hbm:drillbit_ferro
  - hbm:drillbit_ferro_diamond
---

# Prospecting and the Large Mining Drill

The Large Mining Drill excavates down through ordinary rock and can keep mining when it reaches an exposed bedrock deposit. The correct location, drill bit, and collection system matter more than raw mining speed.

![Large Mining Drill GUI](../figures/large_mining_drill_gui.png)

## Locating a Deposit

Stand over the proposed shaft and use the Survey Scanner. Its result identifies deposits near that position, including oil, depth rock, and bedrock ore. The Bedrock Ore Density Scanner compares the ore families in a deposit. Read several nearby columns before choosing where to put a large drill.

<Recipe id="hbm:survey_scanner" fallbackText="" />

<Recipe id="hbm:ore_density_scanner" fallbackText="" />

## Crafting

Make the drill and an appropriate bit in the [Assembly Machine](assembly.md). The bit determines the usable mining tier and which special behaviors can operate. A diamond-equipped version can support functions that the ordinary bit lacks. Check the tooltip and compare the required hardness and options before supplying the bit.

## Usage

1. Place the machine above the scanned deposit, leaving room for its full structure.
2. Connect HE and extraction. Clear the shaft of equipment that must remain intact.
3. Insert the bit and engage **Toggle Drill**. The drill excavates downward in layers. If it stalls at depth rock, clear that layer with the appropriate [mining tool or charge](depth-ores.md).
4. When the drill reaches the bedrock deposit, check the fluid demand and the bit. Send the resulting feedstock to the [Bedrock Ore Processor](bedrock-ore.md).

| Menu control | What changes |
| --- | --- |
| Crusher | Processes qualifying ore into shredded output. |
| Walling | Places sandbags along the edge of the shaft. |
| Vein Miner | Lets a capable bit follow nearby ore beyond the shaft. |
| Silk Touch | Lets a capable bit preserve selected blocks. |

Plan output storage for the excavated rock as well as the eventual ore. The base drill bit makes slow progress on bedrock even with a steady HE feed.

[HBM's Nuclear Tech Wiki — Large Mining Drill](https://nucleartech.wiki/wiki/Large_Mining_Drill) · [Bedrock Ore](https://nucleartech.wiki/wiki/Bedrock_Ore)

Wiki image credits · [Large Mining Drill GUI, uploaded by AvrgVanadium](https://nucleartech.wiki/wiki/File:Large_Mining_Drill_GUI.png)
