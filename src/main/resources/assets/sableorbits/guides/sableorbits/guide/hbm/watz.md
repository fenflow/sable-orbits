---
navigation:
  title: "Watz Power Plant"
  parent: sableorbits:hbm/index.md
  position: 690
item_ids:
  - hbm:struct_watz_core
  - hbm:watz_casing
  - hbm:watz_casing_tooled
  - hbm:watz_cooler
  - hbm:watz_element
  - hbm:watz_pellet_boron
  - hbm:watz_pellet_du
  - hbm:watz_pellet_hen
  - hbm:watz_pellet_hes
  - hbm:watz_pellet_lead
  - hbm:watz_pellet_les
  - hbm:watz_pellet_mep
  - hbm:watz_pellet_mes
  - hbm:watz_pellet_meu
  - hbm:watz_pellet_schrabidium
  - hbm:watz_pump
---

# Watz Power Plant

<WikiImage file="V2F0ei5wbmc" />

Watz power plant with a pressure pump on top of itself.

The **Watz Power Plant** is a fission based nuclear reactor that sits beyond the [RBMK](rbmk.md) and [PWR](pwr.md) in progression but before fusion. It is quite similar to the [ZIRNOX](zirnox.md) reactor in the sense that it is (mostly) a single assembled unit into which fuel is placed and then reacts as opposed to a modular design style of other reactors. As such, it is quite simple to operate and is easy to run but unlike the ZIRNOX, it is incredibly expensive to construct and also produces difficult to deal with waste products. As well as this, it produces very little power for its position in the game's progression and aggressively melts down if not dealt with properly, making it a poor choice for for power generation in most cases. The primary reason it is constructed is for the waste byproduct it produces, poisonous mud, which is necessary for the production of [CMB steel](cmb-steel.md), a progression essential component.

After construction, the Watz requires a pressure pump to be placed on top of itself, sufficient coolant in its internal buffers, and fuel pellets placed inside of its GUI to begin reacting. Due to it not boiling water directly, it requires a separate heat exchanging setup in order to boil water for power production. Compared to other reactors, it depletes fuel pellets incredibly slowly, making it a practical choice for a reactor on servers and nearly useless for the purpose of fuel breeding. Another useful feature of the Watz is that individual reactors can be stacked on top of each other and simultaneously activated and deactivated with a single pressure pump, meaning that large high output stacks of reactors can be easily controlled with a single signal.

