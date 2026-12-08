---
navigation:
  title: "Electric Heater"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:heater_electric
---

# Electric Heater

<WikiImage file="TWFjaGluZV9FbGVjdHJpY19IZWF0ZXIucG5n" />

Electric Heater

The **Electric Heater** is a 3x4x1 machine that provides thermal units (TU) by using [HE](power.md), and transferring it to machines that require them to operate, like a [boiler](steam.md). This machine that requires HE energy to produce TU, the other 3 heat producing machines are the [firebox & heating oven](firebox-heating-oven.md) that require solid fuels, and the [fluid burner](fluid-burner.md) which uses [combustible fluids](https://nucleartech.wiki/wiki/Category:Combustible_fluids) to operate.

## Crafting

<MachineRecipe id="hbm:anvil_construction/heater_electric" />

## Operation

Just like its fluid and solid burning counterparts, the electric heater needs to be placed below the machine that requires the TU. Both its copper heat plate and the one in this electric heater must be aligned to work correctly. To ensure the electric heater generates heat, it can be adjusted by right-clicking with a [screwdriver](screwdriver.md). The minimum value is 100 TU/t and maximum is 1000 TU/t. As its heat per tick value increases, its energy efficiency also decreases. It can take heat from below with 85% efficiency and can store any positive integer value (2,147,483,647) which makes it the second best heat buffer, the first one is fluid heat exchanger, because it has a higher heat efficiency.

The electric heater's displayed TU/t is slightly wrong compared to what it actually outputs. The actual amount of TU/t is ~99.0578% of what is advertised, making the 1000TU/t setting actually output 991TU/t.

## Trivia

- It does not produce any [pollution](pollution.md).
- It's a pretty bad machine for heat production, as there are better heat sources such as fluid burners filled with petroleum products or heating oven with [solid fuel](solid-fuel.md).
- This machine does not have an interface, unlike its analogues.
- Thermal efficiency decreases as the amount of stored heat increases.

## Wiki attribution

[Electric Heater](https://nucleartech.wiki/wiki/Electric_Heater) · [Revision 23813](https://nucleartech.wiki/w/index.php?oldid=23813) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Electric_Heater&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Electric Heater.png](https://nucleartech.wiki/wiki/File:Machine_Electric_Heater.png) · Mellow · CC BY-SA 4.0
