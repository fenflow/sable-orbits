---
navigation:
  title: "Oil Derrick & Pumpjack"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:machine_pumpjack
  - hbm:machine_well
---

# Oil Derrick & Pumpjack

<WikiImage file="TWFjaGluZV9PaWxfRGVycmljay5wbmc" />

Oil derrick

The **Oil Derrick** and **Pumpjack** are machines that extract [crude oil](../fluids/crude-oil.md) and [natural gas](../fluids/natural-gas.md) from oil deposits that are directly below them. When supplied with power, they will begin to drill downwards until they cannot drill further or reach an oil deposit. Upon reaching a deposit, they will continuously extract oil and gas from it until the deposit is entirely depleted as indicated in the GUI.

The derrick and pumpjack are nearly identical with the pumpjack only differing compared to the derrick in the fact that it consumes 4 kHE/s rather than 2 kHE/s, has a more expensive recipe, and more efficiently and rapidly extracts oil from deposits with a smaller ratio of natural gas yielded per unit. As well as this, the pumpjack requires materials derived from oil in order to craft, meaning that the derrick must be crafted before the pumpjack.

**Caution.** If [uranium ore](uranium.md) or [asbestos ore](asbestos.md) are destroyed when drilling down to a deposit, dangerous gasses will be released on the surface which can poison the player.

## GUI and Operation

|  |  |
| --- | --- |
| <WikiCellImage file="SW5nb3RfYWR2YW5jZWRfYWxsb3kucG5n" width="35" height="35" /> | **This section contains outdated information, specifically *oil derrick GUI image*.** It should be updated and/or refactored as soon as possible; click here to do so. |

*See: [Guide: Petroleum Processing](petroleum.md) for more info on finding deposits.*

<WikiImage file="T2lsX0RlcnJpY2tfR1VJLnBuZw" />

Oil derrick GUI with important areas highlighted in blue and numbered. (Outdated)

The GUI for the derrick and pumpjack can be accessed by interacting with the machines at any point and is identical between the two of them minus a difference in title.

1. **Power Buffer.** Buffer that the machine draws HE from to operate.
2. **Battery Slot.** Accepts power from valid items placed in its slot.
3. **Status Indicator.** Will display a green check mark when fully functional and a red exclamation point when there is an error of any sort (no deposit, depleted deposit, no power).
4. **Crude Oil Buffer.** 64,000 mB buffer that crude oil is pushed to when extracted.
5. **Crude Oil IO.** Pushes crude oil into valid item containers in its topmost slot.
6. **Natural Gas Buffer.** 64,000 mB buffer that natural gas is pushed to when extracted.
7. **Natural Gas IO.** Pushes natural gas into valid item containers in its topmost slot.
8. **Upgrade Slots.** Accepts machine upgrades, a list of which can be seen by hovering over the blue square.

Once an oil deposit is found, the derrick or pumpjack should be placed directly above it and then supplied with power. During operation, the derrick will spew oil particles from its topmost point and the pumpjack will begin moving in a pumping motion.

<WikiImage file="TWFjaGluZV9QdW1wamFjay5wbmc" />

Pumpjack

The two machines have the following differing stats:

**Derrick**

- Consumes 2 kHE/s during operation.
- Extracts 500 mB of crude oil and a random amount of natural gas between 100-500 mB in a 2.5 second cycle.
- After each cycle, the oil deposit block being extracted from has a 5% chance of being depleted.

**Pumpjack**

- Consumes 4 kHE/s during operation.
- Extracts 750 mB of crude oil and a random amount of natural gas between 50-250 mB in a 1.25 second cycle.
- After each cycle, the oil deposit block being extracted from has a 2.5% chance of being depleted, half that of a derrick.

In total, this means that the pumpjack is on average 3x as efficient at extracting oil and 3x as fast at doing so while producing the same amount of natural gas as the derrick.

## Wiki attribution

[Oil Derrick & Pumpjack](https://nucleartech.wiki/wiki/Oil_Derrick_%26_Pumpjack) · [Revision 22948](https://nucleartech.wiki/w/index.php?oldid=22948) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Oil_Derrick_%26_Pumpjack&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Oil Derrick.png](https://nucleartech.wiki/wiki/File:Machine_Oil_Derrick.png) · Mellow · CC BY-SA 4.0
- [Oil Derrick GUI.png](https://nucleartech.wiki/wiki/File:Oil_Derrick_GUI.png) · InstantNootles · CC BY-SA 4.0
- [Machine Pumpjack.png](https://nucleartech.wiki/wiki/File:Machine_Pumpjack.png) · Mellow · CC BY-SA 4.0
- [Ingot advanced alloy.png](https://nucleartech.wiki/wiki/File:Ingot_advanced_alloy.png)
