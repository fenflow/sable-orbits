---
navigation:
  title: "Charging Station"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:charger
---

# Charging Station

<ItemImage id="hbm:charger" />

A Charging Station

The **Charging Station** is a block that charges the equipment of any players within its range. It'll simultaneously charge all currently worn armor pieces and the currently held item – if they accept electrical charge – including [power armors](https://nucleartech.wiki/wiki/Category:Armor) and [electrical tools](mining-tools.md).

It must be connected to a [power source](https://nucleartech.wiki/wiki/Category:Power_generating_machines) or a [battery socket](batteries.md) with power to operate.

## Usage

### Basic Operation

A charging station works by waiting until one or more players step next to it. Once a player is close enough, and has equipment in need of charging, the charging station will extend its antenna out and begin charging the equipment of all players in range (although it is rather difficult to cram in more than two players inside its small range). If the charging antenna isn't outputting any particles or emitting any sounds, then there isn't enough power being provided to it.

### Charging Mechanics

The "equipment" that the charging station is able to charge includes a player's power armor, as well as any electrical item in the player's main hand, even [batteries](https://nucleartech.wiki/wiki/Batteries), as long as the item can accept charge.

the charging speed of all equipment is around 20% of each item's charge rate; which is a hidden property for all electrical [tools](mining-tools.md) and power armors, that acts just like the charge rate visible on any battery's tooltip. The charge rate of each [armor](https://nucleartech.wiki/wiki/Armors) set can be in that set's wiki page.

Multiple charging stations can be placed next to eachother to increase the charging speed, and consequently, power draw. there is no hard cap for this technique, but there is an effective limit of 8 stations (2x2x2 area) due to their very small range.

## Trivia

- As of version [1.0.27\_X5771](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5771), the charging station's charge speed is bugged and charges certain armor pieces at lower speeds than 20%, prioritizing the main hand item, then the boots, then the leggings, then the chestplate, then finally the helmet.

## Wiki attribution

[Charging Station](https://nucleartech.wiki/wiki/Charging_Station) · [Revision 23024](https://nucleartech.wiki/w/index.php?oldid=23024) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Charging_Station&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Charging Station.png](https://nucleartech.wiki/wiki/File:Block_Charging_Station.png) · Mellow · CC BY-SA 4.0
