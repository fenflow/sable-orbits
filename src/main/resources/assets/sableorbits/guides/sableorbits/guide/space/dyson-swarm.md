---
navigation:
  title: "Dyson Swarm (NTM: Space)"
  parent: sableorbits:space/index.md
  position: 200
item_ids:
  - ntmspace:dyson_converter_anatmogenesis
  - ntmspace:dyson_converter_he
  - ntmspace:dyson_converter_tu
  - ntmspace:dyson_launcher
  - ntmspace:dyson_receiver
  - ntmspace:sat_dyson_relay
  - ntmspace:swarm_member
---

# Dyson Swarm (NTM: Space)

<WikiImage file="RHlzb25fc3dhcm0ucG5n" />

A very dense Dyson swarm viewed from a terraformed Moho

**Dyson swarms** are an endgame way of producing immense power and terraforming entire atmospheres in [NTM: Space](ntm-space.md), utilizing a large swarm of individual near-solar satellites. Instead of using solar panels, each swarm member captures and collimates a significant portion of a stars energy, sending it to linked receivers. These swarm members can be launched from anywhere within the [solar system](solar-system.md).

Dyson swarms are considered an endgame resource automation challenge, and, due to swarm member attenuation rates being calculated based on total swarm members, will encourage players to either work together - or annihilate each other - in order to maximise power outputs.

## Dyson Swarm Member

<WikiImage file="TWFjaGluZV9EeXNvbl9Td2FybV9NZW1iZXIucG5n" />

Dyson Swarm Member

Dyson swarms consist of thousands of **swarm members** encircling the parent star of a system, and energy production from the swarm scales based on the number of members in a swarm. These satellites do not last indefinitely however, they attenuate (decay) over time, with the chance of decay increasing as the number of swarm members increase. With 1,024 members the decay rate is 1 satellite every 5 seconds (100 ticks), which exactly balances the rate a single non-upgraded [assembler](../hbm/assembly.md) can produce the swarm members.

Swarm Count:Energy Equivalence

| Swarm member count | Power produced |
| --- | --- |
| 1 | 12.16kHE/s |
| 2 | 12.66kHE/s |
| 4 | 13.72kHE/s |
| 8 | 16.12kHE/s |
| 16 | 22.22kHE/s |
| 32 | 41.74kHE/s |
| 64 | 141.88kHE/s |
| 128 | 1.42MHE/s |
| 256 | 83.87MHE/s |
| 512 | 51.26GHE/s |
| 1024 | 150.45THE/s |
| 2048 | 85.64PHE/s |
| 4096 | 773.08PHE/s |

Dyson swarm members are assembled in an assembly machine with the following recipe:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="ntmspace:assembly_machine/dysonmember" />

## Dyson Spinlauncher

<WikiImage file="TWFjaGluZV9EeXNvbl9TcGlubGF1bmNoZXIucG5n" />

Dyson Spinlauncher

Dyson swarm members must be launched into solar orbit via the use of a huge centrifugal launch platform, known as the **Spinlauncher**. The spinlauncher launches 4 swarm members at a time, consuming a large amount of electricity to do so. The launcher must have a [satellite ID chip](satellites.md) installed in order to begin launching swarm members. Swarm members are inserted into the launcher via the port at the front.

The spinlauncher is assembled with the following recipe:

[Plasma Forge](../hbm/plasma-forge.md)

Dyson Spinlauncher

Duration: 60.0s
 Consumption: 200MHE/s
 **Total:** 12.0GHE
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="ntmspace:plasma_forge/dysonlauncher" />

FEED ME A FAT TETO

## Dyson Receiver

<WikiImage file="TWFjaGluZV9EeXNvbl9SZWNlaXZlci5wbmc" />

Dyson Receiver

This receiver is the main machine required for collecting energy from the swarm. It collimates the immense energy collected from the swarm into a immensely powerful beam. Setting up requires only a satellite ID chip that is matched to an existing swarm.

These receivers can be pointed at [tungsten crates](../hbm/crates.md) in order to produce [yharonite](../hbm/yharonite.md), requiring approximately 666 swarm members in order to perform the transmutation.

This machine is assembled with the following recipe:

