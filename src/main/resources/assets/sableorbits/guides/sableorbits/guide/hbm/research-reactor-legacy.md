---
navigation:
  title: "Research Reactor (LEGACY)"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:machine_reactor_small
---

# Research Reactor (LEGACY)

|  |  |
| --- | --- |
| <WikiCellImage file="U2NocmFiaWRpdW1fVHJhbnNtdXRhdGlvbl9EZXZpY2UucG5n" width="35" height="35" /> | **This page describes a feature that has been completely removed from the mod**. As such, it is only documented here for archival purposes. *Removed since [1.0.27\_X5894](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5894), because it was unpopular.* |

<WikiImage file="UmVzZWFyY2hfUmVhY3Rvci5wbmc" />

Research Reactor

The **Research Reactor** is a non-power reactor intended for burning fuel efficiently and acting as a neutron source for [breeding reactors](breeding-reactor-deprecated.md). It replaced the original **small nuclear reactor** in version `1.0.27X4109`. It has to be submerged in water to cool since it does not have the active cooling of a typical power reactor. A [Ra226Be neutron source](radium-226.md) or [Pu238Be neutron source](plutonium-238.md) plate is needed to begin the reaction, and then can be removed. It explodes at exactly 1,000°C, so be careful when using strong fuels and several breeders simultaneously. The temperature and the outgoing flux can be observed with the seven-segment displays in the GUI. It emits [Cherenkov radiation](https://en.wikipedia.org/wiki/Cherenkov_radiation) when operating as well as gas bubbles of [oxyhydrogen](https://en.wikipedia.org/wiki/Oxyhydrogen) formed from the decomposition of water due to the neutron flux.

## Production

The research reactor is [assembled](assembly.md) using the following recipe:

[Assembly Machine](assembly.md)

Research Reactor

Plate fuel must be made in a tier 4 anvil with an ingot of the corresponding material, while neutron sources like [Ra226Be](radium-226.md) and [Pu238Be](plutonium-238.md) must be made with a billet instead. The following recipe shows how to make [plutonium-239](plutonium-239.md) plate fuel and the Ra226Be neutron source:

## Use

<WikiImage file="UmVzZWFyY2hfcmVhY3Rvcl9ndWkucG5n" />

Example GUI using MOX fuel.

The research reactor has access to 2 neutron sources and 5 fuel types, 4 of which are highly enriched and are pure fissile isotope material. This allows the reactor to generate high fluxes for breeding. However, despite efforts against it, these fuels will still generate large amounts of heat, even the weakest ones, especially if the reactor lacks proper cooling on all sides using water. The fuels use a method to check flux similar to the [RBMK](rbmk.md) but don't lose strength with depletion. Each fuel has a different function, causing it to create different amounts of flux and heat. A calculator can be used to calculate the flux levels given the fuel setup the same way.

Flux can be checked with the seven-segment display at the top left; higher numbers are usually better, as this will allow for more advanced recipes in the breeding reactor. The middle left display shows the heat of the reactor, a lower number is better as heat is detrimental to the function of the reactor. The display at the bottom left is a control rod extraction percentage input: 100% means full extraction and full power, and 0% means no extraction and an off state; the display must be clicked on to modify the value. Control rods will move swiftly to the target value once inputted.

The reactor has 12 slots for fuel plates. The core is split into vertical and horizontal sections. These sections are isolated from each other, requiring neutron sources to be used on both; however, it allows for more variety in fuel configuration in the process. There are no neutron reflectors in this reactor, by requirement, meaning that the outermost fuel plates will receive the least amount of flux, especially compared to the "inner" fuel plates, causing them to deplete slower. This should be kept in mind, as plates in the center will be exposed to the most flux, so fuel plates with powerful functions should be managed properly with these mechanics in mind.

Breeder reactors use the total flux value, with each recipe requiring a minimum flux level needed to be bred. Flux can be increased for a breeding reactor by using different fuel configurations or using multiple reactors. Given the expensive nature of most of the fuels, the reactor should be shut down when not being actively used for breeding.

### Fuels

Fuels have 2 statistics: flux function and yield. The function is used to calculate the flux outputted, given an input flux. Yield is how many interactions can occur before depletion. Radiation increases as depletion does, due to fission, decay, and neutron capture products.

#### [Ra226Be](radium-226.md)

The weakest "fuel", has a flux function of 30, meaning it has a constant output flux level regardless of incoming flux. It also has a small yield of 1.3 million.

It has a starting radiation level of 3.75 RAD/s and emits 22.5 RAD/s when depleted. This is due to the buildup of [polonium-210](polonium-210.md).

After recycling, it results in 2 [beryllium](beryllium.md) nuggets, 2 [polonium-210](polonium-210.md) nuggets, 1 tiny pile of coal powder, and 1 [lead](lead.md) nugget.

#### [Pu238Be](plutonium-238.md)

The second weakest "fuel," but the best neutron source with a constant output flux of 50. It has the lowest yield of all fuels, at 1 million.

It has a starting radiation level of 5 RAD/s and emits only 1 RAD/s once depleted. This is due to the decay of the [plutonium-238](plutonium-238.md).

After recycling, it results in 1 [beryllium](beryllium.md) nugget, 1 [plutonium-238](plutonium-238.md) nugget, 2 tiny piles of coal powder, and 2 [lead](lead.md) nuggets.

#### [MOX](https://nucleartech.wiki/wiki/MOX_Fuel)

Third weakest fuel, has a flux function of log10(x+1)⋅0.5⋅50. It has a high yield of 2.4 million.

It has a starting radiation level of 2.5 RAD/s and emits 187.5 RAD/s when depleted.

After recycling, it results in 1 tiny pile of [strontium-90](strontium-90.md) powder, 3 [reactor grade plutonium](reactor-grade-plutonium.md) nuggets, 1 tiny pile of [caesium-137](caesium-137.md) powder, and 4 bits of [generic nuclear waste](https://nucleartech.wiki/wiki/Nuclear_Waste_%28Generic%29).

#### [Uranium-235](uranium-235.md)

A common fuel type for research reactors, it has a decent flux function of x⋅4010. It has an average yield of 2.2 million.

It has a starting radiation level of 1 RAD/s and emits 100 RAD/s when depleted.

After recycling, it results in 1 nugget of [neptunium-237](neptunium-237.md), 1 nugget of [plutonium-238](plutonium-238.md), 1 nugget of [technetium-99](technetium-99.md), and 6 bits of generic nuclear waste.

#### [Uranium-233](uranium-233.md)

An alternate to Uranium-235, it has a slightly stronger function of x⋅5010 due to its lower critical mass. It has an average yield of 2.2 million.

It has a starting radiation level of 5 RAD/s and emits 500 RAD/s when depleted.

After recycling, it results in 1 nugget of [uranium-235](uranium-235.md), 1 tiny pile of [iodine-131](iodine-131.md) powder, 1 tiny pile of strontium-90 powder, and 6 bits of generic nuclear waste.

#### [Plutonium-239](plutonium-239.md)

A very strong fuel, it has a flux function of x−(x210000)100⋅25 and is easily one of the best choices for advanced breeding. It has an average yield of 2 million.

It has a starting radiation level of 5 RAD/s and emits 500 RAD/s when depleted.

After recycling, it results in 2 nuggets of [plutonium-240](plutonium-240.md), 1 nugget of technetium-99, 1 tiny pile of caesium-137, and 5 bits of generic nuclear waste.

#### [Schrabidium-326](schrabidium.md)

An extremely strong fuel, it has a flux function of x100⋅80. It has an average yield of 2 million.

It has a starting radiation level of 15 RAD/s and emits 1,500 RAD/s when depleted.

After recycling, it results in 1 nugget of [solinium (schrabidium-327)](solinium.md), 1 tiny pile of [neodymium](rare-earth-elements.md#neodymium) powder, 1 nugget of [tantalium](tantalum.md), and 6 bits of generic nuclear waste.

## Warning

HEP plate fuel should be used with caution; [plutonium-239](plutonium-239.md)'s low critical mass allows for a runaway [chain reaction](https://en.wikipedia.org/wiki/Nuclear_chain_reaction), causing a meltdown. This can be mitigated by the usage of a [reactor remote control block](reactor-remote-control-block-legacy.md) or the manual use of the reactor's adjustable control rods; allowing for very high fluxes.

Play Video

Local File

[Research reactor fuel reactivity.webm](https://nucleartech.wiki/wiki/File:Research_reactor_fuel_reactivity.webm)

Demonstration of high reactivity

## Trivia

- Some real research reactors use plate fuel as well since it allows for high flux and better cooling. However, these plates are usually encased in metal cladding before insertion into the reactor.

## Wiki attribution

[Research Reactor (LEGACY)](https://nucleartech.wiki/wiki/Research_Reactor_%28LEGACY%29) · [Revision 25515](https://nucleartech.wiki/w/index.php?oldid=25515) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Research_Reactor_%28LEGACY%29&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Schrabidium Transmutation Device.png](https://nucleartech.wiki/wiki/File:Schrabidium_Transmutation_Device.png) · Mellow · CC BY-SA 4.0
- [Research Reactor.png](https://nucleartech.wiki/wiki/File:Research_Reactor.png) · UFFR
- [Research reactor gui.png](https://nucleartech.wiki/wiki/File:Research_reactor_gui.png) · UFFR
