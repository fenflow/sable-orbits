---
navigation:
  title: "Particle Accelerator"
  parent: sableorbits:hbm/index.md
  position: 710
item_ids:
  - hbm:book_guide_hadron
  - hbm:hadron_analysis_glass
  - hbm:hadron_coil_alloy
  - hbm:hadron_coil_chlorophyte
  - hbm:hadron_coil_gold
  - hbm:hadron_coil_magtung
  - hbm:hadron_coil_mese
  - hbm:hadron_coil_neodymium
  - hbm:hadron_coil_schrabidate
  - hbm:hadron_coil_schrabidium
  - hbm:hadron_coil_starmetal
  - hbm:hadron_plating_glass
  - hbm:pa_beamline
  - hbm:pa_detector
  - hbm:pa_dipole
  - hbm:pa_quadrupole
  - hbm:pa_rfc
  - hbm:pa_source
  - hbm:particle_dark
  - hbm:particle_higgs
  - hbm:particle_muon
  - hbm:particle_sparkticle
  - hbm:particle_strange
  - hbm:particle_tachyon
---

# Particle Accelerator

<WikiImage file="TGluZWFyX1BBLnBuZw" />

A linear particle accelerator example (uses 3 **RF cavities** and 3 **quadrupole magnets**).

<WikiImage file="Ml9zdGFnZV9QQS5wbmc" />

A two stage particle accelerator example (uses 8 **RF cavities**, 8 **quadrupole magnets** and 8 **dipole magnets**).

The **Particle Accelerator** is a complex modular machine that accelerates particles to relativistic speeds via superconducting magnets in order to produce various exotic particles required for late game materials. Some of these late game materials include  [dineutronium](dineutronium.md),  [schrabidium](schrabidium.md) and  [euphemium](euphemium.md).

Unlike the  [cyclotron](cyclotron.md) which bombards elements into other elements to transmute them into heavier ones, the particle accelerator collides them together to create new byproducts.

## Basics

Particle accelerators are either two types; linear (straight) or circular (synchronous) accelerators. Since circles do not exist in Minecraft, synchronous accelerators are square in design. They are both modular and can be built to any size, with the only restriction being resources, intended byproduct, and energy costs.

Most of the components within particle accelerators require cooling via  [cold perfluoromethyl](../fluids/perfluoromethyl.md). The used perfluoromethyl can be redirected to a  [compressor](compressor.md) for re-cooling, creating a feedback loop despite energy loss.

### Power Consumption and Management

The particle accelerator requires couple **M[HE](power.md)**s to function properly. [Fission](rbmk.md) or [fusion](fusion.md) reactors can be used to meet these power needs. It is recommended to calculate how much energy is needed before constructing an accelerator, so the player is not overwhelmed.

### Components

Both types of particle accelerators require:

- **Particle source**: To create the particle
- **Particle detector** (at a receiving end): To form the intended byproduct
- **Quadrupole magnets**: To reduce particle defocus
- **RF cavities**: For electromagnetic acceleration
- **Coils**: For quadrupole magnets to function

However, synchronous accelerators need dipole magnets for turns.

## Components

Component

[Assembler](assembly.md) Recipe

Tooltip

**Beamline**

<MachineRecipe id="hbm:assembly_machine/beamline" />

Optional part, connects different accelerator parts.

Also allows to cheaply extend the rings size, for meeting dipole coil size requirements.

**Particle Source**

<MachineRecipe id="hbm:assembly_machine/source" />

Requires cooling!

Uses two items to create a particle

**RF Cavity**

<MachineRecipe id="hbm:assembly_machine/rfc" />

Requires cooling!

Accelerates particle by 100 points, and adds 100 points of defocus. The particle will crash when reaching points of 1000 defocus.

**Quadrupole Magnets**

<MachineRecipe id="hbm:assembly_machine/quadrupole" />

Requires cooling!

Reduces particle defocus by 100 points. Requires large coils to work.

**Dipole Magnets**

<MachineRecipe id="hbm:assembly_machine/dipole" />

Requires cooling!

Redirects particles based on momentum. Has outputs for below threshold, above threshold and above threshold with redstone applied. Requires large coil to work.

**Particle Detector**

<MachineRecipe id="hbm:assembly_machine/detector" />

Requires cooling!

Accepts particles and performs the recipe. Recipes may require containers (particle capsules). Particles need a defocus of 0 to be accepted.

## Coil Types

