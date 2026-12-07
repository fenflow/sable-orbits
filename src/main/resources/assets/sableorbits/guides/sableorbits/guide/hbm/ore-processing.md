---
navigation:
  title: "Ore processing"
  parent: sableorbits:hbm/index.md
  position: 70
item_ids:
  - hbm:machine_shredder
  - hbm:machine_centrifuge
  - hbm:machine_electric_furnace_off
  - hbm:machine_crystallizer
  - hbm:ore_rare
  - hbm:ore_rare_deepslate
  - hbm:ore_aluminium
  - hbm:ore_aluminium_deepslate
  - hbm:ore_tungsten
  - hbm:ore_tungsten_deepslate
  - hbm:ore_titanium
  - hbm:ore_titanium_deepslate
  - hbm:ore_lead
  - hbm:ore_lead_deepslate
---

# Ore processing

Ore can move through several different production routes. Compare the final yield and required machines before smelting all of a new ore.

![Shredder new](../figures/shredder_new.png)

## Shredder

### Crafting

Manufacture a separate pair of blades before powering the machine.

<MachineRecipe id="hbm:assembly_machine/shredder" />

### Usage

Spread stock among the nine input positions to make use of parallel processing. A cycle can process one item from each occupied compatible input and use one durability from each blade, so loading nine slots costs fewer cycles than loading one slot per item. Many early ores give two piles of powder, which can be smelted into two ingots.

Put random items in only if you want the generic scrap output. Scrap can be burned or compressed. Shredding diamonds, quartz or emeralds into powder calls for a flat [press stamp](presses.md) to compact them again. Furnace smelting cannot restore these gemstones.

<MachineRecipe id="hbm:shredder/crystal_iron" />

## Centrifuge

Give the Centrifuge supported ores or powders and enough space for every output. It can separate materials that the Shredder only renders into dust. Keep secondary outputs clear. A full coproduct slot can stop a line even when the main output has room.

<MachineRecipe id="hbm:assembly_machine/centrifuge" />

<MachineRecipe id="hbm:centrifuge/tag_ores_iron" />

## Ore Acidizer

### Crafting

<MachineRecipe id="hbm:assembly_machine/acidizer" />

### Operation

Select an applicable recipe and connect HE and the fluid that recipe requires. The wiki lists an 8,000 mB input tank and a 1 MHE power buffer. Time and fluid requirements depend on the recipe. Overdrive shortens the interaction and raises instantaneous power draw, while effectiveness can preserve the item input on some cycles. Check supported [upgrades](upgrades.md) before upgrading an automated line.

### Recipes

Grinding and smelting are straightforward ways to get useful ingots, but the Acidizer can crystallize many ores. Send the crystals to the [Electrolysis Machine](chemistry.md) for higher recovery. Acidizer uses also include converting a prepared Desh blend, recovering mercury from cinnabar or redstone, and processing borax into boron. Multiple acid and solvent paths are available for [bedrock ores](bedrock-ore.md).

## Next processing stage

Smelt compatible powders in an Electric Furnace, or send them to an [Electric Arc Furnace](arc-furnace.md) and cast the result in a foundry. A [Rock Mill](rock-mill.md) is useful for stone, gravel, and normal aggregate recipes that need no specialized ore machine.

[HBM's Nuclear Tech Wiki · Shredder](https://nucleartech.wiki/wiki/Shredder) · [Ore Acidizer](https://nucleartech.wiki/wiki/Ore_Acidizer) · [Pre-Nuclear Guide](https://nucleartech.wiki/wiki/Guide%3A_Pre-Nuclear)

Wiki image credits · [Shredder new, uploaded by IdkAName](https://nucleartech.wiki/wiki/File:Shredder_new.png)
