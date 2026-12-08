---
navigation:
  title: "Redstone-over-Radio"
  parent: sableorbits:hbm/index.md
  position: 420
item_ids:
  - hbm:radio_telex
  - hbm:radio_torch_controller
  - hbm:radio_torch_counter
  - hbm:radio_torch_logic
  - hbm:radio_torch_reader
  - hbm:radio_torch_receiver
  - hbm:radio_torch_sender
  - hbm:rbmk_display_blank
  - hbm:rbmk_gauge
  - hbm:rbmk_graph
  - hbm:rbmk_indicator
  - hbm:rbmk_key_pad
  - hbm:rbmk_lever
  - hbm:rbmk_numitron
  - hbm:rbmk_terminal
  - hbm:rtty_designator
  - hbm:rtty_pager
---

# Redstone-over-Radio

<WikiImage file="Um9vbV93aXRoX1JvUl9zdHVmZi5wbmc" />

A room with RoR components.

**Redstone-over-Radio** is a complex mechanic in NTM that allows for the advanced monitoring and control of various industrial systems through the use of transmitters, receivers, and even basic arithmetic comparison components. One of the simplest but most powerful uses of RoR is in the replacing of the vanilla comparator with a much more versatile and easily used device.

## Crafting

Each RoR component is relatively cheap with the most expensive component requiring a [microchip](electronics.md), though each component requires glowstone which necessarily gates their acquisition behind entering the nether.

Recipes

Component

Recipe

Redstone-Over-Radio Transmitter

<Recipe id="hbm:radio_torch_sender" />

Redstone-Over-Radio Receiver

<Recipe id="hbm:radio_torch_receiver" />

Redstone-Over-Radio Item Counter

<Recipe id="hbm:radio_torch_counter" />

Redstone-Over-Radio Logic Receiver

<Recipe id="hbm:radio_torch_logic" />

Redstone-Over-Radio Reader

<Recipe id="hbm:radio_torch_reader" />

Redstone-Over-Radio Controller

<Recipe id="hbm:radio_torch_controller" />

## Basic Operation

<WikiImage file="Um9SX3RyYW5zbWl0dGVyLnBuZw" />

RoR transmitter with a valid 10 character long ID.

*Note: Changes to RoR components must be manually saved by pressing the "Save Settings" button*

The most basic components in RoR are the transmitter and receiver. In order to set up transmission, the ID field (which can be composed of any 10 ASCII characters) must be equal in both the transmitter and receiver.

Multiple receivers will work as expected, with each receiver correctly reading the transmitted state. Multiple transmitters however are **not** supported. Each transmitter will simply write over the previous signal, with whatever transmitter happens to broadcast last having the final say. Due to the arbitrary nature of what an RoR signal can represent, there is no signal prioritization.

When placed on a block or part of a machine which outputs a comparator signal (fluid tank, crate, etc), the RoR transmitter will output a signal that is equivalent to its vanilla counterpart which will be immediately sent out to all receivers.

RoR components have similar placement rules to levers, being able to stick to any side of a solid block, even upside-down. In addition to sticking to solid blocks, they can also be attached to blocks they can interact with, like non-solid blocks with comparator output (e.g. chests), direct redstone output (e.g. radars) or in the case of the item counter, any block with an inventory (e.g. the item port on any multiblock machine).

## Intermediate Operation

<WikiImage file="Um9SX3RyYW5zbWl0dGVyX2N1c3RvbV9wYXNzdGhyb3VnaC5wbmc" />

RoR transmitter set to custom mapping.

Transmitters and receivers are by default set to read and transmit signals exactly as vanilla comparators operate with a linearly increasing output according to the fullness of the container they are reading from. This behavior can be changed to a custom mapping by clicking the first button in the GUI of the transmitter, switching it to custom mapping mode. In this mode, the original signal that would be sent out by the transmitter is marked with the number next to the input field and can be changed by typing in any number between 0 and 15. When the transmitter reads a comparator signal equal to the number next to this field, it will then output a signal of whatever strength is input into this box.

This behavior only functions when set in a transmitter and will not influence the operation of any receiver that is set to its ID.

