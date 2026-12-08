---
navigation:
  title: "Groundwater Pump"
  parent: sableorbits:hbm/index.md
  position: 180
item_ids:
  - hbm:machine_pump_electric
  - hbm:machine_pump_steam
---

# Groundwater Pump

**Groundwater pumps** are pseudo-multiblocks that use [steam](../fluids/steam.md) or [electricity](power.md) to produce [water](../fluids/water.md) infinitely, and are essentially enhanced infinite water tanks. They both have an equal footprint of 3x3x4 blocks.

Both types of pumps require a 3x3 cube of dirt directly beneath them and be below Y:70, otherwise they won't work.

## Types

<WikiImage file="TWFjaGluZV9TdGVhbS1Qb3dlcmVkX0dyb3VuZHdhdGVyX1B1bXAucG5n" />

A steam-powered groundwater pump.

### Steam-Powered

The **steam-powered groundwater pump** is an early-game pump that uses steam to pump water, the steam can be used in a closed loop as the pump outputs [low-pressure steam](../fluids/steam.md#low-pressure-steam). It can output up to 1,000 mB/t of water and it has an internal buffer of 100,000 mB of water, 1,000 mB of steam, and 10 mB of low-pressure steam.

#### Recipe

It can be made in a [tier 2 anvil](anvils.md) with the following recipe:

[Tier 2 Anvil](anvils.md)

<MachineRecipe id="hbm:anvil_construction/machine_pump_steam" />

<WikiImage file="TWFjaGluZV9FbGVjdHJpY19Hcm91bmR3YXRlcl9QdW1wLnBuZw" />

An electric groundwater pump.

### Electric

The **electric groundwater pump** is a more advanced version of the steam-powered pump that uses electricity to pump water. It can produce up to 10,000 mB/t of water and it has an internal buffer of 10,000 HE and 1,000,000 mB of water.

#### Recipe

It can be made in a [tier 3 anvil](anvils.md) with the following recipe:

[Tier 3 Anvil](anvils.md)

<MachineRecipe id="hbm:anvil_construction/machine_pump_electric" />

## Troubleshooting

### No Valid Ground

Invalid terrain underneath it. Ensure that the groundwater pump has at minimum a 3x3 cube of dirt underneath it.

### Altitude

Invalid altitude. Ensure that the groundwater pump is below Y:70.

## Wiki attribution

[Groundwater Pump](https://nucleartech.wiki/wiki/Groundwater_Pump) · [Revision 21751](https://nucleartech.wiki/w/index.php?oldid=21751) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Groundwater_Pump&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Steam-Powered Groundwater Pump.png](https://nucleartech.wiki/wiki/File:Machine_Steam-Powered_Groundwater_Pump.png) · Mellow · CC BY-SA 4.0
- [Machine Electric Groundwater Pump.png](https://nucleartech.wiki/wiki/File:Machine_Electric_Groundwater_Pump.png) · IdkAName · CC BY-SA 4.0
