---
navigation:
  title: "Water pumps and solar boilers"
  parent: sableorbits:hbm/index.md
  position: 180
item_ids:
  - hbm:machine_pump_electric
  - hbm:machine_pump_steam
  - hbm:machine_solar_boiler
  - hbm:solar_mirror
---

# Water pumps and solar boilers

![Steam-Powered Groundwater Pump](../figures/machine_steam-powered_groundwater_pump.png)

## Groundwater pumps

Both pumps need suitable ground, a dimension with skylight and an available local groundwater fluid. In Continuum, the default altitude cap is Y=70. Put the pump over a solid 3 × 3 surface with dirt beneath it. The default ground check scans four layers and requires at least half the scanned blocks to be valid pump ground. Servers can configure the altitude, depth, and output speeds.

### Steam-powered groundwater pump

Make it at a tier-2 anvil. Feed ordinary steam and send the low-pressure exhaust to a [condenser](steam.md) if reusing the water in a loop. The default water output is up to 1,000 mB/t with 100,000 mB of storage. Its steam and low-pressure steam buffers hold 1,000 mB and 10 mB respectively.

<MachineRecipe id="hbm:anvil_construction/machine_pump_steam" />

### Electric groundwater pump

The electric variant is a tier-3 anvil recipe. Feed [HE](power.md) and connect the water output. It has a 10,000 HE buffer and a 1,000,000 mB water buffer at the default speed. It consumes 1,000 HE/t while producing up to 10,000 mB/t of water. Both variants pump supported fluids other than water at a lower rate.

<MachineRecipe id="hbm:anvil_construction/machine_pump_electric" />

### Troubleshooting

- **No Valid Ground** can indicate unsuitable blocks beneath the intake, an incomplete top layer, or a dimension without groundwater. Check the full footprint.
- **Altitude** points to a pump above the supported range.
- If both conditions pass, inspect the fuel or power feed and whether the water destination is full. A steam pump also needs an exit for its low-pressure exhaust.

## Solar Tower Boiler

### Crafting

<Recipe id="hbm:machine_solar_boiler" fallbackText="" />

### Usage

1. Place the boiler overlooking a clear mirror field. Right-click the boiler with the Mirror Adjustment Tool to record the receiver, then use the tool on each Heliostat Mirror to aim it.
2. Place mirrors where they can see the sky. The wiki documents a maximum link distance of 100 blocks and an aiming limit of 45°. A taller receiver can reach more mirrors across the field.
3. Fill the boiler with water. It produces regular steam during daylight, with 100 mB of steam per millibucket of water. Upstream at full sun, 13 active mirrors produce the first 100 mB/t. Shadows, evening sun and night reduce or stop production.
4. Pipe the steam to a Steam Engine or turbine, then condense the low-pressure exhaust if you want to reuse its water. A Fluid Identifier cannot change this boiler to another product.

[HBM's Nuclear Tech Wiki · Groundwater Pump](https://nucleartech.wiki/wiki/Groundwater_Pump) · [Solar Tower Boiler](https://nucleartech.wiki/wiki/Solar_Tower_Boiler)

Wiki image credits · [Steam-Powered Groundwater Pump, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Machine_Steam-Powered_Groundwater_Pump.png)