### State Change vs. Polling

The next button present in this menu changes the RoR transmitter from only sending out a signal upon a change in the read comparator value (State Change) to constantly sending out a signal of its current comparator value (Polling). Unlike custom mapping, this setting does have an effect upon the behavior of receivers when set in addition to transmitters.

The most obvious instance where this option applies is if the transmitter is set to state change whereas the receiver is set to polling then when the receiver detects a change and sends out a signal, the receiver will pulse for only a single tick as the transmitter only outputted the signal for a single tick after the state change. The default behavior of state change may also cause RoR circuits to not function until a change in the system, meaning that a transmitter set to detect when a crate becomes full by sending out a signal only when the comparator value is equal to 15 will never activate as the state will never shift.

## Advanced Operation

The final RoR components are substantially more complex than previous components, especially the logic receiver which is capable of a variety of arithmetic and string matching functions to allow for very advanced behaviors to be implemented.

### Item Counter

<WikiImage file="Um9SX2l0ZW1fY291bnRlci5wbmc" />

RoR item counter interface with item designation slots on the right.

The item counter is relatively simple but is made more complex by the fact that it is capable of superseding the previous limit of 15 on signal strength. As the name suggests, it counts items in containers but on the scale of individual items rather than as a measure of fullness like a comparator. Once attached to a valid block, items can be placed in the blue box on the right side of the interface to designate which item in the container should be counted and the ID field to the left determines to which receivers it will send its signal.

The exact behavior of what types of items it counts can be changed by right clicking the item in the blue box to change it between **Item Matches** and **Item and Meta Matches**. Due to the fact that the count of items in an inventory can greatly exceed the standard Minecraft max redstone signal of 15, the item counter is complemented in its function well by the next RoR component: the logic receiver.

### Logic Receiver

The logic receiver can perform a variety of comparison operations on a received signal in comparison to a specified constant and perform them in a specific order. The constant can be specified in the field to the left of the redstone output number displayed and the manner in which the constant is evaluated can be specified with the button to the left of the constant field. The function of each operator where it is not already obvious is below:

- **Signal MATCHES String**. Output if the text of the signal received is exactly equal to the constant. (e.g. Signal 15, Constant 15 = Match)
- **Signal DOES NOT MATCH String**. Output if the text of the signal received is **NOT** exactly equal to the constant. (e.g. Signal 15, Constant 14 = Match)
- **Signal CONTAINS String**. Output if the text of the signal contains the constant. (e.g. Signal 15, Constant 1 = Match)
- **Signal DOES NOT CONTAIN String**. Output if the text of the signal does **NOT** contain the constant. (e.g. Signal 15, Constant 2 = Match)

Each specified logical operation will occur in a set order and any operations performed after another will take precedence (operations for higher outputs are considered more important). This behavior can be switched to the opposite direction by pressing the first button to the right of the ID field which is by default set to evaluate the top-leftmost condition first and move down and rightwards.

### Reader

*A list of values and commands can be found [here](radio-values-and-commands.md).*

<WikiImage file="Um9SX3JlYWRlci5wbmc" />

RoR reader interface.

The reader is a transmitting device that reads values relating to certain machines and then sends them on specified frequencies, of which there are 8 that can be set in its GUI. It can be set up by designating a frequency in the ID section and a value in the V section; the V button on the top right corner shows all available values that can be read when hovered over.

As opposed to transmitters and comparators (which are limited to values from 0 to 15), the reader can send any integer or string. It can be paired with a receiver by setting it to custom mapping and setting a value to output a certain redstone signal. It can also be paired with a logic receiver, an RoR gauge, an RoR numeric display, and an RoR graph.

It is important to note that not all machines are compatible with the reader.

#### Example

Fluid barrels are compatible with RoR readers, and can have the following values read:

- **type**: Outputs a string with the fluid's [unlocalized name](https://nucleartech.wiki/wiki/OpenComputers_Integration/Unlocalized_Names) in all caps.
- **fill**: The amount of fluid in the barrel in mB.
- **fillpercent**: The amount of fluid in the barrel in percentage (0 for empty, 100 for full).

### Controller

