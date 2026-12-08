---
navigation:
  title: "Guide: Nuclear Age"
  parent: sableorbits:hbm/index.md
  position: 280
---

# Guide: Nuclear Age

*Before trying to handle radioactive materials, please read up on **[Material Safety](protection.md)** for your own safety and information.*

Now you can finally start with the nuclear stuff. In the [previous guide](pre-nuclear.md), the [ZIRNOX](zirnox.md) was mentioned as your first nuclear reactor. If you already made one, that's okay, however, to make full use of the ZIRNOX, better fuels will be required. This can **either** be done through the [chicago pile](chicago-pile.md) **or** [gas centrifuges](isotope-separation.md), which are mentioned in the next two sections. Alternatively, you can do both! This part of progression is decently long, so get ready.

## Chicago Pile

|  |  |
| --- | --- |
| <WikiCellImage item="hbm:stone_keyhole" /> | **This section is lacking information about its topic, specifically *reactor designs and designing*.** It should be refactored/updated as soon as possible to include all relevant information. Click here to do so. |

*Main Page: [Chicago Pile](chicago-pile.md)*

The **Chicago Pile** is an early breeding reactor whose main purpose is that of transmuting  [uranium](uranium.md) into various isotopes of  [plutonium](plutonium.md).

In order to make a Chicago pile, you will need Chicago pile graphite bricks. The minimum size of a Chicago pile is 5x5x5, with the maximum being 15x15x15, meaning that 125 to 3375 bricks will be required. A Chicago pile is not limited to cubes, though; it can be any rectangular prism so long as the size is in between those constraints. These bricks are crafted like so:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pileblock" />

A Chicago pile can be assembled with a hand drill, with the spot you clicked on acting as the "core". There are 3 types of channels which can then be drilled into the pile: fuel channels, air channels and control rod channels. Channels go through the whole pile and **must not intersect**. They also cannot go along the edges of the pile.

