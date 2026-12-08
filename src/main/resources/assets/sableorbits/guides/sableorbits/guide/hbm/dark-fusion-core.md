---
navigation:
  title: "DFC"
  parent: sableorbits:hbm/index.md
  position: 730
item_ids:
  - hbm:dfc_core
  - hbm:dfc_emitter
  - hbm:dfc_injector
  - hbm:dfc_receiver
  - hbm:dfc_stabilizer
---

# DFC

<WikiImage file="REZDZWVOZXcuanBn" />

A DFC reactor with lithium catalysts.

The **Dark Fusion Core** (**DFC**) is the ultimate reactor of the mod, capable of generating many GHEs of power per tick, even in weak configurations. In terms of power generation, it is likely the only reactor one would ever need. It has 10 fuel types.

It has a proclivity for "melting down" violently via [Fölkvangr field](https://nucleartech.wiki/wiki/F%C3%B6lkvangr_Field).

DFC components are forged in a [plasma forge](plasma-forge.md). They require welded  **osmiridium** plates and maximum **plasma input energy**.

## DFC Fuels

List of all compatible fuels, from best to worst. The number is the energy multiplier the fuel provides, which is used in the power generation calculations.

1. [Antischrabidium](../fluids/antischrabidium.md) (2.7)
2. [BF Rocket Fuel](../fluids/bf-rocket-fuel.md) (2.5)
3. [Antimatter](../fluids/antimatter.md) (2.2)
4. [Schrabidium trisulfide](../fluids/schrabidium-trisulfide.md) (2.0)
5. [Tritium](../fluids/tritium.md) (1.7)
6. [Deuterium](../fluids/deuterium.md) **/**  [Xenon gas](../fluids/xenon-gas.md) (1.5)
7. [Poisonous mud](../fluids/poisonous-mud.md) (1.4)
8. [Liquid oxygen](../fluids/liquid-oxygen.md) (1.2)
9. [Liquid hydrogen](../fluids/liquid-hydrogen.md) (1.0)

## Components

### Core

The core is where the main reaction occurs and is the namesake of the reactor. It requires 2 reaction catalysts and core item to properly operate in addition to the rest of the components.

It receives an energy beam sent by the emitter (explained below) which triggers the reaction and increases the power of the beam by a significant amount, for it to be absorbed by a receiver (also explained below).

The GUI of the core has 4 indicators: first fuel type, second fuel type, restriction field strength, and heat saturation.

While running, the core's size varies depending on the fuel amount, with its maximum size being if fuel is at maximum, shrinking as its internal fuel reserve does. If the restriction field reaches 0%, the DFC explodes. Heat saturation shows how many chained emitters can be added to the core. If it reaches 100%, it will also explode.

**Warning:** While running, the core will set nearby players and entities on fire and deal large amounts of damage if they aren't properly protected with armor and have a line of sight to the core. The armors that protect from the core are:

- [PaA battle hazmat suit](https://nucleartech.wiki/wiki/Vanilla-Like_Armors#PaA_Alloy_Armor).
- [Liquidator suit armor](https://nucleartech.wiki/wiki/Vanilla-Like_Armors#Liquidator_Suit_Armor).
- [Remnants power armor](https://nucleartech.wiki/wiki/Remnants_Power_Armor).
- [Fau armor](fau-armor.md).
- [DNT nano suit](dnt-nano-suit.md).
- [Euphemium armor](https://nucleartech.wiki/wiki/Euphemium_Armor).

*Note: Euphemium armor, DNT nano suit and Fau armor requires  [yharonite](yharonite.md), which can only be made after the DFC is turned on.*

[Plasma Forge](plasma-forge.md)

Dark Fusion Core

Duration: 600.0s
 Consumption: 2.0GHE/s
 **Total:** 1.2THE
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="hbm:plasma_forge/dfccore" />

### Emitter

<ItemImage id="hbm:dfc_emitter" />

The emitter.

The **Emitter** is the component that supplies the core with the energy to trigger its reaction. It must be constantly cooled with  [cryogel](../fluids/cryogel.md) while running, otherwise it will immediately melt into a lava source block. As noted above, it is possible to chain multiple emitters together by pointing them into one another and into a primary emitter aimed at a core, however, the efficiency of energy from chained emitters is only 95%, though this is likely insignificant compared to the energy output of the core itself.

The output level of an emitter can be adjusted between 1 - 100% (with 0% being off).

**Warning:** The beam also deals 50 damage to players and destroys most blocks that don't have very high blast resistance.

[Plasma Forge](plasma-forge.md)

DFC Emitter

Duration: 60.0s
 Consumption: 10.0MHE/t
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="hbm:plasma_forge/dfcemitter" />

### Receiver

<ItemImage id="hbm:dfc_receiver" />

The receiver.

The **Receiver** is the component that absorbs the generated energy from the core and outputs it as electricity. Do note to properly point this component to where the beam will arrive from, otherwise it'll be destroyed. This component also requires cryogel cooling like the emitter or it too will melt.

[Plasma Forge](plasma-forge.md)

DFC Receiver

Duration: 60.0s
 Consumption: 10.0MHE/t
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="hbm:plasma_forge/dfcreceiver" />

### Stabilizer

<ItemImage id="hbm:dfc_stabilizer" />

The stabilizer.

The **Stabilizer** contains the reaction of the core (noted by the restriction field level) and prevents it from exploding in normal operating ranges. It requires a  lens to operate, which will eventually need to be replaced, though, it has very high durability. It also has an adjustable output between 1 - 100%, with higher levels providing higher core restriction at the cost of more energy and lens durability consumed.

[Plasma Forge](plasma-forge.md)

DFC Stabilizer

Duration: 60.0s
 Consumption: 10.0MHE/t
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="hbm:plasma_forge/dfcstabilizer" />

### Fuel Injector

<ItemImage id="hbm:dfc_injector" />

The fuel injector.

The **Fuel Injector** is how the core receives its 2 fuel types. It does not have any slots for fluid containers, so fuel can only be supplied externally via pipes. The fluid types can be changed via fluid identifiers, which will automatically update the core's fuel types. It does not require power to work.

[Plasma Forge](plasma-forge.md)

DFC Fuel Injector

Duration: 60.0s
 Consumption: 10.0MHE/t
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="hbm:plasma_forge/dfcinjector" />

### Tungsten Crate

<ItemImage id="hbm:crate_tungsten" />

A tungsten crate.

The **Tungsten Crate** is an alternative to the receiver, instead of producing electricity from the beam, it can use the heat it produces to instantly smelt items and turn  [polonium-210](polonium-210.md) into  [yharonite](yharonite.md). The crate can also be used to charge the  [crucible](https://nucleartech.wiki/wiki/Crucible_%28Weapon%29)

### Reactor Setup

<WikiImage file="REZDZWVOZXcuanBn" />

Example DFC setup.

1. Place a  fuel injector at the x,z position the core will be at.
2. A  receiver or a  tungsten crate can be placed at an appropriate position and desired height at most 15 blocks away pointed at the center.
3. Place the  emitter and  stabilizers in similar positions and heights.
4. Finally, place a  dark fusion core in the direct center right above the fuel injector at the right height (using temporary scaffolding if necessary).

While there is a 15 block maximum distance, there is no minimum distance, meaning it is possible to make it highly compact in a 3x3 space.

### Safety

Remember to have stabilizers online at all times and it is good practice to have a backup running, which is why most designs have 2 stabilizers, besides for symmetry.

A [high energy field jammer](high-energy-field-jammer.md) can prevent much of the destruction from a Fölkvangr field, but the core will still be destroyed.

## Power Generation

The following formula is used to calculate the amount of power to generate per second:

P=(w⋅100)⋅f1⋅f2⋅c⋅95000

- *P* represents power output in HE/s.
- *w* represents the input energy from the emitter(s) (0-100%).
- *f1* represents the first fuel's energy multiplier.
- *f2* represents the second fuel's energy multiplier.
- *c* represents the core type's multiplier.

### Core Types

| Type | Multiplier |
| --- | --- |
| <WikiCellImage file="U2xvdF9WaWJyYW50X1Npbmd1bGFyaXR5XyhBTVNERkNfQ29yZSkucG5n" width="20" height="20" /> Vibrant Singularity | 500 |
| <WikiCellImage file="U2xvdF9UaW55X1dvcm1ob2xlXyhBTVNERkNfQ29yZSkucG5n" width="20" height="20" /> Tiny Wormhole | 650 |
| <WikiCellImage file="U2xvdF9FeWVfb2ZfSGFybW9ueV8oQU1TREZDX0NvcmUpLnBuZw" width="20" height="20" /> Eye of Harmony | 800 |

 Crafting Table

## Pros and Cons

### Pros

- Generates ludicrous amounts of energy, even when compared to the input.
- Can be scaled to an excessive degree.
- Required for a few very late-game recipes.
- Can be quite compact.

### Cons

- Requires launching of [Tom](../space/satellites.md#gerald-the-construction-android) to acquire large amounts of a required resource: [osmiridium](osmiridium.md)

- Can destroy a huge amount of area via Fölkvangr field if any mistake occurs, which are often easy to make.

- Needs huge amounts of power just to get the reaction started.

- Cannot be within both proximity and line of sight of the core without fire/hazard protection.

## Trivia

- It is based off of the Combine [Dark Fusion Reactor](https://combineoverwiki.net/wiki/Dark_Energy#Dark_Fusion_Reactor) from Half-Life 2.
- According to Bob, the DFC is powered by "Satanic energy", which is why a pentagram can be seen in the fuel injector's GUI.

  The DFC experimental renderer.

  On release `1.0.27X3633` (specifically, commit `94c8552`/`94c8552bc867e5a48f583d2b97c4cfa9346e24b0`) on September 20, 2020, the DFC received a special experimental render effect that turned the bright "orb" into a dark one using a similar effect to the End Portal.

  - It was reverted back to normal on release `1.0.27X3731` (commit `7159f83`/`7159f83d2d86d566cc1c708f1a5a62247b0dff3a`) on December 27, 2020.
  - On a tangential note, there is a typo in this version that notes itself as version `X3365`.

## Gallery

- DFC with nominal fuel levels.

  DFC with nominal fuel levels.
- DFC with low fuel levels, note the reduced size.

  DFC with low fuel levels, note the reduced size.
- Diagram of the setup.

  Diagram of the setup.

## Wiki attribution

[DFC](https://nucleartech.wiki/wiki/DFC) · [Revision 25382](https://nucleartech.wiki/w/index.php?oldid=25382) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=DFC&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [DFCeeNew.jpg](https://nucleartech.wiki/wiki/File:DFCeeNew.jpg) · Halaybasi · CC BY-SA 4.0
- [Block DFC Emitter.png](https://nucleartech.wiki/wiki/File:Block_DFC_Emitter.png) · Halaybasi · CC BY-SA 4.0
- [Block DFC Receiver.png](https://nucleartech.wiki/wiki/File:Block_DFC_Receiver.png) · Halaybasi · CC BY-SA 4.0
- [Block DFC Stabilizer.png](https://nucleartech.wiki/wiki/File:Block_DFC_Stabilizer.png) · Halaybasi · CC BY-SA 4.0
- [Block DFC Fuel Injector.png](https://nucleartech.wiki/wiki/File:Block_DFC_Fuel_Injector.png) · Halaybasi · CC BY-SA 4.0
- [Block Tungsten Crate.png](https://nucleartech.wiki/wiki/File:Block_Tungsten_Crate.png) · Mellow · CC BY-SA 4.0
- [Slot Eye of Harmony (AMSDFC Core).png](https://nucleartech.wiki/wiki/File:Slot_Eye_of_Harmony_%28AMSDFC_Core%29.png)
- [Slot Tiny Wormhole (AMSDFC Core).png](https://nucleartech.wiki/wiki/File:Slot_Tiny_Wormhole_%28AMSDFC_Core%29.png)
- [Slot Vibrant Singularity (AMSDFC Core).png](https://nucleartech.wiki/wiki/File:Slot_Vibrant_Singularity_%28AMSDFC_Core%29.png)
