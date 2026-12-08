---
navigation:
  title: "Powered Drill"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:gun_drill
---

# Powered Drill

Powered Drill

|  |  |
| --- | --- |
| <WikiCellImage file="R3VuX1Bvd2VyZWRfRHJpbGwucG5n" width="96" height="96" /> |  |
| Tactical Information |  |
| Caliber | [N/A](weapon-ammo.md) |
| Capacity | 4,000mb |
| Reload type | Other |
| Base damage | 10 (5 hearts) |
| Firerate | once per second |
| Lifespan | unlimited |
| Action type | Other |
| Sight type | None |

The **Powered Drill** is a utility weapon, meant for mass excavation of terrain. By default, it digs out a 3x3x3 area once per second, and can double as an automatic melee weapon, dealing 5 hearts of damage per operation. Its primary feature compared to most other guns is its large selection of weapon mods to upgrade both its mining and combat abilities.

## Crafting

The powered drill can be crafted with [steel](steel.md) and [gunmetal](gunmetal.md), which are relatively early game materials. However, the [combustion engine piston](crafting-items.md) is crafted with a [high-speed steel](high-speed-steel.md) bolt, requiring either a crucible setup or finding an engine piston as uncommon loot in most structures.

<Recipe id="hbm:gun_drill" />

## Mechanics and Play

As a mining tool, the powered drill excels at clearing out large areas. Without any weapon mods, the drill - which has the mining level of an iron pickaxe - attempts to mine a 3x3x3 cube, once per second, consuming 10 mB of fuel from its 4000 mB tank. Said fuel could be [gasoline](../fluids/gasoline.md), [coal gasoline](../fluids/coal-gasoline.md), or their [leaded](tetraethyllead-antiknock-agent.md) variants; but since the fuel consumption is constant, it is best to use whichever fuel is cheapest to produce. Note that the drill consumes 10 mB per operation, meaning fuel consumption scales linearly with mining speed. As well as that, the drill *always* consumes fuel when drilling, even if no terrain was mined because it was out of reach, so it is more efficient to not mine continously, or at least move fast enough to keep up with its mining speed.

The drill can also be used as a weapon, however, it lacks good damage output, making it undesirable to be used as such. It effectively works as a full-auto melee weapon, with low DPS and somewhat unreliable hit detection, with the added risk of accidentally mining blocks instead of hitting an enemy.

The powered drill will show a red wireframe preview of the area to be mined, and while sneaking, will mine only one block.

## Mods

Unlike other weapons, the powered drill's main feature is its own extensive set of weapon mods, which can dramatically improve the drill's stats in various ways. Ingame, they are all prefixed with "Powered drill".

The powered drill can take an upgraded drillbit, an upgraded engine, and a few other mods. Drillbits improve the mining level, extend the mining area and how far the drill reaches, as well as boosting its damage stats. Meanwhile, engines boost mining speed and change which fuel types are valid, which can be cheaper or more expensive fuels. All engines/drillbits are mutually exclusive, meaning the drill can only take one drillbit and one engine.

### Drillbits

Higher tier drillbits improve the mining level of the powered drill beyond diamond tier, however, this is rarely important as a mining level of 3 (diamond tier) can mine all the relevant resources and blocks within vanilla Minecraft and NTM.

| Name | Mining area | Reach | Mining level | Damage modifier | DT negation | DR piercing |
| --- | --- | --- | --- | --- | --- | --- |
| <WikiCellImage file="U2xvdF9Qb3dlcmVkX0RyaWxsXy1fSGlnaC1TcGVlZF9TdGVlbF9EcmlsbGJpdC5wbmc" width="20" height="20" /> [HSS](high-speed-steel.md) | 3x3x3 blocks | 5 blocks | 3 (diamond tier) | 1.25x | 3 | 15% |
| <WikiCellImage file="U2xvdF9Qb3dlcmVkX0RyaWxsXy1fV2VhcG9uX1N0ZWVsX0RyaWxsYml0LnBuZw" width="20" height="20" /> [Weapon Steel](weapon-steel.md) | 5x5x5 blocks | 5 blocks | 3 (diamond tier) | 1.5x | 5 | 20% |
| <WikiCellImage file="U2xvdF9Qb3dlcmVkX0RyaWxsXy1fVGVjaG5ldGl1bV9TdGVlbF9EcmlsbGJpdC5wbmc" width="20" height="20" /> [Technetium Steel](technetium-steel.md) | 7x7x7 blocks | 10 blocks | 4 (1 level above diamond tier) | 2.0x | 7.5 | 20% |
| <WikiCellImage file="U2xvdF9Qb3dlcmVkX0RyaWxsXy1fU2F0dXJuaXRlX0RyaWxsYml0LnBuZw" width="20" height="20" /> [Saturnite](saturnite.md) | 7x7x7 blocks | 10 blocks | 5 (2 levels above diamond tier) | 3.0x | 10 | 25% |

### Engines

