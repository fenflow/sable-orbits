---
navigation:
  title: "PWR"
  parent: sableorbits:hbm/index.md
  position: 310
item_ids:
  - hbm:pwr_casing
  - hbm:pwr_channel
  - hbm:pwr_control
  - hbm:pwr_controller
  - hbm:pwr_fuel
  - hbm:pwr_fuel_bfb_am_mix
  - hbm:pwr_fuel_bfb_pu241
  - hbm:pwr_fuel_hea242
  - hbm:pwr_fuel_hen237
  - hbm:pwr_fuel_hep239
  - hbm:pwr_fuel_hep241
  - hbm:pwr_fuel_hes326
  - hbm:pwr_fuel_hes327
  - hbm:pwr_fuel_heu233
  - hbm:pwr_fuel_heu235
  - hbm:pwr_fuel_mea
  - hbm:pwr_fuel_men
  - hbm:pwr_fuel_mep
  - hbm:pwr_fuel_meu
  - hbm:pwr_fuel_mox
  - hbm:pwr_heatex
  - hbm:pwr_heatsink
  - hbm:pwr_neutron_source
  - hbm:pwr_port
  - hbm:pwr_reflector
---

# PWR

| PWR |  |
| --- | --- |
| <WikiCellImage file="Tm9ybWFsX1BXUi5wbmc" width="54" height="104" /> A typical PWR shape. |  |
| Information |  |
| Category | [Nuclear reactor](https://nucleartech.wiki/wiki/Nuclear_Reactors) |
| Progression Tier | [Nuclear age](reactors.md#pressurized-water-reactor) |
| Relative Effort | Medium |
| Multiblock | Yes |
| Modular | Yes |

The **PWR** (**Pressurized Water Reactor**) is a modular fission reactor added in `1.0.27 X4704` (1.7.10) that is designed to be a replacement for the old multi block fission reactor. The behavior of the reactor is similar in principle to the [RBMK](rbmk.md) except that it is in 3D and does not iteratively calculate flux values, meaning that no runaway flux feedback loops can occur. It is more limited than the RBMK in terms of capability and fuel types but it is *much* safer and easier to use due to it melting down more gently and being far more stable in its operation. All statistics are pre-calculated upon construction, meaning that it has better computational efficiency than the RBMK which calculates everything in an iterative fashion.

## Component Blocks

(Each block is prefixed with "PWR" in game.)

### Fuel Rod

Holds PWR fuel which can react with other fuel rods or neutron reflectors to produce flux and therefore heat. Each fuel rod can hold a single piece of PWR fuel which is inserted into the reactor through its GUI or through an access port. Fuel rods will emit flux in all 6 cardinal directions for 15 blocks in each direction and can only interact with one other fuel rod or neutron reflector in any given direction. Unlike the RBMK, PWR fuel rod flux calculations cannot result in positive feedback loops, meaning that when the quantity of flux a PWR produces with a given fuel stabilizes, it will stay at that level of flux unless the conditions of the reactor are modified. As such, powerful fuels in PWRs are highly stable and do not experience similar issues to RBMK fuels such as linear and negative quadratic type flux function fuels.

Unlike the RBMK, there can only be 1 fuel type at a time despite the ability to have multiple separate fuel rods inside of the reactor.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrfuel" />

### Control Rod

Restricts the amount of neutron flux that passes through it to other fuel rods, thereby limiting the reaction. Must be placed between two reactive blocks (two fuel rods or a fuel rod and a neutron reflector) in order to work. Lacking this block may lead to excessive reactivity and prevent the reactor from shutting down in an emergency.

Unlike the RBMK, all control rods operate in unison and cannot be individually controlled.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrcontrol" />

### Heat Exchanger

Transfers heat out from the reactors core for use by the coolant channels to heat the hull. Lacking a sufficient proportion of this block will inhibit the reactor's ability to move heat to the coolant channels, thus reducing efficiency and increasing the risk of a meltdown.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrheatex" />

### Coolant Channel

Transfers heat pulled from the core by heat exchangers to the hull to heat the cooling fluid of the reactor. Lacking a sufficient proportion this block will inhibit the cooling fluids ability to fully utilize the heat the reactor generates, thus reducing efficiency and increasing the risk of a meltdown.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrchannel" />

### Heatsink

Increases the maximum core temperature by 5%. PWRs are normally limited to a maximum core heat capacity - thereby capping their heat generation. Heatsinks allow for the creation of extremely powerful (and hot) designs that would result in meltdown otherwise. However, they reduce the effect of heat exchangers and coolant channels.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrheatsink" />

### Neutron Source

Provides a constant flux level inside of the reactor to initiate a reaction. Quantity and use may vary based upon reactor design but broadly PWRs do not need more than one. The flux production of a single neutron source will not heat the reactor sufficiently to cause a meltdown if not cooled meaning that a reactor can be safely shutdown.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrneutronsource" />

### Neutron Reflector

Valid casing block that reflects incoming neutrons back to their origin. Useful for reducing lost neutron flux on the outside of the reactor or for increasing reactivity inside of the reactor without needing to fill more fuel rods.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrreflector" />

<MachineRecipe id="hbm:assembly_machine/pwrreflectoralt" />

### Pressure Vessel

Valid casing block that has no other function but to enclose the reactor. Blocks neutron radiation.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrcasing" />

### Access Port

Valid casing block that allows for access to the reactor's fluid and item input/output. Each port can serve as many functions as can be attached to it with current options including:

- Inserting fuel.
- Extracting spent fuel.
- Inserting cooling fluid
- Extracting hot cooling fluid.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrcasing" />

### Controller

Valid casing block of which only one can exist in a reactors casing in a single reactor. Necessary for assembly of the reactor. Allows for access to the PWR GUI which displays things such as current flux, core heat, hull heat, fuel depletion amount, control rod extension, and various manual IO functions.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/pwrcontroller" />

## Construction

<WikiImage file="RnVja2VkX3VwX1BXUi5wbmc" />

Two valid operational interlocking ring shaped PWRs

The PWR is fully modular and has no single set design with the only requirements for a valid reactor being:

1. All internal blocks (fuel rods, control rods, coolant channels, heat exchangers, neutron sources) must be entirely enclosed by a shell of casing blocks (neutron reflectors, pressure vessels, access ports, controller).
2. Must have only a single controller block in the casing as any other controller block in a reactor besides from the first will not act as a valid casing block.
3. Must have a single fuel rod and a single neutron source. The neutron source's position in the reactor does not matter and does not need to be adjacent to a fuel rod to operate.

With these requirements met at the absolute minimum, the reactor will assemble but will not operate as the fuel rod does not have a neutron reflector or other fuel rod to react with. Additionally, it does not have the necessary blocks to transfer heat away from the fuel rods, meaning that the reactor will build up heat until melting down. As such, the recommended requirements for a fully functional PWR are:

1. Fuel rods arranged in such a way that there are other fuel rods or neutron reflectors in the 6 cardinal directions surrounding it.
2. Access ports for pulling hot cooling fluid out of the reactor for use in an external heat exchanging heater and putting spent cooling fluid back into the reactor for reheating.
3. Heat exchangers and coolant channels to transfer heat from the core to the cooling fluid. The position of heat exchangers and coolant channels in relation to the fuel rods and each other inside of the reactor does not matter. Additionally, reactors typically require far more coolant tubes than heat exchangers to operate effectively.
4. Control rods placed between cardinally adjacent fuel rods or a neutron reflector and a fuel rod to moderate their reaction to allow for reactor shutdown or use of higher power fuels without meltdown.
5. Sufficient quantity of cooling fluid inside of the reactor, usually in the range of 10,000 mB to 30,000 mB depending on the amount of heat generated.
6. Optionally, heatsinks can be used to prevent meltdowns in reactors with high heat generation. To maintain the same level of cooling in the reactor, more heat exchangers and coolant channels are needed for each heatsink; every 4 heatsinks can be treated as 1 fuel rod.

To complete construction, right click the controller and the PWR will assemble itself (indicated by the casing blocks besides from the controller turning into PWR blocks). Any issues will be highlighted in red with text describing the issue.

## User Interface

<WikiImage file="UFdSX0dVSV9udW1iZXJlZC5wbmc" />

PWR GUI with important areas highlighted in blue and numbered.

The GUI for the PWR is accessed by interacting with the controller and shows all needed information about the reactor's operation.

1. **Cold Cooling Fluid Buffer**. Contains up to 128,000 mB of a specified cooling fluid which will be heated by the reactors hull temperature.
2. **Hot Cooling Fluid Buffer**. Contains up to 128,000 mB of a specified cooling fluid that has been heated by the reactor.
3. **Fluid Identifier**. Specifies the type of cooling fluid the reactor will use. Must be a valid cooling fluid.
4. **Fuel Input**. Used to place fuel inside the reactor. Will automatically place fuel in empty fuel rods when available. Will only accept fuel of the type that is already inside of the reactor or any if the reactor is empty.
5. **Fuel Type/Count**. Displays the icon of the current type of fuel in the reactor as well as the quantity of fuel rods in the reactor that have a piece of fuel inside of them.
6. **Depletion Progress**. Displays the amount the that the current piece of fuel has been depleted with the arrow filling with white until completely full.
7. **Spent Fuel Output**. Automatically receives hot spent fuel from the reactor for extraction.
8. **Control Rod Extension**. Amount the control rods are removed from the reactor with 0 indicating full insertion and 100 indicating full removal. Takes in numerical input when selected to specify an amount of control rod extension.
9. **Control Rod Set**. Sets the control rods to move towards the amount of extension specified in 8.
10. **Heat Warning**. Glows an ominous yellow and orange if the reactor is above 80% of its heat capacity. Does nothing otherwise.
11. **Core Heat**. Displays the current core heat with a visual dial and a precise numerical display when hovered over. Base capacity of 10,000,000 TU
12. **Hull Heat**. Displays the current hull heat with a visual dial and a precise numerical display when hovered over. Maximum capacity of 10,000,000 TU
13. **Total Flux**. Displays the amount of flux that is currently occurring between fuel rods and reflectors in the reactor.

## General Operation

### Fuel

Fuel is inserted into the reactor through the GUI or access ports and decays at a rate specified by the amount of flux that the reactor is currently producing. Any fuels added to the fuel input slot will be automatically added to the reactor if any space is available, meaning that adding a stack of fuel at a time may lead to a rapid uncontrolled rise in reactivity. The amount of space available depends on the number of fuel rods currently present in the reactor with a fuller reactor leading to a greater amount of flux produced. Different fuels cannot be mixed unlike other reactors such as the RBMK, so arrangements featuring low enriched fuels with highly enriched driver fuels are impossible. Fuel cannot be removed from the reactor once inserted and fuel reactivity drops greatly as fewer fuel rods are occupied, resulting in the last few fuel rods inside of a reactor taking an exponentially longer amount of time to fully deplete which makes the full shutdown of a reactor difficult. This issue can be "resolved" by simply breaking the controller block but this also voids all currently present cooling fluid and stored fuel so it should only be used for disassembly.

### Cooling

Cooling is performed passively by the reactor by pushing and pulling to and from internal buffers for hot and cold cooling fluid. Fluid can only be added to and removed from the PWR by fluid ducts attached to access ports. During operation, the amount of cooling fluid that is present in the cooling fluid buffer will not affect how efficiently the reactor cools itself with the only requirement being that enough cooling fluid is left inside the reactor such that it can fully cool itself every tick. The amount used each tick varies based upon the heat production of the reactor so testing is highly recommended for operation to ensure that the quantity of cooling fluid in the buffer is sufficient. This is especially important because due to how fluids are handled in this mod as there will always be a certain quantity of fluid in the heat exchanging heater each tick. This means that a reactor can potentially lose all of its cooling fluid on every other tick which will result in a rapid meltdown due to the 20 ticks per second update rate of Minecraft.

Any fluid with the tag **\[PWR Coolant\]** in its extended tooltip can be used as a cooling fluid with some providing different benefits over others such as increasing the amount of flux produced in the core and/or being better at absorbing and transferring heat.

#### Cooling Fluid Types

- [Coolant](../fluids/coolant.md)
- [MUG Root Beer](../fluids/mug-root-beer.md)
- [Heavy Water](../fluids/heavy-water.md)
- [Liquid Sodium](../fluids/liquid-sodium.md)
- [Liquid Thorium Salt](../fluids/liquid-thorium-salt.md)

## Pros and Cons

<WikiImage file="UFdSX01lbHRkb3duLnBuZw" />

A PWR after melting down, showcasing the relatively small amount of nearby block damage.

**Pros**

- Incredibly safe once the flux level has reached an equilibrium.
- Far fewer variables to keep track of at any given moment, making it more friendly for new players to use.
- 100% modular, allowing for a wide variety of designs to fit various purposes.
- No xenon poisoning at low operating temperatures allows it to run at incredibly low powers reliably.
- The shell can be of any shape as long as it fully encloses the interior, meaning that it can be constructed to fit in a variety of spaces.
- Safest meltdown out of all fission reactors, coming solely in the form of corium dripping down from the reactor and radiation being spread around with little block damage and no debris.
- Refueling and processing of spent fuel can be easily automated with conveyors and access ports.
- Simple waste processing chain that does not require SILEX or waste barrels to fully utilize.
- Does not require the inclusion of a neutron source fuel rod or self igniting fuel in order to start its reaction unlike the RBMK.
- 3D design allows for highly vertical reactors which allows for large reactors to be contained in a smaller amount of chunks, reducing performance load in games with chunk loading.
- Heat exchanging heaters are naturally self balancing such that even if not given a machine to transfer its heat to, it will build up heat and reach a point of equilibrium such that it dissipates enough heat to fully cool the reactor.

**Neutral**

- Requires a separate heat exchanger and boiler setup in order to utilize the heated cooling fluid.
- Requires chunk loading of the chunk the controller is in, and in the four corners of a 5x5 square centered on the controller chunk, as well as the coolant and steam loops.
- Makes a nice noise.

**Cons**

- Significantly less efficient than the RBMK in terms of power generation potential.
- Expensive, though less so than the RBMK in terms of rare resources such as zirconium.
- More performant cooling fluids can be expensive, particularly liquid thorium salt which requires a separate enrichment process to be reused.
- 3D design can be more difficult than the 2D design of the RBMK.
- Fewer options for late game high power fuels compared to the RBMK (no balefire, flashgold, flashlead, or digamma fuel).
- More difficult to run on medium enriched fuels such as MEP, MEU, and MOX compared to the RBMK.
- Cannot be used to breed bismuth or to irradiate items.

## Trivia

- Despite the name, it is *technically not* a PWR, since the coolant in the cooling circuit doesn't necessarily have to be water.

  - Because of this, there was an unofficial competition to give the reactor a comically excessive acronym to fully capture its capabilities, but ultimately the name remained "PWR".
  - With the different possible coolant types, it could function as a [PHWR](https://en.wikipedia.org/wiki/Pressurized_heavy-water_reactor) (Pressurized [Heavy Water](../fluids/heavy-water.md) Reactor), [LMCR](https://en.wikipedia.org/wiki/Liquid_metal_cooled_reactor) (Liquid Metal Cooled Reactor), or even a [breeder reactor](https://en.wikipedia.org/wiki/Breeder_reactor).
  - Ironically, it *cannot* use plain light water as coolant.
- There is a **PWR printer** item that, when used on a controller, saves screenshots of each slice of the reactor into a folder called .minecraft/printer.

## Wiki attribution

[PWR](https://nucleartech.wiki/wiki/PWR) · [Revision 24441](https://nucleartech.wiki/w/index.php?oldid=24441) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=PWR&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Fucked up PWR.png](https://nucleartech.wiki/wiki/File:Fucked_up_PWR.png) · InstantNootles
- [PWR GUI numbered.png](https://nucleartech.wiki/wiki/File:PWR_GUI_numbered.png) · InstantNootles
- [PWR Meltdown.png](https://nucleartech.wiki/wiki/File:PWR_Meltdown.png) · InstantNootles
- [Normal PWR.png](https://nucleartech.wiki/wiki/File:Normal_PWR.png) · InstantNootles
