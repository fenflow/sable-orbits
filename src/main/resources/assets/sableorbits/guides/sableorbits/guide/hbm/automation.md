---
navigation:
  title: "Automation"
  parent: sableorbits:hbm/index.md
  position: 210
item_ids:
  - hbm:conveyor
  - hbm:conveyor_chute
  - hbm:conveyor_double
  - hbm:conveyor_express
  - hbm:conveyor_lift
  - hbm:conveyor_triple
  - hbm:conveyor_wand_double
  - hbm:conveyor_wand_express
  - hbm:conveyor_wand_regular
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
  - hbm:pneumatic_storage_access
  - hbm:pneumatic_storage_clutter
  - hbm:pneumatic_storage_exporter
  - hbm:pneumatic_storage_importer
  - hbm:pneumatic_storage_mono
  - hbm:pneumatic_tube
  - hbm:pneumatic_tube_paintable
  - hbm:screwdriver_desh
  - hbm:upgrade_ejector_1
  - hbm:upgrade_ejector_2
  - hbm:upgrade_ejector_3
  - hbm:upgrade_stack_1
  - hbm:upgrade_stack_2
  - hbm:upgrade_stack_3
---

# Automation

This page contains information about blocks and machines that are used to automate production.

## Conveyors

Conveyors provide the simplest way of moving items around. There are multiple blocks that can interface with machines as well as items moving along conveyor belts. Belts are cheap, but require some setup, and items move at a relatively slow speed.

### Conveyor Belts

<WikiImage file="Q29udmV5b3JfdHlwZXMucG5n" />

One-Lane, Double-Lane and Triple-Lane Conveyor Belts, with Conveyor Ejectors pointed to all possible inputs.

**Conveyor Belts** are blocks used to transport items. They can pick up dropped items or items from conveyor ejectors. Conveyor inserters can take items from conveyor belts. If there are no conveyor inserters present, the item will be dropped at the end of the conveyor belt line.

Conveyor belts have 4 different types: standard conveyor belts (yellow) , double-lane conveyor belts (red), triple-Lane conveyor belts (purple) and express conveyor belts (green). Items do not collide with each other on conveyor belts, therefore they do not have an inherent throughput limit, meaning that multi-lane belts are only useful either for aesthetic purposes or when using conveyor grabbers.

There are three different recipes for crafting conveyor belts:

<Recipe id="hbm:conveyor_wand_regular" />

<Recipe id="hbm:conveyor_wand_regular_1" />

<Recipe id="hbm:conveyor_wand_regular_rubber" />

Double-lane and triple-lane conveyor belts are upgrades of normal conveyor belts (they are crafted normal/double belts and iron/steel plates). They can take inputs from multiple sides.

 Crafting Table

Express Conveyor Belts are faster versions of normal conveyor belts. They are crafted with normal conveyor belts and [engine lubricant](../fluids/engine-lubricant.md).

 Crafting Table

