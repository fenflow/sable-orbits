---
navigation:
  title: "Guide: Lategame"
  parent: sableorbits:hbm/index.md
  position: 100
---

# Guide: Lategame

You have arrived to late-game, the longest part of progression. Previously, you got better oil, nuclear reactors, and rocketry. You will finally get your hands on  [fusion](fusion.md),  [CMB steel](cmb-steel.md), and the  [particle accelerator](particle-accelerator.md).

## Watz

*Main page: [Watz Power Plant](watz.md)*

The Watz power plant is a fission based nuclear reactor that is quite similar to the  [ZIRNOX](zirnox.md) reactor in the sense that it is (mostly) a single assembled unit into which fuel is placed and then reacts as opposed to a modular design style of other reactors. As such, it is quite simple to operate and is easy to run but unlike the ZIRNOX, it is expensive to construct and also produces difficult to deal with waste products. As well as this, it produces **very little power** for its position in the game's progression and aggressively melts down if not dealt with properly, making it a poor choice for for power generation in most cases.

The primary reason it is constructed is for the waste byproduct it produces,  [poisonous mud](../fluids/poisonous-mud.md), which is necessary for the production of  [CMB steel](cmb-steel.md). CMB steel is only required **near the end of the game**, so the watz can be put off for a while if needed. However, it can be useful if made right now. There is more information about this and how to use the reactor in its own page.

After construction, the Watz power plant requires a pressure pump to be placed on top of itself, sufficient coolant in its internal buffers, and fuel pellets placed inside to begin reacting. Due to it not boiling water directly, it requires a separate heat exchanging setup in order to boil water for power production. Compared to other reactors, it depletes fuel pellets incredibly slowly, making it a practical choice for a reactor on servers and nearly useless for the purpose of fuel breeding. Another useful feature of the Watz is that individual reactors can be stacked on top of each other and simultaneously activated and deactivated with a single pressure pump, meaning that large high output stacks of reactors can be easily controlled with a single signal.

<WikiImage file="V0FUWl9HVUkucG5n" />

Watz power plants GUI.

1. **Fuel Pellet Assembly**. Contains the fuel pellets that react to produce heat in the reactor. Not locationally dependent like the ZIRNOX.
2. **Fluid Gauges**. Quantity of a certain type of fluid within the reactor out of 64,000mb. From left to right, each bar is for coolant, hot coolant, and poisonous mud respectively.
3. **Pellet Configuration Lock**. Enables and disables pellet configuration lock. When enabled, the current configuration of pellets in the reactor will be maintained when spent pellets are removed and new pellets are inserted automatically.
4. **Heat Gauge**. Displays the reactors current heat in TU visually as well as in numerical form when hovered over. A needle pointing to the end of the gauge does not indicate a maximum heat value or meltdown risk.
5. **Flux Value**. Displays the current amount of flux that the reactor is experiencing.

