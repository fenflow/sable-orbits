---
navigation:
  title: "Firebox & Heating Oven"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:heater_firebox
  - hbm:heater_oven
---

# Firebox & Heating Oven

<WikiImage file="TWFjaGluZV9GaXJlYm94LnBuZw" />

A firebox

<WikiImage file="TWFjaGluZV9IZWF0aW5nX092ZW4ucG5n" />

A heating oven

The **firebox** and the **heating oven** are machines capable of producing heat (TU) from furnace fuels for any machines that require heat to operate, such as the [stirling engine](stirling-engine.md). Only items are burnable in these; fluids can be burned in a [fluid burner](fluid-burner.md), and an [electric heater](electric-heater.md) can directly convert energy into heat.

## Crafting

Both machines are crafted in an [anvil](anvils.md). The firebox is crafted with the following materials:

<MachineRecipe id="hbm:anvil_construction/heater_firebox" />

The heating oven is crafted similarly:

<MachineRecipe id="hbm:anvil_construction/heater_oven" />

## Operation

Both machines are similar in operation. In order for them to transfer heat, another machine for receiving the heat must be placed on top, such that the copper heat plate on the receiving machine sits on top of the copper heat plate of the heat producing machine.

Once constructed, these machines can be filled with furnace fuel, which will burn until either the fuel runs out, or the heat buffer is filled. No fuel will be consumed if its buffer is full — as such, both machines are fairly efficient at conserving fuel. If the fuel runs out while the buffer is not filled yet, the heat will gradually decrease, so it is advised to always keep it fueled in order to avoid losing heat.

The primary difference in these two machines lie in their speed: the firebox burns fuel much slower at full efficiency, whilst the heating oven produces 5x the heat, has 5x the buffer capacity, and burns fuel 8x faster. Despite its inefficiency, the heating oven is often preferred for its much higher heat outputs *and* heat capacity. However, it cannot be used for the [stirling engine](stirling-engine.md), as its direct base output (**500 TU/t**) will over-speed and break it; the heavy stirling engine does not have this issue.

Additionally, the heating oven can receive heat from other heat producing machines placed underneath it: multiple can be stacked for heat-hungry machines like the [crucible](foundry.md). The heat received, however, is halved when transferring to the machine above. This can also be used to power stirling machines, as the standard heat intake limit is 300TU/t, and 250TU/t is just below.

## Fuel Bonuses

Certain fuels confer bonuses to both burn time and heat produced, making them more valuable than others:

Burning Bonuses

| Burnable Items | Burn Time | Burn Heat |
| --- | --- | --- |
| Coal | +25% | +100% |
| Lignite | +25% | +100% |
| Coke | +25% | +100% |
| Solid Fuel | +50% | +200% |
| Rocket Fuel | +50% | +400% |
| Balefire | -50% | +1400% |

## Wiki attribution

[Firebox & Heating Oven](https://nucleartech.wiki/wiki/Firebox_%26_Heating_Oven) · [Revision 24513](https://nucleartech.wiki/w/index.php?oldid=24513) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Firebox_%26_Heating_Oven&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Firebox.png](https://nucleartech.wiki/wiki/File:Machine_Firebox.png) · Mellow · CC BY-SA 4.0
- [Machine Heating Oven.png](https://nucleartech.wiki/wiki/File:Machine_Heating_Oven.png) · Mellow · CC BY-SA 4.0
