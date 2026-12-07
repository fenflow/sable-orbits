---
navigation:
  title: Satellites and orbital deployment
  parent: sableorbits:space/index.md
  position: 190
item_ids:
  - hbm:sat_base
  - hbm:sat_chip
  - hbm:sat_dock
  - hbm:machine_satlinker
  - hbm:machine_satlink
  - hbm:sat_head_mapper
  - hbm:sat_head_radar
  - hbm:sat_head_scanner
  - hbm:sat_mapper
  - hbm:sat_radar
  - hbm:sat_scanner
  - hbm:sat_miner
  - hbm:sat_lunar_miner
  - hbm:satellite_spy
  - hbm:satellite_scanner
  - hbm:satellite_radar
  - hbm:satellite_miner_astro
  - hbm:satellite_miner_lunar
---
# Satellites and orbital deployment

Satellite payloads can survey terrain, show active entities, find resources or return mining products. Match the payload to its ground equipment while you can still reach both.

![Satellites I](../figures/satellites_i.png)

## Linking

Use a Satellite ID Manager to generate a new frequency, then copy it between the payload and the corresponding chip or control interface. The manager’s left slot is the copy source, the middle slot is the copy target and the right slot randomizes the ID. Give independent satellites different frequencies. Retain a matching chip on the surface.

The 1.0.5 ID Manager uses 4 resistant-alloy ingots, 4 plastic ingots and a Satellite ID-Chip.

<Recipe id="hbm:machine_satlinker" fallbackText="" />

Make the chip in an HBM soldering machine with 8 microchips, 2 capacitors, 2 circuit boards and 4 lead wires. A Satellite Ground Station uses 16 steel scaffolds, 16 aluminium plates, 3 magnetrons and a controller in an Assembly Machine.

## Launching

To launch a satellite from a surface, select it as the payload in the [Vehicle Assembly Base](rockets.md) and prepare an orbital mission. Some satellites show that they can be deployed by hand. While in orbit, use one with that capability while aiming into empty space to deploy it around the current body. This also gives a mobile [station](../sable-orbits/orbital-stations.md) a purpose as a satellite launch platform.

## The satellites

### Satellite Base

The base is a component for assembling the older satellite variants. The current Continuum recipes can build complete satellites with their own parts lists. Its product names distinguish current items from their legacy counterparts.

### Surface mapping, depth scans and radar

- **Surface Mapping** or **Spy Satellite** shows surface detail. The legacy system uses a high-gain optical camera. The current Assembly Machine recipe for the Spy Satellite uses 16 aluminium shells, 32 photovoltaic panels, 16 basic circuits, 8 polarized-glass components, 16 LDE components and 3 controllers.
- **Depth Scanning Satellite** surveys underground resources. A depth survey helps pick sites to check on foot with a scanner. The legacy head is the M700 Survey Scanner.
- **Radar Satellite** reports active objects. The radar dish is the survey head used by the older recipe.

### Mining ships

Fit the matching ID chip in a Cargo Landing Pad. Leave clear space above it and set up item extraction before the delivery arrives. The asteroid ship’s cargo can include common ores and powders and rarer crystals, including useful early metals and much later materials. The lunar ship brings lunar turf and outputs such as lithium and iron. The older wiki’s yield figures were for a different build, so use the installed loot data or the first deliveries to size storage.

The 1.0.5 Cargo Landing Pad uses 2 resistant-alloy ingots, 8 hard plastic ingots and a controller in an Assembly Machine.

### Dyson relay

For night-time power collection, see the [Satellite Dyson Relay](dyson-swarm.md).

[Satellites](https://nucleartech.wiki/wiki/Satellites) and [orbital station deployment](https://nucleartech.wiki/wiki/Orbital_Station_%28NTM%3A_Space%29).

Wiki image credits · [Satellites I, uploaded by Halaybasi](https://nucleartech.wiki/wiki/File:Satellites_I.png)