When compared against the fuel capacity of other engines, and against the combustion energy of their valid fuels, the Electric Engine can last for 2.5x as many operations, while also being vastly more energy efficient (between 12 to 96 times as efficient), with the only downside being its somewhat slow mining speed.

| Name | Delay between operations | Accepted fuels |
| --- | --- | --- |
| <WikiCellImage item="hbm:weapon_mod_special_engine_diesel" /> **Diesel** | 15 ticks (1.33‾ operations per second) | <WikiCellImage file="U2xvdF9EaWVzZWwucG5n" width="20" height="20" /> <WikiCellImage file="U2xvdF9DcmFja2VkX0RpZXNlbC5wbmc" width="20" height="20" /> <WikiCellImage file="U2xvdF9MaWdodF9PaWwucG5n" width="20" height="20" /> [Diesel](../fluids/diesel.md),  [Cracked Diesel](../fluids/cracked-diesel.md),  [Light Oil](../fluids/light-oil.md) |
| <WikiCellImage item="hbm:weapon_mod_special_engine_aviation" /> **Aircraft** | 10 ticks (2 operations per second) | <WikiCellImage file="U2xvdF9LZXJvc2VuZS5wbmc" width="20" height="20" /> <WikiCellImage file="U2xvdF9MUEcucG5n" width="20" height="20" /> [Kerosene](../fluids/kerosene.md),  [LPG](../fluids/liquid-petroleum-gas.md) |
| <WikiCellImage item="hbm:weapon_mod_special_engine_electric" /> **Electric** | 15 ticks (1.33‾ operations per second) | [Electricity](power.md) (consumption changed to 1 kHE, capacity changed to 1 MHE) |
| <WikiCellImage item="hbm:weapon_mod_special_engine_turbo" /> **Turbo** | 5 ticks (4 operations per second) | <WikiCellImage file="U2xvdF9KZXRfRnVlbC5wbmc" width="20" height="20" /> <WikiCellImage file="U2xvdF9SZWZvcm1hdGUucG5n" width="20" height="20" /> [Jet Fuel](../fluids/jet-fuel.md),  [Reformate](../fluids/reformate.md) |

### Other

These mods are extra upgrades that are not mutually exclusive, but still can't stack with themselves. This means it is possible to apply all of these upgrades together, but not more than one of each mod.

| <WikiCellImage item="hbm:weapon_mod_special_canisters" /> **Extension Canisters** | <WikiCellImage item="hbm:weapon_mod_special_sifter" /> **Sifter** | <WikiCellImage item="hbm:weapon_mod_special_magnet" /> **Electromagnet** |
| --- | --- | --- |
| Multiplies fuel/energy capacity by 3x | Adds Fortune I (stacks with Electromagnet) | Adds Fortune II (stacks with Sifter) |

## Wiki attribution

[Powered Drill](https://nucleartech.wiki/wiki/Powered_Drill) · [Revision 22251](https://nucleartech.wiki/w/index.php?oldid=22251) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Powered_Drill&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Gun Powered Drill.png](https://nucleartech.wiki/wiki/File:Gun_Powered_Drill.png) · Tam69 · CC BY-SA 4.0
- [Slot Cracked Diesel.png](https://nucleartech.wiki/wiki/File:Slot_Cracked_Diesel.png)
- [Slot Diesel.png](https://nucleartech.wiki/wiki/File:Slot_Diesel.png)
- [Slot Jet Fuel.png](https://nucleartech.wiki/wiki/File:Slot_Jet_Fuel.png) · Mellow · CC BY-SA 4.0
- [Slot Kerosene.png](https://nucleartech.wiki/wiki/File:Slot_Kerosene.png) · Mellow · CC BY-SA 4.0
- [Slot LPG.png](https://nucleartech.wiki/wiki/File:Slot_LPG.png)
- [Slot Light Oil.png](https://nucleartech.wiki/wiki/File:Slot_Light_Oil.png) · Mellow · CC BY-SA 4.0
- [Slot Powered Drill - Aircraft Engine.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Aircraft_Engine.png)
- [Slot Powered Drill - Diesel Engine.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Diesel_Engine.png)
- [Slot Powered Drill - Electric Engine.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Electric_Engine.png)
- [Slot Powered Drill - Electromagnet.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Electromagnet.png)
- [Slot Powered Drill - Extension Canisters.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Extension_Canisters.png)
- [Slot Powered Drill - High-Speed Steel Drillbit.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_High-Speed_Steel_Drillbit.png)
- [Slot Powered Drill - Saturnite Drillbit.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Saturnite_Drillbit.png)
- [Slot Powered Drill - Sifter.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Sifter.png)
- [Slot Powered Drill - Technetium Steel Drillbit.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Technetium_Steel_Drillbit.png)
- [Slot Powered Drill - Turbo Engine.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Turbo_Engine.png)
- [Slot Powered Drill - Weapon Steel Drillbit.png](https://nucleartech.wiki/wiki/File:Slot_Powered_Drill_-_Weapon_Steel_Drillbit.png)
- [Slot Reformate.png](https://nucleartech.wiki/wiki/File:Slot_Reformate.png)