- Fuel channels are where fresh fuel goes in and spent fuel goes out. A fuel loader can hold a fuel rod, and when right-clicked or powered with redstone, it will push its fuel rod into the fuel channel. This will push along all other fuel rods, which will eject a fuel rod if there is one at the other end of the reactor. These spent rods will come out as dropped items, where hoppers can pick them up. Fuel loaders can also have a  [redstone-over-radio readers](radio-controls.md#reader) on them to see which fuel rod is about to be ejected out of the reactor. Fuel channels are made through using a hand drill on the front or back of the reactor, with the side you drill on always being the input. Each fuel channel has a limit of 800°C .

- Air channels serve to cool the reactor down. Air channels are fed by a pile vent, which takes 1 PU of  [compressed air](../fluids/compressed-air.md). Air channels only cool down fuel channels immediately next to them (which, due to the geometry of the pile, means either directly above or directly below them). Air channels have a continuous usage of 100 [mB](https://nucleartech.wiki/wiki/Units#Volume_%28mB%29)/s. Air channels are made through using a hand drill on the left or right of the reactor, with the side you drill on always being the input.

- Control rod channels serve to block reactivity between the fuel channels in the pile. Control rod channels are used with a control rod, which controls its extraction either through a redstone signal or redstone-over-radio controller. Control rod channels are made through using a hand drill on the top or bottom of the reactor, however, control rods can only be placed at the top.

All of the attachments to the channels are made with the crafting table:

 Crafting Table

The Chicago pile as a whole also cannot exceed 800°C, like the fuel channels.

There are also a variety of fuels that can be used with the pile. These include the two neutron sources made out of [Ra226Be](radium-226.md) and [Po210Be](polonium-210.md), the [zirconium](zirconium.md) rods, and the two chains of uranium and [thorium](thorium-232.md). Neutron sources ignite the reaction between all the rods. Without them, the reactor would not start. The zirconium rods act as blank space which do not interfere with the reaction but also do not boost it. The uranium rods transmute into  [plutonium-239](plutonium-239.md), which after a short time transform into  [reactor grade plutonium](reactor-grade-plutonium.md), and then after a slightly longer time transform into [nuclear waste](nuclear-waste.md) rods which are highly reactive. The thorium rods transform into  [thorium fuel](https://nucleartech.wiki/wiki/Thorium_Fuel) after not too long, with the reaction stopping there. Bred rods can be put into the [PUREX](purex.md) along with [sulfuric acid](../fluids/sulfuric-acid.md) to transform them into real products.

## Uranium Enrichment

*Related Pages: [Uranium Hexafluoride](../fluids/uranium-hexafluoride.md), [Gas Centrifuge](isotope-separation.md)*

<WikiImage file="VGhlX2FycmFuZ2VtZW50X29mX0dhc19DZW50cmlmdWdlc19uZWVkZWRfdG9fcHJvZHVjZV9VRjYucG5n" />

4 [gas centrifuges](isotope-separation.md) placed next to eachother to enrich [uranium hexafluoride](../fluids/uranium-hexafluoride.md).

Enriching uranium involves several steps in order to convert raw uranium ore into usable isotopes like  [uranium-235](uranium-235.md) and  [uranium-238](uranium-238.md). In order to enrich uranium from the ore you must first obtain  [yellowcake](yellowcake.md), which is pure uranium oxide; yellowcake can be made in a chemical plant with uranium billets,  [sulfur](sulfur.md), and [hydrogen peroxide](../fluids/hydrogen-peroxide.md) as shown in the recipe below.

[Chemical Plant](chemistry.md)

<MachineRecipe id="hbm:chemical_plant/yellowcake" />

The next step to enriching uranium is making [uranium hexafluoride](../fluids/uranium-hexafluoride.md), which will be essential for extracting pure uranium isotopes. To make it you must combine your yellowcake with  [water](../fluids/water.md) and  [fluorite](fluorite.md) in a chemical plant, this will also give you your  [sulfur](sulfur.md) back which you can reuse to produce more uranium hexafluoride.

[Chemical Plant](chemistry.md)

<MachineRecipe id="hbm:chemical_plant/uf6" />

Now we must use a  [gas centrifuge](isotope-separation.md), or rather, 4 of them. To start we must place 4 gas centrifuges in a row (consult the image above), you should notice that there is a kind of output on one of the sides, this is where the centrifuges connect with each other; you should also remember to craft a gas **centrifuge overclocking** upgrade and place it on the last centrifuge, otherwise it won't work; we should then connect our chemical plant with the first centrifuge in line and from there the 4 centrifuges will process the hexafluoride.

See the gas centrifuge page for the outputs from each centrifuge.

With uranium enrichment done, we can now properly use that uranium to make fuel for the ZIRNOX reactor.

## ZIRNOX

*Main Page: [ZIRNOX](zirnox.md)*

Nuclear reactors are machines designed for large-scale energy production that are based on nuclear reactions, generally fission. Unlike regular power-generating machines, reactors do not necessarily produce electricity directly, though some can. Nuclear reactors are used for making energy, depleting fuel or doing other kinds of work. These usually use a cooling loop where electricity is generated by steam, though some don't.

<WikiImage file="Wmlybm94X1JlYWN0b3JfUGljdHVyZS5wbmc" />

Picture of a ZIRNOX

We talked about the ZIRNOX nuclear reactor in the [pre-nuclear guide](pre-nuclear.md). Now it is time to talk about how to operate it.

*Its operation is described in more detail in its main page.*

There are some components to its operation that may catch players off guard for the first time:

- The ZIRNOX outputs  [super dense steam](../fluids/steam.md), not normal  [steam](../fluids/steam.md). As such, the first fluid pipe that connects to the reactor should be set to super dense steam and the turbine it leads to should be set to super dense steam as well. The next pipe and turbine should then be set to dense steam as running a dense type of steam through a turbine will lower it down a level of compression.

*(Ultra Dense Steam -\> Super Dense Steam -\> Dense Steam -\> Steam -\> Low Pressure Steam).*

The reactor starts emitting [radiation](radiation.md) if super dense steam gets stuck in it, so be careful and don't mess up!

- If the reactor's temperature gauge is not at minimum 100°C, then no steam will be produced. The reactor's temperature can be increased by venting  [CO2](../fluids/carbon-dioxide.md) and therefore allowing the reactor's core to run hotter, but the reactor will not function below 4000 mB of CO2.

- Even though more powerful fuel rods meaning more heat meaning more power, the ZIRNOX setup might not be enough for powerful fuel rods. So be balanced and don't use high power fuel rods or else boom!

- It is recommended not to rely on the ZIRNOX reactor for power over long periods of time due to it having greatly lower than average fuel efficiency compared to other kinds of reactors, so it is recommended to use it to provide power only as long as it takes to set up a slightly stronger reactor.

### Fission Products

Fission waste products can be extracted from the depleted fuel from these reactors through isotope seperation by a  [SILEX](laser-isotope-separation-chamber.md) or by processing it with a  [PUREX](purex.md).

The depleted fuels are extremely useful as they are used to make alloys used in a LOT of crafting recipes.  [Technetium steel](technetium-steel.md) for example, which is required for progression. Some of the waste products can be extremely radioactive, so it is recommended to use radiation resistant armor when dealing with them.

## Technetium Steel

*Main pages: [Technetium](technetium-99.md), [Technetium Steel](technetium-steel.md)*

Once the ZIRNOX nuclear reactor or a PWR is complete, you can get technetium-99 through depleted fuels from those reactors which will be used for various work and crafting, most notably [technetium steel](technetium-steel.md) plates.

To produce technetium steel, you need to combine  [steel](steel.md) with a single nugget of  [technetium-99](technetium-99.md) in a  [blast furnace](blast-furnace.md) or through the  [crucible](foundry.md).

[Crucible](foundry.md)

This will yield one ingot of  [technetium steel](technetium-steel.md). Technetium-99 is a common waste product from the fission of  [uranium](uranium.md) and  [plutonium](plutonium.md). It has a relatively high half-life for a fission product, so its radioactivity is only mild. Technetium-99 can also be extracted from [MOX fuel](https://nucleartech.wiki/wiki/MOX_Fuel) via a [ZIRNOX](zirnox.md) or [research reactor](research-reactor-legacy.md).

To get the depleted fuel you just have to put the spent ZIRNOX fuel rod in a crafting table to get the depleted fuel, which then has to be put in a  [spent fuel pool drum](spent-fuel-pool-drum.md) to cool it. The spent fuel drum needs to be underwater for it to work.

## Ferrouranium

*Main page: [Ferrouranium](ferrouranium.md)*

**Ferrouranium** is a [carbon steel](steel.md)-[uranium (238)](uranium-238.md) alloy (hence the name) known for its high hardness and durability. It is also radiation resistant due to its uranium content.

It can be used to make the  tier 4 anvil, which is required for making the  [HEV Mark IV power armor](hev-mark-iv.md). It is used in many numerous other things like making the  [research reactor](research-reactor-legacy.md),  [breeding reactor](breeding-reactor-deprecated.md),  [ducrete](reinforced-blocks.md#ducrete) and the  [cooling tower](cooling-towers-and-condenser.md).

It is produced in a crucible with one nugget of uranium-238 and 2 nuggets of steel giving you 3 nuggets of ferrouranium.

[Crucible](foundry.md)

##  RBMK & PWR

*Main Pages: [RBMK](rbmk.md), [Guide: Designing an RBMK Reactor](guide-designing-an-rbmk-reactor.md)*

*There is an in-game book titled "My first RBMK: Basics of building a reactor" that provides a detailed explanation of RBMK reactors. Be sure to check it out for in-depth information.*

The **RBMK** is a modular and complex reactor. A more detailed guide is available on its dedicated page. For now, only a small-scale RBMK is needed, as it will primarily be used for power generation and material irradiation.

### Small & Simple RBMK Reactor

<WikiImage file="UkJNS19UaGVfU3RhbmRhcmQucG5n" />

Figure A: The reactor itself viewed through an RBMK console.

<WikiImage file="U3RlYW1fY29ubmVjdG9yLnBuZw" />

Figure B: How the steam connectors should be set up.

<WikiImage file="UkJNS19UaGVfU3RhbmRhcmRfU2V0dXAucG5n" />

Figure C: How each component should be connected.

Currently we don't need a humongous and complex reactor for our needs, so we are just going to build a small reactor which will get the job done. This is a starter reactor and it could be replaced by a bigger one as you get more materials.

#### Materials

- 1 steam channel.
- 4 fuel rods.
- 8 boron neutron absorbers.
- 4 graphite moderators.
- 1 steam connector (optional).
- 1 [industrial steam turbine](steam-turbines.md).
- 1 [auxiliary cooling tower](cooling-towers-and-condenser.md).
- 1 [barrel](fluids.md).
- 1 [Ra226Be](radium-226.md) RBMK neutron source.
- 4 [MEP](https://nucleartech.wiki/wiki/Uranium_Fuel) RBMK fuel rods.
- 21 cover panels (any variant).

#### Setting Up

1. Find a spacious spot where you will build your RBMK reactor.
2. Place down a moderator, then place down 2 fuel rods and a steam channel next to it (the fuel rods should be **opposite** to each other), then surround the fuel rods with moderators and neutron reflectors (refer to figure A).
3. Underneath the reactor, dig a hole and connect a water fluid duct to the bottom of the steam channel; then above the reactor, connect a steam fluid duct to the top of the steam channel.

   - Alternatively, if you don't want a pipe above the reactor, place down a steam connector underneath the water pipe and the steam channel and then place the steam pipe under the connector (refer to figure B).
4. Connect the fluid ducts that are set to water to your cooling tower and place a barrel next to the pipe. Place down your steam turbine, and connect the steam pipe to the turbines, connect the turbine which is outputting low-pressure steam to the cooling tower and basically form a cooling loop like you did with the ZIRNOX and PWR (refer to figure C).
5. Once all that is done, place down your cover panels on top of the RBMK channels to prevent radiation from leaking. Then put your MEP rods in the fuel rod then quickly place and replace a Ra226Be neutron source in one of the fuel rods to start the reactor.

Check out this [guide](guide-designing-an-rbmk-reactor.md) to learn more about designing RBMK reactors.

###  RBMK Irradiation Channel

The RBMK irradiation channel allows us to transmute materials into different items using the flux from a RBMK reactor. It needs to be directly in the path of flowing neutrons to operate. It works significantly more effective with slow neutrons and will absorb all neutrons that impact it no matter their type. Its mostly used to make [high-performance solvent](../fluids/high-performance-solvent.md) or [gold-198](gold-198.md).

 [RBMK Irradiation Channel](rbmk.md#irradiation-channels)

###  Progression Gate

An RBMK **must** be constructed in order to progress further within the mod, as it is the only way to produce your first  [bismuth](bismuth.md). This makes the RBMK a "hard gate" to progression.

<WikiImage file="Q29uc3RydWN0ZWRfUkJNSy5qcGc" />

A fully constructed RBMK with a crane, all steam channel pipework is underneath.

#### Bismuth

*Main page: [Bismuth](bismuth.md)*

Bismuth is an extremely rare heavy element used to create  [versatile integrated circuits](electronics.md),  [catalytic converter](catalytic-reformer.md) and other advanced materials. It can be used to make various items like [SiOX cancer medication](https://nucleartech.wiki/w/index.php?title=SiOX_Cancer_Medication&action=edit&redlink=1) to eliminate [lung diseases](https://nucleartech.wiki/wiki/Lung_Diseases), a tier 5  [anvil](anvils.md),  [bismuth tools](mining-tools.md#materials) and  [bismuth armor](https://nucleartech.wiki/wiki/Vanilla-Like_Armors#Bismuth_Armor).

It can be produced in various ways:

- Bismuth is found in the decay chains of **most** nuclear waste, [short-lived](short-lived-nuclear-waste.md) and [long-lived nuclear waste](long-lived-nuclear-waste.md), most of which consist of 15% bismuth with a few exceptions: [neptunium fuel](https://nucleartech.wiki/w/index.php?title=Neptunium_Fuel&action=edit&redlink=1) produces absolutely no bismuth and decayed [highly enriched plutonium-241 fuel](https://nucleartech.wiki/wiki/Plutonium_Fuel) waste consists of 55% bismuth.
- Bismuth can be bred more directly using **bismuth zirconium fast breeders** which yields 43.3% bismuth fully depleted, with an initial investment of 1 bismuth nugget per billet, making a total of 8 nuggets in investment per rod to potentially get ~20-21 nuggets (assuming average normal distribution).
- Bismuth can be obtained from decaying  [lead-209](lead-209.md), produced by spent  [low enriched australium fuel](https://nucleartech.wiki/w/index.php?title=Australium_Fuel&action=edit&redlink=1).
- Bismuth can also be made by processing heavy metal [bedrock ore](bedrock-ore.md) with  [high-performance solvent](../fluids/high-performance-solvent.md).

But, initially for now, you can deplete  [thorium fuel](https://nucleartech.wiki/wiki/Thorium_Fuel) rods as they have the best chance of giving a bismuth nugget:

1. Deplete thorium fuel in a RBMK, it'll take a while, you can take out the fuel rod when it's **80% depleted**.
2. Disassemble the fuel rod in a crafting table.
3. Put the pellets into the  [SILEX](laser-isotope-separation-chamber.md) and hope for tiny piles of short-lived nuclear waste.
4. Turn the tiny piles of short-lived nuclear waste into short-lived nuclear waste.
5. Put the short-lived nuclear waste into a nuclear waste disposal drum and wait for it to turn into long-lived nuclear waste. This'll take a while.
6. Put the long-lived nuclear waste into the SILEX and hope for a few  bismuth nuggets.

#### Arsenic

*Main Page: [Arsenic](arsenic.md)*

**arsenic jus like bimuth :) ‎‎**

Arsenic is a material that can replace bismuth in some recipes, mainly the  versatile integrated circuit and  catalytic converter, cutting back costs and allowing production.

 [Ore Acidizer](ore-acidizer.md)

####  Bismuth Bronze & Arsenic Bronze

*Main Pages: [Bismuth Bronze](bismuth-bronze.md), [Arsenic Bronze](arsenic-bronze.md)*

Bismuth and arsenic bronze are two interchangeable materials used in many late and end-game recipes in the cast plate form.

 [Crucible](foundry.md)

Bismuth Bronze

Arsenic Bronze

They can be used to make  tier 5  [anvils](anvils.md). They are used to make some advanced machines and materials, making them required for progression.

<WikiImage file="TWFjaGluZV9Bc3NlbWJseV9NYWNoaW5lLnBuZw" />

 [Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fusionplasmaforge" />

[Plasma Forge](plasma-forge.md)

Heavy Duty Element

Duration: 30.0s
 Consumption: 500.0MHE/s
 Plasma Input Energy: 200.0MTU/s

<MachineRecipe id="hbm:plasma_forge/hde" />

Cast bismuth and arsenic bronze plates are also used in the assembly of the  [inertial confinement fusion reactor](inertial-confinement-fusion-reactor.md).

#### High-Performance Solvent

*Main page: [High-Performance Solvent](../fluids/high-performance-solvent.md)*

High-performance solvent, also known as **HPS**, is a **very** important late mid-game fluid, allowing for the full processing of [bedrock ore](bedrock-ore.md), and in the production of  [fullerene solution](../fluids/fullerene-solution.md), a fluid used to make  [crystalline fullerite](crystalline-fullerite.md), a material used in many late-game recipes. It is a light blue, corrosive, flammable, [radioactive](radiation.md) fluid, providing **150.0kTU** per bucket.

High-performance solvent can be produced in two different ways: In the industrial mixer and in an irradiation channel:

[Industrial Mixer](industrial-mixer.md)

<MachineRecipe id="hbm:mixer/radiosolvent.0" />

 [RBMK Irradiation Channel](rbmk.md)

#### Tritium

*Main page: [Tritium](../fluids/tritium.md)*

Tritium (Hydrogen-3) is a weakly radioactive isotope of  [hydrogen](../fluids/liquid-hydrogen.md) which can only be acquired by irradiating  [lithium](lithium.md) or breeding it. It is used in a  [fusion reactor](fusion.md) along with  [deuterium](../fluids/deuterium.md).

### Designing Your Own RBMK Reactors

Once you have a basic grasp of RBMK design (or you wish to try a few more beginner designs!), more reactor designs and tips can be found at [Guide: Designing an RBMK Reactor](guide-designing-an-rbmk-reactor.md).

### Pressurized Water Reactor

*Main page: [PWR](pwr.md)*

<WikiImage file="Tm9ybWFsX1BXUi5wbmc" />

A pwr.

*Note: Making a PWR is completely optional.*

The PWR (Pressurized Water Reactor) is a modular fission reactor and beginnner-friendly nuclear reactor. This reactor's construction is similar to the [RBMK](rbmk.md), except that it's in [3D](https://en.wikipedia.org/wiki/Three-dimensional_space). It is much safer and easier to operate, stable in its operation and melts down gently. In terms of capability, it's below the RBMK but above the  [ZIRNOX](zirnox.md).

Fluids that can be used in the PWR have the tag \[PWR Coolant\] and each component block is prefixed with "PWR".

Cooling is performed passively by the reactor by pushing and pulling to and from internal buffers for hot and cold cooling fluid. Fluid can only be added to and removed from the PWR by fluid ducts attached to access ports. During operation, the amount of cooling fluid that is present in the fluid buffer will not affect how efficiently the reactor cools itself with the only requirement being that enough cooling fluid is left inside the reactor such that it can fully cool itself every tick.

Fuel is inserted into the reactor through the GUI or through access ports and decays at a rate specified by the amount of flux that the reactor is currently producing. Any fuels added to the fuel input slot will be automatically added to the reactor if any space is available, meaning that adding a stack of fuel at a time may lead to a rapid uncontrolled rise in reactivity.

## Advanced Petrochemicals

*Main page: [Advanced Petroleum Processing](petroleum.md)*

Once we have progressed beyond RBMK, a whole suite of new petrochemical products become available to us. Revisit [petroleum processing guide](petroleum.md) to learn more about constructing an advanced oil refinery so you can get the required materials discussed below.

### Catalytic Reformer

*Main Page: [Catalytic Reformer](catalytic-reformer.md)*

*Note: Catalytic converter requires PVC or hard plastic bars. You can only make PVC bars at this stage.*

The catalytic reformer is an optional advanced petroleum processing machine. The machine converts certain fluids to more valuable ones, and is commonly known to produce  [reformate](../fluids/reformate.md) and  [liquid hydrogen](../fluids/liquid-hydrogen.md) as a byproduct.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/reformer" />

- It uses a  [versatile integrated circuit](electronics.md#versatile-circuit-board) and [catalytic convertor](catalytic-reformer.md), which means that  [bismuth](bismuth.md) or  [arsenic](arsenic.md) is required in order to craft it.

Its most popular recipe produces reformate from naphtha.

[Catalytic Reformer](catalytic-reformer.md)

###  Reformate/Reformate Gas

*Main pages: [Reformate](../fluids/reformate.md), [Reformate Gas](../fluids/reformate-gas.md)*

Reformate is a product of pressurized  [crude oil](../fluids/crude-oil.md) refined via a  [vacuum refinery](vacuum-refinery.md) or  [naptha](../fluids/naphtha.md) getting reformed in a  [catalytic reformate](catalytic-reformer.md).

Reformate is required for progression as it is used to produce  [jet fuel](../fluids/jet-fuel.md),  [BTX](../fluids/btx.md) and more. Its most important use is reformate gas production and BTX.

Reformate gas is a gaseous version of reformate. It can be produced by pressurized and desulfurized crude oil being refined via the vacuum refinery. It can also be produced by various other machines, catalytic reformer having the most recipes.

Reformate gas is required for progression as it's used to make  [saturnite](saturnite.md). It is also used to make  [HPS](../fluids/high-performance-solvent.md) and to weld  [CMB](cmb-steel.md) or  [osmiridium](osmiridium.md) plates.

Both reformate and reformate gas are [flammable](https://nucleartech.wiki/wiki/Category:Flammable_fluids) and [combustible](https://nucleartech.wiki/wiki/Category:Combustible_fluids).

### BTX

*Main page: [BTX](../fluids/btx.md)*

BTX is also a product of crude oil obtained via a vaccum refinery. This fluid is important of progression which is because it's the only fluid that can produce hard plastic in addition with phosgene. It is also used in [endgame](https://nucleartech.wiki/wiki/Guide:_Endgame) to make  [crystalline fullerite](crystalline-fullerite.md) which is used to assemble the  [inertial confinement fusion reactor (ICF)](inertial-confinement-fusion-reactor.md) and  [FEnSU](batteries.md), though that isn't important currently....

BTX can be produced in only 2 ways through fractioning towers.

[Fractioning Tower](fractioning-tower.md)

###  Hard Plastic & PVC

*Main page: [Hard Plastic](hard-plastic.md)*

Hard plastic is a [post-bismuth](bismuth.md) crafting material used in various late game recipes including [missiles](https://nucleartech.wiki/wiki/Missiles), the [catalytic reformer](catalytic-reformer.md), and various [circuits](electronics.md). It can be produced in a chemical plant with the following recipe:

[Chemical Plant](chemistry.md)

**PVC** is an alternative to hard plastic that is crafted with [cadmium](cadmium.md). It is useful in that it no longer requires [BTX](../fluids/btx.md) to craft and uses less [chlorine](../fluids/chlorine-gas.md) and [unsaturated hydrocarbons](../fluids/unsaturated-hydrocarbons.md), but the presence of cadmium introduces different challenges to production.

It can be produced in a chemical plant with the following recipe:

[Chemical Plant](chemistry.md)

## Saturnite

*Main page: [Saturnite](saturnite.md)*

Saturnite is a very durable, heat-resistant and corrosion-resistant exotic alloy that is commonly used in containers and [weapons](https://nucleartech.wiki/wiki/Category:Weapons). We need it as the watz power plant requires it which is necessary for progression. Its plate form is what's most used in items, blocks, and machines, such as the antimatter containment barrel. It can be combined with  [meteorite powder](meteorite.md) to make  [starmetal](starmetal.md).

It can be produced in a rotary furnace with the following recipe.

[Rotary Furnace](rotary-furnace.md)

Saturnite can be used to make the 3rd tier of anvil, not much to explain, just unlocks some extra recipes. Can be made by combining a normal iron anvil with 10 saturnite in a anvil.

## Starmetal

*Main Page: [Starmetal](starmetal.md)*

Starmetal is an exotic, natural alloy that comes from outer space. It is commonly found in asteroids, [meteorites](meteors-and-dungeons.md), and other rocky bodies found in space. It can be made artificially on Earth too however, so you don't have to rely on luck with meteors or an expensive [asteroid mining ship](../space/satellites.md).

[Blast Furnace](blast-furnace.md)

<MachineRecipe id="hbm:blast_furnace/starmetal" />

It's is a very durable, yet reactive alloy that is used in many "exotic" recipes like the  [schrabidium clusters](schrabidium-cluster.md).

It can be found in meteors or mined with the [asteroid mining ship](../space/satellites.md#asteroid-mining-ship) as crystals. It is usually made in a [blast furnace](blast-furnace.md) by combining saturnite and meteorite powder however, since the former methods can take a long time.

## Mid-game Armors

### HEV Mark IV Armor

*Main Page: [HEV Mark IV](hev-mark-iv.md)*

**HEV (Hazardous EnVironment) Mk. IV** suit is a power armor set which has a capacity of 1MHE per piece, and charges at a rate of 10kHE/t. It has decent protection and particularly **high** radiation resistance. It is very cheap considering the part of progression you are in.

[Anvil](anvils.md) ([Ferrouranium](ferrouranium.md) or above)

<MachineRecipe id="hbm:anvil_construction/plate_armor_hev" />

The full set radiation resistance of 2.29 reduces incoming radiation by **99.49%**.

### Bismuth Armor

*Main Page: [Vanilla-Like Armors#Bismuth Armor](https://nucleartech.wiki/wiki/Vanilla-Like_Armors#Bismuth_Armor)*

**Bismuth armor** gives the player  **jump boost**,  **speed**,  **regeneration II** and more benefits while  [bismuth](bismuth.md) and  [starmetal rings](starmetal.md) being the most expensive materials it requires.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/platebismuth" />

It also has a special mechanic that grants the player 3 dashes.

### Starmetal Armor

*Main Page: [Vanilla-Like Armors#Starmetal Armor](https://nucleartech.wiki/wiki/Vanilla-Like_Armors#Starmetal_Armor)*

**Starmetal armor** is one of the armors in the mod.

## The Supercomputer

*Main Page: [Supercomputer](supercomputer.md)*

The **Supercomputer** is a machine which handles data, either in the form of flash drives or disk drives. Many of its recipes are chance based like the [precision assembler](precision-assembly-machine.md). Its recipe is the following:

<MachineRecipe id="hbm:assembly_machine/sal9000" />

Flash drives and disk drives can be crafted easily in the assembly machine:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/flashdrive" />

Disk Drive (Empty)

<MachineRecipe id="hbm:assembly_machine/diskdrive" />

Flash drives can be turned into either flight simulation data for the soyuz or particle simulation data for the [fusion reactor](fusion.md). Flash drives can be copied, with a small chance of failure. Disk drives must be diversified through the [space laboratory](../space/satellites.md#space-laboratory) and its modules, and they must be processed by the supercomputer before used. The flight simulation disk drives are used for the [lambda-98](lambda-98.md), while the orbital simulation data disk drives are used in [Gerald](../space/satellites.md).

The recipes in the supercomputer require coolant. This can either be water (turning into low-pressure steam), [cold perfluoromethyl](../fluids/perfluoromethyl.md#cold-perfluoromethyl) (turning into room temperature perfluoromethyl), or [helium-4](../fluids/helium-4.md) (which does not provide any return coolant and requires the fusion reactor). The worst coolant is water, with the best being helium-4. Better coolants reduce recipe time, however they also increase the chance of the recipe failing.

The supercomputer can also be used to make [blueprint booklets](blueprint-booklet.md) without pufferfish, and it can also make Klaus.

## Space

### The Soyuz-FG

*Main Page: [Soyuz-FG](soyuz-fg.md)*

The **Soyuz-FG** rocket is an immensely powerful soviet rocket that is the primary launch vehicle for all [satellites](../space/satellites.md). The Soyuz also has an important purpose in [endgame](https://nucleartech.wiki/wiki/Guide:_Endgame), launching  Gerald The Construction Android. This capable rocket must be launched from a suitably large mount - in this case, the **Soyuz Launch Pad**, which is one of the largest machines in NTM.

It requires 100,000 mB of  [jet fuel](../fluids/jet-fuel.md) and  [liquid oxygen](../fluids/liquid-oxygen.md) to be launched as well as a passive consumption 200 kHE/s of power. Pressing the launch button starts a 30 second countdown, and will sound 2 alarms: one playing constantly and a louder one playing every 5 seconds. After the countdown has completed, the Soyuz will launch.

The rocket and launch pad must be assembled in an assembly machine with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/soyuz" />

Soyuz Launch Pad

<MachineRecipe id="hbm:assembly_machine/launchpadsoyuz" />

<WikiImage file="U295dXpfTGF1bmNoX1BhZF9VSS5wbmc" />

A Soyuz launch pad with a space laboratory loaded. It is ready to launch.

To launch a rocket with the soyuz launch system, simply load a rocket, fuel, and power in. It can operate either in satellite mode or cargo mode. In satellite mode, a satellite must be loaded into the satellite slot, and an orbital module can be added if Gerald is loaded in. In cargo mode, a designator and cargo can be loaded in. Cargo mode causes the rocket to deliver a capsule with cargo inside at the designator's marked position.

### Satellites

*For more information on specific satellites, as well as other details, see [Satellites](../space/satellites.md).*

**Satellites** are an important step in progression. Although technically not required until endgame, they are very useful and many of them can be made in the nuclear age. Satellites typically interact with a satellite base station to serve their function.

The first step in launching a satellite, after it has been made, is to give it an ID. The satellite ID manager works to do just that, allowing for generating random IDs and copying them between satellites and ID chips. It is highly recommended to make an ID chip, otherwise the satellite will be difficult to reach if not unreachable.

Then, it can be loaded into a rocket to be launched. After being launched, the satellite base station can typically send over commands using [redstone-over-radio](radio-controls.md). A controller on the base station can receive a `tx!payload` command, where payload is the command for the satellite. Some satellites also respond through the satellite base station to be picked up by a reader checking the `rx` value.

An important satellite to highlight is the space laboratory. It does not use base station commands, however, with a drive enclosure attached to the satellite base station, disk drives will be converted into unprocessed disk drives with flight data. It also accepts modules, however these modules only become available in [lategame](guide-lategame.md), and they only become useful in endgame.

### Lambda-98

*Main Page: [Lambda-98](lambda-98.md)*

The **Lambda-98** is a small rocket that can be automated. Its main use is sending crafting materials for [crystal circuit boards](electronics.md#crystal-circuit-board), or automatically sending up sensor relays. It uses 200 kHE/s of power passively, and when launched, it uses 16,000 mB of both  [leaded gasoline](../fluids/gasoline.md) and  [hydrogen peroxide](../fluids/hydrogen-peroxide.md). It operates in one of two modes: manual mode or automatic mode. In manual mode, it launches when the large red button is pressed. In automatic mode, it launches as soon as possible. To facilitate this, a rocket can be loaded through the ports on its sides. It cannot launch with an orbital module and it cannot deliver cargo. It, along with its launchpad, are made in the assembly machine:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/lambdarocket" />

Lambda Launch Pad

<MachineRecipe id="hbm:assembly_machine/launchpadlambda" />

Due to the requirement of processed disk drives with flight data, a Soyuz carrying a space laboratory must have already been launched.

## Next Step

Get ready for **[late-game](guide-lategame.md)**, the longest part of progression.

## Wiki attribution

[Guide: Nuclear Age](https://nucleartech.wiki/wiki/Guide:_Nuclear_Age) · [Revision 24907](https://nucleartech.wiki/w/index.php?oldid=24907) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Guide%3A_Nuclear_Age&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Strange Stone.png](https://nucleartech.wiki/wiki/File:Block_Strange_Stone.png) · Mellow · CC BY-SA 4.0
- [The arrangement of Gas Centrifuges needed to produce UF6.png](https://nucleartech.wiki/wiki/File:The_arrangement_of_Gas_Centrifuges_needed_to_produce_UF6.png) · IdkAName · CC BY-SA 4.0
- [Zirnox Reactor Picture.png](https://nucleartech.wiki/wiki/File:Zirnox_Reactor_Picture.png) · ItzRikoz · CC BY-SA 4.0
- [RBMK The Standard.png](https://nucleartech.wiki/wiki/File:RBMK_The_Standard.png) · Mellow · CC BY-SA 4.0
- [RBMK The Standard Setup.png](https://nucleartech.wiki/wiki/File:RBMK_The_Standard_Setup.png) · Mellow · CC BY-SA 4.0
- [Constructed RBMK.jpg](https://nucleartech.wiki/wiki/File:Constructed_RBMK.jpg) · Mellow · CC BY-SA 4.0
- [Machine Assembly Machine.png](https://nucleartech.wiki/wiki/File:Machine_Assembly_Machine.png) · IdkAName · CC BY-SA 4.0
- [Soyuz Launch Pad UI.png](https://nucleartech.wiki/wiki/File:Soyuz_Launch_Pad_UI.png) · Alurgix · CC BY-SA 4.0
- [Steam connector.png](https://nucleartech.wiki/wiki/File:Steam_connector.png) · InstantNootles
- [Normal PWR.png](https://nucleartech.wiki/wiki/File:Normal_PWR.png) · InstantNootles
