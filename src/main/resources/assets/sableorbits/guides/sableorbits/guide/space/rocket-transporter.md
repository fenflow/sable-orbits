---
navigation:
  title: Rocket Transporter Pad and Linker
  parent: sableorbits:space/index.md
  position: 180
item_ids:
  - ntmspace:transporter_rocket
  - ntmspace:transporter_linker
---
# Rocket Transporter Pad and Linker

Rocket Transporter Pads move items and fluids between linked locations. Hydrogen and oxygen fuel their transport flights.

![Rocket Transporter Pad GUI](../figures/rocket_transporter_pad_gui.png)

## Crafting

<MachineRecipe id="ntmspace:assembly_machine/transporterrocket" />

<Recipe id="ntmspace:transporter_linker" fallbackText="" />

## Operation

### Linking

Place and name one pad. Sneak-use a Transporter Pad Linker on it to save its location. Use that linker normally on the other pad and choose the saved pad in the selection menu. A linked destination leaves the available list until it is unlinked.

### Sending

Connect item or fluid loading at the send pad’s edge and extraction at the destination. Feed hydrogen and oxygen to the launch supply. The screen’s slider sets how much cargo accumulates before a flight. A threshold of 32 corresponds to 32 items or 32,000 mB of fluid. Mixed cargo can contribute to the same threshold. Required fuel depends on the route’s delta-v and the mass being sent. If a loaded pad remains idle, check the link, threshold and both propellant tanks.

Use the [Rocket Launch Pad](launch-pad.md) for a piloted orbital rocket or dedicated satellite launch.

[Rocket Transporter Pad on HBM’s Nuclear Tech Wiki](https://nucleartech.wiki/wiki/Rocket_Transporter_Pad_%28NTM%3A_Space%29).

Wiki image credits · [Rocket Transporter Pad GUI, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Rocket_Transporter_Pad_GUI.png)
