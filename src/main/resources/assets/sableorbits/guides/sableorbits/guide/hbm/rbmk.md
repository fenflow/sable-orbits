---
navigation:
  title: "RBMK"
  parent: sableorbits:hbm/index.md
  position: 320
item_ids:
  - hbm:rbmk_absorber
  - hbm:rbmk_autoloader
  - hbm:rbmk_blank
  - hbm:rbmk_boiler
  - hbm:rbmk_console
  - hbm:rbmk_control
  - hbm:rbmk_control_auto
  - hbm:rbmk_control_mod
  - hbm:rbmk_control_reasim
  - hbm:rbmk_control_reasim_auto
  - hbm:rbmk_cooler
  - hbm:rbmk_crane_console
  - hbm:rbmk_display
  - hbm:rbmk_fuel_balefire
  - hbm:rbmk_fuel_balefire_gold
  - hbm:rbmk_fuel_drx
  - hbm:rbmk_fuel_empty
  - hbm:rbmk_fuel_flashlead
  - hbm:rbmk_fuel_hea241
  - hbm:rbmk_fuel_hea242
  - hbm:rbmk_fuel_heaus
  - hbm:rbmk_fuel_hen
  - hbm:rbmk_fuel_hep
  - hbm:rbmk_fuel_hep241
  - hbm:rbmk_fuel_hes
  - hbm:rbmk_fuel_heu233
  - hbm:rbmk_fuel_heu235
  - hbm:rbmk_fuel_lea
  - hbm:rbmk_fuel_leaus
  - hbm:rbmk_fuel_lep
  - hbm:rbmk_fuel_les
  - hbm:rbmk_fuel_mea
  - hbm:rbmk_fuel_men
  - hbm:rbmk_fuel_mep
  - hbm:rbmk_fuel_mes
  - hbm:rbmk_fuel_meu
  - hbm:rbmk_fuel_mox
  - hbm:rbmk_fuel_po210be
  - hbm:rbmk_fuel_pu238be
  - hbm:rbmk_fuel_ra226be
  - hbm:rbmk_fuel_rod
  - hbm:rbmk_fuel_rod_moderated
  - hbm:rbmk_fuel_rod_reasim
  - hbm:rbmk_fuel_rod_reasim_moderated
  - hbm:rbmk_fuel_thmeu
  - hbm:rbmk_fuel_ueu
  - hbm:rbmk_fuel_uzh
  - hbm:rbmk_fuel_zfb_am_mix
  - hbm:rbmk_fuel_zfb_bismuth
  - hbm:rbmk_fuel_zfb_pu241
  - hbm:rbmk_heater
  - hbm:rbmk_lid
  - hbm:rbmk_lid_glass
  - hbm:rbmk_loader
  - hbm:rbmk_moderator
  - hbm:rbmk_outgasser
  - hbm:rbmk_pellet_balefire
  - hbm:rbmk_pellet_balefire_gold
  - hbm:rbmk_pellet_drx
  - hbm:rbmk_pellet_flashlead
  - hbm:rbmk_pellet_hea241
  - hbm:rbmk_pellet_hea242
  - hbm:rbmk_pellet_heaus
  - hbm:rbmk_pellet_hen
  - hbm:rbmk_pellet_hep
  - hbm:rbmk_pellet_hep241
  - hbm:rbmk_pellet_hes
  - hbm:rbmk_pellet_heu233
  - hbm:rbmk_pellet_heu235
  - hbm:rbmk_pellet_lea
  - hbm:rbmk_pellet_leaus
  - hbm:rbmk_pellet_lep
  - hbm:rbmk_pellet_les
  - hbm:rbmk_pellet_mea
  - hbm:rbmk_pellet_men
  - hbm:rbmk_pellet_mep
  - hbm:rbmk_pellet_mes
  - hbm:rbmk_pellet_meu
  - hbm:rbmk_pellet_mox
  - hbm:rbmk_pellet_po210be
  - hbm:rbmk_pellet_pu238be
  - hbm:rbmk_pellet_ra226be
  - hbm:rbmk_pellet_thmeu
  - hbm:rbmk_pellet_ueu
  - hbm:rbmk_pellet_uzh
  - hbm:rbmk_pellet_zfb_am_mix
  - hbm:rbmk_pellet_zfb_bismuth
  - hbm:rbmk_pellet_zfb_pu241
  - hbm:rbmk_reflector
  - hbm:rbmk_steam_inlet
  - hbm:rbmk_steam_outlet
  - hbm:rbmk_storage
  - hbm:rbmk_tool
