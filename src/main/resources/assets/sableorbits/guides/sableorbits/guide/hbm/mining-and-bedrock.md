---
navigation:
  title: "Large Mining Drill"
  parent: sableorbits:hbm/index.md
  position: 800
item_ids:
  - hbm:drillbit_desh
  - hbm:drillbit_desh_diamond
  - hbm:drillbit_ferro
  - hbm:drillbit_ferro_diamond
  - hbm:drillbit_hss
  - hbm:drillbit_hss_diamond
  - hbm:drillbit_steel
  - hbm:drillbit_steel_diamond
  - hbm:drillbit_tcalloy
  - hbm:drillbit_tcalloy_diamond
  - hbm:machine_excavator
  - hbm:ore_density_scanner
---

# Large Mining Drill

| Large Mining Drill |  |
| --- | --- |
| <WikiCellImage file="TWFjaGluZV9MYXJnZV9NaW5pbmdfRHJpbGwucG5n" width="96" height="96" /> |  |
| Information |  |
| Category | Extractor |
| Dimensions | 7x7x7 |
| Consumption | **200 k[HE](power.md)/s** (10 kHE/t) |
| Progression Tier | [Earlygame](https://nucleartech.wiki/wiki/Earlygame) |
| Relative Effort | Low |

The **Large Mining Drill** is a machine which drills down in to the ground to mine ores. It allows the player to extract [bedrock ore](bedrock-ore.md).

## Crafting

The large mining drill is made in the [assembly machine](assembly.md) with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/excavator" />

## Usage

<WikiImage file="TGFyZ2VfTWluaW5nX0RyaWxsX0dVSS5wbmc" />

The UI of the large mining drill.

The large mining drill must have a drill bit and power in order to operate. When the first lever ("Toggle Drill") is flipped, the drill will start mining. It will mine downwards with a radius of 3, however each level of [effectiveness](upgrades.md) will add 2 blocks to this radius. If there are fluids in the path of the drill, they will be deleted. If there are fluids beside the drill hole, they will be replaced by [sandbags](https://nucleartech.wiki/w/index.php?title=Sandbags&action=edit&redlink=1). While mining, it will collect all items within its radius, plus one block outside of its radius. These items are deposited into its inventory. If the inventory is full, it queues them up internally for depositing.

The large mining drill has some other abilities that can be used. The second lever ("Toggle Crusher") will [shred](ore-processing.md) any ore the drill mines, often yielding powder. The third lever ("Toggle Walling") will add sandbags along the edge of the drill hole, even if there are not fluids. These sandbags can replace solid blocks. The fourth lever ("Toggle Vein Miner") will allow for the drill to vein mine ores. Whether this is allowed is dictated by the drill bit used. The vein miner will vein mine up to 10 additional ores, even if they are outside of the drill hole. The last lever ("Toggle Silk Touch") applies silk touch on all blocks. This is more powerful than standard silk touch as it also allows the drill to mine [strange stones](red-room.md). Again, this requires a drill bit with the silk touch ability.

There are many options for the large mining drill's drill bit. Below is a table of all the statistics of all drill bits. All recipes take 5 seconds at 2.0 kHE/s for a total of 10 kHE used.

All Drillbits

Drillbit

Stats

Recipe ([Assembly Machine](assembly.md))

Steel Drill Bit

Speed: 100%

Tier: 1

<MachineRecipe id="hbm:assembly_machine/drillsteel" />

Steel Drill Bit (Diamond-Tipped)

Speed: 100%

Tier: 1
 Fortune 2
 Silk touch

<MachineRecipe id="hbm:assembly_machine/drillsteeldiamond" />

High-Speed Steel Drill Bit

Speed: 120%

Tier: 2
 Vein miner

<MachineRecipe id="hbm:assembly_machine/drilldura" />

High-Speed Steel Drill Bit (Diamond-Tipped)

Speed: 120%

Tier: 2
 Fortune 3
 Vein miner
 Silk touch

<MachineRecipe id="hbm:assembly_machine/drillduradiamond" />

Desh Drill Bit

Speed: 150%

Tier: 3
 Fortune 1
 Vein miner
 Silk touch

<MachineRecipe id="hbm:assembly_machine/drilldesh" />

Desh Drill Bit (Diamond-Tipped)

Speed: 150%

Tier: 3
 Fortune 4
 Vein miner
 Silk touch

<MachineRecipe id="hbm:assembly_machine/drilldeshdiamond" />

Technetium Steel Drill Bit

Speed: 200%

Tier: 4
 Fortune 1
 Vein miner
 Silk touch

<MachineRecipe id="hbm:assembly_machine/drilltc" />

Technetium Steel Drill Bit (Diamond-Tipped)

Speed: 200%

Tier: 4
 Fortune 4
 Vein miner
 Silk touch

<MachineRecipe id="hbm:assembly_machine/drilltcdiamond" />

Ferrouranium Drill Bit

Speed: 250%

Tier: 5
 Fortune 1
 Vein miner
 Silk touch

<MachineRecipe id="hbm:assembly_machine/drillferro" />

Ferrouranium Drill Bit (Diamond-Tipped)

Speed: 250%

Tier: 5
 Fortune 4
 Vein miner
 Silk touch

<MachineRecipe id="hbm:assembly_machine/drillferrodiamond" />

The large mining drill is the only machine that can mine [bedrock ore](bedrock-ore.md), which it will never deplete. It cannot mine the depth rock over the bedrock ore. Bedrock ore has tier and fluid requirements depending on its quality. The tier of the drill bit must be at least the tier of the ore, and the large mining drill must have the required fluid, or else the bedrock ore will not be drilled. In [NTM: Space](../space/ntm-space.md), planets with their own drilling fluid requirements such as [Dres](../space/solar-system.md#dres) will overwrite the fluid requirement. The different drilling requirements of bedrock ore are below:

Bedrock ore drilling requirements

| Requirement | Tier | Drilling fluid |
| --- | --- | --- |
| Avg. density: ≤0.75 | 1 | None |
| Avg. density: 0.76-1 | 2 | 1000 mB of [water](../fluids/water.md) |
| Avg. density: 1.01-1.5 | 3 | 1000 mB of [sulfuric acid](../fluids/sulfuric-acid.md) |
| Avg. density: \>1.5 | 4 | 2000 mB of [solvent](../fluids/solvent.md) |
| If ore is on [Dres](../space/solar-system.md#dres) ([NTM: Space](../space/ntm-space.md)) | 1 | 500 mB of [nitric acid](../fluids/nitric-acid.md) |
| If ore is on [Eve](../space/solar-system.md#eve) ([NTM: Space](../space/ntm-space.md)) | 1 | 500 mB of [potassium permanganate solution](../fluids/potassium-permanganate-solution.md) |

When mining bedrock ore, the fortune level on the drill will increase the density of the ore by 10% per level of fortune, allowing for a maximum of 2.8 quality.

The drill supports speed [upgrades](upgrades.md), effectiveness upgrades, and power saving upgrades. It does not allow for overdrive upgrades, nor does it allow for any of the [mining laser](mining-laser.md)'s upgrades. The effectiveness upgrade increases the radius of the drill, as previously mentioned.

It has a base power consumption of 200 kHE/s (10 kHE/t). To factor in upgrades, the base power consumption is multiplied by 1 + the speed upgrade's level, then divided by 1 + the power upgrade's level.

The time it takes to mine bedrock ore is by default 5 minutes, or 300 seconds. This is divided by the speed of the drill. The speed of the drill is first the speed of the drill bit, with a steel drill bit being 1 and a ferrouranium drill bit being 2.5. This value is multiplied by 1 + (the speed level / 2), which means that it would be multiplied by 2.5 for a speed III upgrade. Therefore, the fastest speed of the drill is 6.5 with a ferrouranium drill bit and a speed III upgrade. This means the fastest the drill can mine bedrock ore is one ore every 48 seconds.

Near the "miller" part of the drill is an output port for items. This output port will output directly to containers, which means that if any container or machine is next to it, it will transfer items from the drill into the machine. This is useful for connecting it to [crates](crates.md).

## History

|  |  |
| --- | --- |
| <WikiCellImage file="UG93ZGVyX2VtZXJhbGQucG5n" width="35" height="35" /> | **This section has been marked for a revision, because *the claim in X4474 that drills mine ores outside on the edges of their drill shafts is unverified*.** Click here to help improve it. |

- [1.0.27\_X5860](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5860) (undocumented)

  - Renamed "Drillbit" to "Drill bit" for all drill bit items. For the purpose of readability, the page above uses "drill bit" in body text and "Drill Bit" otherwise. However, recipes still use "Drill bit".
- [1.0.27\_X5685](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5685)

  - Added bedrock ore drilling requirements. Previously, bedrock ore had no fluid requirements and was always tier 1.

- [1.0.27\_X5467](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5467)

  - No longer goes through depth rock.
- [1.0.27\_X5299](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5299)

  - The default bore fluid is now set to none.
- [1.0.27\_X5057](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5057)

  - Speed reduced by 80%.
- [1.0.27\_X4914](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4914)

  - Drill bits can now be used to set the tier of bedrock ore.
  - Shift-clicking improved.
- [1.0.27\_X4655](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4655)

  - The levers on the drill's UI now have labels.
- [1.0.27\_X4515](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4515)

  - Added tiers 4 and 5 to drill bits.
- [1.0.27\_X4474](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4474)

  - Drills now mine ores at the edges of drill shafts.
  - Increased pickup radius of the drill.
  - Decreased vein mine range from 15 additional ores to 10.
- [1.0.27\_X4473](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4473)

  - Added.

## Wiki attribution

[Large Mining Drill](https://nucleartech.wiki/wiki/Large_Mining_Drill) · [Revision 25039](https://nucleartech.wiki/w/index.php?oldid=25039) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Large_Mining_Drill&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Large Mining Drill.png](https://nucleartech.wiki/wiki/File:Machine_Large_Mining_Drill.png) · Mellow · CC BY-SA 4.0
- [Large Mining Drill GUI.png](https://nucleartech.wiki/wiki/File:Large_Mining_Drill_GUI.png) · AvrgVanadium · CC BY-SA 4.0
- [Powder emerald.png](https://nucleartech.wiki/wiki/File:Powder_emerald.png)
