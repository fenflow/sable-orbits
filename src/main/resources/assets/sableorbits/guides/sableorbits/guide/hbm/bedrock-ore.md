---
navigation:
  title: "Bedrock Ore"
  parent: sableorbits:hbm/index.md
  position: 80
item_ids:
  - hbm:bedrock_ore_base
  - hbm:ore_bedrock_block
---

# Bedrock Ore

|  |  |
| --- | --- |
| <WikiCellImage file="SW5nb3RfYWR2YW5jZWRfYWxsb3kucG5n" width="35" height="35" /> | **This page contains outdated information, but the outdated information has not been specified.** It should be updated and/or refactored as soon as possible; click here to do so. |

Bedrock ores are a type of special ore added in version `1.0.27X3991`. This was later further improved upon in a rework that streamlined processing in version `1.0.27X5012`

<WikiImage file="QmVkcm9ja19PcmUucG5n" />

Raw bedrock ore. The "Tier" of the bedrock ore only matters if the legacy bedrock ores are activated.

They appear in the bedrock layer, directly under a [depth ore](depth-ores.md) vein and are capable of providing infinite resources, with the amount depending on how it is processed.

## Locating

The easiest way to find a vein is to use a **survey scanner** (hand-held item). It will show the type of ore directly under the player in a small **radius**. It can also be found using a satellite with the [depth-resource scanning module](../space/satellites.md) (neutrino lens). Note that the satellite will only show where the bedrock ore is located, not the type. Bedrock ore will be raw, which contains many types of ore that can be separated and processed into fragments. A **bedrock ore density scanner** can reveal the relative densities of ores contained within the raw bedrock.

<WikiImage file="QmVkcm9ja19PcmVfRGVuc2l0eV9TY2FubmVyLnBuZw" />

Bedrock ore density scanner.

Crafting the survey scanner and bedrock ore density scanner can both be done in a crafting table:

<Recipe id="hbm:ore_density_scanner" />

<Recipe id="hbm:survey_scanner" />

Bedrock ore can also be located with the much more expensive [neutrino lens](armor-attachments.md).

## Raw Bedrock Ore

### Extraction

Bedrock ores cannot be obtained by hand nor explosives, but need a [large mining drill](mining-and-bedrock.md) to be extracted. The bedrock ore itself will be located under depth rock, requiring mining charges to expose them for drilling. Once exposed and the drill is operating on the bedrock, it'll take around 5 minutes (assuming no speed upgrades and a steel drill bit) to extract one raw bedrock ore.

### Processing

Bedrock ore processing at a glance may appear quite confusing, but the complexity is far more manageable than it may first appear since there are patterns in its processing. Importantly, all types of ore share the exact same extraction processes, meaning all different ore types can be sent through the same machines to get material outputs, saving on duplicating complex and expensive setups.

See the processing diagram at the end of this section for a visual representation of the step descriptions below.

#### Slopping

The first step to processing raw bedrock ore straight out of the ground is to run it through a [bedrock ore processor](bedrock-ore-processor.md) (also known as the "ore slopper"). This will split the raw ore into general types, with amounts depending on the location the ore was extracted and any effectiveness [upgrades](upgrades.md). These types are:

- Light Metal - common metals including iron/copper
- Heavy Metal - heavier metals including tungsten/lead
- Rare Earth - rare earth metals including cobalt/boron
- Actinide - radioactive heavy metals including uranium/thorium
- Non-Metal - non-metallic ores including coal/sulfur
- Crystalline - crystals including redstone/cinnabar

#### Centrifuging

All ores must be processed in a [centrifuge](centrifuge.md) in order to extract products from them. The first stage of centrifuging will produce a second stage of ore which can either be centrifuged again to immediately get primary products and finish processing, or can be washed with solvents to acquire useful byproducts.

#### Washing

Ores can be washed to increase the number of primary products and even add useful additional byproducts. Washing is done in [ore acidizers](ore-acidizer.md) with different fluids.