Currently, the Watz reactor has a very limited selection of fuels with the majority of fuels being derived from  [schrabidium](schrabidium.md). The only non-schrabidium fuels are [MEU](https://nucleartech.wiki/wiki/Uranium_Fuel), [MEP](https://nucleartech.wiki/wiki/Plutonium_Fuel), and [HEN](https://nucleartech.wiki/w/index.php?title=Neptunium_Fuel&action=edit&redlink=1). There are also absorber pellets which are designed to absorb radiation and deplete into useful isotopes and materials but due to the previously described slow rate of depletion, this is rarely ever practical compared to other types of reactors.

The following parts make the Watz:

Parts

Recipe

**x1** Watz Powerplant Core Component

<Recipe id="hbm:struct_watz_core" />

**x26** Watz Reactor Supercoolers

<MachineRecipe id="hbm:assembly_machine/watzcooler" />

**x36** Watz Reaction Chambers

<MachineRecipe id="hbm:assembly_machine/watzrod" />

**x48** Watz Reactor Stability Elements

**x192** [High-Speed Steel](high-speed-steel.md) Bolts

**x1** Pneumatic Rivet Gun

<Recipe id="hbm:boltgun" />

**x1** (per tower of Watzes) Watz Pressure Pump

<Recipe id="hbm:watz_pump" />

### Poisonous Mud

*Main page: [Poisonous Mud](../fluids/poisonous-mud.md)*

Poisonous mud is a special type of waste/byproduct produced by the Watz power plant operation and is used for obtaining CMB steel, a necessary metal in the progression. It is highly corrosive to granular blocks like dirt and gravel and can slowly corrode stone into cobblestone. It can be  [gas centrifuged](isotope-separation.md) to produce lots of dust,  [lead](lead.md),  [iron](iron.md), and some  tiny piles of [nuclear waste](https://nucleartech.wiki/wiki/Nuclear_Waste_%28Generic%29). In case of truly ludicrous amounts, it can be annihilated or dumped. Dumping has the added bonus of making a giant unlivable exclusion zone around where it is dumped, as poisonous mud pollutes more than most other polluting fluids. However, its main use is either [solidifying](industrial-solidification-machine.md) or [coking](coker-unit.md) it into  mud bricks.

### CMB Steel

*Main page: [CMB Steel](cmb-steel.md)*

Combine steel is a progression necessary material that is used in various ways, making tools and armor and tiles.

It is produced by [crucible](foundry.md) alloying of  [magnetized tungsten](magnetized-tungsten.md) and molten  poisonous mud bricks in a ratio of 6:3. It exists in block form, so block casts can be used to extract it from the crucible. We will talk about magnetized tungsten more when we make the fusion reactor.

 [Crucible](foundry.md)

It is mainly used in many crafting recipes. Two recipes that use CMB steel for example are:

- CMB-schrabidate antimatter laser crystal:

 Crafting Table

- Spark capacitor:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/capacitorspark" />

It is also used in [NTM: Space](../space/ntm-space.md) for the [CMB insert](armor-attachments.md). The CMB insert provides resistance against corrosive atmospheres, which is very useful for exploring [Eve](../space/solar-system.md#eve) and gaining the riches found within.

## BSCCO

*Main Page: [BSCCO](bscco.md)*

BSCCO is an **[alloy](https://nucleartech.wiki/wiki/Category:Alloys)** made in a crucible with  [bismuth](bismuth.md),  [strontium](strontium.md),  [calcium](https://nucleartech.wiki/w/index.php?title=Calcium&action=edit&redlink=1), and  [copper](copper.md). It’s used in the form of dense wires.

 [Crucible](foundry.md)

It's used for making  [solid state quantum processors](electronics.md),  [particle accelerator coils](particle-accelerator.md#coil-types),  [Gerald The Construction Android](../space/satellites.md) and more. Most importantly, it is used to make the  fusion reactor and the  plasma forge.

## Fusion Reactor

*Main page: [Fusion Reactor](fusion.md)*

*Reading the main page is highly recommended.*

<WikiImage file="RnVzaW9uX1JlYWN0b3JfRXhhbXBsZS5wbmc" />

Fusion reactor.

The fusion reactor is a large, expensive, and advanced type of reactor that works by fusing light elements into heavier ones, producing heat to then be converted into large amounts of electricity. The plasma also produces various different byproducts and neutron flux (if the reaction is not aneutronic). Don't be worried about getting anything wrong with it, as it is **impossible to melt down**.

The most basic setup consists of a plasma vessel (torus), cooled with perfluoromethyl, and an air-cooled klystron, to ignite the plasma. In more advanced setups, where more energy is needed to ignite the higher-tier plasmas, multiple vessels can be connected together to avoid using multiple klystrons.

### Construction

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

There are no hatches/ports for access, it will automatically convert itself to a multiblock that lets you access the GUI from any part.

### Perfluoromethyl

*Main Page: [Perfluoromethyl](../fluids/perfluoromethyl.md)*

Perfluoromethyl is a liquid coolant derived from oil. It is made in an industrial mixer:

[Industrial Mixer](industrial-mixer.md)

<MachineRecipe id="hbm:mixer/perfluoromethyl.0" />

It is cooled into  cold perfluoromethyl by compressing perfluoromethyl in a compressor twice.

### Plasma Types

Load video

YouTube

YouTube might collect personal data. [Privacy Policy](https://www.youtube.com/howyoutubeworks/privacy/)

[Helium-3](../fluids/helium-3.md) plasma inside of a fusion reactor.

The following is a table listing all possible fuel combinations to be used in the fusion reactor. All recipes take 5 seconds to process at a power consumption rate of 500 k[HE](power.md)/s (25 kHE/t).

| Plasma Type | Input(s) | Output | Klystron Input Energy | Plasma Output Energy | Output Neutron Flux | Requires coupler to ignite |
| --- | --- | --- | --- | --- | --- | --- |
| **Deuterium** | <WikiCellImage file="U2xvdF9EZXV0ZXJpdW0ucG5n" width="20" height="20" /> [Deuterium](../fluids/deuterium.md) **(20 mB/t)** | <WikiCellImage file="U2xvdF9IZWxpdW0tNC5wbmc" width="20" height="20" /> [Helium-4](../fluids/helium-4.md) **(1000 mB)** | 750.0 kKyU/t | **1.0 MTU/t** | 50.0 flux/t | No |
| **Deuterium-Oxygen** | <WikiCellImage file="U2xvdF9EZXV0ZXJpdW0ucG5n" width="20" height="20" /> <WikiCellImage file="U2xvdF9MaXF1aWRfT3h5Z2VuLnBuZw" width="20" height="20" /> [Deuterium](../fluids/deuterium.md) **(10 mB/t)** [Liquid Oxygen](../fluids/liquid-oxygen.md) **(10 mB/t)** | <WikiCellImage item="hbm:pellet_charged" /> [Ionized Particles](ionized-particles.md) | 250.0 kKyU/t | **1.25 MTU/t** | 50.0 flux/t | No |
| **Deuterium-Tritium** | <WikiCellImage file="U2xvdF9EZXV0ZXJpdW0ucG5n" width="20" height="20" /> <WikiCellImage file="U2xvdF9Ucml0aXVtLnBuZw" width="20" height="20" /> [Deuterium](../fluids/deuterium.md) **(10 mB/t)** [Tritium](../fluids/tritium.md) **(10 mB/t)** | <WikiCellImage file="U2xvdF9IZWxpdW0tNC5wbmc" width="20" height="20" /> [Helium-4](../fluids/helium-4.md) **(1000 mB)** | 750.0 kKyU/t | **3.75 MTU/t** | 100.0 flux/t | No |
| **Tritium-Chlorine** | <WikiCellImage file="U2xvdF9Ucml0aXVtLnBuZw" width="20" height="20" /> <WikiCellImage item="hbm:chlorine_gas" /> [Tritium](../fluids/tritium.md) **(10 mB/t)** [Chlorine Gas](../fluids/chlorine-gas.md) **(10 mB/t)** | <WikiCellImage item="hbm:powder_chlorophyte" /> [Chlorophyte Powder](chlorophyte.md) | 2.5 MKyU/t | **6.25 MTU/t** | 500.0 flux/t | No |
| **Helium-3** | <WikiCellImage file="U2xvdF9IZWxpdW0tMy5wbmc" width="20" height="20" /> [Helium-3](../fluids/helium-3.md) **(20 mB/t)** | <WikiCellImage file="U2xvdF9IZWxpdW0tNC5wbmc" width="20" height="20" /> [Helium-4](../fluids/helium-4.md) **(1000 mB)** | 500.0 kKyU/t | **3.75 MTU/t** | 0.0 flux/t **(aneutronic)** | No |
| **Tritium-Helium-4** | <WikiCellImage file="U2xvdF9Ucml0aXVtLnBuZw" width="20" height="20" /> <WikiCellImage file="U2xvdF9IZWxpdW0tNC5wbmc" width="20" height="20" /> [Tritium](../fluids/tritium.md) **(10 mB/t)** [Helium-4](../fluids/helium-4.md) **(10 mB/t)** | <WikiCellImage item="hbm:pellet_charged" /> [Ionized Particles](ionized-particles.md) | 875.0 kKyU/t | **4.0 MTU/t** | 500.0 flux/t | No |
| **Chlorine** | <WikiCellImage item="hbm:chlorine_gas" /> [Chlorine Gas](../fluids/chlorine-gas.md) **(20 mB/t)** | <WikiCellImage item="hbm:powder_chlorophyte" /> [Chlorophyte Powder](chlorophyte.md) | 3.75 MKyU/t | **10.0 MTU/t** | 1000.0 flux/t | No[\[1\]](guide-lategame.md) |
| **DHC** | <WikiCellImage file="U2xvdF9EZXV0ZXJhdGVkX0h5ZHJvY2FyYm9uLnBuZw" width="20" height="20" /> [Deuterated Hydrocarbon](../fluids/deuterated-hydrocarbon.md) **(10 mB/t)** | <WikiCellImage item="hbm:powder_chlorophyte" /> [Chlorophyte Powder](chlorophyte.md) | 10.0 MKyU/t | **25.0 MTU/t** | 2000.0 flux/t | Yes |
| **Balefire** | <WikiCellImage file="U2xvdF9CRl9Sb2NrZXRfRnVlbC5wbmc" width="20" height="20" /> <WikiCellImage file="U2xvdF9BbnRpbWF0dGVyLnBuZw" width="20" height="20" /> [BF Rocket Fuel](../fluids/bf-rocket-fuel.md) **(15 mB/t)** [Antimatter](../fluids/antimatter.md) **(5 mB/t)** | <WikiCellImage item="hbm:powder_balefire" /> [Thermonuclear Ashes](balefire.md) | 1.0 MKyU/t | **12.5 MTU/t** | 2000.0 flux/t | No |
| **Stellar** | <WikiCellImage file="U2xvdF9TdGVsbGFyX0ZsdXgucG5n" width="20" height="20" /> [Stellar Flux](../fluids/stellar-flux.md) **(10 mB/t)** | <WikiCellImage item="hbm:powder_gold" /> [Gold Powder](gold.md) | 10.0 MKyU/t | **50.0 MTU/t** | 10000.0 flux/t | Yes |

1. [↑](guide-lategame.md) Chlorine plasma requires 4 klystrons in order to ignite it, making it impossible to attach any other external components to the fusion vessel. It is advised to use a coupler instead if more components are to be added.

### Ionized Particles

*Main Page: [Ionized Particles](ionized-particles.md)*

Ionized particles are used to make some lategame materials, such as  [schrabidic acid](../fluids/schrabidic-acid.md) and [solid state quantum processors](electronics.md). Schrabidic acid is required to make  [ferric schrabidate](ferric-schrabidate.md) that is necessary for progression. Quantum processors are a component to make lategame circuits, used in the alternate production of the fusion reactor and in the production of the [ICF](inertial-confinement-fusion-reactor.md). They are also used for [batteries](batteries.md). Ionized particles can be produced by  [deuterium](../fluids/deuterium.md)- [oxygen](../fluids/liquid-oxygen.md) plasma and  [tritium](../fluids/tritium.md)- [helium-4](../fluids/helium-4.md) plasma.

### Helium-4

*Main Page: [Helium-4](../fluids/helium-4.md)*

Helium-4 is an important plasma byproduct, used to make [quantum processing units](electronics.md), used for lategame machines. It can also be used as coolant for the [supercomputer](supercomputer.md), as well as a plasma fuel.

### Chlorophyte

*Main Page: [Chlorophyte](chlorophyte.md)*

Chlorophyte is a material that can be used for making  [particle accelerator coils](particle-accelerator.md#coil-types) or strong tools. Its main use is making the  [dark fusion core](dark-fusion-core.md), used for the [DFC](dark-fusion-core.md) reactor. It can be obtained as a byproduct of any chlorine-based plasma, as well as  [deuterated hydrocarbon](../fluids/deuterated-hydrocarbon.md) plasma at a rate of 1 powder every 5 seconds.

## Schrabidium

*Main page: [Schrabidium](schrabidium.md), [Guide: Schrabidium Creation](guide-schrabidium-creation.md)*

Schrabidium is an exotic, transuranic superactinide metal. It is quite radioactive with each ingot providing 15 RAD/s. It has a multitude of uses including high-tier [reactor fuel](https://nucleartech.wiki/w/index.php?title=Schrabidium_Fuel&action=edit&redlink=1), next-gen [nuclear weapons](https://nucleartech.wiki/wiki/F%C3%B6lkvangr_Field), producing [truly exotic materials](euphemium.md), and even as a core part of highly advanced bullets and [batteries](batteries.md). It can be produced in a cyclotron, but only in tiny amounts (nuggets) from  [ionized particles](ionized-particles.md), a byproduct of some [fusion](fusion.md) reactions.

[Cyclotron](cyclotron.md)

Later on, you'll be able to use a [Higgs Boson particle](particle-accelerator.md) from a particle accelerator. It is capable of transmuting  uranium-238 into  schrabidium at **100%** efficiency in an exposure chamber.

[Exposure Chamber](exposure-chamber.md)

See [schrabidium creation guide](guide-schrabidium-creation.md) for all production methods, such as uranium ore transmutation. With this, you can start making **[schrabidic](https://nucleartech.wiki/wiki/Category:Schrabidic)** materials.

### Magnetized Tungsten

*Main Page: [Magnetized Tungsten](magnetized-tungsten.md)*

Magnetic tungsten is a basic exotic alloy of  [tungsten](tungsten.md) and  [schrabidium](schrabidium.md).

[Crucible](foundry.md)

Magnetized tungsten can be used for making  [N² mines](n2-mine.md),  [energy powder](crafting-items.md), and  [reinforced CMB bricks](reinforced-blocks.md#concretes). But most importantly, it is used for making the previously-mentioned  [CMB steel](cmb-steel.md).

[Crucible](foundry.md)

### Lunar Cybernetic Armor

The lunar cybernetic armor is a late-game power armor set which has a capacity of 10 MHE per piece, and charges at a rate of 10 kHE/t. The set has strong protection and bonuses, even providing an integrated jetpack, if the winged version of the chestplate is crafted. It requires  [magnetized tungsten](magnetized-tungsten.md) we just made,  [military grade circuit boards](electronics.md) and a lot of  [starmetal](starmetal.md). The winged chestplate also requires  [xenon gas](../fluids/xenon-gas.md).

If any piece of this armor set runs out of energy, the player wearing it will instantly die, with the following death message "PLAYER forgot to charge their organs".

 [Anvil](anvils.md) ([Ferrouranium](ferrouranium.md) or above)

<MachineRecipe id="hbm:anvil_construction/plate_armor_lunar" />

The armor will not provide any protection against airborne hazards. The full set radiation resistance of 1.2 reduces incoming radiation by **93.69%**, which is quite weak.

### Ferric Schrabidate

*Main Pages: [Schrabidium Trisulfide](../fluids/schrabidium-trisulfide.md), [Schrabidic Acid](../fluids/schrabidic-acid.md), [Ferric Schrabidate](ferric-schrabidate.md)*

Ferric schrabidate is an exotic alloy between  [iron](iron.md) and  [schrabidium](schrabidium.md). It behaves like a regular radioactive material with the added bonus of being schrabidic, which means it also causes blindness. It is one of the essential materials needed in progression.

To make it, first we need to produce schrabidium trisulfide. Then, we use that to make schrabidic acid, and then finally ferric schrabidate.

[Chemical Plant](chemistry.md)

Schrabidium Trisulfide

Duration: 10.0s
 Consumption: 100.0kHE/s
 **Total:** 1.0MHE
 **Input:**
 1x Schrabidium Powder
 2x Sulfur
 2000mB Hydrogen Peroxide
 **Output**:
 1000mB Schrabidium Trisulfide

<MachineRecipe id="hbm:chemical_plant/sas3" />

Schrabidic Acid

Duration: 3.0s
 Consumption: 100.0kHE/s
 **Total:** 300.0kHE
 **Input:**
 1x Ionized Particles
 2000mB Schrabidium Trisulfide
 2000mB Hydrogen Peroxide
 **Output**:
 2000mB Schrabidic Acid

<MachineRecipe id="hbm:chemical_plant/schrabidic" />

Ferric Schrabidate

Duration: 7.5s
 Consumption: 100.0kHE/s
 **Total:** 750.0kHE
 **Input:**
 1x Iron Powder
 250mB Schrabidic Acid
 **Output**:
 1x Ferric Schrabidate Powder

<MachineRecipe id="hbm:chemical_plant/schrabidate" />

This powder can be smelted into ingots.

Uniquely, you can use schrabidic acid with [plutonium](plutonium.md)-based [ZIRNOX](zirnox.md) and [PWR](pwr.md) fuels in the [PUREX](purex.md) to get more schrabidium than what was used to make the schrabidic acid. This is another way of making schrabidium.

Ferric schrabidate can be used for  [tier 6 anvils](anvils.md),  [CMB-Schrabidate antimatter laser crystals](fel.md) and MHD turbines. MHD turbines can produce electricity directly from plasma energy without needing to boil water. While they are considerably more expensive than boilers, they have a +35% bonus when converting from TU to HE.

<WikiImage file="TWFjaGluZV9Bc3NlbWJseV9NYWNoaW5lLnBuZw" />

 [Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fusionmhdt" />

Ferric schrabidate is also used to create the **ultimate** [endgame](https://nucleartech.wiki/wiki/Endgame) material, dineutronium. We will make this later on in the endgame.

[Exposure Chamber](exposure-chamber.md)

## Plasma Forge

*Main Page: [Plasma Forge](plasma-forge.md)*

The plasma forge is a machine used to forge endgame items like  Gerald,  DFC and  ICF laser parts. Some recipes require  stellar flux,  heavy duty elements for example.

The plasma forge is assembled with an assembly machine:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fusionplasmaforge" />

The plasma forge can also make cheaper fusion reactor vessels at the cost of using quantum circuits.

<WikiImage file="UGxhc21hX0ZvcmdlX1JlY2lwZXMuanBn" />

All plasma forge recipes.

The plasma forge does not accept upgrades but it can use up useless  fission fragments and  unstable isotopes to gain a temporary x4 speed bonus. Using fragments and isotope to get a speed bonus is heavily recommended as plasma forge recipes have a long duration. The available materials are listed in the main page.

Plasma forge will be essential for progression for forging Gerald The Construction Android.

## Crystalline Fullerite

*Main Page: [Crystalline Fullerite](crystalline-fullerite.md)*

Crystalline fullerite is a material essential for progress as it is used to forge heavy duty elements and ICF laser parts. It is produced with  [fullerene solution](../fluids/fullerene-solution.md).

Step 1:  [Industrial Mixer](industrial-mixer.md)

<MachineRecipe id="hbm:mixer/fullerene.0" />

Step 2:  [SILEX](laser-isotope-separation-chamber.md)

<MachineRecipe id="hbm:silex/fluid_fullerene" />

Step 3:  [Ore Acidizer](ore-acidizer.md)

Crystalline fullerite can be used to make  [quantum batteries](batteries.md),  [overdrive upgrades](upgrades.md), and the  [FEnSU](batteries.md). It's essential for progression because it is required for forging heavy duty elements.

[Plasma Forge](plasma-forge.md)

Heavy Duty Element

Duration: 30.0s
 Consumption: 500.0MHE/s
 **Total:** 15.0GHE
 Plasma Input Energy: 10.0MTU/t

<MachineRecipe id="hbm:plasma_forge/hde" />

##  Particle Accerelator & Exposure Chamber

*Main pages: [Particle Accelerator](particle-accelerator.md) , [Exposure Chamber](exposure-chamber.md)*

### Particle Accerelator

<WikiImage file="TWVsbG93X1BBLnBuZw" />

Particle accelerator example.

Particle accelerators are complex modular machines that accelerate particles to relativistic speeds in order to produce various particles required for **[exotic](https://nucleartech.wiki/wiki/Category:Exotic)** materials like  [dineutronium](dineutronium.md),  [schrabidium](schrabidium.md) and  [euphemium](euphemium.md).

It requires materials that need  [helium-4](../fluids/helium-4.md) and  [BSCCO](bscco.md).

#### Recipes

- [Chicken nugget](chicken-nugget.md).
- [Antimatter capsule](../fluids/antimatter.md).
- [Antischrabidium capsule](../fluids/antischrabidium.md).
- [Muon capsule](particle-accelerator.md#recipes).
- [Tachyon capsule](particle-accelerator.md#recipes).
- [Higgs Boson capsule](particle-accelerator.md#recipes).
- [Dark matter capsule](particle-accelerator.md#recipes).
- [Strange quark capsule](particle-accelerator.md#recipes).
- [Sparkticle capsule.](particle-accelerator.md)
- [The Digamma particle](https://nucleartech.wiki/wiki/The_Digamma_Particle).

### Exposure Chamber

<WikiImage file="RXhwb3N1cmVfQ2hhbWJlcl9FeGFtcGxlLnBuZw" />

Exposure chamber exposing plutonium to dark matter.

Once you have created the necessary particles in the particle accelerator, this will be the machine you will use them in to create exotic metals like euphemium and dineutronium. It can also serve as a method of producing schrabidium. This machine, like many others, is constructed in the assembly machine.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/exposurechamber" />

Currently, it is the only way to create  [dineutronium](dineutronium.md). As such, it is necessary for progression. It is also the fastest way of creating  [euphemium](euphemium.md), a material that is as necessary.

**Viewing the main pages of these machines are highly recommended to learn how to use them.**

### Digamma Particle

*Main Page: [Digamma Particle](https://nucleartech.wiki/wiki/Digamma_Particle)*

**The Digamma Particle** is a mysterious particle that can be **optionally** made as it doesn't affect progression. It can be used to make  Digamma RBMK fuel rods.

<Recipe id="hbm:rbmk_fuel_drx" />

The fuel rods can be recycled in a  [SILEX](laser-isotope-separation-chamber.md) to get  [Undefined](https://nucleartech.wiki/wiki/Undefined) which is used for crafting the murky anvil and the digamma laser crystal.

It is made by [colliding](particle-accelerator.md) two particles which are already hard to produce. It requires 70,000 momentum.

[Particle Detector](particle-accelerator.md)

## Next Step

Prepare to enter the **[endgame](https://nucleartech.wiki/wiki/Guide:_Endgame)**, where you must use the greatest superweapon available.

## Wiki attribution

[Guide: Lategame](https://nucleartech.wiki/wiki/Guide:_Lategame) · [Revision 25363](https://nucleartech.wiki/w/index.php?oldid=25363) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Guide%3A_Lategame&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Fusion Reactor Example.png](https://nucleartech.wiki/wiki/File:Fusion_Reactor_Example.png) · Halaybasi · CC BY-SA 4.0
- [Machine Assembly Machine.png](https://nucleartech.wiki/wiki/File:Machine_Assembly_Machine.png) · IdkAName · CC BY-SA 4.0
- [Plasma Forge Recipes.jpg](https://nucleartech.wiki/wiki/File:Plasma_Forge_Recipes.jpg) · Halaybasi · CC BY-SA 4.0
- [Mellow PA.png](https://nucleartech.wiki/wiki/File:Mellow_PA.png) · Halaybasi · CC BY-SA 4.0
- [Exposure Chamber Example.png](https://nucleartech.wiki/wiki/File:Exposure_Chamber_Example.png) · Forage303 · CC BY-SA 4.0
- [WATZ GUI.png](https://nucleartech.wiki/wiki/File:WATZ_GUI.png) · InstantNootles
- [Slot Antimatter.png](https://nucleartech.wiki/wiki/File:Slot_Antimatter.png) · Mellow · CC BY-SA 4.0
- [Slot BF Rocket Fuel.png](https://nucleartech.wiki/wiki/File:Slot_BF_Rocket_Fuel.png)
- [Slot Chlorine Gas.png](https://nucleartech.wiki/wiki/File:Slot_Chlorine_Gas.png) · Mellow · CC BY-SA 4.0
- [Slot Chlorophyte Powder.png](https://nucleartech.wiki/wiki/File:Slot_Chlorophyte_Powder.png)
- [Slot Deuterated Hydrocarbon.png](https://nucleartech.wiki/wiki/File:Slot_Deuterated_Hydrocarbon.png) · Halaybasi · CC BY-SA 4.0
- [Slot Deuterium.png](https://nucleartech.wiki/wiki/File:Slot_Deuterium.png)
- [Slot Gold Powder.png](https://nucleartech.wiki/wiki/File:Slot_Gold_Powder.png)
- [Slot Helium-3.png](https://nucleartech.wiki/wiki/File:Slot_Helium-3.png) · Mellow · CC BY-SA 4.0
- [Slot Helium-4.png](https://nucleartech.wiki/wiki/File:Slot_Helium-4.png) · Mellow · CC BY-SA 4.0
- [Slot Ionized Particles.png](https://nucleartech.wiki/wiki/File:Slot_Ionized_Particles.png) · Mellow · CC BY-SA 4.0
- [Slot Liquid Oxygen.png](https://nucleartech.wiki/wiki/File:Slot_Liquid_Oxygen.png) · Mellow · CC BY-SA 4.0
- [Slot Stellar Flux.png](https://nucleartech.wiki/wiki/File:Slot_Stellar_Flux.png) · Mellow · CC BY-SA 4.0
- [Slot Thermonuclear Ashes.png](https://nucleartech.wiki/wiki/File:Slot_Thermonuclear_Ashes.png)
- [Slot Tritium.png](https://nucleartech.wiki/wiki/File:Slot_Tritium.png) · Mellow · CC BY-SA 4.0
