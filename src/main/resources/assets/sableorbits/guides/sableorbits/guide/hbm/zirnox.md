---
navigation:
  title: "ZIRNOX"
  parent: sableorbits:hbm/index.md
  position: 300
item_ids:
  - hbm:machine_zirnox
  - hbm:rod_zirnox_empty
  - hbm:rod_zirnox_les_fuel
  - hbm:rod_zirnox_lithium_fuel
  - hbm:rod_zirnox_mox_fuel
  - hbm:rod_zirnox_natural_uranium_fuel
  - hbm:rod_zirnox_plutonium_fuel
  - hbm:rod_zirnox_th232_fuel
  - hbm:rod_zirnox_thorium_fuel
  - hbm:rod_zirnox_tritium
  - hbm:rod_zirnox_u233_fuel
  - hbm:rod_zirnox_u235_fuel
  - hbm:rod_zirnox_uranium_fuel
  - hbm:rod_zirnox_zfb_mox_fuel
---

# ZIRNOX

| ZIRNOX |  |
| --- | --- |
| <WikiCellImage file="Wmlybm94LnBuZw" width="96" height="99" /> ZIRNOX Reactor. The fluid in/output ports can be found on the sides. |  |
| Information |  |
| Category | [Nuclear reactor](https://nucleartech.wiki/wiki/Reactors) |
| Dimensions | TBA |
| Progression Tier | [Nuclear age](reactors.md) |
| Relative Effort | Low |
| Requires Coolant | Yes |
| Modular | No |

The **ZIRNOX** GCR ([gas-cooled reactor](https://en.wikipedia.org/wiki/Gas-cooled_reactor)) is a nuclear reactor that is generally the first reactor that the majority of players will be able to construct in a world due to its low cost and minimal supporting components. Unlike the  [RBMK](rbmk.md) and the  [PWR](pwr.md), the ZIRNOX is a single, fully assembled machine with a fixed capacity that cannot be extended or modified in a modular fashion like other reactors. As such, it is generally much safer to use and simpler to set up as the player cannot make mistakes in constructing the reactor itself. As well as this, it has a very low power output and very simple operation that only requires a small amount of resources and planning to make completely sustainable. Because of all of these factors, it is generally seen as the best reactor for new players to operate despite its low power output and high fuel consumption.

After construction, the ZIRNOX only requires relatively cheap and reusable zirconium fuel rods to house fuel as well as a small amount of CO2 and water to fill it's internal tanks. It can run on [industrial steam turbines](steam-turbines.md) and a single steam condenser on lower power fuels. This makes the reactor even simpler to construct as it requires very little infrastructure to cool and spent fuel can be easily removed with a conveyor extractor and routed into a spent fuel processing chain. In addition to this, it can run well on  [natural uranium](uranium.md) fuel, bypassing the need for an expensive uranium processing chain and making it work very well as a breeding reactor.

It is possible to run the ZIRNOX on more powerful fuels, but its power output will always be limited by the maximum allowed pressure and temperature of the reactor, meaning that it has a hard cap to the amount of power that it can produce and amount of fuel it can breed. As such, most players will quickly move onto stronger, more efficient reactors after they exceed the power production capabilities of the ZIRNOX with it being relegated to the role of fuel breeding for isotopes such as  [plutonium-239](plutonium-239.md) and  [plutonium-238](plutonium-238.md) or  [uranium-233](uranium-233.md) or for the direct breeding of things such as  [tritium](../fluids/tritium.md) or [thorium fuel](https://nucleartech.wiki/wiki/Thorium_Fuel). Many of the isotopes that the ZIRNOX produces are useful for nuclear weapons or for fuels that can be used in a PWR or RBMK, meaning that it is usually best to continue using the ZIRNOX as a dedicated breeding reactor to supply stronger reactors with fissile material.

## Crafting

The ZIRNOX can be made in an [assembly machine](assembly.md) with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/cirnox" />

## GUI and Operation

<WikiImage file="WklSTk9YX0dVSS5wbmc" />

ZIRNOX GUI with important areas highlighted in blue and numbered.

The GUI for the ZIRNOX reactor can be accessed by interacting with the machine at any point and shows all needed information about the reactor's operation and all controls necessary for its operation.

1. **Fuel Rod Assembly**. Contains the fuel rods that react to produce heat within the reactor. Fuel rods with greater amounts of other fuel rods near them will react faster than rods with lesser amounts of other fuel rods near them, meaning that fuel rods placed in the center of a full reactor will deplete faster than fuel rods around the edges. This property does not apply to breeding rods.
2. **Control Rod Button**. Extends or retracts the reactor's control rods which disables or enables the reactor entirely. Functionally an of/off button.
3. **Temperature Gauge**. Displays the reactors current temperature visually as well as in numerical form when hovered over. Temperatures at or above 800°C will cause the reactor to immediately melt down, also indicated by the temperature gauge dial reaching the end of its display.
4. **Pressure Gauge**. Displays the reactor's current pressure in the same way the temperature gauge displays temperature. Pressures at or above 30 BAR will cause the reactor to immediately melt down, also indicated by the pressure gauge dial reaching the end of its display.
5. **Pressure Relief Valve**. Allows for 1,000 mB of CO2 to be vented out of the reactor to reduce pressure.
6. **CO2 Gauge**. Quantity of CO2 present in the reactor out of 16,000 mB. Most fuels operate with maximum efficiency with 14000 mB CO2.
7. **Steam Gauge**. Quantity of super dense steam present in the reactor out of 8,000 mB.
8. **Water Gauge**. Quantity of water present in the reactor out of 32,000 mB.
9. **CO2 Input**. Allows CO2 to be input into the reactor through fluid containers.
10. **Water Input**. Allows water to be input into the reactor through fluid containers.

## Fuel Reprocessing

*See: [Guide: Recycling Depleted Fuel](spent-fuel.md) for more information*

Depleted ZIRNOX fuel can either be removed manually from the GUI or the reactor or automatically by any kind of item extracting block, yielding a spent nuclear fuel rod. The spent fuel can then be extracted from the fuel rod, yielding two pieces of hot spent fuel and the original ZIRNOX rod assembly. This hot fuel then must be cooled down in a [spent fuel pool drum](spent-fuel-pool-drum.md) before it can be processed into its constituent isotopes in a  [PUREX](purex.md). Spent ZIRNOX fuels can provide a variety of very useful and progression necessary isotopes with  [technetium](technetium-99.md) being one of the most important as it is essential for the production of  [technetium steel](technetium-steel.md), a material that is useful for creating powerful machinery and tools. All uranium fuels aside from natural uranium, MOX, plutonium, and ZFB MOX fuel will yield technetium when their depleted products are processed, meaning that a variety of arrangements of fuels can yield useful products.

Depleted fuel and fuel rods are highly radioactive and also pyrophoric, meaning that contact with them without strong protection can result in rapid injury and/or death. As such, it is recommended to set up an autonomous handling chain to deal with the waste with [conveyor belts](automation.md) and [auto crafters](autocrafting.md), though a good [hazmat suit](https://nucleartech.wiki/wiki/Armors#Vanilla-Like_Armors), a pair of  [tungsten reachers](tungsten-reacher.md), a decontaminator, and some fast crafting may work well enough in a pinch.

## Meltdown

*Recommended Page: [Guide: Material Safety](protection.md)*

<WikiImage file="Wmlybm94X0V4cGxvZGVkX05ldy5wbmc" />

What remains of a ZIRNOX Reactor after meltdown.

The little black particles around the reactor is the meltdown gas, which is the cause of the  [fallout](fallout.md). If either the temperature gauge or the pressure gauge reaches their maximum value, the reactor will violently explode, destroying blocks around it and spewing highly radioactive debris in a wide area that must be picked up manually and either destroyed or processed back into resources so that they do not further contaminate the environment. In addition to this, it will spew radioactive gasses in a wide area and spread radiation into surrounding chunks. The destroyed reactor itself will constantly emit radioactive gas until it is removed, meaning that the reactor must eventually be destroyed to fully clean up the meltdown event.

Fallout can be useful for obtaining rare isotopes but its uses are so limited and it produces so little that it isn't worth it to leave a melted down reactor to obtain infinite fallout.

## Zirnox Efficiency Table

*All tables were created using a setup with three (3) [industrial steam turbines](steam-turbines.md), and with only a single type of fuel, to mimic a fully automated Zirnox.*

*The energy produced by a Zirnox can be higher with mixed fuel types, but will be more risky to automate.*

If a cell is missing, it means that the reactor *will not be stable* with that amount of CO2 and will eventually meltdown. The highlighted cell shows the optimal power output.

Peak ZIRNOX Power Generation

| Fuel | kHE/s generated per 1000 mB of CO2 |  |  |  |  |  |  |  |  |  |  |  |  |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
|  | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14 | 15 | 16 |
| Natural Uranium | 199.92 | 214.20 | 228.48 | 242.76 | 249.90 | 257.04 | 264.18 | 271.32 | 278.46 | 278.46 | 285.60 | 264.18 | 249.90 |
| Uranium Fuel |  |  | 321.30 | 342.72 | 357.00 | 371.28 | 385.56 | 399.84 | 406.98 | 414.12 | 421.26 | 399.84 | 385.56 |
| Thorium Fuel |  | 264.18 | 278.46 | 292.74 | 307.02 | 321.30 | 328.44 | 335.58 | 342.72 | 349.86 | 357.00 | 342.72 | 321.30 |
| MOX Fuel |  |  |  |  |  | 485.52 | 506.94 | 521.22 | 542.64 | 556.92 | 564.06 | 542.64 |  |
| Plutonium Fuel |  |  |  |  | 428.40 | 442.68 | 464.10 | 478.38 | 492.66 | 499.80 | 514.08 | 485.52 | 464.10 |
| Uranium-233 |  |  |  |  |  |  |  |  | 649.74 |  |  |  |  |
| Uranium-235 |  |  |  |  |  |  | 549.78 | 571.20 | 585.48 | 599.76 | 621.18 |  |  |
| ZFB Fuel | 221.34 | 242.76 | 257.04 | 271.32 | 278.46 | 292.74 | 299.88 | 307.02 | 314.16 | 314.16 | 321.30 | 307.02 | 285.60 |
| LES Fuel | It is not possible to run a ZIRNOX fully loaded with LES without it [melting down](https://nucleartech.wiki/wiki/Meltdown). |  |  |  |  |  |  |  |  |  |  |  |  |

## Pros and Cons

**Pros**

- Very cheap to construct all of the necessary infrastructure to run.
- Incredibly simple to operate.
- Can rapidly yield many useful isotopes from common materials, with the most notable one being [technetium-99](technetium-99.md).
- Can run on cheap unenriched fuels.

**Neutral**

- Outputs super dense steam which lowers the amount of cooling infrastructure needed but increases the number of turbines required.

**Cons**

- Incredibly low power output, maxing out below 700 kHE/s.
- Rapidly depletes fuel, consuming many times more units of fuel materials per unit of power produced than equivalently powerful RBMKs or PWRs.
- Very few options for powerful fuels.
- Cannot be used to breed  [bismuth](bismuth.md).

## Trivia

- The ZIRNOX is inspired by the British [Magnox GCR](https://en.wikipedia.org/wiki/Magnox), which functions effectively the same way.

  - The only difference being that the Magnox used a Magnesium-Aluminum fuel rod cladding and the ZIRNOX uses a Zirconium-Beryllium cladding, hence the names.
- Its usefulness for breeding weapons grade and reactor grade fuels is also accurate to real life Magnox reactors.
- It is often called the CIRNOX as a reference to [Cirno](https://en.touhouwiki.net/wiki/Cirno) from the Touhou project

## History

- [1.0.27\_X5842](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5842)

  - Added [RoR](radio-controls.md) integration allowing to select a monitor slot, which can provide values about the rod's type and depletion value.

- [1.0.27\_X5751](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5751)

  - Increased the base steam production per consumed heat by 50%.

- [1.0.27\_X5714](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5714)

  - Now tilts in [528 Mode](https://nucleartech.wiki/wiki/528_Mode) if the gravity config is enabled.

- [1.0.27\_X5842](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5842)

  - Now can be toggled by supplying [redstone](https://minecraft.wiki/w/Redstone) to one of its ports.

- [1.0.27X4522](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4522)

  - Fuel rods now show their depletion in the tooltip.

- [1.0.27X4277](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4277)

  - Added zirconium fast breeder fuel.
  - Now has an IO port for items at the very top.
  - Increased the lifespan of most fuel rods.

- [1.0.27X4263](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4263)

  - Now can be extinguished with foam.
  - Added [Dyatlov instant meltdown applicator](dyatlov-instant-meltdown-applicator.md) support.

- [1.0.27X4277](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4277)

  - Now produces 5x more [steam](../fluids/steam.md).

- [1.0.27X4088](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4088)

  - Now uses [super dense steam](../fluids/steam.md#super-dense-steam).
  - Now passively cools at a low rate even if no coolant is present.

- [1.0.27X4053](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4053)

  - Introduced.

## Wiki attribution

[ZIRNOX](https://nucleartech.wiki/wiki/ZIRNOX) · [Revision 24890](https://nucleartech.wiki/w/index.php?oldid=24890) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=ZIRNOX&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Zirnox.png](https://nucleartech.wiki/wiki/File:Zirnox.png) · InstantNootles · CC BY-SA 4.0
- [ZIRNOX GUI.png](https://nucleartech.wiki/wiki/File:ZIRNOX_GUI.png) · InstantNootles
- [Zirnox Exploded New.png](https://nucleartech.wiki/wiki/File:Zirnox_Exploded_New.png) · Microwave