Dyson Receiver

Duration: 60.0s
 Consumption: 200MHE/s
 **Total:** 12.0GHE
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="ntmspace:plasma_forge/dysonreceiver" />

## Dyson Anatmogenesis Terraformer

<WikiImage file="TWFjaGluZV9EeXNvbl9BbmF0bW9nZW5lc2lzX1RlcnJhZm9ybWVyLnBuZw" />

Dyson Anatmogenesis Terraformer

> *an- = without*
>
> *atmo- = vapour, air (from atmosphere)*
>
> *genesis = creation*

This machine provides the most utility out of all the currently available Dyson converters, accepting a beam from a receiver and providing a direct energy to mass conversion, producing planetary scale atmospheric gases, terraforming any planet or moon as a player sees fit.

By default it will release oxygen into an atmosphere, making it breathable once it crosses the 0.1atm threshold for breathing. A fluid identifier can be used to switch the gas emitted, and a [screwdriver](../hbm/screwdriver.md) can switch it between emitting or extracting gases from the atmosphere.

If powered with 150THE/s power from a swarm (equivalent to a swarm size of 1,024), it will take 8 hours to reach 0.1atm of pressure.

This machine is assembled with the following recipe:

Dyson Anatmogenesis Terraformer

Duration: 60.0s
 Consumption: 200MHE/s
 **Total:** 12.0GHE
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="ntmspace:plasma_forge/dysonconverteranatmo" />

## Dyson Power Converter

<WikiImage file="TWFjaGluZV9EeXNvbl9Qb3dlcl9Db252ZXJ0ZXIucG5n" />

Dyson Power Converter

This converting machine converts the energy beam directly into HE via magnetic field deformation. At full swarm power it is capable of generating 1EHE in only 1 second.

This machine is assembled with the following recipe:

Dyson Power Converter

Duration: 60.0s
 Consumption: 200MHE/s
 **Total:** 12.0GHE
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="ntmspace:plasma_forge/dysonconverterhe" />

## Dyson Heat Converter

<WikiImage file="TWFjaGluZV9EeXNvbl9IZWF0X0NvbnZlcnRlci5wbmc" />

Dyson Heat Converter

This converting machine exposes a heat plate that [boilers](../hbm/steam.md) and other heat receiving machines can accept TU from. Due to Java integer limits, this will quite easily max out any heat generation with only a few swarm members.

This machine is assembled with the following recipe:

Dyson Heat Converter

Duration: 60.0s
 Consumption: 200MHE/s
 **Total:** 12.0GHE
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="ntmspace:plasma_forge/dysonconvertertu" />

## Wiki attribution

[Dyson Swarm (NTM: Space)](https://nucleartech.wiki/wiki/Dyson_Swarm_%28NTM:_Space%29) · [Revision 24719](https://nucleartech.wiki/w/index.php?oldid=24719) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Dyson_Swarm_%28NTM%3A_Space%29&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Dyson swarm.png](https://nucleartech.wiki/wiki/File:Dyson_swarm.png) · Mellow · CC BY-SA 4.0
- [Machine Dyson Swarm Member.png](https://nucleartech.wiki/wiki/File:Machine_Dyson_Swarm_Member.png) · Mellow · CC BY-SA 4.0
- [Machine Dyson Spinlauncher.png](https://nucleartech.wiki/wiki/File:Machine_Dyson_Spinlauncher.png) · Mellow · CC BY-SA 4.0
- [Machine Dyson Receiver.png](https://nucleartech.wiki/wiki/File:Machine_Dyson_Receiver.png) · Mellow · CC BY-SA 4.0
- [Machine Dyson Anatmogenesis Terraformer.png](https://nucleartech.wiki/wiki/File:Machine_Dyson_Anatmogenesis_Terraformer.png) · Mellow · CC BY-SA 4.0
- [Machine Dyson Power Converter.png](https://nucleartech.wiki/wiki/File:Machine_Dyson_Power_Converter.png) · Mellow · CC BY-SA 4.0
- [Machine Dyson Heat Converter.png](https://nucleartech.wiki/wiki/File:Machine_Dyson_Heat_Converter.png) · Mellow · CC BY-SA 4.0
