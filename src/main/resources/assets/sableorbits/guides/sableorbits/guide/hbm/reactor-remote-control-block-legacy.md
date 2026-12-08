---
navigation:
  title: "Reactor Remote Control Block (LEGACY)"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:machine_controller
---

# Reactor Remote Control Block (LEGACY)

|  |  |
| --- | --- |
| <WikiCellImage item="hbm:battery_spark" /> | **This page describes a feature that has been replaced or 'soft' removed from the mod.** It may no longer be craftable/obtainable, function in a correct & lag-free manner, or interact correctly with other features. As such, it is only documented for archival purposes. *Deprecated because the research reactor was deprecated.* |

<ItemImage id="hbm:machine_controller" />

The remote control block.

As its name implies, the **reactor remote control block** is used to remotely control a [research reactor](research-reactor-legacy.md). It can automatically control the control rods according to the parameters set in its GUI. Its GUI is very similar to the [RBMK automatic control rods](rbmk.md).

## Crafting

The remote control block itself:

The reactor sensor:

<Recipe id="hbm:reactor_sensor" />

## Usage

<WikiImage file="UmVhY3Rvcl9SZW1vdGVfQ29udHJvbF9CbG9ja19HVUkucG5n" />

The GUI of a reactor remote control block.

<WikiImage file="UmVhY3Rvci1SZW1vdGUtQ29udHJvbC1CbG9jay1FeGFtcGxlLnBuZw" />

A reactor remote control block maintaining a constant temperature (and thus neutron rate) for breeding.

<WikiImage file="UmVhY3Rvci1SZW1vdGUtQ29udHJvbC1CbG9jay1MYWJlbGVkLnBuZw" />

The GUI with labeled controls.

- Right-click on a functioning reactor with a reactor remote sensor, then insert it in the slot.

- The block will display 3 numbers, those being:

1. **Left:** The current extension of the control rods;
2. **Middle:** The current flux outputted by the reactor;
3. **Right:** The current core temperature.

- Values can also be input to automatically control the control rods:

  - The **blue** buttons at the bottom set a minimum and maximum temperature (represented by the x axis in the rods-temperature graph).
  - The **yellow** buttons set the control rod levels at the minimum and maximum temperature (represented by the y axis or f(x) in the rods-temperature graph).
  - **Confusingly, the light brown field is minimum rod withdrawal and dark is max while the light blue field is max temp and dark blue min.**
  - When saved with the save button at the bottom, the rods will move to match the reactor temperature on the graph. The control rods will never go outside of the limits that are set, even if the temperature goes beyond the limits.
- The graphs at the very left are used to set how the rods move in between the minimum and maximum temperatures. There are 3 functions, those being:

1. Linear
2. Exponential
3. Logarithmic

- The block will emit a vanilla comparator signal proportional to the reactor's temperature. This can be used to setup a redstone circuit to do various things depending on the temperature of the reactor, such as activating alarms for depleted fuel or high temperatures.
- If properly configured, a remote control block makes a reactor very safe to operate as it will react quickly to arrest the reaction if it heats up too much.
- These blocks can also be used to maintain a constant neutron rate for breeding. In a manually controlled reactor, once a fuel plate is depleted it will reduce reactivity and require manual adjustment to maintain the same neutron rate.

## Trivia

- The reactor remote control block is not available in the creative menu, it can however be crafted.

## Wiki attribution

[Reactor Remote Control Block (LEGACY)](https://nucleartech.wiki/wiki/Reactor_Remote_Control_Block_%28LEGACY%29) · [Revision 24065](https://nucleartech.wiki/w/index.php?oldid=24065) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Reactor_Remote_Control_Block_%28LEGACY%29&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Reactor Remote Control Block.png](https://nucleartech.wiki/wiki/File:Block_Reactor_Remote_Control_Block.png) · IdkAName · CC BY-SA 4.0
- [Reactor Remote Control Block GUI.png](https://nucleartech.wiki/wiki/File:Reactor_Remote_Control_Block_GUI.png) · IdkAName · CC BY-SA 4.0
- [Reactor-Remote-Control-Block-Example.png](https://nucleartech.wiki/wiki/File:Reactor-Remote-Control-Block-Example.png) · T3435ryt · CC BY-SA 4.0
- [Reactor-Remote-Control-Block-Labeled.png](https://nucleartech.wiki/wiki/File:Reactor-Remote-Control-Block-Labeled.png) · T3435ryt · CC BY-SA 4.0
- [Slot Spark Battery.png](https://nucleartech.wiki/wiki/File:Slot_Spark_Battery.png)
