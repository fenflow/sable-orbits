---
navigation:
  title: "Radar"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:machine_radar
  - hbm:machine_radar_large
---

# Radar

| Radar |  |
| --- | --- |
| <WikiCellImage file="UmFkYXJfc21hbGwucG5n" width="96" height="96" /> |  |
| Information |  |
| Category | [Defensive machinery](https://nucleartech.wiki/wiki/Category:Warfare_machines) |
| Dimensions | TBA |
| Consumption | **10.0 k[HE](power.md)/s** (500 HE/t) |
| Progression Tier | [Pre-nuclear](pre-nuclear.md) |
| Relative Effort | Medium |

**Radars** are a collection of two machines that can both detect airborne objects (any object above y=110), map out surrounding loaded terrain, and designate targets for weaponry. The small radar is capable of performing all of these functions within an approximately **2000x2000** block area centered on itself when provided with 10kHE/s of energy.

Radars are the only means of constructing automated [missile](https://nucleartech.wiki/wiki/Missiles) defense and early warning systems.

### Crafting

[Assembly Machine](assembly.md)

## Large Radar

| Radar |  |
| --- | --- |
| <WikiCellImage file="TWFjaGluZV9MYXJnZV9SYWRhci5wbmc" width="96" height="96" /> |  |
| Information |  |
| Category | [Defensive machinery](https://nucleartech.wiki/wiki/Category:Warfare_machines) |
| Dimensions | TBA |
| Consumption | **10.0 k[HE](power.md)/s** (500 HE/t) |
| Progression Tier | [Nuclear age](reactors.md) |
| Relative Effort | Low |

The **Large Radar** acts the exact same as the regular radar except that it covers a **6000x6000** block area.

### Crafting

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/radarlarge" />

## GUI and Operation

<WikiImage file="UmFkYXJfTGlua19HVUkucG5n" />

Radar linking GUI with fields for targeted weaponry and a screen.

The radar's GUI has a multitude of functions which are described in text when hovering over their icons. The primary point of interest in the radar's GUI is the large screen which will display any airborne entities that it detects as well as information about them, such as what type of object it is, what tier it is (if it is a missile), and its exact position in the world.

When detecting any entity, the radar will emit a redstone signal whose exact output conditions can be changed with buttons in the main radar GUI. In typical operation, it will output a full strength redstone signal whenever it detects any airborne object. Usually this is used for either early missile or artillery warning systems or anti ballistic missile deployment setups by wiring the redstone output into a missile launch pad.

Additional functionality is contained in the menu accessible by clicking the purple icon in the bottom left and is described below.

1. **Weaponry Linkers**. Slots for [radar linkers](https://nucleartech.wiki/w/index.php?title=Radar_Linker&action=edit&redlink=1) connected to weapons to be placed in. When a linker with a valid target is placed inside of a numbered slot, that weapon can then be directed to fire at a position that the mouse is hovered over on the main radar screen by pressing the corresponding number key. This behavior works with artillery, missile launching pads, and rocket artillery.
2. **Screen Linker**. Slot for radar linkers connected to radar screens to be placed in. Radar screens show the main radar display on their front face and allow for remote access to all of the radar's functionality.
3. **Battery Slot**. Slot for any power containing item.

## Wiki attribution

[Radar](https://nucleartech.wiki/wiki/Radar) · [Revision 24339](https://nucleartech.wiki/w/index.php?oldid=24339) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Radar&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Large Radar.png](https://nucleartech.wiki/wiki/File:Machine_Large_Radar.png) · Mellow · CC BY-SA 4.0
- [Radar Link GUI.png](https://nucleartech.wiki/wiki/File:Radar_Link_GUI.png) · InstantNootles
- [Radar small.png](https://nucleartech.wiki/wiki/File:Radar_small.png) · InstantNootles
