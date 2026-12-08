---
navigation:
  title: "Heat Exchanging Heater"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:heater_heatex
---

# Heat Exchanging Heater

<WikiImage file="Rmx1aWRfSGVhdF9FeGNoYW5nZXIucG5n" />

The Heat Exchanging Heater

The **Heat Exchanging Heater** is a compact 3x3x1 [machine](https://nucleartech.wiki/wiki/Category:Machines) designed to transfer thermal energy (TU) by utilizing the temperature of hot fluids. It heats other machines that need TU to work, such as the [boiler](steam.md) or the [steel furnace](furnaces.md).

## Crafting

 [Anvil](anvils.md) ([Desh](desh.md) or above)

<MachineRecipe id="hbm:anvil_construction/heater_heatex" />

## Usage

<WikiImage file="SGVhdF9FeGNoYW5naW5nX0hlYXRlci5wbmc" />

GUI for the Heat Exchanging Heater.

Just like its [electric](electric-heater.md) and [solid burning](firebox-heating-oven.md) machines, the heat exchanger needs to be placed below the machine that requires TU, and cannot be stacked. It can buffer up to 24,000 mB of both the hot and cold fluids. If the cold fluid buffer is filled, the heat exchanger will stop until it is emptied.

The player can insert or extract fluids by using the 4 ports located on two opposite sides of the machine. The fluid's type can also be changed using the fluid identifier slot in the GUI, located right between the fluid buffers.

The amount of TU generated per mB depends on the heat capacity of the hot fluid, and the efficiency multiplier (the percentage in front of the "\[Coolable\]" property). The heat exchanger has a TU buffer with near infinite capacity (exactly 2,147,483,647), which is displayed when looking at the machine. If this buffer is filled, the machine will stop until that heat is used.

There are two settings that can change the rate at which the heat exchanger consumes fluids, the bottom setting adjusts the delay between cycles in ticks, and the top setting can change the amount of fluid consumed per cycle. The maximum amount of fluid that can be exchanged per cycle is 24,000 mB.

The heat exchanging heater does not have a 100% efficiency as it advertises. It actually has ~99.1% efficiency meaning that 1mb/t of [coolant](../fluids/coolant.md) will output 297TU/t instead of 300TU/t.

## Trivia

- This machine does not produce any pollution.
- This machine is one of the best machines for heat producing.
- This machine is mostly used for [PWR](pwr.md) and [ICF](inertial-confinement-fusion-reactor.md) reactor.
- This machine can't take heat from below.

## Wiki attribution

[Heat Exchanging Heater](https://nucleartech.wiki/wiki/Heat_Exchanging_Heater) · [Revision 23814](https://nucleartech.wiki/w/index.php?oldid=23814) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Heat_Exchanging_Heater&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Fluid Heat Exchanger.png](https://nucleartech.wiki/wiki/File:Fluid_Heat_Exchanger.png) · Brie · CC BY-SA 4.0
- [Heat Exchanging Heater.png](https://nucleartech.wiki/wiki/File:Heat_Exchanging_Heater.png) · Brie · CC BY-SA 4.0
