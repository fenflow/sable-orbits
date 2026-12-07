---
navigation:
  title: "Redstone-over-Radio"
  parent: sableorbits:hbm/index.md
  position: 420
item_ids:
  - hbm:radio_torch_sender
  - hbm:radio_torch_receiver
  - hbm:radio_torch_reader
  - hbm:radio_torch_logic
  - hbm:radio_torch_counter
  - hbm:radio_torch_controller
  - hbm:rbmk_display_blank
  - hbm:rbmk_gauge
  - hbm:rbmk_graph
  - hbm:rbmk_indicator
  - hbm:rbmk_key_pad
  - hbm:rbmk_lever
  - hbm:rbmk_numitron
  - hbm:rbmk_terminal
  - hbm:radio_telex
  - hbm:rtty_designator
  - hbm:rtty_pager
---

# Redstone-over-Radio

Redstone-over-Radio (RoR) lets a factory send ordinary redstone strengths, machine measurements, or text commands without running a wire between the endpoints. Give the sender and its receiving devices the same channel ID. Channels are separate for each dimension, so two devices on different bodies or in different station dimensions do not share a channel.

![A room with Redstone-over-Radio controls and displays](../figures/room_with_ror_stuff.png)

## Crafting

The six RoR torch recipes each make four torches. The advanced torch recipes appear alongside their controls below.

### Transmitter and Receiver

<Recipe id="hbm:radio_torch_sender" fallbackText="" />

<Recipe id="hbm:radio_torch_receiver" fallbackText="" />

## Basic Operation

1. Attach a **Transmitter** to the side of a block carrying a redstone signal or to a container with a comparator output. A fluid barrel or chest can serve as an input. The transmitter reads the block it is attached to.
2. Place a **Receiver** at the destination and wire its output to a redstone lamp for testing. Both endpoints need to be loaded and in the same dimension.
3. Open each torch, enter the same ID, such as `workshop`, and click **Save Settings** on both. The pinned Continuum build allows up to 15 characters in the channel name. Leave both torches in their ordinary redstone passthrough and State Change modes for the first test.
4. Change the input after saving. The transmitter broadcasts the new strength and the receiver recreates it. If the source is a chest or tank, the normal signal describes how full it is on the 0–15 redstone scale.

Several receivers can use one broadcast. Give unrelated transmitters different channels. The pinned radio system adds together integer messages sent on the same channel in the same tick, while competing text messages can overwrite each other.

## Intermediate Operation

### Custom Mapping

Switch a torch from passthrough to custom mapping to use the 16 entries in its setup screen. A **Transmitter** looks up its input strength and sends the text in that row. For example, give row 0 the text `idle` and row 15 the text `full`. A **Receiver** looks up incoming text and uses the number of the matching row as its output strength. Set row 15 to `full` on the receiving side to light a lamp at full power. Save both devices after changing their maps.

An empty transmitter row sends no message. A custom receiver outputs zero for text it cannot match. If you use the same text in multiple receiver rows, the highest of those rows wins.

### State Change and Polling

- **State Change** on a transmitter broadcasts after the input changes. A State Change receiver keeps its latest output until a new message arrives.
- **Polling** on a transmitter continuously sends its current value. A Polling receiver expects fresh updates and returns to zero when the stream stops.
- A State Change transmitter paired with a Polling receiver produces a short pulse when the input changes. Use Polling on both ends when the output should disappear if the sender is unloaded.

## Advanced Operation

### Item Counter

The counter reads the actual number of matching items in an attached inventory. Configure up to three item filters and give each a channel. Choose the matching mode to determine whether the filter also checks the item's variant. Its result can exceed 15, so use a **Logic Receiver** for thresholds or a **Numitron** to display the count.

<Recipe id="hbm:radio_torch_counter" fallbackText="" />

### Logic Receiver

Connect the logic receiver to a channel carrying a number or text. For each desired redstone output, choose an operator and enter a comparison value. The numeric operators compare whole numbers. The text operators compare equality or check whether the incoming message contains a substring. The ordering control changes which matching row takes priority when several rules apply.

For a low-stock alarm, filter an item in a crate with the Item Counter. Set its channel to `ironstock`. Subscribe a Logic Receiver to `ironstock` and configure an output of 15 when the count is less than 64. Connect a lamp to that receiver. Unlike a comparator threshold, the alarm responds to the selected item and its count.

<Recipe id="hbm:radio_torch_logic" fallbackText="" />

### Reader

Attach a Reader directly to a supported machine. Configure up to eight channel/value pairs in its menu. Hover the **V** button to see the values provided by the block it can currently read. Enter a value name beside its channel and save. Different machines expose different values.

For a fluid barrel, enter `fillpercent` on channel `coolant` and set a Gauge to read `coolant` over a 0–100 range. Use `fill` for the volume in mB, or `type` for the reported fluid name. For a reactor, a Reader can feed a graph or gauge from values such as `columnheat` on a supported RBMK fuel column. Check the machine's **V** list before assuming it supports a value.

<Recipe id="hbm:radio_torch_reader" fallbackText="" />

### Controller

A Controller listens for commands and passes them to its attached machine. Set the channel, hover **V** to check what the machine accepts, and save the settings. Write a command as `name!parameter`. Separate multiple parameters with colons.

For example, attach a Controller to a fluid barrel and set its channel to `barrelmode`. Enable a Keypad button and configure that same channel with `setmode!2` to switch the barrel to Output mode. The barrel accepts 0 for Input, 1 for Input/Output, 2 for Output, and 3 to close both directions. A command such as `setmode!0:2` switches to Input unless Input is already selected, in which case it switches to Output.

<Recipe id="hbm:radio_torch_controller" fallbackText="" />

## Panels and Wireless Tools

Craft a **Blank RoR Panel** as the base for panel blocks. Use a screwdriver to open a panel's setup screen, then enable the rows you want, configure their channels, and set labels. Controls send on those channels. Displays listen.

| Device | Function |
| --- | --- |
| Keypad | Up to four buttons with configured messages and channels. State Change sends on press. Polling keeps a button latched and repeats its value until you press it again. |
| Lever | Physical panel control for sending a configured signal. |
| Indicator | Visual state light for a monitored channel. |
| Gauge | Up to four analog readings. Set the minimum and the point at which the gauge enters its red zone. |
| Graph | Plots a channel's readings over time. |
| Numitron | Displays a transmitted number. |
| Terminal | Accepts console commands and can display incoming messages. |
| TELEX Machine | Sends and receives text over radio. |
| Designator and Pager | Handheld tools for interacting with RoR channels. |

<Recipe id="hbm:rbmk_display_blank" fallbackText="" />

<Recipe id="hbm:rbmk_key_pad" fallbackText="" />

<Recipe id="hbm:rbmk_gauge" fallbackText="" />

## Further Reading

The main wiki article covers component placement and example circuits. Its companion reference lists machine-specific values and commands. Use the in-game **V** menu for the supported keys on your current machine.

[HBM's Nuclear Tech Wiki — Redstone-over-Radio](https://nucleartech.wiki/wiki/Redstone-over-Radio) · [Values & Commands](https://nucleartech.wiki/wiki/Redstone-over-Radio/Values_%26_Commands)

Wiki image credit · [Room with RoR stuff, uploaded by Halaybasi](https://nucleartech.wiki/wiki/File:Room_with_RoR_stuff.png)