Belts are directly inspired by [Factorio](https://wiki.factorio.com/).

### Conveyor Inserters/Ejectors

<WikiImage file="RWplY3Rvcl9HVUkucG5n" />

GUI for a Conveyor Ejector.

<WikiImage file="RWplY3Rvcl9hbmRfaW5zZXJ0ZXIucG5n" />

Conveyor Ejector (left) and Conveyor Inserter (right).

**Conveyor Inserters** are blocks that take items from conveyor belts and outputs them into a storage space. Conveyor ejectors are the opposite; they take items from storage and place them onto conveyor belts.

Conveyor inserters have 21 storage slots, but ejectors have only nine. However, ejectors can be upgraded with ejection speed and stack ejection upgrades, up to level 3. Inserters have an option to destroy surplus items if the input buffer has run full, otherwise the items that can neither be inserted in the target nor the inserter's buffer is simply dropped.

The ejector has a whitelist/blacklist system (the default mode is blacklist with no restrictions - this means that everything will go through). Rick-clicking the white arrow will toggle between whitelist and blacklist. An item can be added to the blacklist/whitelist by "depositing" it into the blue inventory square - the item will not be consumed, however.

Conveyor Ejector recipes:

 Crafting Table

Conveyor Inserter recipes:

 Crafting Table

### Conveyor Splitter

<WikiImage file="U3BsaXR0ZXIucG5n" />

Basic Splitter setup. For Example, putting a stack of blocks inside the starting crate will result in 32 blocks being in each crate at the end.

The **Conveyor Splitter** is a type of conveyor belt that splits items evenly onto 2 lanes.

**Important**: Ejectors will simply place items onto whatever conveyor belt is in front of them. If an ejector is placed facing a splitter with no other belts between them, the ejector will place the items onto the splitter's output belt, meaning it will skip the splitting section entirely.

It's crafted with 6 steel ingots, 2 pneumatic pistons and a [vacuum tube](electronics.md).

<Recipe id="hbm:crane_splitter" />

The splitter can be used to split a belt's output into 2 lanes, or create belt balancers, setups that balance out imbalanced lanes to prevent clogging.

Splitters are also taken directly from [Factorio](https://wiki.factorio.com/). For information about belt balancers, see [Balancer Mechanics](https://wiki.factorio.com/Balancer_mechanics).

### Conveyor Sorters

<WikiImage file="U29ydGVyX0dVSS5wbmc" />

The GUI of a conveyor sorter.

<WikiImage file="Q29udmV5b3JfU29ydGVyX1NldHVwLnBuZw" />

A typical setup of a conveyor sorter. Especially useful with centrifuges.

**Conveyor Sorters** are blocks that can sort various items to a specific conveyor belt. They do not have a buffer and simple move items to connected conveyor belts based on their filter options, therefore they can sort items as quickly as they receive them.

The sorter has six outputs with five slots each, making it able to route multiple items to one belt. The outputs have three modes:

- Whitelist, where it routes if the item matches with the filter
- Blacklist, where it route if the item does not match with the filter
- Wildcard, if the item doesn't match with any of the filters.

<Recipe id="hbm:crane_router" />

The sorter requires [integrated circuits](electronics.md#integrated-circuit-board) to make, meaning [silicon](silicon.md) and therefore an [electric arc furnace](arc-furnace.md) are required. If the sorter is unavailable, a simple inserter inserting into a crate with multiple filtered ejectors can act as a substitute, although this way, sorting speed is limited by the ejectors.

## Pneumatic Tubes

<WikiImage file="UG5ldW1hdGljX1R1YmVfU2V0dXAucG5n" />

Basic setup for pneumatic tubes. Requires an air intake, compressor and a connection to the pneumatic line.

<WikiImage file="UGVudWFtdGljX1R1YmVfR1VJLnBuZw" />

The GUI of the pneumatic tube, which is set to output (red arrow) and connected to the compressor. Left to right: Air gauge, compressor and redstone setting; filter slots with black/whitelist toggle; receiving container order and sending slot order.

**Pneumatic Tubes** provide an alternate way of moving items. The tubes behave more like cables or fluid ducts, sending items instantly, instead of relying on slow moving entities. They also require less setup for the connections themselves, while conveyor belts have a minimum distance of three blocks (ejector, belt, inserter), a pneumatic tube can eject and insert within one single block.

Pneumatic tubes do come with their downsides, though. They are way more expensive, require power in the form of [compressed air](../fluids/compressed-air.md) to work, and while their base speed (one stack per 0.25 seconds) is substantially faster than an ejector, it cannot be upgraded, making it slower than a fully upgraded conveyor ejector.

Like conveyors, pneumatic tubes have multiple recipes with different efficiencies:

<Recipe id="hbm:pneumatic_tube" />

<Recipe id="hbm:pneumatic_tube_welded" />

Pneumatic tubes also have paintable and anchor forms. These have their own crafting recipes:

<Recipe id="hbm:pneumatic_tube_paintable" />

<Recipe id="hbm:pipe_anchor_pneumatic" />

Pneumatic tubes need compressed air to work. Per operation, they will use up 50mB, if constantly busy, they will use 200mB per second. Air has to be connected to the ejecting part of the tube, fluid pipes will not connect to any other part of the pneumatic line. The air needs to be pressurized, starting at 1 PU, meaning to use pneumatic tubes, at least one [compressor](compressor.md) is necessary. Compression levels have different range limits, so depending on how the tubes are used, multiple compressors may be required:

- 1 PU: 10m
- 2 PU: 25m
- 3 PU: 100m
- 4 PU: 250m
- 5 PU: 1000m

Note that the range limits apply to the direct distance from the source tube to the receiving block, the actual length of the entire line doesn't matter. A tube that forms a 500m wide loop with the sending and receiving blocks right next to each other can be powered with just 1 PU.

Pneumatic tubes can have their redstone behavior configured. By default, ejecting tubes will be disabled by redstone, but this an be inverted, making them only work if redstone is supplied.

The ejecting tubes have 15 filter slots which work identically to the conveyor ejectors. Each filter option can be configured which trait to filter by (item, item+meta, ore dictionary names, bedrock ore grade) and the entire filter grid can be either set to blacklist or whitelist. Without configuring anything, the tube is set to blacklist with no filter, therefore allowing all items to pass.

Ejecting tubes have two additional settings, one allows to configure the order of recipients (round robin, sorted by distance, or random), and the other the order of slots to access when pulling items from the source (first item in grid, last item in grid or random slot). For most direct 1:1 connections, neither option really matters. Recipient order may be beneficial when sending items to an array of machines, effectively splitting the amount of sent items fairly. Source order may matter in certain edge cases, for example if a slot in a crate with mixed contents is constantly being replenished, the ejecting tube will only ever access that one slot, not sending any of the other items, in which case random slot order may be preferred.

Tubes will not connect to containers automatically, they need to be configured to connect. Right-clicking a tube with a screwdriver will cycle through all neighboring containers and place an ejector port. Shift right-clicking will do the same but for an inserter port. A single pneumatic tube block can have both an ejector and inserter port at the same time, however there can only ever be one port of a type on the same block.

All these traits and settings make pneumatic tubes very powerful and useful in cases where conveyor belts wouldn't really work, both on super short distances (i.e. single-block) and very long distances (hundreds of blocks), at the cost of requiring a source of compressed air, and not having direct sorting options. Indeed, it is often best to combine the use of tubes and belts, with the tubes connecting outposts (processing plants or bedrock ore mines) with a factory, which then ejects the received items onto a conveyor belt for proper sorting.

### Pneumatic Storage Network (PSN)

<WikiImage file="RXhhbXBsZV9QU05fc2V0dXAucG5n" />

A small showcase of the PSN components (excluding the importer). Note the connections to the storages and the pneumatic tube going from the exporter to the dispenser without a separate connection.

*Note: All PSN blocks are currently uncraftable as they are still being tested.*

The pneumatic storage network is a centralized storage, connected using pneumatic tubes. It is similar to content added from other mods such as *Applied Energistics 2*. It consists of access terminals, 2 storage types, and I/O blocks. All pneumatic storage blocks act as passthroughs for the pneumatic tubes. Pneumatic tubes can handle both running a storage network and standard item transfer at the same time; separate networks for these two tasks are not required.

#### Access Terminal

<ItemImage id="hbm:pneumatic_storage_access" />

The access terminal. It has a white grid on a black surface not visible in this photo.

<WikiImage file="UFNOX0FjY2Vzc19UZXJtaW5hbF9VSS5wbmc" />

An example of the UI of the access terminal.

The access terminal is the central site to access all storages, allowing items to be inserted and removed from it using the UI. It does not require any compressed air itself. There is a search bar at the bottom which allows for filtering by the items' localized names, alongside a scrollbar on the right which allows scrolling through the list of items. There are 6 settings to the left of the UI. The first 4 control sorting, with the options being amount, item ID, name and internal name. The next two, which are orange, allow focusing the search when opening the UI and allowing the search bar to check against tooltips in addition to searching names.

#### Storages

<ItemImage id="hbm:pneumatic_storage_clutter" />

A clutter storage.

<ItemImage id="hbm:pneumatic_storage_mono" />

A bulk storage.

Storages are the part of the PSN that stores items. They must be connected to compressed air, though storages can pass compressed air through eachother, meaning that a large wall of storages only requires 1 connection point. The compression level of each storage must be set manually. The compression level determines the range of the storage, using the same distances as for regular pneumatic tubes. If a storage is too far, it will not be recognized by the access terminal or exporters. There are 2 types of storage:

Clutter storages are standard containers. They hold the same amount of stacks as a steel crate, and therefore are great for items that are not stored in large volumes.

Bulk storages are similar to [mass storage units](mass-storage-unit.md). A bulk storage can hold 100,000 of 3 different types of items. Item types must be manually assigned. This makes it equivalent to 3 desh-tier mass storage units. Bulk storages are great for items produced in large scale.

Access terminals and importers will prioritize putting items in bulk storages rather than clutter storages.

##### Importers

<ItemImage id="hbm:pneumatic_storage_importer" />

An importer.

Importers allow for automatically receiving items and putting them into a pneumatic storage network. Any items within their 9 slots will be put into the PSN if possible. This is useful for automation, allowing large factories to deposit their outputs directly into the network. Importers act as inventories, therefore requiring inserters or pneumatic tubes to insert items.

#### Exporters

<ItemImage id="hbm:pneumatic_storage_exporter" />

An exporter.

Exporters are the most complicated block in the pneumatic storage system. They have 2 sets of 9 slots, the one on the left being blue and the one on the right being gray. The blue slots, or filters, are where items (and their quantities) can be set for export. Setting an item for export will allow exporting items directly from the PSN into the gray slots (outputs). Exporters act as inventories, therefore requiring ejectors or pneumatic tubes to remove their outputs. Only the slots assigned to that item will be used (as in, if an item is configured on the first filter, only the first output will fill up with that item). There are also 3 different settings. These are:

- Request mode, which can either be "By request" or "Continuous". The first option means that it will only export when an [RoR](radio-controls.md) signal is given (more on this later). Continuous means that it will export whenever possible. The "By request" setting is able to make the exporters analogous to the ME interfaces from the *Applied Energistics 2* mod.
- Request type, which can be "As much as possible", "Only full stacks", or "Only full requests". The first setting means that the exporter will export however much it can, up to the quantity set in the filters. The second setting means that the exporter will not export an item if there isn't enough to fulfill the quantity set in the filter, though it will still export the rest of the items if they are in a high enough quantity. The last option means that if any item is not in a high enough quantity to fulfill the conditions in the filters, nothing will be exported at all.
- Filter type, which can either be "Manually configured" or "RoR configured". The first option means that a player can click items into the filters to set them, while the second option means that it is to be configured by RoR (more on this later). Changing this setting will still save the RoR configuration. When the RoR configuration mode is in place, the filters will appear gray, and their settings cannot be seen there. Instead, the settings of filters are seen by hovering over the filter type setting.

Exporters have several commands that can be used by a [redstone-over-radio](radio-controls.md) controller:

Available [Redstone-over-Radio](radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `request` | Makes the exporter export if the request mode is "By request" |
| `requestslot!slot` | Makes the exporter export a specific slot if the request mode is "By request". Slots are numbered 1-9. |
| `checkavailability!itemid:itemmeta:returnchannel` | Checks if a specific item is available in the exporter's accessible storages. The item ID is numeric. The number of that item available is sent in the specified return channel. |
| `setfilter!slot:itemid:itemmeta:amount` | Changes a filter, assuming the filter type is "RoR configured". Slots are numbered 1-9, and the item ID is numeric. If the amount is over 64, the command will be ignored. All fields are required. |
| `setcontinuous!on/off` | Changes the request mode to be either "Continuous" or "By request". |

Exporters are very useful. They can provide resources to processing lines continuously, or, with the support of the [AUTOCAL](autocal.md) or the [*Opencomputers*](https://nucleartech.wiki/wiki/OpenComputers_Integration) mod, they can be made into stock control systems that automatically craft if the quantity of a specific resource is below a threshold. It is also theoretically possible to make full on-demand autocrafting which orders any missing materials for a request, however this would require very complicated AUTOCAL or *OpenComputers* scripts.

## Drones

*See: [Drones](https://nucleartech.wiki/wiki/Drones)*

## Material Automation

Producing vast quantities of materials is vital during the mid- to late-game, in order to produce the incredibly advanced and complex machines in the mod's progression. Automation is thus crucial to exploit the infinitely renewable resources available in the world, including [bedrock ores](bedrock-ore.md) and [bedrock oil](fracking-tower.md).

These machines are useful for extracting the two aforementioned materials indefinitely and automatically:

- The [large mining drill](mining-and-bedrock.md), which, when provided with the appropriate drill-bit and fluid, can mine bedrock ore. This takes several minutes without upgrades.
- The [hydraulic fracking tower](fracking-tower.md), which, when provided with [fracking solution](../fluids/fracking-solution.md), can extract [crude oil](../fluids/crude-oil.md) from bedrock oil.

## Wiki attribution

[Automation](https://nucleartech.wiki/wiki/Automation) · [Revision 25007](https://nucleartech.wiki/w/index.php?oldid=25007) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Automation&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Conveyor types.png](https://nucleartech.wiki/wiki/File:Conveyor_types.png) · IgnSomething · CC BY-SA 4.0
- [Ejector GUI.png](https://nucleartech.wiki/wiki/File:Ejector_GUI.png) · IgnSomething · CC BY-SA 4.0
- [Ejector and inserter.png](https://nucleartech.wiki/wiki/File:Ejector_and_inserter.png) · IgnSomething · CC BY-SA 4.0
- [Splitter.png](https://nucleartech.wiki/wiki/File:Splitter.png) · IgnSomething · CC BY-SA 4.0
- [Sorter GUI.png](https://nucleartech.wiki/wiki/File:Sorter_GUI.png) · Systemcombine · CC BY-SA 4.0
- [Conveyor Sorter Setup.png](https://nucleartech.wiki/wiki/File:Conveyor_Sorter_Setup.png) · Systemcombine · CC BY-SA 4.0
- [Pneumatic Tube Setup.png](https://nucleartech.wiki/wiki/File:Pneumatic_Tube_Setup.png) · HbMinecraft · CC BY-SA 4.0
- [Penuamtic Tube GUI.png](https://nucleartech.wiki/wiki/File:Penuamtic_Tube_GUI.png) · HbMinecraft · CC BY-SA 4.0
- [Example PSN setup.png](https://nucleartech.wiki/wiki/File:Example_PSN_setup.png) · Alurgix · CC BY-SA 4.0
- [Block Pneumatic Storage Network - Access Terminal.png](https://nucleartech.wiki/wiki/File:Block_Pneumatic_Storage_Network_-_Access_Terminal.png) · Alurgix · CC BY-SA 4.0
- [PSN Access Terminal UI.png](https://nucleartech.wiki/wiki/File:PSN_Access_Terminal_UI.png) · Alurgix · CC BY-SA 4.0
- [Block Pneumatic Storage Network - Clutter Storage.png](https://nucleartech.wiki/wiki/File:Block_Pneumatic_Storage_Network_-_Clutter_Storage.png) · Alurgix · CC BY-SA 4.0
- [Block Pneumatic Storage Network - Bulk Storage.png](https://nucleartech.wiki/wiki/File:Block_Pneumatic_Storage_Network_-_Bulk_Storage.png) · Alurgix · CC BY-SA 4.0
- [Block Pneumatic Storage Network - Importer.png](https://nucleartech.wiki/wiki/File:Block_Pneumatic_Storage_Network_-_Importer.png) · Alurgix · CC BY-SA 4.0
- [Block Pneumatic Storage Network - Exporter.png](https://nucleartech.wiki/wiki/File:Block_Pneumatic_Storage_Network_-_Exporter.png) · Alurgix · CC BY-SA 4.0