*A list of values and commands can be found [here](radio-values-and-commands.md).*

The controller is a receiving device that receives a command sent over a frequency and applies it to a machine. Its GUI is fairly simple and consists of a single ID section to input the frequency; the V button shows all available commands when hovered over.

It uses polling by default.

All commands are of the form `<command_name>!<parameter1>:<parameter2>`, where `!` separates the command name from the parameters and `:` separates the parameters from themselves.

It is important to note that not all machines are compatible with the controller.

#### Example

Fluid barrels are compatible with RoR controllers, and can have the following command executed:

- **setmode!mode**: An integer that sets the input/output mode of the barrel, those being:

  - 0: Input
  - 1: Input/Output
  - 2: Output
  - 3: None
- **setmode!mode:fallback**: A variant of the first command that has an extra fallback parameter that sets another mode if the one on the first parameter is already selected, allowing the command to essentially switch between the two.

Every panel's "components" must first be enabled by using the red buttons in their GUI, and they each present text underneath that also can be set up in the GUI.

### Panels

|  |  |
| --- | --- |
| <WikiCellImage file="T2lsX3JlZmluZXJ5X2J1cnN0X3JlbmRlci5wbmc" width="19" height="35" /> | **This page/section is severely lacking in information as it is unfinished.** Click here to help with its completion. |

Panels are devices that, unlike torches, are blocks that are built to resemble and function like control panels. Every panel is crafted with a blank redstone-over-radio panel, and each of them can be configured with a screwdriver.

Panels can be divided into 2 different categories, those being:

- **Interactive**: Panels that can be interacted with and transmit signals to receiving devices.
- **Aesthetic**: Panels that show information that is received from transmitting devices.

#### Keypad

<WikiImage file="Um9SX2tleXBhZC5wbmc" />

RoR keypad interface.

The redstone-over-radio keypad is an interactive device that can be configured with up to 4 buttons which can each transmit 1 value across 1 channel, which is especially useful when paired up with controllers. Each button can also have their color (in hexadecimal) edited in the GUI.

When in state change mode, buttons send a signal once when pressed; while when in polling mode, they remain pressed and send a signal every tick until they are pressed again.

#### Gauge

<WikiImage file="Um9SX2dhdWdlLnBuZw" />

RoR gauge interface.

The redstone-over-radio gauge is an aesthetic device that can be configured with up to 4 gauges which can each show a value being transmitted from an ID via a pointer in an analog gauge. Each gauge can also have their pointer's color (in hexadecimal) edited in the GUI.

Each gauge can be set up with a minimum and a maximum value (where the default is 0 and 100), where the maximum value actually denotes the start of the red zone in the gauge, which extends to 150% of the maximum value.

## Wiki attribution

[Redstone-over-Radio](https://nucleartech.wiki/wiki/Redstone-over-Radio) · [Revision 21690](https://nucleartech.wiki/w/index.php?oldid=21690) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Redstone-over-Radio&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Room with RoR stuff.png](https://nucleartech.wiki/wiki/File:Room_with_RoR_stuff.png) · Halaybasi · CC BY-SA 4.0
- [RoR transmitter.png](https://nucleartech.wiki/wiki/File:RoR_transmitter.png) · InstantNootles · CC BY-SA 4.0
- [RoR transmitter custom passthrough.png](https://nucleartech.wiki/wiki/File:RoR_transmitter_custom_passthrough.png) · InstantNootles · CC BY-SA 4.0
- [RoR item counter.png](https://nucleartech.wiki/wiki/File:RoR_item_counter.png) · InstantNootles · CC BY-SA 4.0
- [RoR reader.png](https://nucleartech.wiki/wiki/File:RoR_reader.png) · IdkAName · CC BY-SA 4.0
- [RoR keypad.png](https://nucleartech.wiki/wiki/File:RoR_keypad.png) · IdkAName · CC BY-SA 4.0
- [RoR gauge.png](https://nucleartech.wiki/wiki/File:RoR_gauge.png) · IdkAName · CC BY-SA 4.0
- [Oil refinery burst render.png](https://nucleartech.wiki/wiki/File:Oil_refinery_burst_render.png) · UFFR
