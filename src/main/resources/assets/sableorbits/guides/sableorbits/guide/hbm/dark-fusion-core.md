---
navigation:
  title: Dark Fusion Core
  parent: sableorbits:hbm/index.md
  position: 730
item_ids:
  - hbm:dfc_core
  - hbm:dfc_emitter
  - hbm:dfc_receiver
  - hbm:dfc_injector
  - hbm:dfc_stabilizer
---

# Dark Fusion Core

The Dark Fusion Core is a late-game plant that amplifies an input beam and captures the resulting power as HE. It combines a fuel injector, core, emitter, receiver, and stabilization equipment. Obtain the components with the [Plasma Forge](plasma-forge.md).

![DFCeeNew](../figures/dfceenew.png)

## DFC Fuels

The wiki lists Antischrabidium, BF Rocket Fuel, antimatter, schrabidium trisulfide, tritium, deuterium, xenon, poisonous mud, liquid oxygen, and liquid hydrogen. The fuel affects the energy yield and what production chain must run beside the plant. Check both feed slots and the installed catalysts.

## Components

| Component | Function |
| --- | --- |
| Core | Receives the beam and holds a core item and catalysts. The interface displays the fuel pair, field strength, and heat saturation. |
| Emitter | Sends an energy beam toward the core. Supply electricity and cooling. |
| Receiver | Converts the outgoing beam to HE. Arrange an output network with room for the intended load. |
| Stabilizer | Maintains the restriction field while the reaction runs. Install the suitable lens. |
| Fuel Injector | Moves the fuel streams into the core. |
| Tungsten Crate | Can take the place of the receiver for processing items with the beam, including Yharonite production. |

### Plasma Forge recipes

<MachineRecipe id="hbm:plasma_forge/dfccore" />

<MachineRecipe id="hbm:plasma_forge/dfcemitter" />

<MachineRecipe id="hbm:plasma_forge/dfcreceiver" />

<MachineRecipe id="hbm:plasma_forge/dfcinjector" />

<MachineRecipe id="hbm:plasma_forge/dfcstabilizer" />

## Reactor Setup

Align emitter, core, and receiver before turning on the beam. Connect the cryogel loop for the components that require it. Supply the two fuels, fit the catalysts and lens, and bring the stabilizer online. Start at low beam energy and confirm that fuel delivery, the restriction field, and the receiver behave as expected before adding input.

## Safety

The active beam harms players and can ignite nearby entities with a line of sight to the core. Keep walkways out of the beam and establish a shutdown control outside the reaction area. Falling field strength or rising heat saturation can precede catastrophic failure. Shut down on a cooling or containment loss.

## Power Generation

Changing the beam input, catalyst pair, cooling, or fuel can affect the output and the safe operating range. Run small trials with the actual setup. The receiver and its HE network must be ready before output is increased.

[HBM's Nuclear Tech Wiki — DFC](https://nucleartech.wiki/wiki/DFC)

Wiki image credits · [DFCeeNew, uploaded by Halaybasi](https://nucleartech.wiki/wiki/File:DFCeeNew.jpg)
