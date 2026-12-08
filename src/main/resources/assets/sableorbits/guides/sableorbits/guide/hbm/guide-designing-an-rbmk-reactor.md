---
navigation:
  title: "Guide: Designing an RBMK Reactor"
  parent: sableorbits:hbm/index.md
  position: 100
---

# Guide: Designing an RBMK Reactor

RBMK reactors vary wildly in how unstable they are but are broadly some of the most difficult reactors to control in this mod. As such, great care must be taken in constructing one to make it as safe to operate as possible and to account for all possible risk factors in the operation of one so that it does not melt down violently. This guide will not address the principles of designing a ReaSim reactor as the mechanics surrounding them are greatly more complicated and volatile than standard RBMK mechanics.

Designing reactors should be done in creative mode in a test world with the gamerule `dialDisableMeltdowns` set to `true` so any mistakes made in the operation or design of a reactor will not result in a lengthy and annoying cleanup process.

## Beginner Designs

For a first time reactor designer, it can be quite the challenge to understand how the reactor works before witnessing one in action. To this end, here are some beginner friendly designs. Reactor layout screenshots are from the RBMK console, see the legend below to understand what each icon means. The list is not exhaustive, once you have made a simple reactor you may want to try your hand at more complex designs using columns not listed here!

Most reactor designs will need a self-igniting rod in order to kickstart the reaction, this process can be done by placing one of these self-igniting rods into one of the fuel columns briefly, then replacing it with the intended fuel. This way, the self-igniting rod can be reused again.

RBMK Columns

