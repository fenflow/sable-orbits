---
navigation:
  title: "Satellites"
  parent: sableorbits:space/index.md
  position: 190
item_ids:
  - hbm:machine_satlink
  - hbm:machine_satlinker
  - hbm:sat_base
  - hbm:sat_chip
  - hbm:sat_dock
  - hbm:sat_gerald
  - hbm:sat_head_mapper
  - hbm:sat_head_radar
  - hbm:sat_head_resonator
  - hbm:sat_head_scanner
  - hbm:sat_lunar_miner
  - hbm:sat_mapper
  - hbm:sat_miner
  - hbm:sat_radar
  - hbm:sat_scanner
  - hbm:satellite_death_ray
  - hbm:satellite_miner_astro
  - hbm:satellite_miner_lunar
  - hbm:satellite_precision_laser
  - hbm:satellite_radar
  - hbm:satellite_scanner
  - hbm:satellite_spy
---

# Satellites

*For [NTM: Space](ntm-space.md)'s dyson swarm members, see [Dyson Swarm (NTM: Space)](dyson-swarm.md)*

<WikiImage file="U2F0ZWxsaXRlc19JLnBuZw" />

Satellites.

**Satellites** are expensive items which can be launched into space on [Soyuz](../hbm/soyuz-fg.md) or [lambda-98](../hbm/lambda-98.md) rockets to provide different services. There are multiple types of satellites, each with different functions and recipes. Satellite must be properly linked before launch, **otherwise they will be useless and unrecoverable**.

## Linking

<ItemImage id="hbm:machine_satlinker" />

Satellite ID Manager.

Satellite ID Managers are used to generate new IDs and to copy IDs. Despite the outlines in the GUI, they work with any item (satellites, ID chips, and interfaces) that can have a satellite ID.

<WikiImage file="U2F0ZWxsaXRlX2lkX21hbmFnZXJfZ3VpLnBuZw" />

Satellite ID Manager GUI.

The leftmost slot is the source for copying, the middle slot is the destination for copied IDs, and the rightmost generates a random ID. The typical usage is to place a satellite in the randomizing slot, then copy its ID to an interface or chip that it will be used with. If a satellite is launched with the same ID as an existing satellite, the old satellite becomes useless hence the importance generating new IDs. Additionally, satellites only work with specific interfaces. Be sure to choose the correct interface for the satellite. Both are made in a regular crafting table.

<Recipe id="hbm:machine_satlinker" />

[Soldering Station](../hbm/soldering-station.md)

Satellite ID Chip

Duration: 5.0s
 Consumption: 2.0KHE/s
 **Total:** 10.0KHE

<MachineRecipe id="hbm:soldering/sat_chip" />

## Launching