Ores straight out of the ore processor (before initial centrifuging) can be washed with [water](../fluids/water.md) to immediately duplicate all products, making it a very desirable first step.

After the first centrifuging stage, ores can be washed with various fluids to increase primary products or add byproducts, these include:

- [Sulfuric Acid](../fluids/sulfuric-acid.md) - adds the first tier of byproducts to the outputs
- [Solvent](../fluids/solvent.md) - adds the second tier of byproducts
- [High-Performance Solvent](../fluids/high-performance-solvent.md) - adds the final tier of byproducts
- [Liquid Hydrogen](../fluids/liquid-hydrogen.md) - increases the yield of the first primary product
- [Chlorine Gas](../fluids/chlorine-gas.md) - increases the yield of the second primary product

Note that processing with higher tier solvents will produce lower tier products as well, meaning processing with HPS will provide all available byproducts. Ores processed with lower tier solvents can be processed again with higher tiers to further increase yields, doubling outputs each time!

#### Roasting

Most ore processing stages can be passed through a combination oven or a pyrolysis oven to produce [vitriol](../fluids/vitriol.md). The ore itself will not be affected by this process - yielding the same outputs whether or not the ore is roasted - so this can be done to add bonus byproducts (from processing the vitriol) effectively for free.

#### Crumbs

Some steps will produce crumbs which can be further processed into more primary outputs in an [arc furnace](arc-furnace.md) or [electrolyzer](electrolysis-machine.md), or combined into a full stack of 64 and washed with nitric acid to produce more unprocessed ore, which can be passed back into the system to yield *even more* ores.

#### Shredding

All ores at any stage can be shredded to produce gravel.

### Processing Diagram

<WikiImage file="QmVkcm9ja19vcmVfY2hhcnRfc21hbGwucG5n" />

Click to enlarge

## Individual Bedrock Ores (Legacy)

*These individual legacy ores are from version* `1.0.27_X5012` *and prior, and can be reinstated by setting* `2.NB_newBedrockOres` *to false in* `hbm.cfg`*. This is also the case in [NTM: Space](../space/ntm-space.md). Please see above for the current system.*

### Extraction

The individual ores are extracted in the same way as the raw bedrock ore, using a [large mining drill](mining-and-bedrock.md).

Every type of bedrock ores are categorized in different tier, each one needing a different drillbit tier and/or different type of acid.

Once the needed material is supplied and the drill reaches bedrock, it will start mining that ore infinitely, which is especially advantageous for rare ores.

#### Tiers

