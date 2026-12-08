---
navigation:
  title: "Fusion Reactor"
  parent: sableorbits:hbm/index.md
  position: 360
item_ids:
  - hbm:fusion_boiler
  - hbm:fusion_breeder
  - hbm:fusion_collector
  - hbm:fusion_component
  - hbm:fusion_component_blanket
  - hbm:fusion_component_bscco_welded
  - hbm:fusion_component_motor
  - hbm:fusion_core_block
  - hbm:fusion_coupler
  - hbm:fusion_heater
  - hbm:fusion_klystron
  - hbm:fusion_klystron_creative
  - hbm:fusion_mhdt
  - hbm:fusion_torus
---

# Fusion Reactor

The **Fusion Reactor** is a large, expensive, and advanced type of reactor that works by fusing light elements into heavier ones, producing heat to then be converted into large amounts of electricity. The plasma also produces various different byproducts and neutron flux (if the reaction is not [aneutronic](https://en.wikipedia.org/wiki/Aneutronic_fusion)).

<WikiImage file="RnVzaW9uX1JlYWN0b3JfRXhhbXBsZS5wbmc" />

Fusion reactor.

The most basic setup consists of a **plasma vessel** **(torus)**, cooled with [perfluoromethyl](../fluids/perfluoromethyl.md), and an air-cooled **klystron** to ignite the plasma.

In more advanced setups, where more energy is needed to ignite the higher-tier plasmas, multiple tori can be connected together to avoid using multiple klystrons.

## Components

### Fusion Reactor Vessel

<ItemImage id="hbm:fusion_torus" />

The fusion reactor vessel.

The  **fusion reactor vessel** or the **torus** is the main component of the fusion reactor, where energy from a klystron is used to generate plasma. It requires both perfluoromethyl cooling and electricity to work. The structure itself has 4 connection ports for any external components, and any devices that use plasma energy split the total output amongst themselves.

Some external components are affected by **port sharing rules**, which essentially define how plasma energy is sent to them. With 1 component, the overall output plasma energy has a multiplier of 1, then every additional component increases that multiplier by 0.25 while evenly splitting the energy across them. This results in less energy per component but more energy overall.

It has 3 input fluid slots and 1 output fluid and item slot, with it holding 4000 mB of fuel and 10 MHE of electricity; below its GUI there are 3 gauges, with the left one indicating input klystron energy, the middle one indicating output plasma energy in MTU, and the right one indicating fuel consumption.

Working speed is determined by both the buffered electric charge and the fuel levels, as when either is below 50%, fuel will be burned slower, decreasing output plasma energy.

The amount of klystron energy that is going into the torus doesn't affect the processing speed, as more energy will not accelerate the reaction.

#### Construction

The torus is a 15x15x5 multiblock structure that requires the following items to be assembled:

Torus Construction Recipes

Part

Recipe

**x1** Fusion Reactor Vessel Core Component

<MachineRecipe id="hbm:assembly_machine/fusioncore" />

**x484** Superconducting [BSCCO](bscco.md) Coils

<MachineRecipe id="hbm:assembly_machine/fusionbscco" />

**x484** Cast [Steel](steel.md) Plates

**x280** Fusion Reactor Piping Blocks

<MachineRecipe id="hbm:assembly_machine/fusionpipes" />

**x160** Fusion Reactor Blankets

<MachineRecipe id="hbm:assembly_machine/fusionblanket" />

**x1** [Blowtorch *or* Acetylene Welding Torch](mining-tools.md)

<Recipe id="hbm:acetylene_torch" />

It can also be made in the plasma forge with a much cheaper recipe, though it requires plasma from an already existing fusion reactor.

[Plasma Forge](plasma-forge.md)

Fusion Reactor Vessel

Duration: 60.0s
 Consumption: 40.0MHE/s
 **Total**: 2.4GHE
 Plasma Input Energy: 3.0MTU/s

<MachineRecipe id="hbm:plasma_forge/fusionvessel" />

### Klystron

The  **Klystron** serves as the main energy source of a fusion reactor, it uses electricity and [compressed air](../fluids/compressed-air.md) to generate input klystron energy (KyU) at a rate of 1 HE : 1 KyU.

Its GUI contains a text box that defines the output target, with it being able to generate up to 1 MKyU/t. It can hold 25 MHE of buffered energy and 150,000 mB of compressed air; if any of the 2 falls below 50%, the klystron will start to throttle; if the klystron output does not meet the torus' required input energy, the plasma will instantly extinguish.

#### Recipe

It can be assembled in an [assembly machine](assembly.md) using the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fusionklystron" />

### Collector Chamber

The  **Collector Chamber** is a component that can be attached to a torus in order to increase the byproduct yield. It has no GUI or ports, and it does not use any plasma energy or flux.

When a collector chamber is attached to a torus, a bonus progress bar appears below the normal progress bar in its GUI; when that bar reaches the end, it will produce 1 byproduct, working in tandem with the normal bar.

The speed of the bonus bar is dependent on how many collector chambers there are:

- 1 collector: 50% of the normal bar.
- 2 collectors: 100% of the normal bar.
- 3 collectors: 150% of the normal bar.

#### Recipe

It can be assembled in an assembly machine using the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fusioncollector" />

### Breeding Chamber

The  **Breeding Chamber** is a component that uses neutron flux from a torus in order to process materials. It can perform any recipe from the [RBMK irradiation chamber](rbmk.md#irradiation-channels) as well as a few additional recipes.

It is not affected by port sharing rules, and thus all 4 of the torus' ports output the same amount of flux.

#### Recipe

It can be assembled in an assembly machine using the following recipe:

[Assembly Machine](assembly.md)

### Boiler

The  **Boiler** is the most basic energy-extracting component, it uses incoming plasma output energy (in TU/t) from the torus to boil [water](../fluids/water.md) into [super dense steam](../fluids/steam.md#super-dense-steam). Like a regular boiler, it requires 200 TU per mB of water to make steam, however, it produces a higher compression level of steam, making it more efficient than conventional boilers.

It has an internal buffer of 32,000 mB of water and super dense steam.

Since they use plasma energy, boilers are affected by port sharing rules, thus multiple boilers connected to a torus will have decreased energy amounts for each boiler, but will overall increase the total energy extracted from the torus.

#### Recipe

It can be assembled in an assembly machine using the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fusionboiler" />

### MHD Turbine

The  **Magnetohydrodynamic Turbine** or **MHD turbine** is an advanced component that can produce electricity directly from plasma energy without needing to boil water. While they are considerably more expensive than boilers, they have a +35% bonus when converting from TU to HE.

It requires perfluoromethyl cooling in order to function, and it must also have a minimum input of 5 MTU/t of plasma energy otherwise its efficiency will be halved; this makes it useful for stronger fuels such as tritium-chlorine.

Since they use plasma energy, MHD turbines are affected by port sharing rules, thus multiple turbines connected to a torus will have decreased energy amounts for each turbine, but will overall increase the total energy extracted from the torus.

#### Recipe

It can be assembled in an assembly machine using the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fusionmhdt" />

### Plasma Coupler

The  **Plasma Coupler** is one of the most useful fusion reactor components (especially for higher-tier plasmas), being able to connect 2 tori together and turn outgoing plasma energy from one torus into usable klystron energy to be used as a power source for another torus. Higher-tier fuel combinations require this as the minimum input energies can exceed what 4 klystrons are able to provide (4 MKyU/t).

It is affected by port sharing rules, meaning that the coupler's output **will** be affected if a boiler or an MHD turbine is connected to the same torus.

#### Recipe

It can be assembled in an assembly machine using the following recipe:

[Assembly Machine](assembly.md)

### Plasma Forge

*Main Page: [Plasma Forge](plasma-forge.md)*

The  **[Plasma Forge](plasma-forge.md)** is an advanced component of the fusion reactor, using for welding plates and creating endgame machine parts. It passes 75% of the plasma energy through, meaning another torus or energy-extracting component can be connected on the end. Collection chambers cannot be connected to the end of the plasma forge.

#### Recipe

It can be assembled in an assembly machine using the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fusionplasmaforge" />

### Creative Klystron

The  **creative klystron** is a klystron without a GUI that outputs an infinite amount of **KyU**, requiring no power or compressed air. It has no recipe.

## Plasma Types

Load video

YouTube

YouTube might collect personal data. [Privacy Policy](https://www.youtube.com/howyoutubeworks/privacy/)

[Helium-3](../fluids/helium-3.md) plasma inside of a fusion reactor.

The following is a table listing all possible fuel combinations to be used in the fusion reactor. All recipes take 5 seconds to process at a power consumption rate of 500 k[HE](power.md)/s (25 kHE/t).

| Plasma Type | Input(s) | Output | Klystron Input Energy | Plasma Output Energy | Output Neutron Flux | Requires coupler to ignite |
| --- | --- | --- | --- | --- | --- | --- |
| **Deuterium** | [20mB Deuterium](../fluids/deuterium.md) | [1000mB Helium-4](../fluids/helium-4.md) | 750.0 kKyU/t | 1.0 MTU/t | 50.0 flux/t | No |
| **Deuterium-Oxygen** | [10mB Deuterium](../fluids/deuterium.md) [10mB LOX](../fluids/liquid-oxygen.md) | [1x Ionized Particles](ionized-particles.md) | 250.0 kKyU/t | 1.25 MTU/t | 50.0 flux/t | No |
| **Deuterium-Tritium** | [10mB Deuterium](../fluids/deuterium.md) [10mB Tritium](../fluids/tritium.md) | [1000mB Helium-4](../fluids/helium-4.md) | 750.0 kKyU/t | 3.75 MTU/t | 100.0 flux/t | No |
| **Tritium-Chlorine** | [10mB Tritium](../fluids/tritium.md) [10mB Chlorine](../fluids/chlorine-gas.md) | [1x Chlorophyte Powder](chlorophyte.md) | 2.5 MKyU/t | 6.25 MTU/t | 500.0 flux/t | No |
| **Helium-3** | [20mB Helium-3](../fluids/helium-3.md) | [1000mB Helium-4](../fluids/helium-4.md) | 500.0 kKyU/t | 3.75 MTU/t | 0.0 flux/t | No |
| **Tritium-Helium-4** | [10mB Tritium](../fluids/tritium.md) [10mB Helium-4](../fluids/helium-4.md) | [1x Ionized Particles](ionized-particles.md) | 875.0 kKyU/t | 4.5 MTU/t | 500.0 flux/t | No |
| **Chlorine** | [20mB Chlorine](../fluids/chlorine-gas.md) | [1x Chlorophyte Powder](chlorophyte.md) | 3.75 MKyU/t | 10.0 MTU/t | 1000.0 flux/t | No[\[1\]](fusion.md) |
| **DHC** | [10mB DHC](../fluids/deuterated-hydrocarbon.md) | [1x Chlorophyte Powder](chlorophyte.md) | 10.0 MKyU/t | 25.0 MTU/t | 2000.0 flux/t | Yes |
| **Balefire** | [15mB BF Rocket Fuel](../fluids/bf-rocket-fuel.md) [5mB Antimatter](../fluids/antimatter.md) | [1x Thermonuclear Ashes](balefire.md) | 1.0 MKyU/t | 12.5 MTU/t | 2000.0 flux/t | No |
| **Stellar** | [10mB Stellar Flux](../fluids/stellar-flux.md) | [1x Gold Powder](gold.md) | 10.0 MKyU/t | 50.0 MTU/t | 10000.0 flux/t | Yes |

1. [↑](fusion.md) Chlorine plasma requires 4 klystrons in order to ignite it, making it impossible to attach any other external components to the fusion vessel. It is advised to use a coupler instead if more components are to be added.

## Pros and Cons

### Pros

- Runs quickly.
- Multiple plasma types.
- Can be started and stopped easily.
- Can process breeding recipes.
- Impossible to meltdown.

### Neutral

- Requires a very good setup.
- Requires perfluoromethyl cooling, which uses compressors.

### Cons

- Requires lots of input power to kickstart and sustain.
- Expensive.

## Trivia

- It is based on a real life fusion reactor, the [ITER](https://en.wikipedia.org/wiki/ITER) (International Thermonuclear Experimental Reactor) being constructed in France.

  - It also used to be referred to as the ITER in the mod's source code until v3 was developed.
  - They are both *[tokamak](https://en.wikipedia.org/wiki/Tokamak)*-type fusion reactors.
- This reactor is actually the third iteration of the fusion reactor, with [v2](https://nucleartech.wiki/wiki/Fusion_Reactor_%28LEGACY%29) being deprecated in version `1.0.27_X5523`.

## External Links

- [Fusion power](https://en.wikipedia.org/wiki/Fusion_power) at [Wikipedia](https://en.wikipedia.org/wiki/Main_Page)
- [Tokamak](https://en.wikipedia.org/wiki/Tokamak) at Wikipedia
- [Klystron](https://en.wikipedia.org/wiki/Klystron) at Wikipedia

## Wiki attribution

[Fusion Reactor](https://nucleartech.wiki/wiki/Fusion_Reactor) · [Revision 24991](https://nucleartech.wiki/w/index.php?oldid=24991) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Fusion_Reactor&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Fusion Reactor Example.png](https://nucleartech.wiki/wiki/File:Fusion_Reactor_Example.png) · Halaybasi · CC BY-SA 4.0
- [Block Fusion Reactor Vessel.png](https://nucleartech.wiki/wiki/File:Block_Fusion_Reactor_Vessel.png) · Halaybasi · CC BY-SA 4.0
