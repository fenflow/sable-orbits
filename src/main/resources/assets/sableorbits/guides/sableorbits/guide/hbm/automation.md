---
navigation:
  title: "Item automation"
  parent: sableorbits:hbm/index.md
  position: 210
item_ids:
  - hbm:conveyor
  - hbm:conveyor_chute
  - hbm:conveyor_double
  - hbm:conveyor_express
  - hbm:conveyor_lift
  - hbm:conveyor_triple
  - hbm:conveyor_wand_regular
  - hbm:conveyor_wand_express
  - hbm:conveyor_wand_double
  - hbm:conveyor_wand_triple
  - hbm:crane_boxer
  - hbm:crane_extractor
  - hbm:crane_grabber
  - hbm:crane_inserter
  - hbm:crane_partitioner
  - hbm:crane_router
  - hbm:crane_splitter
  - hbm:crane_unboxer
  - hbm:piston_inserter
  - hbm:pneumatic_tube
  - hbm:pneumatic_tube_paintable
  - hbm:pneumatic_storage_access
  - hbm:pneumatic_storage_clutter
  - hbm:pneumatic_storage_exporter
  - hbm:pneumatic_storage_importer
  - hbm:pneumatic_storage_mono
  - hbm:upgrade_ejector_1
  - hbm:upgrade_ejector_2
  - hbm:upgrade_ejector_3
  - hbm:upgrade_stack_1
  - hbm:upgrade_stack_2
  - hbm:upgrade_stack_3
  - hbm:screwdriver
  - hbm:screwdriver_desh
---

# Item automation

HBM machines can be linked with conveyor belts or compressed-air tubes. Choose a route that covers both the product and byproduct inventories before running the factory continuously.

![Conveyor types](../figures/conveyor_types.png)

## Conveyors

### Conveyor belts

Belts pick up dropped items and accept stock from an ejector. Set their direction and corners with a screwdriver. The yellow, red, purple and green versions are the standard, double-lane, triple-lane and express belts respectively. Additional lanes offer more connections for handling items from the sides. If there is no inserter or continuation at the far end, the item drops into the world.

<Recipe id="hbm:conveyor_wand_regular" fallbackText="" />

### Conveyor inserters and ejectors

An inserter pulls items off the belt into the neighboring inventory. An ejector draws stock from an adjacent inventory onto the belt. The ejector buffer has nine slots and supports speed and stack upgrades. The inserter buffer holds 21. When the destination and buffer fill, choose whether overflow drops out or is destroyed.

On the ejector, use the arrow to switch between allow-list and deny-list filters. The filter square records an example without consuming the item. A blank deny list allows everything through.

### Conveyor splitters and sorters

Put a splitter across a belt to fan one stream into two lanes. A sorter has six outlets and five filter positions per outlet. Assign the routes before feeding a mixed stream. A crate with several filtered ejectors can substitute for a sorter before Integrated Circuit Boards are available. Use lifts or chutes if the process has separate floors.

## Pneumatic tubes

Tubes send items between configured endpoints with compressed air. The ejecting endpoint takes the air feed. Other tube segments carry the items. The wiki lists 50 mB of air per dispatch and a throughput of one stack per quarter second when continuously supplied.

Right-click a tube with a screwdriver to cycle through nearby inventories and select the extraction port. Sneak-right-click to configure the insertion port. A tube block can have one of each. Start at 1 PU and raise air pressure when the endpoints are farther apart than that pressure tier allows. The distance check is between the endpoints, so detours through pipework do not require an increase by themselves.

Ejecting ports have a 15-slot filter, configurable redstone behavior, source-slot ordering, and a recipient rule such as round-robin or nearest first. A round-robin dispatch can distribute batches across a bank of identical machines. Change the source order if a constantly refilled first slot prevents other stock from moving.

### Pneumatic storage network

The access terminal searches and transfers items in connected storage. Clutter storage is suited to mixed items. Bulk storage is intended for large volumes of manually assigned item types. Supply pressurized air to the storage group and check that the terminal is within range. An importer deposits the items from its buffer. An exporter uses matching filter and output positions to keep a downstream line stocked.

## Material automation

A [large mining drill](mining-and-bedrock.md) can feed a continuous ore process from suitable bedrock deposits. A [fracking tower](petroleum.md) does the same for oil if supplied with fracking solution. Control everyday recipe lines with an [Automatic Crafting Table](autocrafting.md) or a [Combinator Funnel](combinator-funnel.md) for recipes made by filling the grid with a single ingredient.

[HBM's Nuclear Tech Wiki · Automation](https://nucleartech.wiki/wiki/Automation)

Wiki image credits · [Conveyor types, uploaded by IgnSomething](https://nucleartech.wiki/wiki/File:Conveyor_types.png)