| Tier | Ore | Minimum Drillbit | Acid |
| --- | --- | --- | --- |
| Tier 1 | <WikiCellImage item="hbm:powder_coltan_ore" /> [Coltan](coltan.md) | [Steel](steel.md) | - |
|  | <WikiCellImage file="U2xvdF9Db3BwZXJfQmVkcm9ja19PcmUucG5n" width="20" height="20" /> [Copper](copper.md) |  |  |
|  | <WikiCellImage item="minecraft:coal" /> Coal |  |  |
|  | <WikiCellImage item="minecraft:emerald" /> Emerald |  |  |
|  | <WikiCellImage item="hbm:stone_resource_bauxite" /> [Bauxite](ore-caves.md) |  |  |
|  | <WikiCellImage file="U2xvdF9Hb2xkX0JlZHJvY2tfT3JlLnBuZw" width="20" height="20" /> Gold |  |  |
|  | <WikiCellImage file="U2xvdF9GbHVvcml0ZV9CZWRyb2NrX09yZS5wbmc" width="20" height="20" /> [Fluorite](fluorite.md) |  |  |
|  | <WikiCellImage item="minecraft:redstone" /> Redstone |  |  |
|  | <WikiCellImage file="U2xvdF9Jcm9uX0JlZHJvY2tfT3JlLnBuZw" width="20" height="20" /> Iron |  |  |
| Tier 2 | <WikiCellImage file="U2xvdF9Bc2Jlc3Rvc19CZWRyb2NrX09yZS5wbmc" width="20" height="20" /> [Asbestos](asbestos.md) | [High-Speed Steel](high-speed-steel.md) | - |
|  | <WikiCellImage file="U2xvdF9OaW9iaXVtX0JlZHJvY2tfT3JlLnBuZw" width="20" height="20" /> [Niobium](rare-earth-elements.md#niobium) |  | [Hydrogen Peroxide](../fluids/hydrogen-peroxide.md) (500 mB) |
|  | <WikiCellImage item="hbm:niter" /> [Niter](niter.md) |  | [Hydrogen Peroxide](../fluids/hydrogen-peroxide.md) (500 mB) |
|  | <WikiCellImage file="U2xvdF9UaXRhbml1bV9CZWRyb2NrX09yZS5wbmc" width="20" height="20" /> [Titanium](titanium.md) |  | [Sulfuric Acid](../fluids/sulfuric-acid.md) (500 mB) |
|  | <WikiCellImage file="U2xvdF9UdW5nc3Rlbl9CZWRyb2NrX09yZS5wbmc" width="20" height="20" /> [Tungsten](tungsten.md) |  | [Hydrogen Peroxide](../fluids/hydrogen-peroxide.md) (500 mB) |
|  | <WikiCellImage item="hbm:chunk_ore_rare" /> [Rare Earth Ore](rare-earth-elements.md) |  | [Hydrogen Peroxide](../fluids/hydrogen-peroxide.md) (500 mB) |
| Tier 3 | <WikiCellImage file="U2xvdF9Cb3JheF9CZWRyb2NrX09yZS5wbmc" width="20" height="20" /> [Borax](borax.md) | [Desh](desh.md) | [Sulfuric Acid](../fluids/sulfuric-acid.md) (500 mB) |
|  | <WikiCellImage file="U2xvdF9DaGxvcm9jYWxjaXRlX0JlZHJvY2tfT3JlLnBuZw" width="20" height="20" /> Chlorocalcite |  | [Sulfuric Acid](../fluids/sulfuric-acid.md) (500 mB) |
|  | <WikiCellImage file="U2xvdF9OZW9keW1pdW1fQmVkcm9ja19PcmUucG5n" width="20" height="20" /> [Neodymium](rare-earth-elements.md#neodymium) |  | [Hydrogen Peroxide](../fluids/hydrogen-peroxide.md) (500 mB) |
| Tier 4 | <WikiCellImage file="U2xvdF9VcmFuaXVtX0JlZHJvY2tfT3JlLnBuZw" width="20" height="20" /> [Uranium](uranium.md) | [Technetium Steel](technetium-steel.md) | [Sulfuric Acid](../fluids/sulfuric-acid.md) (500 mB) |
|  | <WikiCellImage file="U2xvdF9UaG9yaXVtX0JlZHJvY2tfT3JlLnBuZw" width="20" height="20" /> [Thorium](thorium-232.md) |  | [Sulfuric Acid](../fluids/sulfuric-acid.md) (500 mB) |

There are also bedrock ores that are only in the nether:

| Tier | Ore | Minimum Drillbit | Acid |
| --- | --- | --- | --- |
| Tier 1 | <WikiCellImage item="minecraft:quartz" /> Nether Quartz | [Steel](steel.md) | - |
|  | <WikiCellImage item="minecraft:glowstone_dust" /> Glowstone Dust |  |  |
|  | <WikiCellImage item="hbm:powder_fire" /> [Red Phosphorus](red-phosphorus.md) |  |  |

### Processing

Most of the bedrock ores give their bedrock form, excluding [niter](niter.md), [coltan](coltan.md), coal, redstone, and [rare earth ore](rare-earth-elements.md), which will give mined form.

There are in total 10 states of bedrock ore: Bedrock Ore (the raw form), Centrifuged, Cleaned, Separated, Purified, Nitrated, Nitrocrystalline, Deep Cleaned, Seared and Enriched. Each stage will unlock new stages, Enriched stage can be done in any other stages and is required for final process, which will give the actual usable material. Nitrated, Deep Cleaned and Seared gives crystalline fragments after processing them.

On the flowchart below, there are routes for bedrock ore (please note that Enriched stage can be done at any time, and is the reason why It's out of the diagram):

<WikiImage file="TlRNX0JlZHJvY2tfT3JlX1Byb2Nlc3NpbmdfQ2hhaW4ucG5n" />

### Useful byproducts

Highly processed bedrock ores eventually produce crystals, some of these crystals are of rare elements that are usually quite difficult to produce, such as bismuth. Each crystal is equivalent to a nugget of the ore, combining 9 of them in a crafting table will produce a powder. Note that the higher tiers of processing are gated in such a way that bedrock ores will not allow skipping progression.

| Crystal | Combined powder | From nitrated | From deep cleaned | From seared |
| --- | --- | --- | --- | --- |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9BbHVtaW5pdW1fRnJhZ21lbnQucG5n" width="20" height="20" /> Crystalline Aluminium Fragment | <WikiCellImage item="hbm:powder_aluminium" /> [Aluminium Powder](aluminium.md) |  |  | Titanium Fluorite |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9CaXNtdXRoX0ZyYWdtZW50LnBuZw" width="20" height="20" /> Crystalline Bismuth Fragment | <WikiCellImage item="hbm:powder_bismuth" /> [Bismuth Powder](bismuth.md) |  |  | Gold Neodymium Tungsten |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9DYWxjaXVtX0ZyYWdtZW50LnBuZw" width="20" height="20" /> Crystalline Calcium Fragment | <WikiCellImage item="hbm:powder_calcium" /> [Calcium Powder](https://nucleartech.wiki/w/index.php?title=Calcium&action=edit&redlink=1) |  | Borax Titanium | Borax |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9Db3BwZXJfRnJhZ21lbnQucG5n" width="20" height="20" /> Crystalline Copper Fragment | <WikiCellImage item="hbm:powder_copper" /> [Copper Powder](copper.md) |  | Gold |  |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9Jcm9uX0ZyYWdtZW50LnBuZw" width="20" height="20" /> Crystalline Iron Fragment | <WikiCellImage item="hbm:powder_iron" /> [Iron Powder](https://minecraft.wiki/w/Iron_Ingot) | Niobium | Niobium Tungsten | Niobium |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9MZWFkX0ZyYWdtZW50LnBuZw" width="20" height="20" /> Crystalline Lead Fragment | <WikiCellImage item="hbm:powder_lead" /> [Lead Powder](lead.md) | Gold Tungsten Uranium |  |  |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9MaXRoaXVtX0ZyYWdtZW50LnBuZw" width="20" height="20" /> Crystalline Lithium Fragment | <WikiCellImage item="hbm:powder_lithium" /> [Lithium Powder](lithium.md) | Borax Chlorocalcite Neodymium | Fluorite |  |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9Qb2xvbml1bV9GcmFnbWVudC5wbmc" width="20" height="20" /> Crystalline Polonium Fragment | <WikiCellImage item="hbm:billet_polonium" /> [Polonium-210 Billet](polonium-210.md) |  |  | Uranium |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9SYWRpdW1fRnJhZ21lbnQucG5n" width="20" height="20" /> Crystalline Radium Fragment | <WikiCellImage item="hbm:powder_ra226" /> [Radium-226 Powder](radium-226.md) |  | Uranium |  |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9TaWxpY29uX0ZyYWdtZW50LnBuZw" width="20" height="20" /> Crystalline Silicon Fragment | <WikiCellImage item="hbm:powder_quartz" /> [Quartz Powder](https://minecraft.wiki/w/Nether_Quartz) | Asbestos Fluorite Thorium Titanium | Asbestos Chlorocalcite Neodymium | Asbestos Chlorocalcite |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9TdWxmdXJfRnJhZ21lbnQucG5n" width="20" height="20" /> Crystalline Sulfur Fragment | <WikiCellImage item="hbm:sulfur" /> [Sulfur](sulfur.md) | Copper Iron | Copper | Copper |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9UZWNobmV0aXVtX0ZyYWdtZW50LnBuZw" width="20" height="20" /> Crystalline Technetium Fragment | <WikiCellImage item="hbm:billet_technetium" /> [Technetium-99 Billet](technetium-99.md) |  |  | Thorium |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9UaXRhbml1bV9GcmFnbWVudC5wbmc" width="20" height="20" /> Crystalline Titanium Fragment | <WikiCellImage item="hbm:powder_titanium" /> [Titanium Powder](titanium.md) |  | Iron | Iron |
| <WikiCellImage file="U2xvdF9DcnlzdGFsbGluZV9VcmFuaXVtX0ZyYWdtZW50LnBuZw" width="20" height="20" /> Crystalline Uranium Fragment | <WikiCellImage item="hbm:powder_uranium" /> [Uranium Powder](uranium.md) |  | Thorium |  |

## Trivia

- Bedrock ores can be modified in creative (both placed and generated).

  - Right clicking with an item will set the ore to be extracted to that item. Wacky ores like the mini-nuke ore can be made from this.
  - Right clicking with a fluid container will set the required liquid to the volume. Pipettes can be used for more specific values.
  - Right clicking with a drill bit will set the tier required for extraction to that drill bit.
- Bedrock ore with no specified ore inside is a visual bug, if a [survey scanner](../space/satellites.md) is used near it, it'll give info on what the block contains.
- When bedrock ore is detonated by a fissure bomb, it will transform into a geothermal vent, which can have pipes connected to it (though there is no visual to indicate so) to extract [lava](../fluids/lava.md) at a rate of 1000 mB/t.

## Gallery

## Wiki attribution

[Bedrock Ore](https://nucleartech.wiki/wiki/Bedrock_Ore) · [Revision 24880](https://nucleartech.wiki/w/index.php?oldid=24880) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Bedrock_Ore&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Bedrock_Ore.png) · Halaybasi · CC BY-SA 4.0
- [Bedrock Ore Density Scanner.png](https://nucleartech.wiki/wiki/File:Bedrock_Ore_Density_Scanner.png) · Halaybasi · CC BY-SA 4.0
- [Bedrock ore chart small.png](https://nucleartech.wiki/wiki/File:Bedrock_ore_chart_small.png) · Mellow · CC BY-SA 4.0
- [Slot Coal.png](https://nucleartech.wiki/wiki/File:Slot_Coal.png) · Mellow · CC BY-SA 4.0
- [Slot Redstone.png](https://nucleartech.wiki/wiki/File:Slot_Redstone.png) · Mellow · CC BY-SA 4.0
- [Slot Niter.png](https://nucleartech.wiki/wiki/File:Slot_Niter.png) · Mellow · CC BY-SA 4.0
- [NTM Bedrock Ore Processing Chain.png](https://nucleartech.wiki/wiki/File:NTM_Bedrock_Ore_Processing_Chain.png) · AvrgVanadium · CC BY-SA 4.0
- [Slot Quartz Powder.png](https://nucleartech.wiki/wiki/File:Slot_Quartz_Powder.png) · Mellow · CC BY-SA 4.0
- [Ingot advanced alloy.png](https://nucleartech.wiki/wiki/File:Ingot_advanced_alloy.png)
- [Slot Aluminium Powder.png](https://nucleartech.wiki/wiki/File:Slot_Aluminium_Powder.png)
- [Slot Asbestos Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Asbestos_Bedrock_Ore.png)
- [Slot Bauxite.png](https://nucleartech.wiki/wiki/File:Slot_Bauxite.png)
- [Slot Bismuth Powder.png](https://nucleartech.wiki/wiki/File:Slot_Bismuth_Powder.png)
- [Slot Borax Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Borax_Bedrock_Ore.png)
- [Slot Calcium Powder.png](https://nucleartech.wiki/wiki/File:Slot_Calcium_Powder.png)
- [Slot Chlorocalcite Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Chlorocalcite_Bedrock_Ore.png)
- [Slot Copper Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Copper_Bedrock_Ore.png)
- [Slot Copper Powder.png](https://nucleartech.wiki/wiki/File:Slot_Copper_Powder.png)
- [Slot Crushed Coltan.png](https://nucleartech.wiki/wiki/File:Slot_Crushed_Coltan.png)
- [Slot Crystalline Aluminium Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Aluminium_Fragment.png)
- [Slot Crystalline Bismuth Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Bismuth_Fragment.png)
- [Slot Crystalline Calcium Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Calcium_Fragment.png)
- [Slot Crystalline Copper Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Copper_Fragment.png)
- [Slot Crystalline Iron Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Iron_Fragment.png)
- [Slot Crystalline Lead Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Lead_Fragment.png)
- [Slot Crystalline Lithium Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Lithium_Fragment.png)
- [Slot Crystalline Polonium Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Polonium_Fragment.png)
- [Slot Crystalline Radium Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Radium_Fragment.png)
- [Slot Crystalline Silicon Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Silicon_Fragment.png)
- [Slot Crystalline Sulfur Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Sulfur_Fragment.png)
- [Slot Crystalline Technetium Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Technetium_Fragment.png)
- [Slot Crystalline Titanium Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Titanium_Fragment.png)
- [Slot Crystalline Uranium Fragment.png](https://nucleartech.wiki/wiki/File:Slot_Crystalline_Uranium_Fragment.png)
- [Slot Emerald.png](https://nucleartech.wiki/wiki/File:Slot_Emerald.png)
- [Slot Fluorite Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Fluorite_Bedrock_Ore.png)
- [Slot Glowstone Dust.png](https://nucleartech.wiki/wiki/File:Slot_Glowstone_Dust.png)
- [Slot Gold Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Gold_Bedrock_Ore.png)
- [Slot Iron Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Iron_Bedrock_Ore.png)
- [Slot Iron Powder.png](https://nucleartech.wiki/wiki/File:Slot_Iron_Powder.png)
- [Slot Lead Powder.png](https://nucleartech.wiki/wiki/File:Slot_Lead_Powder.png)
- [Slot Lithium Powder.png](https://nucleartech.wiki/wiki/File:Slot_Lithium_Powder.png)
- [Slot Neodymium Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Neodymium_Bedrock_Ore.png)
- [Slot Nether Quartz.png](https://nucleartech.wiki/wiki/File:Slot_Nether_Quartz.png)
- [Slot Niobium Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Niobium_Bedrock_Ore.png)
- [Slot Polonium-210 Billet.png](https://nucleartech.wiki/wiki/File:Slot_Polonium-210_Billet.png)
- [Slot Radium-226 Powder.png](https://nucleartech.wiki/wiki/File:Slot_Radium-226_Powder.png)
- [Slot Rare Earth Ore Chunk.png](https://nucleartech.wiki/wiki/File:Slot_Rare_Earth_Ore_Chunk.png)
- [Slot Red Phosphorus.png](https://nucleartech.wiki/wiki/File:Slot_Red_Phosphorus.png)
- [Slot Sulfur.png](https://nucleartech.wiki/wiki/File:Slot_Sulfur.png)
- [Slot Technetium-99 Billet.png](https://nucleartech.wiki/wiki/File:Slot_Technetium-99_Billet.png)
- [Slot Thorium Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Thorium_Bedrock_Ore.png)
- [Slot Titanium Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Titanium_Bedrock_Ore.png)
- [Slot Titanium Powder.png](https://nucleartech.wiki/wiki/File:Slot_Titanium_Powder.png)
- [Slot Tungsten Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Tungsten_Bedrock_Ore.png)
- [Slot Uranium Bedrock Ore.png](https://nucleartech.wiki/wiki/File:Slot_Uranium_Bedrock_Ore.png)
- [Slot Uranium Powder.png](https://nucleartech.wiki/wiki/File:Slot_Uranium_Powder.png)