Coils determine how fast a particle needs to be to enter a ring and how fast it can be once it leaves. They are required for both dipoles and quadrupoles to work, having various attributes and restrictions to them. Coils have three relevant stats to them: The **minimum operational range**, the **maximum operational range** and the **dipole minimum side length**.

If the particle passes a coil while falling short of the minimum operational range, it will still work, however the dipole/quadrupole will be subject to a power draw penalty (10x power required).

If the particle passes a coil in a dipole while the distance between it and the previous dipole is less than the dipole minimum side length, it will also be subject to the same power draw penalty. These penalties stack, having an accelerator that is both undersized and overtiered results in a 100x increase in power draw which exceeds the magnet's power buffer, crashing the particle.

Exceeding the maximum operational range will not cause a penalty, instead the particle will simply crash.

Coil Type

[Assembler](assembly.md) Recipe

Minimum Operational Range

Maximum Operational Range

Dipole Minimum Side Length

**Large Gold Coil**

<MachineRecipe id="hbm:assembly_machine/pagold" />

0

2,200

15

**Large NbTi Coil**

<MachineRecipe id="hbm:assembly_machine/panbti" />

1,500

8,400

21

**Large BSCCO Coil**

<MachineRecipe id="hbm:assembly_machine/pabscco" />

7,500

15,000

27

**Large Chlorophyte Coil**

<MachineRecipe id="hbm:assembly_machine/pachlorophyte" />

14,500

75,000

51

## Recipes

Output

 Particle Detector Recipe

Details

**Chicken Nugget x2**

Completely fills hunger.

**Antimatter Capsule**

Contains 1000 mB of  [antimatter](../fluids/antimatter.md) when put into a magnetic storage container.

**Antischrabidium Capsule**

Contains 1000 mB of  [antischrabidium](../fluids/antischrabidium.md) when put into a magnetic storage container.

**Muon Capsule**

Used to catalyse

<WikiImage file="SW5lcnRpYWxfQ29uZmluZW1lbnRfRnVzaW9uXyhJQ0YpX1JlbmRlci5wbmc" />

 [ICF](inertial-confinement-fusion-reactor.md) fuel in the [fuel pellet maker](inertial-confinement-fusion-reactor.md#fuel).

**Tachyon Capsule**

Used to make  [murky wings](armor-attachments.md) in a  [murky anvil](anvils.md).

**Higgs Boson Capsule**

Used to make  [schrabidium](schrabidium.md) from  [uranium-238](uranium-238.md) in an  [exposure chamber](exposure-chamber.md).

**Dark Matter Capsule**

Used to make  [euphemium](euphemium.md) from  [plutonium](plutonium.md) in an  [exposure chamber](exposure-chamber.md).

**Super Dense Matter**

Used to make  [singularity containers](https://nucleartech.wiki/wiki/Singularity) by sending up packages to a  [0G assembler](../space/satellites.md#0g-assembler)

**Strange Quark Capsule**

Used to make the  [dark crystal](virus-blocks.md).

**Sparkticle Capsule**

Used to make  [dineutronium](dineutronium.md) from  [ferric schrabidate](ferric-schrabidate.md) in a  [exposure chamber](exposure-chamber.md), also outputs dust as waste. Also used to make spark singularity containers.

**The Digamma Particle**

Used to make  [digamma fuel](https://nucleartech.wiki/wiki/Digamma_RBMK_Fuel_Rod) for the RBMK. Also outputs an empty capsule.

## Gallery

<WikiImage file="U2tpcHB5X1BBLnBuZw" />

Particle accelerator setup.

## External links

- [Particle accelerator tutorial/guide by Savage Vegeta](https://www.youtube.com/watch?v=os7E3b8NO64)

## Wiki attribution

[Particle Accelerator](https://nucleartech.wiki/wiki/Particle_Accelerator) · [Revision 25385](https://nucleartech.wiki/w/index.php?oldid=25385) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Particle_Accelerator&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Linear PA.png](https://nucleartech.wiki/wiki/File:Linear_PA.png) · Sheepboy · CC BY-SA 4.0
- [2 stage PA.png](https://nucleartech.wiki/wiki/File:2_stage_PA.png) · Sheepboy · CC BY-SA 4.0
- [Inertial Confinement Fusion (ICF) Render.png](https://nucleartech.wiki/wiki/File:Inertial_Confinement_Fusion_%28ICF%29_Render.png) · Goob · CC BY-SA 4.0
- [Skippy PA.png](https://nucleartech.wiki/wiki/File:Skippy_PA.png) · Halaybasi · CC BY-SA 4.0