---

# RBMK

*See the page on [RBMK Fuel](https://nucleartech.wiki/wiki/Category:RBMK_fuel) to find out what fuels the RBMK can use and what stats they have.*

| RBMK |  |
| --- | --- |
| <WikiCellImage file="UkJNS19EZW1vLnBuZw" width="96" height="85" /> Functional RBMK reactor in operation. |  |
| Information |  |
| Category | [Nuclear reactor](https://nucleartech.wiki/wiki/Nuclear_Reactors) |
| Progression Tier | [Nuclear age](reactors.md) |
| Relative Effort | Low |
| Requires Coolant | No |
| Multiblock | No |
| Modular | Yes |

The **RBMK** (Russian: реактор большой мощности канальный, РБМК; *reaktor bolshoy moshchnosti kanalnyy*, "high-power channel-type reactor") is a modular boiling-water type nuclear fission reactor. It consists entirely of columns which by default are 4 blocks tall. Each of these columns has a specific function that it performs. Each column exchanges heat with the column next to it such that temperature differences between columns will gradually equalize within the reactor. If any column reaches 1500C, the reactor will explode incredibly violently, spraying scrap and immensely radioactive material in every direction, ignoring blast resistance.

Building and operating an RBMK is a requirement for progression in the mod to [bismuth](bismuth.md) and [beyond](fusion.md).

## Basic Terminology

In an RBMK, heat is generated through nuclear fission of nuclear fuel. Neutron throughput is measured in neutron flux, referred to simply as **flux** in NTM. Generally, most fuels split into fast neutrons, that need to be moderated, and then hit another fuel rod or be reflected onto the source fuel rod to sustain the reaction. **Nuclear fission** can be slowed down or fully halted by high **xenon poisoning** in fuel rods caused by xenon not being burned fast enough or manually with control rods.

Every RBMK fuel rod has its own xenon generation function and all RBMK rods have the same xenon burn functions. Visit the [RBMK fuel](https://nucleartech.wiki/wiki/Category:RBMK_fuel) category for exact values.

## Mechanics

*Note: Many of these mechanics are covered by the [RBMK design guide](guide-designing-an-rbmk-reactor.md).*

### Neutrons

Referred to as a collective as "flux" in NTM, neutrons are the sole driver of fission and therefore the driver of heat production in an RBMK. Fuel rods in fuel channel columns will create neutrons according to a mathematically defined flux function which is described in more detail in [Category:RBMK Fuel](https://nucleartech.wiki/wiki/Category:RBMK_fuel). Some will spontaneously output neutrons whereas others will only emit them when they receive input neutrons with most fuels requiring some form of input to get started.

Regular fuel rods emit neutrons aligned to the four cardinal directions (a `+` shape). Whereas ReaSim fuel rods emit neutrons in 8 equally spaced horizontal directions (a `⁕` shape), rotated offset from cardinal alignment by a randomly chosen angle of 0°, 9°, 18°, or 27°. Each neutron stream from ReaSim rods carries 75% of the amount of flux as a regular rod neutron stream does.

Neutrons are either emitted as fast moving or slow moving and react best with fuels in either state depending on the properties of the fuel. To convert fast neutrons to slow neutrons, they must pass through moderated rods, control rods or moderators. There is no way to make slow neutrons become fast after being moderated.

If not properly sealed, neutrons can leak out of the RBMK and cause immense environmental radiation. To prevent this, cover every column in the RBMK that neutrons pass through with an RBMK cover panel and seal off all paths that neutrons take with either solid blocks or a column that absorbs the neutrons fully.

### Heat

Fuel Rods generate heat when undergoing fission and when generated, heat is transferred to adjacent columns so that it can be used to generate [steam](../fluids/steam.md) or to heat up certain liquids for use in a [heat exchanger](heat-exchanging-heater.md). Columns with sides exposed to anything other than another column lose more heat the more sides are exposed, so negative space inside a reactor will quickly vent large amounts of heat. If a column reaches 1500C or greater, it will cause an immediate meltdown.

### Fuel Temperature

When fission takes place, heat is produced. This heat is first generated in the core of the fuel rod and is then transferred to the skin of the fuel at a rate defined by the diffusion coefficient and difference in temperature. Core heat does not affect the behavior of the rod substantially, but if skin heat meets or exceeds its melting point then the core heat and skin heat will equalize, nearly immediately melting down the column that the fuel rod is housed in, thus imposing a hard upper limit on the temperature of certain reactors.

### Meltdown

<WikiImage file="TWVsdGRvd24xLnBuZw" />

RBMK meltdown mid-explosion. Notice the debris flying out.

The inevitable result if heat builds up excessively in an RBMK. Consists of an incredibly violent explosion that instantly destroys the entire reactor, explodes in a large radius, throws radioactive scrap and waste in every direction, flings radiation into the atmosphere, and drips [corium](../fluids/corium.md) from where the fuel rods were located. The area around the RBMK will nearly immediately become immensely irradiated and saturated with toxic gas and fallout and this radiation will continue to linger until all radioactive elements are removed and cleaned up.

The radioactive scrap hurled by the meltdown can be picked up and disposed of relatively easily, but certain components like hot graphite chunks and RBMK fuel chunks have multiple deadly properties that make handling and disposal of them very difficult. The corium is more difficult to dispose of as it melts through the ground and penetrates any barrier put in its way in addition to being very resistant to mining and explosions, making it incredibly difficult to remove entirely.

As a whole, the RBMK meltdown is the worst of all of the fission based reactor meltdowns that are present in NTM with the meltdown of even a small reactor requiring extensive cleanup with heavy radiation protection gear.

### Xenon Poison

A decrease in reactive potential of a fuel rod from the buildup of [Xenon-135](xenon-135.md) which is a product of fission reactions. This decrease in reactive potential can be great enough to render a fuel rod nearly completely unreactive if let get bad enough but can be readily burned away by stimulating the rod with a strong enough flux input. This process of burning must be taken very carefully though as an increased level of neutron flux intended only to burn away xenon can cause the fuel to reach a point of normal reactivity where it will cause the reactor to melt down.

Certain types of fuels are immune to xenon poisoning but these are either neutron sources or later game fuels, so xenon poisoning will be a consistent problem in most situations. As well as this, xenon poisoning can slightly lower the yields from spent RBMK fuel processing so it is best to burn away any xenon should it appear.

## Pre-Bismuth Reactor Components

These are all the components available for an initial design in survival. An RBMK must be made in order to produce any [bismuth](bismuth.md) to progress further into both the mod and into more complex RBMK designs.

### Structural Columns

Empty column that does not perform any function besides from the universal RBMK column function of transferring heat, can be useful for filling negative space in a reactor. This part is the base block for constructing all the other column types.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/rbmk" />

### Cover Panel

Blocks radiation from escaping out the top of an RBMK. Cover panels must be placed over every column in the RBMK which have neutron flux moving through them, even if the column does not interact with said neutrons, like structural columns.

It should also be noted that neutron flux can escape from an RBMK horizontally if it encounters air, so all reactors must be surrounded by **absorbers**, **reflectors**, or solid blocks to prevent radiation leaking out.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_lid" />

<Recipe id="hbm:rbmk_lid_glass" />

### Fuel Channels

One of the only strictly essential components of an RBMK. The fuel channel holds a single fuel rod and pulls heat from the fuel in order to heat itself up and provide heat energy to components like boilers to convert it to a useful product. In generating this heat, it also produces neutron flux which will fire out from the fuel rod in all 4 cardinal directions. Fuel rods can be removed and placed into columns with a valid RBMK crane setup. ReaSim rods are available, which send neutrons in diagonal directions as well as horizontal, with a bonus of not requiring [bismuth](bismuth.md) to manufacture the moderated types.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

Type

Recipe

RBMK Fuel ChannelRegular fuel channel, sends neutrons in cardinal directions

<Recipe id="hbm:rbmk_fuel_rod" />

RBMK Fuel Channel (ReaSim)Reasim channel, sends neutrons in 8 directions

<Recipe id="hbm:rbmk_fuel_rod_reasim" />

RBMK Moderated Fuel Channel (ReaSim)Reasim channel, sends neutrons in 8 directions and converts all incoming fast neutrons into slow neutrons

<Recipe id="hbm:rbmk_fuel_rod_reasim_moderated" />

#### Fuel Rod

The fuel rod is the item that contains the fuel and generates heat and flux. Each fuel rod type lists a huge amount of information, but the majority of it is information that is shared by either all or all but a few types.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_fuel_empty" />

### Steam Channels

<WikiImage file="Q29ubmVjdG9yLnBuZw" />

Steam Connector with proper pipe connections.

Allow for the conversion of water contained within them into steam which can then be sent to turbines to convert the thermal energy of fission into electricity. Steam Channels take water from the bottom and output steam from the top with the additional option of being able to send steam to a steam connector contained one block below them. Steam channels can be configured to produce one of the following types of steam.

- Steam (100 °C)
- Dense Steam (300 °C)
- Super Dense Steam (450 °C)
- Ultra Dense Steam (600 °C)

Higher levels of steam density will require higher reactor temperatures in order to be produced which can mean a more dangerous reactor in addition to requiring multiple turbines for every stage, but they require less cooling compared to lower settings of steam.

Steam connectors are recommended for operating most RBMKs as they allow for the laying of pipes entirely below the reactor so that the player does not have to navigate through a web of fluid ducts in order to interact with parts of the reactor, though they do marginally increase the cost as each steam channel will require one steam connector.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_boiler" />

<Recipe id="hbm:rbmk_loader" />

### Graphite Moderators

Turns fast neutrons that pass through it into slow neutrons. Does not impede slow neutrons. Often replaced by the moderated forms of essential components like fuel rods and control rods later on, after [bismuth](bismuth.md) has been acquired.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_moderator" />

### Neutron Absorbers

Absorbs all neutron flux that impacts it, and converts them to heat at a rate of 1C° per 20 flux. Vital for use in reactor designs before reflectors become available later in progression.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_absorber" />

### Control Rods

<WikiImage file="Um9kcy5wbmc" />

Control rod at 50% insertion. Arrows show the flow of neutrons.

Non-essential but useful RBMK component that can smoothly vary the amount of flux that is allowed to pass through it between 0% and 100%. Their level of extension can be controlled in increments of 25% through directly accessing their GUI and their color group can be set which is an important component of operating a reactor remotely with an RBMK console. The RBMK console is capable of setting control rods to any whole number value, so it is recommended for finer manipulation of their position.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_control" />

### Automatic Control Rods

Function exactly as a standard control rod does in preventing the flow of neutrons but has automatic operation that is determined by its current heat value. The exact parameters of this operation can be set in its GUI.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_control_auto" />

### Irradiation Channels

<WikiImage file="T3V0Z2Fzc2VyLnBuZw" />

RBMK Irradiation channel used to make Gold-198.

Stores items to be exposed to neutron radiation in order to convert them into a new form. Useful for a variety of things but particularly useful for the manufacture of thorium fuel which can make a thorium fuel RBMK self sustaining if consistently supplied with unenriched thorium billets.

Will not operate if not directly in the path of flowing neutrons. Significantly more effective with slow neutrons and will absorb all neutrons that impact it no matter their type, as long as there are items to be processed. If the irradiation channel is empty, the neutrons will pass through.

RBMK steam connectors can also be used underneath irradiation channels to extract fluids produced. Usually, these fluids can only be extracted from the top.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_outgasser" />

### Fluid Heaters

Behaves nearly exactly the same as a steam channel but can accept a variety of kinds of heatable liquids and has no density settings. Connects to steam connectors in the same way steam channels do.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_heater" />

### Cooler

Rapidly cools a 5x5 area surrounding the cooler using cold [Perfluoromethyl](../fluids/perfluoromethyl.md), converting it into regular perfluoromethyl it at a steady rate of 50mB/t (even if the surrounding rods are as cold as they can be). Its main use case is in non-power-generating RBMKs that only care about the fission by-products from various high-danger fuels. By depleting these fuels as fast as possible, they burn hotter which normally wouldn't be able to be handled by regular processes such as steam boiling or fluid heating. A secondary use is as an emergency stopgap for a reactor that is running abnormally hot.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_cooler" />

### Storage Column

Stores items in a 12 item buffer that always shifts items towards the first red slot. Can be pulled from by an RBMK crane and can have extraction and insertion of items automated with conveyor parts.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_storage" />

## Post-Bismuth Reactor Components

### Moderated Fuel Channels

Provides the same functionality as regular fuel channels, but with the added bonus of moderating incoming neutrons from fast to slow, saving on the need for a separate dedicated moderator column.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_fuel_rod_moderated" />

### Moderated Control Rods

Same as the above fuel channels, providing the same functionality as regular control rods, with the added bonus of moderating all incoming neutrons.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_control_mod" />

### Neutron Reflectors

Reflects flux that impacts it backwards to its original source regardless of angle, only ever affecting the fuel rod that it was emitted from. Should be used with extreme caution with fuels that have a "dangerous" flux function. Note that these are not available until tungsten carbide can be produced, making them unusable for a first reactor design in survival.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_reflector" />

## Auxiliary Components

### Autoloaders

Autoloaders easily automate the replacement of RBMK fuels. When placed above a fuel channel, configured with a percentage depletion, and supplied with fresh fuel rods, it'll automatically extract fuel rods that have depleted beyond the requested threshold and insert new ones. Unlike the crane it doesn't require a complex setup, but it does have the limitation of only being able to manipulate rods in fuel channels that are below 1,000°C.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/rbmkautoloader" />

### Console

<WikiImage file="TWFjaGluZV9SQk1LX0NvbnNvbGUucG5n" />

RBMK console

Allows for remote control and monitoring of any RBMK reactor. Must be linked to a specific RBMK reactor by with an RBMK console linking device with the column that is clicked on representing what will be considered the center point for the reactor. The console will display as much of a linked reactor on its 17x17 screen as is possible with a special icon representing each type of column along with some other visual information. As well as this, the 6 panels on the sides of the monitor can be set to display a variety of information about the RBMK, such as average column temp, average depletion, average xenon poisoning, and more.

The other primary function of the console is the remote operation of control rods using the panel below the monitor setup buttons. Control rods can be selected on the main monitor and manually set to a certain level of extension or put into color groups and then selected in order for more convenient access to large amounts of control rods at once. The large button labelled "AЗ-5" at the bottom of the screen is the RBMK's equivalent of a SCRAM button, instantly setting every control rod to begin to move as far down as possible.

As well as all of this, the console also displays the total flux output of the reactor and can change the compression settings of selected steam channels.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_console" />

<Recipe id="hbm:rbmk_tool" />

### Crane Console

Requires the same linking procedure as the regular console. Spawns a large crane over the RBMK which can be used to remove fuel rods from and place fuel rods into fuel channels using the space bar. Particularly useful when paired with storage columns as they can have items extracted from and inserted into them by way of conveyor belt automation.

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

<Recipe id="hbm:rbmk_crane_console" />

## Miscellaneous

### ReaSim (Realistic Simulation)

ReaSim is a set of alternate components that are meant to give a more "realistic" style to the reactor on top of its mechanics.

ReaSim fuel columns emit neutrons in 8 directions around the fuel rod, 4 orthogonally and 4 diagonally, and the whole pattern can be rotated by a random multiple of 9° (0, 9, 18, 27, or 36°). In addition, each of the neutron beams is only 75% as effective compared to standard fuel columns.

ReaSim control rods come in standard and automatic versions and function in much the same as their non-ReaSim counterparts, except they require 5kHE/t while moving. they also don't have moderated variations. In [528 mode](https://nucleartech.wiki/wiki/528_Mode) these are the only control rods available to the player.

### ReaSim Boilers

Steam boiling can be done within any component column, activated by `/gamerule dialReasimBoilers true`. Water must be input with a ReaSim water inlet attached anywhere on the reactor and output with a ReaSim steam outlet attached anywhere on the reactor. As well as this, ReaSim only produces super dense steam which requires a multi stage turbine setup to fully process. Note that this gamerule is **not required** for ReaSim reactors to function!

## Pros and Cons

### Pros

- BWR, no coolant required.
- Can make huge amounts of power with the right setup and fuel.
- By far the most efficient power fission reactor in the whole mod.
- 100% modular, allows creativity.
- Can run on a multitude of fuels for one's needs, capabilities, and desires.
- Will maintain use even in [Fusion](fusion.md) or [Watz](watz.md) stages.
- Very aesthetic compared to the regular reactors.

### Neutral

- Building and operating an RBMK is a hard requirement for progression in NTM, it is **unskippable**. Deeeeal with it, they're incredibly useful and very fun anyway so shut up about bismuth already.
- Designing can be complicated or take a lot of space.
- Fuel depletion percentage affects flux output.
- Can take a long time to "fully" deplete (rather deplete to an appreciable percentage), which means breeding can take a very long time but the power produced is incredible even from little fuel.

### Cons

- Egregiously expensive.

  - Takes *lots* of [Asbestos](asbestos.md) and rare earths like [Zirconium](zirconium.md) and [Boron](boron.md).
- Self-igniting fuels cannot be fully stopped from reacting unless manually removed.
- Steam production can be very high, requiring use of numerous [Industrial](steam-turbines.md) or [Leviathan Steam Turbines](steam-turbines.md), which are also expensive.
- Extremely violent meltdown that ignores blast resistance and is extremely hard to fully clean up

## Design Philosophy

*See also: [Guide: Designing an RBMK Reactor](guide-designing-an-rbmk-reactor.md)*

The most important goals of any RBMK reactor is to generate energy whilst preventing a meltdown. Heat is necessary to produce steam in steam channels and heat is generated by fuel rods receiving and outputting neutrons. This means that the most optimal placement for steam channels is somewhere near the fuel rods of a reactor; ideally diagonally from them. However, since neutrons travel horizontally, and most fuel types require slow neutrons to react whilst splitting into fast neutrons, some though must be placed into where the neutrons in the reactor are going and what type they are. Fuel rods should be placed horizontally from each other. Neutrons that reach the edge of a reactor are wasted, but reflectors can be placed there to reflect neutrons back into the fuel rods, increasing the efficiency of the reactor. If a fuel rod requires slow neutrons, moderators should be placed between it and any other source of neutrons, such as reflectors and other fuel rods.

<WikiImage file="QWJzb3JiZXJfRXhhbXBsZV9SZWFjdG9yLnBuZw" />

An RBMK reactor utilizing absorbers.

Preventing a meltdown is important as well, since a destroyed reactor is not very useful. Making the fuel rods of a reactor *too* reactive or not having enough sources of cooling, will lead to the reactor overheating and causing a meltdown. The primary way to reduce reactivity is control rods; which will reduce the amount of neutrons passing through depending on how much of the rod is inserted. Control rods should be placed between fuel rods and other sources of neutrons, whether it be another fuel rod or a reflector. An alternate way is neutron absorbers. As seen in the example to the right, neutron absorbers can be used instead of reflectors to prevent these three fuel rods from becoming too reactive, since they are receiving plenty of neutrons from other sources.

Steam channels are important for cooling down a reactor. Boiling water into steam takes heat away from the reactor, and as such steam channels should be placed regularly and have enough water to be boiled, lest the reactor overheats.

With ReaSim, every component is a boiler itself, this can effectively reduce space and allowing a more power density or minimalist reactor design.

## Tips and Trivia

- Based off the real RBMK-1000 design.
- The real RBMK technically isn't a BWR, it's design is unique to itself, but it's referred to as a BWR for sake of simplicity and since that's the reactor classification it most closely resembles.
- The column height can be changed with the gamerule `dialColumnHeight (2-16)`.

- [Neptunium fuel](neptunium-237.md) (and other fast fissioning fuels) only requires fast neutrons to split, and splits into more fast neutrons.

- [LES](schrabidium.md) splits with slow neutron and splits into slow neutron which also don't require moderator between them unless there is another fuel outputting neutron into it.
- If things are getting out of control, AZ-5 could potentially make the difference between a saved reactor and a meltdown.
- The AZ-5/A3-5 button on the model of the console is actually called "SPAM" instead, which is a play on the word "SCRAM", which is basically the western equivalent to the A3-5.
- While fuel rods cool much faster when inside the reactor, this may not be feasible if depleting fuel rods are actively being replaced or if the fuel is self-igniting, use a [spent fuel pool drum](spent-fuel-pool-drum.md) to cool them down in these cases.
- Meltdowns that occur with [digamma fuel](https://nucleartech.wiki/wiki/Digamma_Fuel) are highly unusual, involving a spear descending from the sky, impaling the reactor, then detonating. Said detonation inflicts a massive amount of digamma radiation, and leaves behind a black & white pattern on the ground. This explosion is even capable of killing players in [creative mode](https://minecraft.wiki/w/Creative).
- Fuel rods increase in radioactivity as they deplete to simulate the effect of accumulating fission and neutron absorption products.

  - This includes [DRX](digamma-radiation.md) as well.
  - Xenon-135 also massively increases radiation.
  - The exceptions are [highly enriched Australium fuel](australium.md) and [low enriched Australium fuel](australium.md), which are fully stable even after depleting and accumulating Xenon.
- RBMK steam connectors don't just work on steam channels, any columns that have fluid outputs (like the irradiation channel) can have fluids extracted from them via these connectors. This can help make irradiator designs cleaner by moving pipework underneath the reactor.

## History

- [1.0.27\_X5628](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5628):

  - Added ReaSim control rods.
  - New RBMK fuel: [UZrH](uranium-zirconium-hydride.md).
  - Updated visuals.
  - Absorber columns now produce heat when absorbing neutrons, improving their utility.
  - RBMK passive cooling increased from 1°C/t to 2.5°C/t.
  - RBMK coolers now use [perfluoromethyl](../fluids/perfluoromethyl.md) instead of [cryogel](../fluids/cryogel.md).
  - ReaSim fuel channels now produce an even star pattern of neutron streams.
  - RBMK fuel rods can no longer be removed by hand over 200°C.
  - RBMK fuel rods can no longer be cycled by autoloaders over 1,000°C.
- [1.0.27\_X5412H1](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5412H1):

  - Added RBMK autoloaders.
- [1.0.27\_X5224](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5224):

  - Digamma fuels now last much longer.
- [1.0.27\_X4977](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4977):

  - MEP has been made no longer self-igniting.

- [1.0.27X4683](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4683):

  - RBMK fuel columns throwing flames when at meltdown temperatures added.

- [1.0.27X4474](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4474):

  - Graphite chunks are spawned on explosion from moderated columns.

- [1.0.27X4445](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4445):

  - RBMK Heatex removed in its entirety.

- [1.0.27X4327](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4327):

  - Irradiation Column leakage fixed.
  - RBMK screens functionality added.
  - ReaSim neutron fixes.

- [1.0.27X4277](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4277):

  - OpenComputers integration added to RBMK.

- [1.0.27X4263](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4263):

  - ThMEU flux production and heat generation balanced.
  - Flux types for Beryllium-moderated fuels changed to slow/slow accordingly.
  - UEU heat generation increased.
  - HEU-233 reactivity halved.
  - HEU-233 given linear function.
  - HEU-235 now has a reactivity of 50 instead of 40
  - MEN now fissions all speeds of neutrons.
  - Po210Be now uses a passive function with higher output
  - Pu238Be now has higher base stats

- [1.0.27X4242](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4242):

  - Depletion functions added to many fuels.
  - Fuel stats changed for many fuels.

- [1.0.27X4214](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4214):

  - RBMK Heater Column added.
  - RBMK Heatex added.

- [1.0.27X4130](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4130):

  - Test RBMK rod added.
  - Flashlead rod added.
  - Fuel rod depletion functions added.
  - Negative-quadratic functions adjusted.
  - Fixed some RBMK rods missing radiation values.

- [1.0.27X4025](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4025):

  - Crane added.
  - Storage Column added.
  - Cooler Column added.

- [1.0.27X4011](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4011):

  - Empty RBMK rods stack to 64.
  - ZFB rods introduced for Bi, Pu-241, and Am.

- [1.0.27X3962](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3962):

  - ReaSim boiling added.

- [1.0.27X3936](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3936):

  - Moderated versions of the columns added.

- [1.0.27X3934](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3934):

  - Neutron source yields increased by \>500%.
  - UEU function changed to log10.

- [1.0.27X3913](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3913):

  - Fuel rods that were added:

    - Ra226Be
    - LES/HES
    - Americium (LEA/MEA/HEA)-242
    - HEU-233
    - HEU-235
  - Flux functions added.

- [1.0.27X3899](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3899):

  - AZ-5 physics added.

- [1.0.27X3892](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3892):

  - Irradiation Column added.
  - Long/short lived waste added.
  - Radiation release for lidless columns/sides of columns added.

- [1.0.27X3864](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3864):

  - Introduced.

## Wiki attribution

[RBMK](https://nucleartech.wiki/wiki/RBMK) · [Revision 24727](https://nucleartech.wiki/w/index.php?oldid=24727) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=RBMK&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine RBMK Console.png](https://nucleartech.wiki/wiki/File:Machine_RBMK_Console.png) · Mellow · CC BY-SA 4.0
- [Meltdown1.png](https://nucleartech.wiki/wiki/File:Meltdown1.png) · UFFR
- [Connector.png](https://nucleartech.wiki/wiki/File:Connector.png) · UFFR
- [Rods.png](https://nucleartech.wiki/wiki/File:Rods.png) · UFFR
- [Outgasser.png](https://nucleartech.wiki/wiki/File:Outgasser.png) · UFFR
- [Absorber Example Reactor.png](https://nucleartech.wiki/wiki/File:Absorber_Example_Reactor.png) · UFFR
- [RBMK Demo.png](https://nucleartech.wiki/wiki/File:RBMK_Demo.png) · UFFR
