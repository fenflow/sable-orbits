---
navigation:
  title: "Vehicle Assembly Base (NTM: Space)"
  parent: sableorbits:space/index.md
  position: 10
item_ids:
  - ntmspace:machine_rocket_assembly
  - ntmspace:rocket_custom
  - ntmspace:rp_l_20
---

# Vehicle Assembly Base (NTM: Space)

|  |  |
| --- | --- |
| <WikiCellImage item="ntmspace:crystal_cleaned" /> | **This page is about a topic/feature from the [NTM: Space](ntm-space.md) [fork](https://en.wikipedia.org/wiki/Fork_%28software_development%29) of the mod.** |

<WikiImage file="TWFjaGluZV9WZWhpY2xlX0Fzc2VtYmx5X0Jhc2UucG5n" />

Vehicle assembly base.

The **Vehicle Assembly Base** is a machine in NTM: Space that is used to construct orbital rockets for traveling to [space stations](native-orbital-station.md), other [celestial bodies](solar-system.md), and for launching [satellites](satellites.md) and stations into orbit.

## Crafting

The vehicle assembly base is crafted in an [assembly machine](../hbm/assembly.md) with the following recipe:

## Usage

<WikiImage file="R1VJX1ZBQi5wbmc" />

GUI of a VAB with important areas highlighted and numbered

After placing the assembly base with sufficient vertical space above it, rockets can now be constructed within. It accepts rocket parts and drives in the various slots, which can be stacked up to 8 fuselages/thrusters to create more powerful stages, which are as follows:

1. **Payload input**, accepts the landing capsule, orbital station core, or satellite that you wish to launch
2. **Stage designer**, accepts fuel tanks in the top slot, fins and landing legs in the middle slot, and thrusters in the bottom slot. The arrows can be used to cycle through the stages of the rocket.
3. **Construction button**, constructs the rocket and inputs it into the result slot. If the rocket designer slots are empty and the result slot has a valid rocket, this button can be used to deconstruct a rocket.
4. **Result slot**, this is where the constructed rocket will be output.
5. **Start drive**, a programmed drive can be placed here for flight planning, these drives are associated with the currently selected stage
6. **Destination drive**, a programmed drive can be placed here as well, once both drives are inserted, the current stage will show whether or not it can make the currently specified journey

## Example Rocket

<WikiImage file="VkFCX3JldHVybl9zdGFnZS5wbmc" />

The return stage of the rocket, for traveling from the surface of the Mun back to Earth

<WikiImage file="VkFCX2xhdW5jaF9zdGFnZS5wbmc" />

The launch stage of the rocket, to take the upper stage from the Earth to the surface of the Mun

Each stage of a designed rocket can make a single journey segment (eg. Earth -\> Mun), and multiple stages can't be consumed for a single journey. To demonstrate this, here is an example rocket that is designed to travel from the Earth, to the Mun, and then back again (a two-stage rocket).

Note the use of the [programmed drives](drive-processor.md) in the drive planner, the top slot being where the rocket is launching from, and the bottom slot being where the rocket is traveling to.

Also note that the return stage must be constructed first before the lower stages can be built.

It is ideal to make your upper stages as light as possible, since the lower stages must lift the entirety of the rocket above them!

## Wiki attribution

[Vehicle Assembly Base (NTM: Space)](https://nucleartech.wiki/wiki/Vehicle_Assembly_Base_%28NTM:_Space%29) · [Revision 22537](https://nucleartech.wiki/w/index.php?oldid=22537) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Vehicle_Assembly_Base_%28NTM%3A_Space%29&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Vehicle Assembly Base.png](https://nucleartech.wiki/wiki/File:Machine_Vehicle_Assembly_Base.png) · Mellow · CC BY-SA 4.0
- [GUI VAB.png](https://nucleartech.wiki/wiki/File:GUI_VAB.png) · Mellow · CC BY-SA 4.0
- [VAB return stage.png](https://nucleartech.wiki/wiki/File:VAB_return_stage.png) · Mellow · CC BY-SA 4.0
- [VAB launch stage.png](https://nucleartech.wiki/wiki/File:VAB_launch_stage.png) · Mellow · CC BY-SA 4.0
- [Slot Cleaned Mineral Crystals.png](https://nucleartech.wiki/wiki/File:Slot_Cleaned_Mineral_Crystals.png)