All satellites must be launched on the Soyuz or lambda-98 rockets. Alternatively, in NTM: Space, the [rocket launch pad](https://nucleartech.wiki/w/index.php?title=Rocket_Launch_Pad_%28NTM:_Space%29&action=edit&redlink=1) can be used. It must also be noted that they need a satellite control interface with the same frequency, if an unlinked satellite is launched, it will be lost forever.

- Soyuz Launcher with the normal Soyuz rocket.

  Soyuz Launcher with the normal Soyuz rocket.

## Satellite Ground Station

<WikiImage file="TWFjaGluZV9TYXRlbGxpdGVfR3JvdW5kX1N0YXRpb24ucG5n" />

Satellite ground station.

The satellite ground station is an advanced [Redstone-over-Radio](../hbm/radio-controls.md) component that allows indirect connection of traditional RoR components and satellites. It doesn't send or receive RoR signals directly, instead, it needs an external Redstone-over-Radio controller or Redstone-over-Radio reader to interface with RoR.

The ground station can only connect to one satellite at a time. The frequency can be set either by using a configured satellite ID chip on the ground station, or via RoR command.

The two most important RoR functions the ground station has are RX and TX.

RX is a readable value that is relayed from the satellite. The contents of that value depend on the satellite, and is usually set in response to a command. For example, on the orbital precision laser, the function 'canfire' will set the RX value to either 'TRUE' or 'FALSE' depending on whether the laser is ready to fire.

TX is a function that allows commands to be relayed from the ground station to the satellite to control it or to request data. For example, the RoR command 'tx!settarget 200 300' will relay the command 'settarget 200 300' to the connected satellite. Do note that satellite commands do not use parameter separators like RoR commands do, since the satellite command is technically just one big RoR parameter.

The following tables contain all commands and readings:

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `setfreq!freq` | Sets the satellite frequency that the satellite ground station is connected to. |
| `tx!payload` | Sends the payload to the satellite. |
| `txrx!return freq:payload` | Sends the payload to the satellite, while also defining a return channel to use in addition to the standard RX. This allows for lower latency. |

Available [Redstone-over-Radio](../hbm/radio-controls.md) Values

| Value | Function |
| --- | --- |
| `connected` | Outputs 'TRUE' if a satellite is connected to the ground station, 'FALSE' otherwise. |
| `freq` | Outputs the satellite frequency currently being used by the ground station. |
| `rx` | Holds any messages from the satellite. |
| `type` | Sends the type of satellite. The returned string is shown in the sections below per satellite. |

It is crafted in the assembly machine:

[Assembly Machine](../hbm/assembly.md)

Satellite Ground Station

Duration: 5.0s
 Consumption: 20.0KHE/s
 **Total:** 100.0kHE

<MachineRecipe id="hbm:assembly_machine/satlink" />

<WikiImage file="TWFjaGluZV9Ecml2ZV9FbmNsb3N1cmUucG5n" />

Drive enclosure that attaches to the ground station.

A drive enclosure can be connected to the ground station for the purposes of the research satellite. It has 12 slots for hard drives. It is crafted in the crafting table:

<Recipe id="hbm:machine_tape_drive" />

## The Satellites

There are a few commands that are commonly used by a few satellites. For any satellites with a specified target, there are a few target commands that can be used:

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `settarget <x> <z>` | Sets the current target position. |
| `gettarget` | Puts the current target position on RX. |
| `gettargetx` | Puts the X component of the current target position on RX. |
| `gettargetz` | Puts the Z component of the current target position on RX. |

In addition, all satellites get the following command for the purposes of the [anti-satellite platform](satellites.md#orbital-anti-satellite-platform):

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `getpositiondata` | Puts the [satellite position data](satellites.md#orbital-anti-satellite-platform) on RX. |

###  Spy Satellite

The spy satellite allows remote viewing of earth's surface. Due to RoR pixel displays not existing as of now, surface mapping functionality does not yet work. However, they can be used in detecting loaded chunks and spotting players in a small radius.

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `targetloaded` | Writes 'TRUE' or 'FALSE' to RX depending on if the chunk that the satellite is pointed at is loaded or not. |
| `getsmog` | Writes the numeric value (rounded up) of the current target position's soot pollution to RX. |
| `spotplayers` | Detects surface players in a 250 block radius and writes all names separated by semicolon to RX. |

[Assembly Machine](../hbm/assembly.md)

Spy Satellite

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/spysat" />

Returns `NOT_A_SPY_SATELLITE_:)` when using the `type` command on the satellite ground station.

###  Depth Scanning Satellite

The depth scanning satellite is required for the neutrino lens to work. It does not yet have any special interactions with the ground station.

[Assembly Machine](../hbm/assembly.md)

Depth Scanning Satellite

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/scansat" />

Returns `DEPTH_SCANNER` when using the `type` command on the satellite ground station.

###  Radar Satellite

The radar satellite can detect all radar-detectable entities like players and missiles in a 1,000 block radius around its target position. It can compile, filter, and provide a list of detected objects, along with their type and exact position.

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `survey` | Scans the area and saves the results to a base list and a filtered list. These two lists are now the same, and stored within the satellite. |
| `filter <name>` | Will overwrite the filtered list with a new list, containing only entries from the original list that match that name filter. Since the original list is retained, the filter operation can be run multiple times for multiple types without needing a survey operation. |
| `count` | Writes the amount of entries on the filterd list to RX. |
| `gettargetid <index>` | Retrieves the unique entity ID from that entry on the list. This ID can be used for precise entity targeting by other satellites. |
| `getposition <index>` | Retrieves the exact x/y/z position of the specified entry. The coordinates are separated by semicolons. |
| `getname <index>` | Retrieves the class name of that entry, this name is what's used for filtering. |

[Assembly Machine](../hbm/assembly.md)

Radar Satellite

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/radarsat" />

Returns `LEO_RADAR` when using the `type` command on the satellite ground station.

###  Relay Satellite

The relay satellite allows sending redstone-over-radio signals to other dimensions. It does not recieve signals, so 2 satellites will be required for bidirectional communication.

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `relay <dimension> <channel> <signal>` | Relays the specified RoR signal to the specified dimension over the specified channel. Dimensions use numeric IDs, with 0 being the overworld, -1 being the nether and 1 being the end. |

[Assembly Machine](../hbm/assembly.md)

Relay Satellite

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

Returns `DIMENSIONAL_RELAY` when using the `type` command on the satellite ground station.

###  Xenium Resonator Satellite

The xenium resonator allows teleportation within the same dimension. It can be controlled either with a satellite designator or the satellite laser designator. When using the satellite designator, the Y value can be omitted, which will default it to surface level.

[Assembly Machine](../hbm/assembly.md)

Xenium Resonator Satellite

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/xenrelay" />

Returns `XEN_RELAY` when using the `type` command on the satellite ground station.

###  Orbital Death Ray

The orbital death ray is a powerful nuclear-powered orbital weapon firing a laser that deals as much damage as a high-yield mini nuke, but without the radiation. Despite the powerful energy source, the ray takes five minutes to fully charge. Unlike the orbital precision laser, it lacks the entity targeting option that would let it shoot down missiles or hit fast-moving targets.

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `fire` | Will fire the laser at the current target position, assuming the ray has finished charging. |
| `canfire` | Will write either 'TRUE' or 'FALSE' to RX depending on whether the cooldown has elapsed and the death ray is ready to fire. |

[Assembly Machine](../hbm/assembly.md)

Orbital Death Ray

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/deathray" />

Returns `ORBITAL_FUN_PLATFORM_:)` when using the `type` command on the satellite ground station.

###  Orbital Precision Laser

The orbital precision laser is a low-power weapon that harvests sunlight to charge up a small laser beam. The beam only takes five seconds to charge up, and deals marginally more block damage than TNT. The direct hit damage for struck entities is however much higher. When combined with the targeting data of a radar satellite, it can potentially also shoot down missiles.

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `fire` | Will fire the laser at the current target position, assuming the laser has finished charging. If the satellite has been supplied with entity target data, it will use the position of that entitiy instead, assuming it its within 1,000 blocks of the target position. After one shot, the entity targeting data is used up and the satellite's target position will be used again. |
| `canfire` | Will write either 'TRUE' or 'FALSE' to RX depending on whether the cooldown has elapsed and the laser is ready to fire. |
| `setentitytarget <id>` | Supplies an entity ID for precise targeting, which is used up after one shot. The ID can be obtained from a radar satellite. |

[Assembly Machine](../hbm/assembly.md)

Orbital Precision Laser

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/orbitallaser" />

Returns `ORBITAL_TATOO_REMOVER` when using the `type` command on the satellite ground station.

###  Wideband Radio Emission Detector Satellite

The wideband radio emission detector is a type of Satellite that can detect certain types of high-energy events from the entire map, albeit with low accuracy. The detector can only give a very rough idea of where such an event is taking place, for more accurate results, the area needs to be scanned either with a spy satellite or narrowband emission scanning satellite.

The types of events this satellite can pick up are as follows:

- Mini nuke explosions (low intensity, accuracy \<10,000m)
- Radar and [satellite tracking radar](satellites.md#satellite-tracking-radar) (medium intensity, accuracy \<2,500m)
- Particle accelerator operations (medium intensity, accuracy \<2,500m)
- Nuclear explosions (high intensity, accuracy \<500m)

Events are timed, medium intense ones are the shortest lived as they only show up for half a second, while other events can show up for multiple seconds or even up to a minute. It is therefore important to scan any given area multiple times in rapid succession to get an accurate result.

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `survey` | Will report any recent events that have not timed out yet. The detector's field of view covers the entire map, so there is no range limitations. All detected results are saved to an internal list. |
| `count` | Will write the amount of detected events to RX. |
| `gettype <index>` | Will write the type (LOW/MEDIUM/HIGH) of the specified event to RX. |
| `getposition <index>` | Will write the estimated X/Z position of the specified event to RX. The coordinated are separated by semicolon. |

[Assembly Machine](../hbm/assembly.md)

Wideband Radio Emission Detector Satellite

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/detectorsat" />

Returns `UWB_EMISSION_DETECTOR` when using the `type` command on the satellite ground station.

###  Narrowband Emission Scanning Satellite

The narrowband scanner can detect certain high-energy events with high precision in a small area. While the wideband radio emission detector satellite can only give a rough estimation of where a small number of things are happening, the narrowband scanner can detect more types of emission and pinpoint their location.

Types of emissions that can be detected include:

- 'NEUTRON\_EMISSION' from nuclear reactors
- 'HIGH\_ENERGY\_PARTICLES' from fusion reactors and particle accelerators
- 'RADAR\_WAVES' from terrestrial radar, including satellite tracking radar
- 'RADIO\_WAVES' from satellite ground stations with active TX

Like with the wideband detector, these emissions are timed, certain events only happen once or in a time interval, so for best results, repeated scans over a timespan are recommended.

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `survey` | Will perform a scan with a radius of 250m around the target location. The results are saved in an internal list. |
| `count` | Will write the amount of scan results to RX. |
| `getinfo <index>` | Will write the specified entry's emission type to RX. |
| `getposition <index>` | Will write the X/Z position of the specified event to RX. The coordinated are separated by semicolon. |

[Assembly Machine](../hbm/assembly.md)

Narrowband Emission Scanning Satellite

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/rayscansat" />

Returns `NB_RAY_SCANNER` when using the `type` command on the satellite ground station.

###  Asteroid Mining Ship

This one needs a cargo landing pad, this rocket periodically (around 10 minutes) will come back to earth and return to space, it will deploy its cargo in the cargo landing pad, the items that it can give are (all in the form of powder, unless otherwise specified):

- Vanilla materials

  - [Coal](../hbm/coal.md) (7.9%)
  - [Iron](../hbm/iron.md) (5.2%)
  - Lapis lazuli (5.2%)
  - [Redstone Dust](../hbm/redstone.md) (7.9%)
  - [Diamond](../hbm/diamond.md) (3.7%)
- Mod materials

  - [Fluorite](../hbm/fluorite.md) (7.9%)
  - [Aluminium](../hbm/aluminium.md) (5.2%)
  - [Titanium](../hbm/titanium.md) (4.2%)
  - [Copper](../hbm/copper.md) (7.9%)
  - [Lead](../hbm/lead.md) (5.2%)
  - [Desh blend](../hbm/desh.md) (2.6%)
  - [Thorium](../hbm/thorium-232.md) (3.7%)
  - [Uranium](../hbm/uranium.md) (2.6%)
  - [Plutonium](../hbm/plutonium.md) (2.6%)
  - [Energy powder](../hbm/crafting-items.md) (2.6%)
  - [Nitanium blend](../hbm/nitanium.md) (2.6%)
- Crystals and Misc.

  - [Phosphorus crystals](../hbm/phosphorus-disambiguation.md) (5.2%)
  - [Aluminium crystals](../hbm/aluminium.md) (2.6%)
  - [Tungsten crystals](../hbm/tungsten.md) (3.7%)
  - [Gold crystals](../hbm/gold.md) (2.6%)
  - [Lithium crystals](../hbm/lithium.md) (2.1%)
  - Diamond gravel (1.5%)
  - [Uranium crystals](../hbm/uranium.md) (1.5%)
  - [Plutonium crystals](../hbm/plutonium.md) (1.5%)
  - [Trixite crystals](../hbm/trixite.md) (0.5%)
  - [Starmetal crystals](../hbm/starmetal.md) (0.5%)

It is perhaps the most useful satellite in the mod.

(The landing cargo pad will require a satellite ID-chip with the same frequency as the satellite itself too.) It can be created in an [assembly machine](../hbm/assembly.md). Warning! If it either crashes into something while lowering itself onto the cargo pad, or the cargo pad happens to have a different ID-chip (by, for example, switching it at the last second for whatever reason), then it will explode and the satellite will be lost!

[Assembly Machine](../hbm/assembly.md)

Asteroid Mining Ship

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/astrominer" />

Returns `ASTEROID_MINER` when using the `type` command on the satellite ground station.

###  Lunar Mining Ship

It is an exact copy of the asteroid mining ship, except that it is slightly cheaper, and has a different loot table.

- Averaged chances:

  - Moon turf - 512 each trip (58.5%)
  - [Lithium powder](../hbm/lithium.md) - 17.5 each trip (17.2%)
  - [Iron powder](../hbm/iron.md) - 17.5 each trip (17.2%)
  - [Iron crystal](../hbm/iron.md) - 1 each trip (3.4%)
  - [Lithium crystal](../hbm/lithium.md) - 1 each trip (3.4%)

Be noted that the items obtained can be changed via the hbmItemPools.json configuration file, inside the hbmConfig folder. It is made in an [assembly machine](../hbm/assembly.md).

[Assembly Machine](../hbm/assembly.md)

Lunar Mining Ship

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

In NTM: Space, it is uncraftable. It returns `LUNAR_MINER` when using the `type` command on the satellite ground station.

### Satellite Dyson Relay (NTM: Space)

|  |  |
| --- | --- |
| <WikiCellImage item="ntmspace:crystal_cleaned" /> | **This section is about a topic/feature from the [NTM: Space](ntm-space.md) [fork](https://en.wikipedia.org/wiki/Fork_%28software_development%29) of the mod.** |

This satellite allows for the dyson receiver to function at night, when the sun is not visible. It has no ground station commands.

[Assembly Machine](../hbm/assembly.md)

Satellite Dyson Relay

Duration: 30.0s
 Consumption: 2.0KHE/s
 **Total:** 60.0kHE

<MachineRecipe id="ntmspace:assembly_machine/satdysonrelay" />

Returns `DYSON_RELAY` when using the `type` command on the satellite ground station.

##  Space Laboratory

The space laboratory is a modular satellite mainly used to produce data. Modules are attached by launching them on the same frequency as the space laboratory. Any satellite ground stations connected to it will produce [unprocessed flight data](../hbm/supercomputer.md) every 15 minutes, assuming the ground station has a drive enclosure connected. There are no commands that can be sent from the ground station, however the ground station does display installed modules and details about them. It, along with all of its modules, is crafted in the assembly machine:

[Assembly Machine](../hbm/assembly.md)

Space Laboratory

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/spacelab" />

It returns `SCIENCE_PROBE` when using the `type` command on the satellite ground station, no matter what modules are connected.

###  Sensor Relay

The sensor relay is a module that allows the space laboratory to obtain unprocessed orbital data and send it to the satellite base station. This takes 100 hours. However, each sensor relay launched makes it faster, with 2 sensor relays making it twice as fast and 3 making it thrice as fast. There is no limit on how many sensor relays can be launched. The satellite ground station displays a counter of "measurements pending", with 1 measurement being made per tick per sensor relay. The automatic launching capabilities of the lambda rocket are useful for launching many relays.

[Assembly Machine](../hbm/assembly.md)

Space Laboratory - Sensor Relay

Duration: 30.0s
 Consumption: 500.0KHE/s
 **Total:** 15.0MHE

<MachineRecipe id="hbm:assembly_machine/sensorrelay" />

###  0G Assembler

The 0G assembler is a module which allows the space laboratory to craft items. Inputs are sent up through orbital assemblies. Orbital assemblies act as satellites which must be launched on the same frequency as the space laboratory. Outputs are sent down through cargo landing pads. Inputs are queued up, and while the output remains in the satellite, no more items will be crafted. Additional 0G assemblers can be launched to speed up assembly, with 2 assemblers making it twice as fast, 3 making it thrice as fast, and so on. The satellite ground station displays the assembly progress and number of recipes queued. The automatic launching capabilities of the lambda rocket are useful for automatic crafting.

[Assembly Machine](../hbm/assembly.md)

Space Laboratory - 0G Assembler

Duration: 30.0s
 Consumption: 500.0KHE/s
 **Total:** 15.0MHE

<MachineRecipe id="hbm:assembly_machine/0gassembler" />

##  Orbital Anti-Satellite Platform

The orbital anti-satellite platform is a satellite which launches anti-satellite missiles. It is sent satellite position data from a satellite tracking radar (described below). It can hold four anti-satellite missiles, with each shipment of missiles containing two missiles. Missile shipments are delivered similarly to orbital assemblies; they are launched on the same frequency as the platform. Missiles have a 50% chance of hitting a satellite, or a 100% chance if that satellite is the platform that the missile is being fired on. To prevent the platform from firing at itself, or other satellites that should not be destroyed, the `getpositiondata` command is very useful.

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `getmissilecount` | Writes the number of missiles on the platform to RX. |
| `fire <target ID>` | Fires a missile at the target ID. Writes either 'NO AMMO', 'TARGET DESTROYED', or 'TARGET MISSED' to RX. If a satellite that doesn't exist is targeted, the missile will still be fired (though it of course cannot destroy a target that doesn't exist). |

[Assembly Machine](../hbm/assembly.md)

Orbital Anti-Satellite Platform

Duration: 60.0s
 Consumption: 500.0KHE/s
 **Total:** 30.0MHE

<MachineRecipe id="hbm:assembly_machine/asat" />

Anti-Satellite Missiles

Duration: 30.0s
 Consumption: 500.0KHE/s
 **Total:** 15.0MHE

<MachineRecipe id="hbm:assembly_machine/asatmissile" />

Returns `ORBITAL_MISSILE_PLATFORM` when using the `type` command on the satellite ground station.

### Satellite Tracking Radar

<WikiImage file="TWFjaGluZV9TYXRlbGxpdGVfVHJhY2tpbmdfUmFkYXIucG5n" />

A satellite tracking radar. It looks similar to the satellite ground station.

The satellite tracking radar is a device which provides the orbital anti-satellite platform with satellite position data. Satellite position data can only be used by the anti-satellite platform and is in the format of `xxxxx-xxxxx-xxxxx`, where x is a number. The UI shows the type of satellite detected, but the raw satellite position data cannot be used to determine the type of satellite. It uses 20 MHE/s constantly.

Three radars are required to triangulate satellites. Increased distance will increase the speed of acquiring data, up to 1000 blocks of distance resulting in about 15 seconds per satellite. The distance used for the speed calculation will be the lowest distance out of the triangle of radars. Gathering data will always reveal one previously unknown satellite at a time. Especially for far away radars, ensure that all three radars are loaded at the same time.

For a proper triangle of radars, one radar, used to view all the data, should be set to primary mode. The other two should be set to secondary and tertiary. These other two modes will not show the data that is found, only the primary radar is capable of doing so. These are connected with [redstone-over-radio](../hbm/radio-controls.md) readers and controllers. There are two readable values and four commands. All four commands are used only on the primary radar and do nothing on the secondary or tertiary radars.

Available [Redstone-over-Radio](../hbm/radio-controls.md) Values

| Value | Function |
| --- | --- |
| `datastream` | On secondary and tertiary radars, it returns a command containing their position and their data. Not available on primary radars. |
| `detectioncount` | On primary radars, it reads the detection count and returns a number. Not available on secondary or tertiary radars. |

Available [Redstone-over-Radio](../hbm/radio-controls.md) Commands

| Command | Function |
| --- | --- |
| `sec!x:y:z:data` | Links the secondary radar to the primary radar. This command is sent out by the `datastream` reader value. The data field changes every second. If the data value is not correct, the radar will not be seen. |
| `tert!x:y:z:data` | Links the tertiary radar to the primary radar. This command is sent out by the `datastream` reader value. The data field changes every second. If the data value is not correct, the radar will not be seen. |
| `getdata!index:returnfreq` | Broadcasts the satellite position ID of the specified index on the radar's list on the specified return frequency. An index of 1 will grab the first entry on the radar's list. |
| `clear` | Removes all satellites documented on the radar's list. |

The satellite tracking radar can easily be detected by wideband and narrowband satellites. It is also easy to hear, as it makes a ping sound similar to a radar.

In conjunction with the anti-satellite platform, this can serve to automatically destroy satellites. A basic rundown of a hypothetical program's job is:

1. Get the number of satellites listed through `detectioncount`.
2. Use that count to check the position of every satellite on the list through `getdata`.
3. Filter out satellites that should not be destroyed (this info can be gathered through the `getpositiondata` command on satellites).
4. Send the positions to the anti-satellite platform to be destroyed via the `fire` command.
5. Repeat step 4 if the platform missed.

The radar can be made in the assembly machine. Do remember that three radars are required for a proper setup.

[Assembly Machine](../hbm/assembly.md)

Satellite Tracking Radar

Duration: 10.0s
 Consumption: 50.0KHE/s
 **Total:** 500.0kHE

<MachineRecipe id="hbm:assembly_machine/trackingradar" />

##  Gerald The Construction Android

<WikiImage file="R2VyYWxkX2NyYXRlcl9tYXAucG5n" />

Gerald's crater in a superflat world rendered using Xaero's World Map. Notice the 2 rings of tektite amidst the lava.

**Gerald The Construction Android** is an [endgame](https://nucleartech.wiki/wiki/Endgame) satellite that is necessary for obtaining  **osmiridium**, one of the final materials of the mod. Gerald is the largest bomb (600 block radius) in the mod, it causes global effects that last several days.

Gerald must be forged in a plasma forge:

[Plasma Forge](../hbm/plasma-forge.md)

Gerald The Construction Android

Duration: 600.0s
 Consumption: 1.0GHE/s
 **Total:** 600.0GHE
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="hbm:plasma_forge/gerald" />

[Expensive Mode](../hbm/expensive-mode.md) Recipe

<MachineRecipe id="hbm:plasma_forge/gerald" />

An  **orbital module** is also needed in order to launch Gerald, it can also be made in an assembly machine using the following recipe:

[Assembly Machine](../hbm/assembly.md)

<MachineRecipe id="hbm:assembly_machine/lander" />

Due to the requirement of the orbital module, the lambda-98 cannot be used.

To launch Gerald, the steps bellow must be followed:

1. Using the satellite ID manager to apply a random code to the designator, then applying the code to Gerald (make sure that the codes are the **exact** same).
2. Fueling the rocket.
3. Pressing the red button and waiting 30 seconds for the Soyuz to launch.
4. After the rocket launch, the player will get the 'Apogee' [achievement](https://nucleartech.wiki/wiki/Guide:_Achievements).
5. Entering cordinates to a satellite designator.
6. Pressing the red button and waiting for Gerald to collide. When the button is pressed the player will get the 'The Horizons' achievement.

After Gerald collides, it will create a crater filled with  [lava](../fluids/lava.md) and  tektite that has a radius of 600 blocks. It will set everything on fire for a day, and fill the sky with ash for 600 days.

Returns `PAYLOAD_UNKNOWN` when using the `type` command on the satellite ground station.

## Tips & Tricks

In conjunction with the [AUTOCAL](../hbm/autocal.md), the ground station becomes incredibly powerful, as it allows for automated targeting of satellites, data processing and more. For example, a Radar Satellite could survey the airspace for airborne missiles, relay that data to the AUTOCAL which then sends a signal to a precision laser which intercepts the missile.

If the player wants to use the Redstone-over-Radio functionality of the satellites manually, the [Redstone-over-Radio](../hbm/radio-controls.md) Terminal can be used to send commands by first setting the chosen channel with 'chan \[channel\]' and then sending a command with 'send tx!\[command\]'. Any signal that comes back from the satellite can be conveniently displayed on the HUD using the Redstone-over-Radio pager.

## Trivia

- Several satellites use [reactor grade plutonium](../hbm/reactor-grade-plutonium.md) billets rather than solar panels in their crafting. This implies that they are powered by a nuclear reactor instead.
- Old satellite textures were resembling primarily KSP (Kerbal Space Program) parts. All satellites followed the same structure, except the top part

  - The surface mapping satellite had a slightly edited version of the "SENTINEL Infrared Telescope" on the top.

    - Despite the fact that the SENTINEL Infrared Telescope scans for asteroids in KSP, the NTM version scans overworld's surface instead.
  - The satellite with depth-resource scanning module had an opened "M700 Survey Scanner" on the top.
  - The radar survey satellite had either a "RA-100" or a "RA-15" relay antenna.

    - The KSP version is just a relay dish and does not feature any scanning abilities, the NTM version scans for airborne objects.
  - The xenium resonator satellite didn't use any known KSP parts, rather it features the device seen in Half-Life 2 Episode 2 which could be seen in the White Forest rocket. The xenium resonator from Half-Life is pretty much the *opposite* to the NTM satellite, as it was used to close an inter-dimensional portal.
  - The orbital death ray's design was loosely based on several RTGs from KSP on top of each other.
  - The now-renamed FOEQ Duna probe with experimental nuclear propulsion is, despite its larger visual differences to the other satellites, also composed of KSP parts:

    - Its experimental engine is the "LV-N Nerv" atomic engine.
    - The significantly smaller solar panels are "OX-4L 1x6" photovoltaic panels.
    - The smaller top satellite dish is based on the "RA-2" relay antenna.
    - "Duna" is a planet in Kerbal Space program.
    - "FOEQ" is a Fo:E reference.
    - After the satellite rework, the achievement it granted was removed, and functionality to send Redstone-over-Radio signals to other dimensions was added.
- Satellites used to have another dedicated rocket that could be used on regular missile launch pads, the HTR-01. This rocket was discontinued and the Soyuz construction cost was rebalanced to make up for it.
- Gerald is a reference to Fallout: Equestria Project Horizons. Tom is the nickname of the moon rock missile that would launch at the Fo:E world and cause an extinction-level event. The robots that were sent to the moon to build it, were supposed to be Gerald The **Construction** Android.
- There is another achievement related to Gerald called "Slam Dunk Diarrhea", however it has no actual trigger.

## Wiki attribution

[Satellites](https://nucleartech.wiki/wiki/Satellites) · [Revision 25441](https://nucleartech.wiki/w/index.php?oldid=25441) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Satellites&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Satellites I.png](https://nucleartech.wiki/wiki/File:Satellites_I.png) · Halaybasi · CC BY-SA 4.0
- [Block Satellite ID Manager.png](https://nucleartech.wiki/wiki/File:Block_Satellite_ID_Manager.png) · IdkAName · CC BY-SA 4.0
- [Satellite id manager gui.png](https://nucleartech.wiki/wiki/File:Satellite_id_manager_gui.png) · RadiumMarshmallows · CC BY-SA 4.0
- [Machine Satellite Ground Station.png](https://nucleartech.wiki/wiki/File:Machine_Satellite_Ground_Station.png) · Alurgix · CC BY-SA 4.0
- [Machine Drive Enclosure.png](https://nucleartech.wiki/wiki/File:Machine_Drive_Enclosure.png) · Alurgix · CC BY-SA 4.0
- [Machine Satellite Tracking Radar.png](https://nucleartech.wiki/wiki/File:Machine_Satellite_Tracking_Radar.png) · Alurgix · CC BY-SA 4.0
- [Gerald crater map.png](https://nucleartech.wiki/wiki/File:Gerald_crater_map.png) · IdkAName · CC BY-SA 4.0
- [Slot Cleaned Mineral Crystals.png](https://nucleartech.wiki/wiki/File:Slot_Cleaned_Mineral_Crystals.png)
