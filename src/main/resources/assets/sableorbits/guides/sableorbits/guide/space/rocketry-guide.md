---
navigation:
  title: "Guide: Rocketry (NTM: Space)"
  parent: sableorbits:space/index.md
  position: 100
item_ids:
  - ntmspace:launch_pad_rocket
---

# Guide: Rocketry (NTM: Space)

|  |  |
| --- | --- |
| <WikiCellImage item="ntmspace:crystal_cleaned" /> | **This page is about a topic/feature from the [NTM: Space](ntm-space.md) [fork](https://en.wikipedia.org/wiki/Fork_%28software_development%29) of the mod.** |

This article is about rocket designs in [NTM: Space](ntm-space.md), and also contains some tips for going to space as early as possible.

## Rocket Science for Dummies

Any custom missile parts can be used in the  [vehicle assembly base](rockets.md) to construct space travel capable rockets, however it is generally recommended to use the 2.0m parts for your rocket designs.

<WikiImage file="R1VJX1ZBQi5wbmc" />

GUI of a VAB with important areas highlighted and numbered

Rockets require 4 parts to operate:

- **Payload**: Landing capsule, satellite or even orbital station.
- **Fuselages**: Stores fuel for the rocket. Each stage can have up to 8.
- **Thrusters**: Provides thrust for the rocket. Must be the same or less than the number of fuselages.
- **Landing legs**: placed into the fin slots on any stages above the bottom most stage. Required to prevent the rocket from tipping on landing.

The GUI slots are:

1. Payload
2. Stage designer

   - accepts fuel tanks in the top slot, fins and landing legs in the middle slot, and thrusters in the bottom slot. The arrows can be used to cycle through the stages of the rocket.
3. Construct rocket button
4. Rocket output, constructed rockets can be placed here and disassembled by clicking the construct button.
5. Flight planner from slot: A StarDar drive placed in here will indicate to the VAB where this stage will launch *from*.
6. Flight planner to slot: A StarDar drive placed in here will indicate to the VAB where this stage will fly *to*.

One way rockets only need 1 stage. If you want or need to go back you need to build 2 stage rockets. The more destinations you will go in one flight, the more stages you need.

Stages are numbered from the bottom. In the guide stages will be present as you would build them in the game.

### ISP

**ISP** stands for *Specific Impulse*, in simple words fuel efficiency. The higher the ISP the better. The most efficient engines in NTM: Space for space travel are:

- Nuclear preheater (Balefire) engines (666 ISP).
- Hydrolox engines (380 ISP).
- Methalox engines (320 ISP).

Kerosene engines are lower efficiency but provide high thrust, useful for heavy stages or high gravity launches.

### Size

There are several fuselage sizes in the game: 10, 10/15, 15, 15/20 and 20.

- Size 10 - Thrusters are useless for non military rocket building because of godawful [thrust-to-weight ratio](https://en.wikipedia.org/wiki/Thrust-to-weight_ratio). Fuel tanks weight too much for the amount of fuel they can hold. Conclusion - **unusable**.
- Size 15 - Thrusters of this size can be used for visiting nearby planets, however it's impractical due to poor efficiency.

  - Only exception are nuclear engines. With an ISP of 666 and good TWR, they are the solid choice for visiting distant planets, but their material and fuel costs make them obsolete.
  - Fuel tanks are usable and even a bit more efficient, but they cost a little more and can only use 1 fuel type.
- Size 20 - "Industry standard" for space travel. Available in 1m, 3m, 6m and 12m.
- Sizes 10/15 and 15/20 - Only for fuselages, used for seamless transition in custom missiles, but ugly in rockets. Best choice for solid fuel rockets, if you don't care about their look.

### Thrusters

- Ion thruster - Available only in size 10. Has the highest ISP and lowest thrust. They can lift only 1500 kilograms of warhead mass. Useless for crewed rockets.
- Solid fuel thrusters - Cheapest engines, requiring  [high-speed steel](../hbm/high-speed-steel.md) and  [heating coils](../hbm/tungsten.md), but very fuel inefficient with an ISP of 195.

  - Solid fuel rockets to the moon require 7.5 stacks of  [solid fuel](../hbm/solid-fuel.md).
- Kerosene (liquid fuel) thrusters - Strongest engines. Optimized for atmosphere. Ideal for heavy rockets. They have an ISP of 306, not the best for long trips, but far better than all options before. It is available in 3 configurations.

  - Uses  [kerosene](../fluids/kerosene.md) and  [hydrogen peroxide](../fluids/hydrogen-peroxide.md).
- Methalox thrusters - Best vacuum engines before  [saturnite](../hbm/saturnite.md). ISP of 320 allows for efficient traveling to other planets. Very good for planets with thin or non-existent atmosphere.

  - Uses  [natural gas](../fluids/natural-gas.md) and  [liquid oxygen](../fluids/liquid-oxygen.md).
- Hydrolox (hydrogen) thrusters - Generally the best option. Best vacuum engine, combining low cost, cheap fuel and an ISP of 380, making this engine the best option. However, the construction of the engine itself is more expensive due to the requirement of saturnite.

  - Uses  [hydrogen](../fluids/liquid-hydrogen.md) and  [oxygen](../fluids/liquid-oxygen.md).
- Nuclear preheaters - These thrusters have an ISP of 666 and very good thrust; making them the strongest engines. But they are quite expensive to construct.

  - Uses  [balefire rocket fuel](../fluids/bf-rocket-fuel.md) (which is also expensive) and  [hydrogen peroxide](../fluids/hydrogen-peroxide.md).

### Fuel Tanks

- 1m-12m Liquid fuel fuselages - These are usually the best choice for rockets because of their versatility. In [VABs](rockets.md) and [orbital station](native-orbital-station.md) launching ports, information about the fuel tanks can be seen.

  - Dry mass is the mass of empty fuel tanks and other rocket parts. Wet mass is fuel mass plus all the rocket parts. You can put a single fuel fuselage to check for its wet and dry mass.
  - The dry mass and the volume of the tanks are listed in their descriptions.

### Fins

Custom missile fins can be used for custom rockets too! They are purely decorational, but some of them clip through models.

### Landing Legs

Do you want to be stranded on another planet and possibly die in a violent explosion? No? Then you should definitely put landing gear to your rocket. If you don't, the rocket will tip over and explode, dropping the  [hard drive](hard-drive.md) and itself with remaining stages as an item. To launch the rocket again you need to use a [rocket launch pad](https://nucleartech.wiki/w/index.php?title=Rocket_Launch_Pad_%28NTM:_Space%29&action=edit&redlink=1).

- Only put landing legs on the stages that will land on other celestial bodies.

### Limitations

You can put only 1 type of item in the respective slot and stack them up to 8. That means that 1 stage can contain a maximum of 8 fuel fuselages and 8 thrusters of one type.

Another limitation is that [VAB](rockets.md) and the rocket launch pad **DO NOT WORK** on orbital stations. To build and launch rockets from orbit you need an [orbital station](native-orbital-station.md) launching port.

## Tips

- Do not overpower your rocket. Use engines which are suitable for the environment you're launching from and travelling to.
- Make upper stage as light as possible.
- Vacuum and low gravity are your friends, they allow you to make cheap rockets.
- Go crazy! Experiment with different designs and configurations, make the most beautiful (or the ugliest) rockets imaginable. Your only limit is your fantasy... also recources and physics...

  - Also make sure that you can craft the  [hard drive](hard-drive.md) tier for your destination.

Recommended things to have before going to space:

- [Intermediate oil refinery](../hbm/petroleum.md) complex - Needed for [desh](../hbm/desh.md), [kerosene](../fluids/kerosene.md), [natural gas](../fluids/natural-gas.md), [rubber](../hbm/rubber.md) and [bakelite](../hbm/bakelite.md)/[polymer](../hbm/polymer.md).
- [Arc furnace](../hbm/arc-furnace.md) - Essential for producing [silicon](../hbm/silicon.md), which is used in [microchips](../hbm/electronics.md).
- [Electrolyser](../hbm/electrolysis-machine.md) - Needed to produce [oxygen](../fluids/liquid-oxygen.md) and [hydrogen](../fluids/liquid-hydrogen.md). It can later be replaced with the  [cryogenic distillation machine](cryogenic-distillation-machine.md) to produce [liquid nitrogen](../fluids/liquid-nitrogen.md), oxygen and [krypton](https://nucleartech.wiki/w/index.php?title=Krypton_Gas_%28NTM:_Space%29&action=edit&redlink=1).
- Any airtight suit - All [armors](https://nucleartech.wiki/wiki/Category:Armor) with the tooltip ***"can be used as a spacesuit"*** are suitable for space exploration. Best among cheapest armors is the [M1TTY environment suit](https://nucleartech.wiki/wiki/M1TTY_Environment_Suit). doubles as the cutest suit.
- [PLSS](life-support.md) - You need to breathe! Can be refuelled in any [liquid storage](../hbm/fluids.md) (barrel, tank, later with refuelling station).

## Tables

Below are 3 tables that show components required for launching satellites, orbital stations and rockets to other planets. Before looking at the tables read this:

- Kerosene and methalox thrusters require  [desh](../hbm/desh.md) ingots which can be made right after acquiring [light oil](../fluids/light-oil.md) in the [oil refinery](../hbm/oil-refinery.md).
- Kerosene thrusters require  [kerosene](../fluids/kerosene.md) and  [hydrogen peroxide](../fluids/hydrogen-peroxide.md).
- Methalox thrusters are made exactly as kerosene thrusters but require  [natural gas](../fluids/natural-gas.md) and  [liquid oxygen](../fluids/liquid-oxygen.md)
- Hydrolox thrusters require  [saturnite](../hbm/saturnite.md) which becomes accessible after producing  [bismuth](../hbm/bismuth.md).

If you're launching [satellites](satellites.md) from Earth's surface, in PLAN slots of VAB, put Earth as the destination.

*ALTERNATIVE means that this design uses Hydrolox engines, which requires saturnite.*

### Satellites

| Destination | Payload | Components |
| --- | --- | --- |
| <WikiCellImage file="S2VyYmluX3Nwb3JrLnBuZw" width="20" height="20" /> [Earth](solar-system.md#earth) ➡ Orbit | <WikiCellImage item="ntmspace:rp_sc_20" /> [Orbital Station](native-orbital-station.md) (64,000 kg) | - 3m Liquid Fuel Fuselages - 6x - [Kerosene](../fluids/kerosene.md) Thruster - 3x |
| <WikiCellImage file="S2VyYmluX3Nwb3JrLnBuZw" width="20" height="20" /> [Earth](solar-system.md#earth) ➡ Earth | <WikiCellImage item="hbm:satellite_miner_astro" /> [Asteroid Mining Ship](satellites.md) (64,000 kg) | - 12m Liquid Fuel Fuselage - 2x - Kerosene Triple Thruster - 2x |
|  | <WikiCellImage item="hbm:satellite_death_ray" /> [Orbital Death Ray](satellites.md) (48,000 kg) | - 12m Liquid Fuel Fuselage - 2x - Kerosene Thruster - 2x |
|  | <WikiCellImage item="hbm:satellite_precision_laser" /> [Orbital Precision Laser](satellites.md) (42,000 kg) | - 6m Liquid Fuel Fuselage - 2x - Kerosene Triple Thruster - 2x |
|  | <WikiCellImage item="hbm:satellite_detector" /> [Wideband Radio Emission Detector](satellites.md) (24,000 kg) | - 3m Liquid Fuel Fuselage - 3x - Kerosene Triple Thruster - 1x |
|  | 32,000 kg - 34,000 kg | - 3m Liquid Fuel Fuselage - 3x - Kerosene Thruster - 3x |
|  | 20,000 kg | - 3m Liquid Fuel Fuselage - 2x - Kerosene Thruster - 2x |
|  | 16,000 kg | - 6m Liquid Fuel Fuselage - 1x - Kerosene Thruster - 1x |

16,000 kg satellites can be launched from orbital stations by hand via right clicking. (Don't forget to configure them first.)

### Orbital Stations

| Destination | Components |
| --- | --- |
| <WikiCellImage file="S2VyYmluX3Nwb3JrLnBuZw" width="20" height="20" /> <WikiCellImage file="TWFjaGluZV9PcmJpdGFsX1N0YXRpb25fUG9ydC5wbmc" width="20" height="20" /> [Earth](solar-system.md#earth) ➡ [Orbital Station](native-orbital-station.md) | - 1m Liquid Fuel Fuselage - 2x - [Methalox](../fluids/natural-gas.md) Thruster - 1x |
| <WikiCellImage file="TWFjaGluZV9PcmJpdGFsX1N0YXRpb25fUG9ydC5wbmc" width="20" height="20" /> <WikiCellImage file="S2VyYmluX3Nwb3JrLnBuZw" width="20" height="20" /> [Orbital Station](native-orbital-station.md) ➡ [Earth](solar-system.md#earth) | <WikiCellImage item="ntmspace:rp_pod_20" /> - [Drop Pod](https://nucleartech.wiki/w/index.php?title=Drop_Pod&action=edit&redlink=1) - 2 way trip costs 5,800 [mB](https://nucleartech.wiki/wiki/Units#Volume_%28mB%29) of [Hydrazine](../fluids/hydrazine.md). |

### Planets

| [Planet](solar-system.md) | Configurations |  |  |
| --- | --- | --- | --- |
| <WikiCellImage file="TWlubXVzX3Nwb3JrLnBuZw" width="20" height="20" /> [Minmus](solar-system.md#minmus) |  |  |  |
| <WikiCellImage file="TXVuX3Nwb3JrLnBuZw" width="20" height="20" /> [Mun](solar-system.md#mun) |  |  |  |
| <WikiCellImage file="RHVuYV9zcG9yay5wbmc" width="20" height="20" /> [Duna](solar-system.md#duna) |  |  |  |
| <WikiCellImage file="SWtlX3Nwb3JrLnBuZw" width="20" height="20" /> [Ike](solar-system.md#ike) |  |  |  |
| <WikiCellImage file="RHJlc19zcG9yay5wbmc" width="20" height="20" /> [Dres](solar-system.md#dres) |  |  |  |
| <WikiCellImage file="TW9ob19zcG9yay5wbmc" width="20" height="20" /> [Moho](solar-system.md#moho) |  |  |  |
| <WikiCellImage file="VGVrdG9fc3BvcmsucG5n" width="20" height="20" /> [Tekto](solar-system.md#tekto) |  |  |  |
| <WikiCellImage file="RXZlX3Nwb3JrLnBuZw" width="20" height="20" /> [Eve](solar-system.md#eve) |  |  |  |
| <WikiCellImage file="TGF5dGhlX3Nwb3JrLnBuZw" width="20" height="20" /> [Laythe](solar-system.md#laythe) |  |  |  |

| Cheapest |
| --- |
| - **Minmus ➡ Earth** 1m Liquid Fuel Fuselage - 6x Kerosene Thruster - 1x - **Earth ➡ Minmus** 1m Liquid Fuel Fuselage - 6x |

| Alternatives |
| --- |
| - **Minmus ➡ Earth** 1m Liquid Fuel Fuselage - 1x Hydrolox Thruster - 1x - **Earth ➡ Minmus** 6m Liquid Fuel Fuselage - 1x Hydrolox Triple Thruster - 1x |

| Cheapest |
| --- |
| - **Mun ➡ Earth** 1m Liquid Fuel Fuselage - 1 Kerosene Thruster - 1x - **Earth ➡ Mun** 3m Liquid Fuel Fuselage - 3 Kerosene Thruster - 1x |

| Alternatives |
| --- |
| - **Earth ➡ Mun** 6m Liquid Fuel Fuselage - 1x Hydrolox Triple Thruster - 1x |

| Cheapest |
| --- |
| - **Duna ➡ Earth** 1m Liquid Fuel Fuselage - 2x Methalox thruster - 1 - **Earth ➡ Duna** 3m Liquid Fuel Fuselage - 3x Kerosene Thruster - 1 |

| Cheapest |
| --- |
| - **Ike ➡ Earth** 1m Liquid Fuel Fuselage - 1x Methalox Thruster - 1x - **Earth ➡ Ike** 12m Liquid Fuel Fuselage - 1 Methalox Thruster - 1x |

| Alternatives |
| --- |
| - **Ike ➡ Earth** 1m Liquid Fuel Fuselage - 1x Hydrolox Thruster - 1x - **Earth ➡ Ike** 1m Liquid Fuel Fuselage - 7x Hydrolox Triple Thruster - 1x |

| Cheapest |
| --- |
| - **Dres ➡ Earth** 3m Liquid Fuel Fuselage - 1x Methalox Thruster - 1x - **Earth ➡ Dres** 6m Liquid Fuel Fuselage - 3x Kerosene Triple Thruster - 1x |

| Cheapest |
| --- |
| - **Moho ➡ Earth** 1m Liquid Fuel Fuselage - 6x Methalox Thruster - 1x - **Earth ➡ Moho** 12m Liquid Fuel Fuselage - 6x Kerosene Thruster - 3x |

| Space Launch |
| --- |
| - **Moho ➡ O. Station** 1m Liquid Fuel Fuselage - 5x Methalox Thruster - 1x - **Moho ➡ O. Station** 12m Liquid Fuel Fuselage - 1x Methalox Thruster - 1x |

| Alternatives |
| --- |
| - **Moho ➡ O. Station** 1m Liquid Fuel Fuselage - 3x Hydrolox Thruster - 1x - **O. Station ➡ Moho** 1m Liquid Fuel Fuselage - 6x Hydrolox Thruster - 1x |

| Cheapest |
| --- |
| - **Tekto ➡ Earth** 1m Liquid Fuel Fuselage - 7x Methalox Thruster - 1x - **Earth ➡ Tekto** 12m Liquid Fuel Fuselage - 6x Kerosene Thruster - 2x |

| Space Launch |
| --- |
| - **Tekto ➡ O. Station** 1m Liquid Fuel Fuselage - 5x Methalox Thruster - 1x - **O. Station ➡ Tekto** 1m Liquid Fuel Fuselage - 7 Methalox Thruster - 1x |

| Alternatives |
| --- |
| - **Tekto ➡ Earth** 6m Liquid Fuel Fuselage - 1x Hydrolox Thruster - 1x - **Tekto ➡ O. Station** 1m Liquid Fuel Fuselage - 4x Hydrolox Thruster - 1x - **O. Station ➡ Tekto** 1m Liquid Fuel Fuselage - 5x Hydrolox Thruster - 1x |

| Cheapest |
| --- |
| - **Eve ➡ Earth** 12m Liquid Fuel Fuselage - 2x Kerosene Twin Thruster - 1x - **Earth ➡ Eve** 12m Liquid Fuel Fuselage - 5x Kerosene Twin Thruster - 5x |

| Space Launch |
| --- |
| - **Eve ➡ O. Station** 6m Liquid Fuel Fuselage - 3x Kerosene Thruster - 1x - **O. Station ➡ Eve** 12m Liquid Fuel Fuselage - 2x Methalox Triple Thruster - 2x |

| Cheapest |
| --- |
| - **Laythe ➡ Earth** 6m Liquid Fuel Fuselage - 3x Kerosene Thruster - 1x - **Earth ➡ Laythe** 12m Liquid Fuel Fuselage - 8x Kerosene Thruster - 8x |

| Space Launch |
| --- |
| - **Laythe ➡ O. Station** 6m Liquid Fuel Fuselage - 2x Methalox Thruster - 1x - **O. Station ➡ Laythe** 12m Liquid Fuel Fuselage - 2x Methalox Twin Thruster - 1x |

## Wiki attribution

[Guide: Rocketry (NTM: Space)](https://nucleartech.wiki/wiki/Guide:_Rocketry_%28NTM:_Space%29) · [Revision 24433](https://nucleartech.wiki/w/index.php?oldid=24433) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Guide%3A_Rocketry_%28NTM%3A_Space%29&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [GUI VAB.png](https://nucleartech.wiki/wiki/File:GUI_VAB.png) · Mellow · CC BY-SA 4.0
- [Dres spork.png](https://nucleartech.wiki/wiki/File:Dres_spork.png)
- [Duna spork.png](https://nucleartech.wiki/wiki/File:Duna_spork.png)
- [Eve spork.png](https://nucleartech.wiki/wiki/File:Eve_spork.png)
- [Ike spork.png](https://nucleartech.wiki/wiki/File:Ike_spork.png)
- [Kerbin spork.png](https://nucleartech.wiki/wiki/File:Kerbin_spork.png)
- [Laythe spork.png](https://nucleartech.wiki/wiki/File:Laythe_spork.png)
- [Machine Orbital Station Port.png](https://nucleartech.wiki/wiki/File:Machine_Orbital_Station_Port.png)
- [Minmus spork.png](https://nucleartech.wiki/wiki/File:Minmus_spork.png)
- [Moho spork.png](https://nucleartech.wiki/wiki/File:Moho_spork.png)
- [Mun spork.png](https://nucleartech.wiki/wiki/File:Mun_spork.png)
- [Slot Asteroid Mining Ship.png](https://nucleartech.wiki/wiki/File:Slot_Asteroid_Mining_Ship.png)
- [Slot Cleaned Mineral Crystals.png](https://nucleartech.wiki/wiki/File:Slot_Cleaned_Mineral_Crystals.png)
- [Slot Drop Pod.png](https://nucleartech.wiki/wiki/File:Slot_Drop_Pod.png) · Mellow · CC BY-SA 4.0
- [Slot Orbital Death Ray.png](https://nucleartech.wiki/wiki/File:Slot_Orbital_Death_Ray.png)
- [Slot Orbital Precision Laser.png](https://nucleartech.wiki/wiki/File:Slot_Orbital_Precision_Laser.png)
- [Slot Orbital Station.png](https://nucleartech.wiki/wiki/File:Slot_Orbital_Station.png)
- [Slot Wideband Radio Emission Detector Satellite.png](https://nucleartech.wiki/wiki/File:Slot_Wideband_Radio_Emission_Detector_Satellite.png)
- [Tekto spork.png](https://nucleartech.wiki/wiki/File:Tekto_spork.png)