| Icon | Block (Render) | Name (In Game) | Usage |
| --- | --- | --- | --- |
| <WikiCellImage file="SWNvbl9SQk1LX0Z1ZWxfUm9kLnBuZw" width="20" height="20" /> | <WikiCellImage file="UkJNS19GdWVsQ2hhbm5lbC5wbmc" width="96" height="96" /> | RBMK Fuel Channel | Fuel rods are inserted into this channel. |
| <WikiCellImage item="hbm:rbmk_moderator" /> | <WikiCellImage file="UkJNS19HcmFwaGl0ZU1vZGVyYXRvci5wbmc" width="96" height="96" /> | RBMK Graphite Moderator | Moderates passing neutrons, turning **fast** neutrons into **slow** neutrons. Check your chosen fuel to see what type it generates, and what it needs to receive. |
| <WikiCellImage file="SWNvbl9SQk1LX0NoYW5uZWxfU3RlYW0ucG5n" width="20" height="20" /> <WikiCellImage file="SWNvbl9SQk1LX0NoYW5uZWxfRGVuc2VfU3RlYW0ucG5n" width="20" height="20" /> <WikiCellImage file="SWNvbl9SQk1LX0NoYW5uZWxfU3VwZXJfRGVuc2VfU3RlYW0ucG5n" width="20" height="20" /> <WikiCellImage file="SWNvbl9SQk1LX0NoYW5uZWxfVWx0cmFfRGVuc2VfU3RlYW0ucG5n" width="20" height="20" /> | <WikiCellImage file="UkJNS19TdGVhbUNoYW5uZWwucG5n" width="96" height="96" /> | RBMK Steam Channel | Heats up water converting it into **steam** of your chosen compression level, using up heat in the process. When full, **does not** consume any heat from the reactor, which can make the reactor overheat! Steam connectors can be used to hide pipes underneath the RBMK for aesthetics. |
| <WikiCellImage file="SWNvbl9SQk1LX05ldXRyb25fQWJzb3JiZXIucG5n" width="20" height="20" /> | <WikiCellImage file="UkJNS19Cb3Jvbk5ldXRyb25BYnNvcmJlci5wbmc" width="96" height="96" /> | RBMK Boron Neutron Absorber | Absorbs all neutron flux, generating extra heat. Should be used on all walls of your reactor to ensure radiation doesn't leak and to harness all available power. |
| <WikiCellImage file="SWNvbl9SQk1LX0NvbnRyb2xfUm9kLnBuZw" width="20" height="20" /> | <WikiCellImage file="UkJNS19Db250cm9sUm9kcy5wbmc" width="96" height="96" /> | RBMK Control Rods | Absorbs all neutrons when fully inserted (0% retraction) and does nothing when fully retracted (100% retraction). Will absorb a fraction of neutrons depending on retraction percentage. (50% blocked at 50% retraction). Colors can be defined and selected in the RBMK console, allowing for quick and easy control of control rod groups. |
| <WikiCellImage file="SWNvbl9SQk1LX0F1dG9tYXRpY19Db250cm9sX1JvZC5wbmc" width="20" height="20" /> | <WikiCellImage file="UkJNS19Db250cm9sUm9kcy5wbmc" width="96" height="96" /> | RBMK Automatic Control Rods | Automatic version of the control rods. Instead of setting the insertion value manually, you input four values: \> insertion at max temperature - sets the insertion value at max temperature, usually 20%, \> insertion at min temperature - sets the insertion value at min temperature, usually 80% or 100%, \> max temperature - sets the max temperature, \> min temperature - sets the min temperature. automatic control rods can only be configured through their GUI and fully ignore the AZ-5 command. |
| <WikiCellImage file="SWNvbl9SQk1LX05ldXRyb25fUmVmbGVjdG9yLnBuZw" width="20" height="20" /> | <WikiCellImage file="UkJNS19UdW5nc3RlbkNhcmJpZGVOZXV0cm9uUmVmbGVjdG9yLnBuZw" width="96" height="96" /> | RBMK Tungsten Carbide Neutron Reflector | Reflects neutrons back to the direction they came from. Useful for boosting the power of low strength fuels, but can be dangerous when combined with linear function fuels. |
| <WikiCellImage item="hbm:rbmk_heater" /> | <WikiCellImage file="UkJNS19GbHVpZEhlYXRlci5wbmc" width="96" height="96" /> | RBMK Fluid Heater | Much like a steam channels, this column heats up fluids using reactor heat. Steam connectors can be used on fluid heaters to hide pipes underneath the RBMK, just like steam channels. |
| <WikiCellImage item="hbm:rbmk_outgasser" /> | <WikiCellImage file="UkJNS19JcnJhZGlhdGlvbkNoYW5uZWwucG5n" width="96" height="96" /> | RBMK Irradiation Channel | Consumes flux flow for material irradiation. Should be placed on places with the highest fast and slow flux flow to speed up the irradiation process, for example between fuel rods with moderators. Fluids can be extracted from the top, or from a steam connector added to the bottom of the column. |
| <WikiCellImage file="UkJNS19Db29sZXItR1VJLnBuZw" width="20" height="20" /> | <WikiCellImage file="UkJNS19Db29sZXIucG5n" width="96" height="96" /> | RBMK Cooler | <WikiCellImage file="U2xvdF9Db2xkX1BlcmZsdW9yb21ldGh5bC5wbmc" width="20" height="20" /> <WikiCellImage file="U2xvdF9QZXJmbHVvcm9tZXRoeWwucG5n" width="20" height="20" /> Optional cooling solution. Cools all nearby channels in a 5x5 square by 200℃/t. Requires  cold perfluoromethyl to function, and uses it at a constant rate of 50mB/t, outputing regular  [perfluoromethyl](../fluids/perfluoromethyl.md). |
| <WikiCellImage item="hbm:rbmk_blank" /> | <WikiCellImage file="UkJNS19TdHJ1Y3R1cmFsQ29sdW1uLnBuZw" width="96" height="96" /> | RBMK Structural Column | Structural component of an RBMK. Can be used on the inner sides of a reactor to reduce its surface area, improving its efficiency. |
| <WikiCellImage file="UkJNS19TdG9yYWdlQ29sdW1uLUdVSS5wbmc" width="20" height="20" /> | <WikiCellImage file="UkJNS19TdG9yYWdlQ29sdW1uLnBuZw" width="96" height="96" /> | RBMK Storage Column | Stores 12 fuel rods in a queue. Can be used as a buffer/storage for new/used fuel rods and moved with the [RBMK crane console](https://nucleartech.wiki/w/index.php?title=RBMK_Crane_Console&action=edit&redlink=1). The storage column does not leak radiation. |

### The Standard

A simple reactor to build and operate, able to produce reasonable amounts of power. Completely safe and stable when run with four MEP-239 rods in the fuel columns, but other potential fuels are also provided. RBMK autoloaders are required for removing hot fuel in the columns to shutdown this reactor.

The structural columns and absorbers can be omitted to save on cost, reducing the operating power to **3.57MHE/s** when running with MEP fuel. Note that the absorbers must be replaced with full blocks like concrete in order to safely contain the radiation of the reactor.

<WikiImage file="UkJNS19UaGVfU3RhbmRhcmQucG5n" />

| Power | **MEP:** 3.75MHE/s **MEU:** 1MHE/s **ThMEU:** 776KHE/s **2 ThMEU/2 HEU235:** 3MHE/s |
| --- | --- |
| Required Parts | - 1 steam channel; - 4 fuel channels; - 8 boron neutron absorbers; - 4 graphite moderators; - 1 [industrial steam turbine](steam-turbines.md) - 1 [auxiliary cooling tower](cooling-towers-and-condenser.md) - 4 RBMK fuel rods of choice; - 21 cover panels (any); - 4 autoloaders. |
| Optional Parts | - 4 structural columns; (optional - 1 steam connector (optional). |
| Steam Type | Steam |

### The Bitshox

This [horrible, no good, fucking awful shitbox](https://rbmksim.nvrsrv.com/s/CJHm581) should never be built, bob will remove your balls, but it *does* produce a whopping 4.8MHE/s for only 6 columns, can be made as a first survival RBMK (does not require bismuth or neutron reflectors), and can even perform irradiation recipes.

## Fuel Types

Each fuel type is primarily identified by one statistic, that being the flux function. This function takes in a given value x determined by the amount of flux that the rod is receiving at a given moment at then outputs an amount of flux that corresponds to that function. For example, a fuel with a flux function of `x + 5` that is being given 20 flux from other rods will experience 20 flux itself and then output 25 flux in all 4 cardinal directions around it. For a detailed description of each flux function, refer to the [main page on RBMKs](rbmk.md).

## Fuel Danger

Fuels can be broadly categorized into 3 different levels of danger, those being:

### Low

Includes passive flux output fuels, fuels that output exponentially less flux the more flux they receive, and fuels that act as strong neutron absorbers. This class of fuel is quite safe to run reactors with if sufficient cooling is provided but can still easily melt down if cooling is cut off, especially LEAus as its self igniting nature means that it can still technically operate without other rods to react with, though its flux function is so weak that this is practically not the case. Some of these fuels also are slightly difficult to operate reactors with due to their sheer unreactivity, meaning that it may be better to run a reactor using a mix of these fuels and more dangerous fuels.

| Name | Relative Danger | Output Type | Notes |
| --- | --- | --- | --- |
| **Ra226Be** (Radium-226 Beryllium) | Low | Constant | Not intended for use as a fuel, instead as a neutron source. |
| **Po210Be** (Polonium-210 Beryllium) | Low | Constant | Same as Ra226Be but with a slightly higher constant flux. |
| **ThMEU** (Thorium with MEU Driver) | Low | Euler | Absolute upper bound on flux output, cannot physically output more than 20 flux to nearby rods. |
| **LEAus** (Low Enriched Australium) | High | Sigmoid | **Self igniting.** Similar to ThMEU but requires a significant starting flux to stabilize, making it slightly more dangerous. |
| **NU** (Natural Uranium) | High | Logarithmic | One of the least reactive fuels, often run with a driver fuel. |

Flux function graphs below cover outputs up to 60 flux (y axis) and inputs up to 200 flux (x axis).

- Radium-226 Beryillium

  Ra226Be
- Polonium-210 Beryllium

  Po210Be
- Thorium with MEU Driver

  ThMEU
- Low Enriched Australium

  LEAus

  NU

### Medium

Includes stronger logarithmic flux output fuels and square root output fuels. This class of fuels can quite easily result in a meltdown if not properly controlled and designed around with large amounts of cooling being a requirement for more dense arrangements. As well as this, some fuels in this category are now dangerously self-igniting, meaning that even if control rods can prevent any fuel rods from reacting with each other, the reactor can still heat up and subsequently melt down if the fuel is left inside of the fuel rods.

| Name | Relative Danger | Output Type | Notes |
| --- | --- | --- | --- |
| **MEU** (Medium Enriched Uranium) | Low | Logarithmic | One of the most basic and also least reactive medium danger fuels. |
| **LEP239** (Low Enriched Plutonium-239) | Low | Logarithmic | MEU but significantly more reactive. |
| **MOX** (Mixed LEP and MEU Oxide) | Low | Logarithmic | LEP239 but slightly more reactive |
| **Pu241 ZFB** (Plutonium-241 ZFB) | Low | Square Root | Breeding fuel rod, not designed for effective use in reactors but is still quite reactive anyways. |
| **BiZFB** (Bismuth ZFB) | Low | Square Root | Same as Pu241 ZFB |
| **MEN** (Medium Enriched Neptunium) | Moderate | Square Root | Very similar to MEU but square root rather than logarithmic, meaning it outputs far more flux at higher fluxes than MEU. |
| **HEAus** (Highly Enriched Australium) | Moderate | Square Root | MEN but slightly more reactive. |
| **HEN** (Highly Enriched Neptunium) | Moderate | Square Root | HEAus but slightly more reactive. Starts off slower than others. |
| **LES** (Low Enriched Schrabidium) | Moderate | Square Root | HEN but slightly more reactive. Emits slow neutrons and thus does not require moderator columns. |
| **MEP239** (Medium Enriched Plutonium-239) | Moderate | Square Root | Starts off slighty reactive but grows more slowly. |
| **HEU** (Highly Enriched Uranium) | Moderate | Square Root | Same as LES |
| **Pu238Be (**Plutonium-238 Beryllium) | High | Square Root | **Self igniting.** Starts off very reactive and grows quite quickly. |
| **LEAm** (Low Enriched Americium) | High | Square Root | **Self igniting.** Starts off slightly reactive and grows very quickly. |
| **HEA241** (Highly Enriched Americium-241) | High | Square Root | **Self igniting.** Starts off very reactive and grows very quickly. |

Flux function graphs below cover outputs up to 100 flux (y axis) and inputs up to 200 flux (x axis).

- Medium enriched uranium

  MEU
- Low enriched plutonium-239

  LEP239
- Mixed low enriched plutonium and medium enriched uranium oxide

  MOX
- Plutonium-241 zirconium fast breeder

  Pu241 ZFB
- Bismuth zirconium fast breeder

  BiZFB
- Medium enriched neptunium

  MEN
- Low enriched schrabidium

  LES
- Highly enriched uranium-235

  HEU235
- Medium enriched plutonium-239

  MEP239
- Plutonium-238 beryllium neutron source

  Pu238Be
- Low enriched americium

  LEAm
- Highly enriched americium-241

  HEA241

### High

Includes the strongest of fuels, including all linear, negative quadratic, and the single quadratic fuel. This class of fuels will nearly instantaneously result in a meltdown if not strictly controlled and moderated and practically prohibit certain designs of reactors due to the sheer reactivity of certain fuels. Using neutron reflectors directly on any of these fuels is strongly discouraged due to their ability to rapidly form positive feedback loops, especially the final two fuels which will always input either an amount of flux as much or greater than what they are given.

| Name | Relative Danger | Output Type | Notes |
| --- | --- | --- | --- |
| **AmZFB** (Plutonium-241 Americium ZFB) | Low | Linear | The least powerful linear fuel. Still quite dangerous. |
| **HEU233** (Highly Enriched Uranium-233) | Low | Linear | AmZFB but significantly more reactive. |
| **HEP239** (Highly Enriched Plutonium-239) | Low | Linear | HEU233 but slightly more reactive. |
| **HEP241** (Highly Enriched Plutonium-241) | Low | Linear | HEP239 but slightly more reactive. |
| **HEA242** (Highly Enriched Americium-242) | Medium | Linear | HEP241 but significantly more reactive. |
| **MES** (Medium Enriched Schrabidium) | Medium | Negative Quadratic | HEA242 but greatly more reactive. |
| **MEA** (Medium Enriched Americium) | Medium | Negative Quadratic | **Self igniting.** Less reactive than MES but starts off more reactive and is self igniting. |
| **HES** (Highly Enriched Schrabidium) | High | Linear | MES but greatly more reactive. |
| **Flashgold** | High | Negative-Quadratic | **Self igniting.** MEA but greatly more reactive. |
| **Flashlead** | High | Negative-Quadratic | **Self igniting.** Flashgold that starts more reactive but is overall slightly less reactive |
| **Balefire** | Insane | Linear | **Self igniting.** Starts off highly reactive and is 1:1 linear with an added constant (100 input flux = 100+30 output flux) |
| **Digamma** | **Incomprehensible** | **Quadratic** | **Self igniting.** Impossibly highly reactive, will nearly immediately achieve absurd flux values if allowed to react with itself. |

Flux function graphs below cover outputs up to 300 flux (y axis) and inputs up to 200 flux (x axis).

- Americium zirconium fast breeder

  AmZFB
- Highly enriched uranium-233

  HEU233
- Highly enriched plutonium-239

  HEP239
- Highly enriched plutonium-241

  HEP241
- Highly enriched americium-242

  HEA242

  MES
- Medium enriched americium

  MEA
- Highly enriched schrabidium

  HES

  Flashgold

  Flashlead

  Balefire
- Digamma

  Digamma

## Fuel Summary

The specific kind of fuel that a reactor should use is greatly dependent upon various factors, including availability of resources in a world, the amount of power required from a reactor, and any number of other factors that may influence the decision of what fuel to use in a reactor. Despite this, there are some fuels that are generally the best option for most use cases on account of either being very safe, very cheap, or just all round practical in many fields. A few particularly good fuels are:

- **ThMEU**. Composed entirely of thorium fuel which can be easily bred from thorium in an RBMK. Has an incredibly safe flux function that physically cannot exceed an output of 20 flux.
- **MEU**. Composed of uranium fuel which only requires a 2 stage gas centrifuge to refine from uranium. Has a very safe flux function.
- **MEP239**. Composed of reactor grade plutonium which can be bred from natural uranium in a chicago pile or in a ZIRNOX with natural uranium fuel. Does not require a neutron source due to its self igniting properties and is generally relatively safe to operate with proper cooling.
- **LES**. Composed of a small amount of schrabidium and various other fuels and binder materials. Splits into slow neutrons which means that no moderator columns are required and has a relatively safe flux function.

## Heat

<WikiImage file="U3RlYW1fY29ubmVjdG9yLnBuZw" />

Proper use of an RBMK steam connector. Placed one block below the bottom of a boiler column with a water fluid duct above it and a steam fluid duct below it.

The most important metric for measuring the power of a reactor and the entire reason behind constructing a reactor, but also the factor which causes meltdowns. Heat in a reactor must be carefully balanced and dealt with such that no single column goes above the meltdown temperature of 1,500C or any fuel rod's skin temperature exceeds its melting point. The primary method of transferring heat away from a reactor is with boiler columns and steam, but fluid heater columns connected to a heat exchanging heater can also work quite well for transferring heat. Boiler columns have multiple steam settings from standard steam to ultra dense steam, with each level of steam being 10 times denser than the previous level of steam and needing to be run through a turbine to be reduced in pressure. As such, any reactor operating at a higher steam pressure will require more turbines in total but less cooling infrastructure, meaning that it can be possible to be more efficient with the use of highly efficient industrial steam turbines for high level steam as compared to the inefficient leviathan turbine. Cooler columns can also be used to remove heat from a reactor but in doing so they completely void the heat and consume cryogel, making them less useful as means of sustainably maintaining a reactor.

Broadly, boiler columns are the most efficient option on account of not needing a separate assembly for transferring around hot and cold heat transfer fluids as well as the fact that there exists a dedicated block for making fluid routing for boiler columns far cleaner: the steam connector, whose function is displayed to the right.

## Closed Loop Cooling

As with any turbine based power generation system, there needs to be a point at which the hot steam is cooled down and condensed back into water. Players that have little experience in designing RBMKs will often attempt to construct a system wherein they have some infinite water input (provided by pumps or infinite barrels) and then an output where they void the low pressure steam. This is a highly inefficient design due to the fact that consistent large sources of water are either expensive or require power to run and voiding fluids in large quantities is incredibly difficult. As such, it is nearly always better to construct a system where water that is obtained from condensing steam is put directly back into the system for reuse. This design is known as closed loop cooling due to the fact that once the system is full of water, it will never run out of water due to the 100% efficiency of conversion of water to steam and then back into water.

## Control Rods

Primarily used with incredibly reactive fuel arrangements to limit reactivity to a certain level, though are also used in reactors designed for multiple different types of fuel so that the reactor does not need to be reconstructed to handle a variety of fuels. In a properly designed reactor that is running off of a specific type of fuel, control rods are generally not necessary as the majority of useful fuels will reach a stable flux equilibrium point which they will not significantly exceed, meaning that there is no need for additional moderation. Automatic control rods are also an option for fuel arrangements where a stable flux equilibrium cannot be reached but they should be used with extreme caution as some fuel arrangements can flip from rapidly decaying in reactivity to a runaway reaction even in the span of a single point of control rod extension.

## Reflectors

Very useful with lower power fuels but becomes immensely dangerous with powerful fuels like balefire or digamma which can rapidly enter into a positive feedback loop. Should be used with extreme caution with highly reactive fuels and ideally with a control rod column between any fuel assembly and a reflector in such a case.

## Wiki attribution

[Guide: Designing an RBMK Reactor](https://nucleartech.wiki/wiki/Guide:_Designing_an_RBMK_Reactor) · [Revision 25401](https://nucleartech.wiki/w/index.php?oldid=25401) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Guide%3A_Designing_an_RBMK_Reactor&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Icon RBMK Fuel Rod.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Fuel_Rod.png) · Mellow · CC BY-SA 4.0
- [Icon RBMK Graphite Moderator.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Graphite_Moderator.png) · Mellow · CC BY-SA 4.0
- [Icon RBMK Channel Steam.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Channel_Steam.png) · Mellow · CC BY-SA 4.0
- [Icon RBMK Channel Dense Steam.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Channel_Dense_Steam.png) · Mellow · CC BY-SA 4.0
- [Icon RBMK Channel Super Dense Steam.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Channel_Super_Dense_Steam.png) · Mellow · CC BY-SA 4.0
- [Icon RBMK Channel Ultra Dense Steam.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Channel_Ultra_Dense_Steam.png) · Mellow · CC BY-SA 4.0
- [RBMK SteamChannel.png](https://nucleartech.wiki/wiki/File:RBMK_SteamChannel.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [Icon RBMK Neutron Absorber.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Neutron_Absorber.png) · Mellow · CC BY-SA 4.0
- [RBMK BoronNeutronAbsorber.png](https://nucleartech.wiki/wiki/File:RBMK_BoronNeutronAbsorber.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [Icon RBMK Control Rod.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Control_Rod.png) · Mellow · CC BY-SA 4.0
- [RBMK ControlRods.png](https://nucleartech.wiki/wiki/File:RBMK_ControlRods.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [Icon RBMK Automatic Control Rod.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Automatic_Control_Rod.png) · Mellow · CC BY-SA 4.0
- [Icon RBMK Neutron Reflector.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Neutron_Reflector.png) · Mellow · CC BY-SA 4.0
- [RBMK TungstenCarbideNeutronReflector.png](https://nucleartech.wiki/wiki/File:RBMK_TungstenCarbideNeutronReflector.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [Icon RBMK Fluid Heater.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Fluid_Heater.png) · Mellow · CC BY-SA 4.0
- [RBMK FluidHeater.png](https://nucleartech.wiki/wiki/File:RBMK_FluidHeater.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [Icon RBMK Irradiation Channel.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Irradiation_Channel.png) · Mellow · CC BY-SA 4.0
- [RBMK IrradiationChannel.png](https://nucleartech.wiki/wiki/File:RBMK_IrradiationChannel.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [RBMK Cooler-GUI.png](https://nucleartech.wiki/wiki/File:RBMK_Cooler-GUI.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [RBMK Cooler.png](https://nucleartech.wiki/wiki/File:RBMK_Cooler.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [Icon RBMK Structural Column.png](https://nucleartech.wiki/wiki/File:Icon_RBMK_Structural_Column.png) · Mellow · CC BY-SA 4.0
- [RBMK StructuralColumn.png](https://nucleartech.wiki/wiki/File:RBMK_StructuralColumn.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [RBMK StorageColumn-GUI.png](https://nucleartech.wiki/wiki/File:RBMK_StorageColumn-GUI.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [RBMK StorageColumn.png](https://nucleartech.wiki/wiki/File:RBMK_StorageColumn.png) · TDSSC aka Q8er2y · CC BY-SA 4.0
- [RBMK The Standard.png](https://nucleartech.wiki/wiki/File:RBMK_The_Standard.png) · Mellow · CC BY-SA 4.0
- [Steam connector.png](https://nucleartech.wiki/wiki/File:Steam_connector.png) · InstantNootles
- [RBMK FuelChannel.png](https://nucleartech.wiki/wiki/File:RBMK_FuelChannel.png)
- [RBMK GraphiteModerator.png](https://nucleartech.wiki/wiki/File:RBMK_GraphiteModerator.png)
- [Slot Cold Perfluoromethyl.png](https://nucleartech.wiki/wiki/File:Slot_Cold_Perfluoromethyl.png)
- [Slot Perfluoromethyl.png](https://nucleartech.wiki/wiki/File:Slot_Perfluoromethyl.png)
