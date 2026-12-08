---
navigation:
  title: "Teleporter"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:machine_teleporter
---

# Teleporter

| Teleporter |  |
| --- | --- |
| <WikiCellImage item="hbm:machine_teleporter" /> |  |
| Information |  |
| Category | Utility |
| Dimensions | 1x1x1 |
| Consumption | **1.0M[HEs](power.md) per operation** |
| Progression Tier | [Earlygame](https://nucleartech.wiki/wiki/Earlygame#Processing_Oil) |
| Relative Effort | High |

The **Teleporter** is used to instantly transport entities (players, [mobs](https://nucleartech.wiki/wiki/Category:Mobs), [items](https://nucleartech.wiki/wiki/Category:Items), etc.) to the linked position.

## Crafting

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/teleporter" />

### Entanglement Kit

Entanglement Kit is a core component of the teleporter.

[Assembly Machine](assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/entanglementkit" />

## Usage

Right-click a block with the telelinker to set the desired exit position, then shift-click the teleporter with the telelinker to configure the teleporter. The teleporter can hold up to 1.5MHE in its buffer and requires 1MHE per teleportation operation. It does not have a GUI, energy is strictly provided via [cable](red-copper-cable.md), and the destination is visible as a tooltip. If the teleporter has sufficient power and a set destination, it will spawn cyan particles to indicate that it is ready for use.

### NTM: Space

The teleporter is way more costly to use in [NTM: Space](../space/ntm-space.md), due to 2 changes:

- The teleporter has an internal buffer of 16,000[mB](https://nucleartech.wiki/wiki/Units#Volumd_%28mB%29) and requires  [N-MASS(II) Driver Fuel](../fluids/n-mass-ii-driver-fuel.md) in order to work.
- The entanglement kit needs  [krypton gas](https://nucleartech.wiki/w/index.php?title=Krypton_Gas&action=edit&redlink=1) instead of xenon gas to assemble.

## Notes

- Due to the teleporter requiring the telelinker, which can only be configured by being at the desired exit position, the teleporter cannot be used to teleport to places that haven't been visited yet.
- The teleporter does work across dimensions, however it is advised to have an exit teleporter or a portal nearby as the teleporter is strictly one-way.
- The teleporter will place entities on top of the block that was linked, linking a wall or a roof may cause entities to teleport into solid blocks, so it is advised to only link to floors with sufficient clearance.
- The teleporter is the fastest way of transferring items across dimensions, however the per operation cost of 1MHE might make it impractical for this purpose. In this case, it's advised to use a conveyor boxer to batch as many items as possible and then send the box through the teleporter, allowing many stacks to be sent for the same energy cost.
- The teleporter will teleport objects on conveyor belts if the conveyor belt runs directly over the teleporter, if the exit position is directly below another conveyor belt (with the effective position being the conveyor belt itself due to the height offset), the teleporter will place the item on that second belt seamlessly.

## Wiki attribution

[Teleporter](https://nucleartech.wiki/wiki/Teleporter) · [Revision 24003](https://nucleartech.wiki/w/index.php?oldid=24003) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Teleporter&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Teleporter.png](https://nucleartech.wiki/wiki/File:Block_Teleporter.png) · IdkAName · CC BY-SA 4.0
