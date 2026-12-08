---
navigation:
  title: "Rocket Transporter Pad (NTM: Space)"
  parent: sableorbits:space/index.md
  position: 180
item_ids:
  - ntmspace:transporter_linker
  - ntmspace:transporter_rocket
---

# Rocket Transporter Pad (NTM: Space)

**Rocket transporter pads** are the premier item transport solution between planets within the [Solar System](solar-system.md) in [NTM: Space](ntm-space.md). Instead of requiring the incredibly expensive [N-MASS(II)](../fluids/n-mass-ii-driver-fuel.md) fuel, it can transport items between planets with any fuel, such as [hydrogen](../fluids/liquid-hydrogen.md), which can be produced from just [water](../fluids/water.md).

## Crafting

Rocket transporter pads are assembled two at a time in an [assembly machine](../hbm/assembly.md) with the following recipe:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/transporterrocket" />

Linking pads together requires the crafting of a transporter pad linker, which is crafted in a [crafting table](https://minecraft.wiki/w/Crafting_Table) with the following recipe:

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="ntmspace:transporter_linker" />

## Operation

<WikiImage file="VHJhbnNwb3J0ZXJfUGFkX0xpbmtlcl9HVUkucG5n" />

A transporter pad linker ready to connect two pads together

### Linking

Before a transporter pad can operate, it must be linked to another pad using a **transporter pad linker**. After placing and naming a transporter pad, a player must sneak-interact with the transporter pad while holding a transporter pad linker to save it to the linker, then interact with a second pad to open the pad selection menu, which will list all saved unlinked pads. Linking a pad will remove it from the list, but it will still be saved, so if the pad becomes unlinked for any reason, it'll return to the list automatically.

<WikiImage file="Um9ja2V0X1RyYW5zcG9ydGVyX1BhZF9HVUkucG5n" />

The sender pad, setup to only send once the buffers fill to x32 or more

### Sending

Items and fluids can be inserted into and extracted from the pad at any point on its circumference, which will fill buffers ready for transport. The slider in the GUI of the transporter pad can be used to specify the *sending threshold*; If the threshold is set to, say **x32**, then the transporter will not attempt sending until either the item buffers have 32 or more items, or the fluid buffers have 32,000mB or more fluid in them, or a combination of the two.

The pad can use any fuel, by default using hydrogen and [oxygen](../fluids/liquid-oxygen.md). All that matters is that either of the fuel buffers contain a rocket grade fuel, and that both buffers have enough fluid. The pad will fail to send anything if the fuel buffers aren't sufficiently filled, based on the **dV** requirement between two bodies and the mass to be sent.

## Wiki attribution

[Rocket Transporter Pad (NTM: Space)](https://nucleartech.wiki/wiki/Rocket_Transporter_Pad_%28NTM:_Space%29) · [Revision 24209](https://nucleartech.wiki/w/index.php?oldid=24209) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Rocket_Transporter_Pad_%28NTM%3A_Space%29&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Transporter Pad Linker GUI.png](https://nucleartech.wiki/wiki/File:Transporter_Pad_Linker_GUI.png) · Mellow · CC BY-SA 4.0
- [Rocket Transporter Pad GUI.png](https://nucleartech.wiki/wiki/File:Rocket_Transporter_Pad_GUI.png) · Mellow · CC BY-SA 4.0
