---
navigation:
  title: Dyson swarm and converters
  parent: sableorbits:space/index.md
  position: 200
item_ids:
  - ntmspace:swarm_member
  - ntmspace:dyson_launcher
  - ntmspace:dyson_receiver
  - ntmspace:dyson_converter_he
  - ntmspace:dyson_converter_tu
  - ntmspace:dyson_converter_anatmogenesis
  - ntmspace:sat_dyson_relay
---
# Dyson swarm and converters

Dyson Swarm Members collect energy in solar orbit and direct it to Dyson Receivers. The swarm supports large power networks, heat production and planet-scale atmospheric work. Use [Rocket Transporter Pads](rocket-transporter.md) to connect production lines supplied by different planets.

![Dyson swarm](../figures/dyson_swarm.png)

## Dyson Swarm Member

Each launched member adds to the same system-wide swarm addressed by its satellite ID. The wiki’s reference curve shows output rising rapidly as the swarm grows, while attenuation regularly removes members. Treat the displayed power as a live reading and keep production running to replace losses.

| Swarm members | Wiki reference output |
| --- | --- |
| 1 | 12.16 kHE/s |
| 2 | 12.66 kHE/s |
| 4 | 13.72 kHE/s |
| 8 | 16.12 kHE/s |
| 16 | 22.22 kHE/s |
| 32 | 41.74 kHE/s |
| 64 | 141.88 kHE/s |
| 128 | 1.42 MHE/s |
| 256 | 83.87 MHE/s |
| 512 | 51.26 GHE/s |
| 1,024 | 150.45 THE/s |
| 2,048 | 85.64 PHE/s |
| 4,096 | 773.08 PHE/s |

<MachineRecipe id="ntmspace:assembly_machine/dysonmember" />

## Dyson Spinlauncher

Install a Satellite ID-Chip, supply HE and feed swarm members to the front of the launcher. The machine launches in groups of four. Keep the selected satellite ID with the production line so new members replenish the intended swarm.

## Dyson Receiver

Install a Satellite ID-Chip linked to the existing swarm and point the receiver at the intended converter. Its beam can also be used for special transmutation, such as the wiki’s tungsten crate to yharonite example. Deploy a Satellite Dyson Relay around the receiver’s body so collection can continue at night.

<MachineRecipe id="ntmspace:assembly_machine/satdysonrelay" />

## Dyson Anatmogenesis Terraformer

Point a receiver at this converter to add or extract planetary atmosphere. Oxygen is the default output. Use a fluid identifier to choose another gas and a screwdriver to switch emission and extraction. Raising a planet’s oxygen level takes sustained beam power. Use the [Atmosphere Scanner](atmosphere-tools.md) to measure progress.

## Dyson Power Converter

Converts a receiver’s beam to HE. Route that output to storage or the electric grid.

## Dyson Heat Converter

Supplies TU at its heat plate. Place the boiler or another heat consumer at the output. The useful output is limited by the connected heat system.

## Plasma Forge recipes

<MachineRecipe id="ntmspace:plasma_forge/dysonlauncher" />

<MachineRecipe id="ntmspace:plasma_forge/dysonreceiver" />

<MachineRecipe id="ntmspace:plasma_forge/dysonconverteranatmo" />

<MachineRecipe id="ntmspace:plasma_forge/dysonconverterhe" />

<MachineRecipe id="ntmspace:plasma_forge/dysonconvertertu" />

[Dyson Swarm on HBM’s Nuclear Tech Wiki](https://nucleartech.wiki/wiki/Dyson_Swarm_%28NTM%3A_Space%29).

Wiki image credits · [Dyson swarm, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Dyson_swarm.png)
