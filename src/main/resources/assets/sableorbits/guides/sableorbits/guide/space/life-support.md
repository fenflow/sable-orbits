---
navigation:
  title: "Life Support (NTM: Space)"
  parent: sableorbits:space/index.md
  position: 70
item_ids:
  - ntmspace:air_scrubber
  - ntmspace:air_vent
  - ntmspace:algae_film
  - ntmspace:hydrobay
  - ntmspace:lox_tank
  - ntmspace:oxy_plss
  - ntmspace:saltleaf
---

# Life Support (NTM: Space)

Surviving in the inhospitable environments found in outer space requires either specialized equipment and well sealed armor, or a pressurized environment.

## Primary Life Support System (PLSS)

The primary life support system, also known as a **PLSS**, is the main way of enabling survival on spacewalks and on the surface of other [planets and moons](solar-system.md). When in an environment where a player can't breathe unassisted, it will automatically activate, draining 1 mB of oxygen every half a second, providing over 2 hours of breathable air.

### Crafting

A PLSS can be crafted in a [crafting table](https://minecraft.wiki/w/Crafting_Table) with the following recipe:

<Recipe id="ntmspace:oxy_plss" />

### Compatible Armors

The PLSS can be combined with most [armors](https://nucleartech.wiki/wiki/Armors) in an [armor modification table](../hbm/armor-modifications.md), the compatible armors are as follows:

- Steam Suit
- T45 Power Armor
- Steel Ranger Armor
- AJR Power Armor
- Remnants Power Armor
- M1TTY Environment Suit
- HEV Mark IV
- Fau Armor
- DNT Nano Suit
- Trenchmaster Armor

### Usage

Once a PLSS has been crafted and fitted to a compatible armor, it must be filled with [oxygen](../fluids/liquid-oxygen.md). It can be filled by either placing it in the output slot of a [tank or barrel](../hbm/fluids.md) filled with oxygen, by standing in front of a [refueling station](../hbm/refueling-station.md) set to oxygen, or by using an **oxygen tank** while wearing the armor.

An oxygen tank can be crafted with the following recipe:

## Air Vent

In order to make an entirely enclosed space safe to breathe within, an **air vent** can be placed and supplied with a constant stream of [oxygen](../fluids/liquid-oxygen.md). Air vents will consume 400 mB/s of oxygen until a room is fully pressurized at 0.2 atm, sufficient for breathing unassisted (only one is necessary, you don't need a full 1atm to survive!).

The room will be fully pressurized once the entire volume of the room is filled, requiring 1mB of oxygen per block. Once the room is pressurized, it will only consume a continuous trickle, consuming 10 mB/s of oxygen on average.

In order to enter/leave the pressurized room, it is desirable to create an airlock, so you don't lose an entire base worth of oxygen every time you open the door. All [animated NTM doors](../hbm/doors.md) are considered sealed, which means they can be used to create an airlock. Vanilla doors will not work to seal rooms!

Air breathing machines will operate as expected within a pressurized room, however, note that they will increase oxygen consumption of the air vent, and with a high enough load will decrease the total pressure of the room, so be careful with those 10 mB/t [fluid burners](../hbm/fluid-burner.md)!

### Crafting

Air vents can be crafted in a crafting table with the following recipe:

<Recipe id="ntmspace:air_vent" />

### Regenerating Oxygen

Regenerating oxygen on [orbital stations](native-orbital-station.md) is quite simple. There exist specialized algae films that, while effective, can only hold their shape in microgravity (see: orbit). On any bodies with gravity however, oxygen can be recovered from carbon dioxide through the use of industrial greenhouses.

In order to capture the [CO2](../fluids/carbon-dioxide.md) produced by air breathing machines or the regular trickle rate, a CO2 scrubber will be required, which is crafted like so:

<MachineRecipe id="ntmspace:assembly_machine/airscrubber" />

The CO2 produced by this machine can then be piped into a microgravity algae film, which is crafted with saltleaf from [Laythe](solar-system.md#laythe) like so:

<MachineRecipe id="ntmspace:assembly_machine/algaefilm" />

This will produce oxygen, which can be piped back into the air vent for a continuous loop. Note that air lost from airlock cycling will not be recovered.

In cases where the algae film is not viable, industrial greenhouses can be used to convert CO2 continuously into O2, and also produce food to eat at the same time. This machine is crafted like so:

<MachineRecipe id="ntmspace:assembly_machine/hydrobay" />

About 16 of these growing continuously can replenish a single air vent worth of atmosphere, or just one if provided with fertilizer.

## Wiki attribution

[Life Support (NTM: Space)](https://nucleartech.wiki/wiki/Life_Support_%28NTM:_Space%29) · [Revision 14986](https://nucleartech.wiki/w/index.php?oldid=14986) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Life_Support_%28NTM%3A_Space%29&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).