Currently, the Watz reactor has a very limited selection of fuels with the majority of fuels being derived from [Schrabidium](schrabidium.md). The only non-Schrabidium fuels are [MEU](https://nucleartech.wiki/wiki/Uranium_Fuel), [MEP](https://nucleartech.wiki/wiki/Plutonium_Fuel), and [HEN](https://nucleartech.wiki/w/index.php?title=Neptunium_Fuel&action=edit&redlink=1). There are also absorber pellets which are designed to absorb radiation and deplete into useful isotopes and materials but due to the previously described slow rate of depletion, this is rarely ever practical compared to other types of reactors, the only main use for it then, being to increase the rate of production of poisonous mud to be processed into useful materials. A greater amount of absorbers, or more efficient absorbers will increase greatly the mud produced, while consuming the flux, based on its absorption function.

## Production

The Watz Powerplant multiblock needs the following blocks/items:

- 1x Watz Powerplant Core Component
- 26x Watz Reactor Supercoolers
- 36x Watz Reaction Chambers
- 48x Watz Reactor Stability Elements
- 1x Pneumatic Rivet Gun
- 192x [High-Speed Steel](high-speed-steel.md) Bolts

The blocks mentioned above can be crafted with the following recipes:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/watzcooler" />

Watz Reaction Chamber

<MachineRecipe id="hbm:assembly_machine/watzrod" />

Watz Reactor Stability Element

[Crafting Table](https://minecraft.wiki/w/Crafting_Table)

**Watz Powerplant Core Component**

<Recipe id="hbm:struct_watz_core" />

**Watz Pressure Pump**

<Recipe id="hbm:watz_pump" />

**Pneumatic Rivet Gun**

Used to rivet the *Watz Reactor Stability Elements* by right clicking while looking at one.

<Recipe id="hbm:boltgun" />

**High-Speed Steel Bolt**

act as ammo for the *Pneumatic Rivet Gun*, and it consumes 4 bolts per riveted block.

## GUI and Operation

<WikiImage file="V0FUWl9HVUkucG5n" />

Watz GUI with important areas highlighted in blue and numbered.

The GUI for the Watz reactor can be access by interacting with the machine at any point. In order to operate properly, it must have a Watz pressure pump placed on top of it, sufficient fuel inside of the reactor, cold coolant being pumped in through the top ports, and hot coolant and poisonous mud being pumped out through the bottom ports located underneath the reactor. The reactor will only operate when the pressure pump is supplied with a redstone signal. When operating, the GUI of the reactor will begin to turn red to indicate its current level of heat. This is purely visual and does not have any bearing on its operation.

1. **Fuel Pellet Assembly**. Contains the fuel pellets that react to produce heat in the reactor. Not locationally dependent like the ZIRNOX.
2. **Fluid Gauges**. Quantity of a certain type of fluid within the reactor out of 64,000mb. From left to right, each bar is for coolant, hot coolant, and poisonous mud respectively.
3. **Pellet Configuration Lock**. Enables and disables pellet configuration lock. When enabled, the current configuration of pellets in the reactor will be maintained when spent pellets are removed and new pellets are inserted automatically.
4. **Heat Gauge**. Displays the reactors current heat in TU visually as well as in numerical form when hovered over. A needle pointing to the end of the gauge does not indicate a maximum heat value or meltdown risk.
5. **Flux Value**. Displays the current amount of flux that the reactor is experiencing.

## Fuel Reprocessing

Depleted Watz pellets can either be removed manually from the GUI of the reactor or automatically by any kind of item extracting block, yielding a spent Watz pellet that is cold and non radioactive, making spent fuel reprocessing much easier with the Watz than with other reactors. After extraction, spent fuel pellets can then be sent to the [PUREX](purex.md) to produce useful materials such as technetium, bismuth, and [euphemium](euphemium.md). Despite producing useful byproducts, the sheer amount of time required to deplete a pellet combined with the fact that the Watz is so expensive to construct makes it not particularly useful as a breeding reactor.

## Meltdown

If the poisonous mud buffer reaches its maximum, the reactor will melt down and explode, irradiating a wide area around it and causing fallout to fall in a small area around it. As well as this, it will spew poisonous mud in a very wide area which will then corrode any blocks that it comes in contact with, similar to [corium](../fluids/corium.md). As such, the Watz reactor has one of the most damaging meltdowns out of all of the fission reactors available if not properly contained.

## Pros and Cons

**Pros**

- Can be stacked on top of each other for simultaneous operation and activation.
- Simple to operate and cannot melt down if properly supplied.
- Has a cool model.

**Neutral**

- Requires a separate heat exchanging setup to utilize the hot coolant produced.
- Depletes fuel so slowly that waste processing is not an issue but also renders it useless for breeding.

**Cons**

- By far the least efficient late-game fission reactors in the mod, having an ideal power production potential in the ballpark of the [ZIRNOX](zirnox.md), the earliest nuclear power reactor.
- Incredibly expensive, requiring late middle game resources and large amounts of difficult to manufacture resources to build even a single one of.
- Low power output, being barely above 5 MHE/s even on the most powerful fuel type possible.
- Has an aggressive meltdown that can destroy large areas easily and be a pain to clean up if not properly contained.
- Waste liquid builds up incredibly quickly (nearly 3,000 mB/s on high power fuels) and must be solidified in order to be disposed of.

## Trivia

- Based loosely upon the real life [pebble bed reactor](https://en.wikipedia.org/wiki/Pebble-bed_reactor) design which uses a chamber of pellets enclosed in graphite to operate, but unlike the Watz, they use gas to cool themselves rather than liquid.
- [Beryllium](beryllium.md) and [desh](desh.md) moderator pellets from the old version were the only ones not to be included with equivalents in the current one.

## Wiki attribution

[Watz Power Plant](https://nucleartech.wiki/wiki/Watz_Power_Plant) · [Revision 24435](https://nucleartech.wiki/w/index.php?oldid=24435) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Watz_Power_Plant&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Watz.png](https://nucleartech.wiki/wiki/File:Watz.png) · InstantNootles
- [WATZ GUI.png](https://nucleartech.wiki/wiki/File:WATZ_GUI.png) · InstantNootles
