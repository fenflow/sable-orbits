---
navigation:
  title: "RBMK reactors"
  parent: sableorbits:hbm/index.md
  position: 320
item_ids:
  - hbm:rbmk_absorber
  - hbm:rbmk_autoloader
  - hbm:rbmk_blank
  - hbm:rbmk_boiler
  - hbm:rbmk_console
  - hbm:rbmk_cooler
  - hbm:rbmk_control
  - hbm:rbmk_control_auto
  - hbm:rbmk_control_mod
  - hbm:rbmk_control_reasim
  - hbm:rbmk_control_reasim_auto
  - hbm:rbmk_crane_console
  - hbm:rbmk_display
  - hbm:rbmk_heater
  - hbm:rbmk_lid
  - hbm:rbmk_lid_glass
  - hbm:rbmk_loader
  - hbm:rbmk_moderator
  - hbm:rbmk_outgasser
  - hbm:rbmk_reflector
  - hbm:rbmk_steam_inlet
  - hbm:rbmk_steam_outlet
  - hbm:rbmk_storage
  - hbm:rbmk_fuel_rod
  - hbm:rbmk_fuel_rod_moderated
  - hbm:rbmk_fuel_rod_reasim
  - hbm:rbmk_fuel_rod_reasim_moderated
  - hbm:rbmk_tool
---

# RBMK Reactors

An RBMK is a modular fission reactor assembled from columns, each handling one function. Neighboring columns exchange heat. Fuel and boiler arrangements determine how much of that heat can become power. The RBMK also supplies irradiation products needed to progress beyond earlier reactors.

![RBMK Console](../figures/machine_rbmk_console.png)

## Basic Terminology

**Flux** measures neutron flow in the reactor. **Moderation** changes fast neutrons into slow neutrons, which many fuels react to more strongly. **Xenon poisoning** reduces reactivity as waste builds up in a fuel rod. The fuel's tooltip is the reference for its individual neutron behavior and temperature limits.

## Mechanics

### Neutrons

A regular channel emits neutrons in four compass directions. ReaSim channels spread streams over horizontal angles. Use moderator columns to slow fast neutrons along the branch of a reactor that needs moderated flux. Cover every column with a neutron path and contain horizontal paths to keep radiation from escaping at the sides.

### Heat and fuel temperature

Fuel produces heat in its core before it reaches the fuel surface and the column. A full reactor may have much hotter fuel than the column reading suggests. Steam channels and fluid heaters remove heat from the layout. An overheated column can melt the reactor, and the rod also has a melting limit.

### Xenon poison

A poisoned rod can respond very weakly to the same control setting. Flux burns off xenon. As the fuel recovers, the flux used to clear the poison can become too high for normal operation. Watch the change while keeping cooling available.

### Meltdown

An overheated RBMK can scatter radioactive scrap, hot graphite, fuel debris, and corium. Cool exposed material and remove contamination only with suitable protection. Plan to observe the reactor remotely through its console.

## Pre-Bismuth Reactor Components

| Column | Role |
| --- | --- |
| Structural column | Transfers heat between neighbors and serves as the base for other columns. |
| Cover panel | Closes a route by which radiation would escape above the column. |
| Fuel channel | Stores one [RBMK fuel rod](rbmk-fuel.md), generates flux, and conducts fuel heat into the reactor. |
| Steam channel | Turns incoming water into steam. Standard connections accept water from below and send steam upward. |
| Graphite moderator | Changes fast neutrons to slow neutrons. |
| Neutron absorber | Stops the neutron stream and releases heat at the absorber. |
| Control rod | Regulates flux passing through its location. Use color groups to control different parts of the reactor. |
| Automatic control rod | Adjusts its setting according to configured temperature rules. |
| Irradiation channel | Exposes supported material to a neutron stream. |
| Fluid heater | Moves reactor heat into a compatible liquid. |
| Cooler | Consumes cold perfluoromethyl to remove heat from nearby columns. |
| Storage column | Buffers items for crane or conveyor movement. |

The steam channel can make ordinary, dense, super dense, or ultra dense steam. Higher grades need hotter columns and matching turbine stages. A steam connector below the channel can move steam out through plumbing under the floor.

## Post-Bismuth Reactor Components

Moderated fuel channels and moderated controls combine moderation with their ordinary job. A reflector returns incident flux to the source that emitted it. With self-reinforcing fuel, a reflector can make a design much more reactive.

## Auxiliary Components

- An **Autoloader** above a fuel channel can replace rods after a chosen amount of depletion. Allow enough room to take used rods away.
- Link the **RBMK Console** to the columns. Confirm it can read the operating area and control each color group. Its emergency shutdown inserts the linked control rods. Cooling must continue afterward.
- A **Crane Console** and a fuel-handling track move fuel between loaded and storage columns. Set up that route before hot rods need replacement.

## Design Philosophy

Build the cooling loop, shielding, and fuel-handling routes before loading the core. Start on a small batch and monitor temperature and flux while changing one control group at a time. Verify what will happen after a pump stops, an output fills, or an autoloader runs out of fresh rods.

[HBM's Nuclear Tech Wiki — RBMK](https://nucleartech.wiki/wiki/RBMK) · [Designing an RBMK Reactor](https://nucleartech.wiki/wiki/Guide%3A_Designing_an_RBMK_Reactor)

Wiki image credits · [RBMK Console, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Machine_RBMK_Console.png)
