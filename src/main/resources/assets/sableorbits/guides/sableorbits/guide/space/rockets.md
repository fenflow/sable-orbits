---
navigation:
  title: Vehicle Assembly Base and orbital rockets
  parent: sableorbits:space/index.md
  position: 10
item_ids:
  - ntmspace:machine_rocket_assembly
  - ntmspace:rocket_custom
  - ntmspace:rp_l_20
---
# Vehicle Assembly Base and orbital rockets

The Vehicle Assembly Base (VAB) turns a payload, fuel tanks, engines and optional landing equipment into an Orbital Rocket item. Set the machine somewhere with room above it, and choose a landing capsule for crewed flight or a satellite for an uncrewed mission.

![Vehicle Assembly Base](../figures/machine_vehicle_assembly_base.png)

## Crafting

<MachineRecipe id="ntmspace:assembly_machine/rocketassembly" />

<MachineRecipe id="ntmspace:assembly_machine/rp_legs_20" />

## Usage

1. Choose a payload. The VAB accepts a Landing Capsule, Orbital Station payload or a compatible satellite.
2. Place fuselages in the top stage slot, fins or landing legs in the middle, and engines in the bottom. Use the arrows to move between stages. The stage designer accepts stacks of up to eight fuselages or thrusters. Match propellants to the engines and check the size of the whole rocket.
3. Set the stage’s starting body in the upper planner slot and its destination in the lower one. Check whether the available delta-v covers the route. Delta-v measures how much the rocket can change its speed. Engine efficiency and propellant mass determine how much a stage can deliver.
4. Build the rocket and take it from the result slot. Put it in a [Rocket Launch Pad](launch-pad.md) to fuel it. To dismantle a rocket, empty the designer slots and press the construction control with the rocket in the result slot.

## Example rocket

For an Earth–Mun round trip, build the stage directly under the capsule first. Give the return stage a Mun start drive and an Earth destination drive. Then assemble the lower launch stage with Earth as the start and the Mun as the destination. A single flight leg uses one stage. Keep the return stage light because the lower stage must lift it too.

The plain Size 20 liquid fuselages trade tank capacity for rocket height and mass. You can also place those parts as [adjustable tanks](../sable-orbits/liquid-fuselages.md) on a physical hull. Landing legs are part of the rocket's stage hardware. The assembled Orbital Rocket flies through the NTM navigation system. For a player-built Sable hull that flies as a structure, see [Orbital stations with Sable Orbits](../sable-orbits/orbital-stations.md).

[Vehicle Assembly Base on HBM’s Nuclear Tech Wiki](https://nucleartech.wiki/wiki/Vehicle_Assembly_Base_%28NTM%3A_Space%29).

Wiki image credits · [Vehicle Assembly Base, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Machine_Vehicle_Assembly_Base.png)
