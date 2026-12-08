---
navigation:
  title: "Cyclotron"
  parent: sableorbits:hbm/index.md
  position: 700
item_ids:
  - hbm:machine_cyclotron
---

# Cyclotron

|  |  |
| --- | --- |
| <WikiCellImage item="hbm:stone_keyhole" /> | **This page is lacking information about its topic, specifically *usage recipes*.** It should be refactored/updated as soon as possible to include all relevant information. Click here to do so. |

| Cyclotron |  |
| --- | --- |
| <WikiCellImage file="TWFjaGluZV9DeWNsb3Ryb24ucG5n" width="96" height="96" /> |  |
| Information |  |
| Category | Manufacturer |
| Dimensions | 5x5x3 |
| Consumption | **20.0 M[HE](power.md)/s** (1 MHE/t) |
| Buffers | Energy: **100.0 MHE** Water: **32,000 [mB](https://nucleartech.wiki/wiki/Units#Volume_%28mB%29)** Antimatter: **8,000 mB** |
| Progression Tier | [Nuclear age](reactors.md) |
| Relative Effort | Low |
| Requires Coolant | Yes |

The **Cyclotron** is a machine that bombards element powders with element boxes to get heavier elements. If not properly cooled it can cause a **catastrophic explosion** similar to a small nuclear explosion. It is akin to an advanced [breeding reactor](breeding-reactor-deprecated.md), but for elements and consumes an extreme amounts of energy. It can be used as a reliable, but expensive method of large-scale advanced material production.

It can also create  [antimatter](../fluids/antimatter.md) as a byproduct for certain operations, which makes it the only method of directly producing it until a full-sized Hadron-style [particle accelerator](particle-accelerator.md) is built.

## Crafting

The cyclotron is made in the [assembly machine](assembly.md) with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/cyclotron" />

## Usage

<WikiImage file="R1VJX0N5Y2xvdHJvbi5wbmc" />

The cyclotron GUI.

The compatible elements for boxes (bombardment "projectile" elements) are:  [lithium](lithium.md),  [beryllium](beryllium.md),  [carbon](coal.md),  [copper](copper.md), and  [plutonium](plutonium.md). They are made in the assembly machine by putting one powder of the respective element in. Almost all pure element powders can be used as "targets" for bombardment.

Many of the elements produced have very few uses, usually for  [nitanium](nitanium.md) production or being an intermediary step for another rare element, such as one of the [rare earth elements](rare-earth-elements.md) (usually for [desh](desh.md)) or trans-schrabidic ultra heavy elements, notably  [australium](australium.md).

The cyclotron can store up to 100 MHE and 32,000 mB of [water](../fluids/water.md). It is a power-intensive machine, consuming 20 MHE/s in operation. It also uses 500 mB/t of water by default, raising to 1000, 1500, and 2000 mB/t for the respective speed upgrades. By default, one operation takes 34.5 seconds. However, you can process up to 3 recipes in parallel for the same duration, water, and power consumption.

### Antimatter

[Antimatter](../fluids/antimatter.md) is produced as a byproduct of operation, heavier element boxes produce less antimatter. The cyclotron has 8,000 mB of internal storage for antimatter.

Respective outputs for each box:

- Plutonium: 100 mB
- Copper: 15 mB
- Carbon: 10 mB
- Beryllium: 25 mB
- Lithium: 50 mB

## Power Consumption

The cyclotron is the only machine where a speed upgrade does *not* increase power consumption and where a power saving upgrade does *not* decrease speed. The following calculator can be used to figure out how much energy the cyclotron consumes every operation with any combination of machine upgrades.

## Trivia

- After its rework, the cyclotron has fewer recipes than it did before.
- In reality, a cyclotron is a type of particle accelerator using a spiral-pattern varying electric field. The first known example of a cyclotron was created 1939 by Ernest Lawrence, for the Lawrence Berkeley National Laboratory. The first sample of synthetically-produced plutonium was synthesized using a cyclotron in 1941.
- The cyclotron appears to have 4 small tanks on its corners, presumably by the way they look: 2 for [antimatter](../fluids/antimatter.md) storage and 2 for [coolant](../fluids/coolant.md) storage.
- Each side has a different symbol on it, see the gallery.

  - The side with the "powder" symbol uses a silhouette of the powder texture used as a base for [energy powder](crafting-items.md), [nitanium](nitanium.md), [desh](desh.md), [spark](spark.md), and [thermonuclear ashes](balefire.md) instead of the typical powder texture for material powders.
  - Placing in thermonuclear ashes, the [book of boxcars](book-of-boxcars-black-book.md), a [Maskman coin](maskman-coin.md), and a diamond gavel in the respective slots activates an "enchanted" mode with a fancy render.

    - It was originally supposed to unlock special recipes, but it never got to that point.

## Gallery

- Side with a gavel silhouette, a diamond gavel.

  Side with a gavel silhouette, a diamond gavel.
- Side with a rectangle silhouette, the book of boxcars.

  Side with a rectangle silhouette, the [book of boxcars](book-of-boxcars-black-book.md).
- Side with a circle silhouette, a Maskman coin.

  Side with a circle silhouette, a [Maskman coin](maskman-coin.md).
- Side with a powder silhouette, thermonuclear ashes.

  Side with a powder silhouette, thermonuclear ashes.

## History

- [1.0.27\_X5663](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5663)

  - Can no longer produce [antischrabidium](../fluids/antischrabidium.md).

- [1.0.27\_X5572](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5572)

  - Now has a cheaper recipe.

- [1.0.27\_X4998](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4998)

  - Now uses [water](../fluids/water.md) instead of regular [coolant](../fluids/coolant.md).
  - Updated GUI.

- [1.0.27X4845](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4845)

  - [Efficiency upgrades](upgrades.md#types) now reduce the cyclotron's coolant demand.

- [1.0.27 X4706](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4760)

  - Now has three [automation](automation.md) ports on each side, corresponding with the colors of the three input pairs.

- [1.0.27X4333](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X4333)

  - Now has a recipe config.

- [1.0.27X3808](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3808)

  - Now requires [neodymium coils](neodymium.md).

- [1.0.27X3640](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3640)

  - Updated recipe.

- [1.0.27X3633](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3633)

  - Reworked.
  - No longer produces [power](power.md) but consumes it.
  - Recipes now always create [antimatter](../fluids/antimatter.md) as a byproduct.
  - The GUI now has an on/off button and features smart shift-click support.
  - Now supports [upgrades](upgrades.md) for speed and power consumption.
  - When out of coolant, the cyclotron will start an invisible overheat timer that will allow it to operate for an additional minute.

- [1.0.27X3365](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27X3365)

  - Decreased the amount of power generated.

- [1.0.25](https://www.curseforge.com/minecraft/mc-mods/hbms-nuclear-tech-mod/files/2437103)

  - Introduced.
  - A special generator that requires powder crates and coolant pellets. It can transmutate any element. It can also be used to create antimatter.

## Wiki attribution

[Cyclotron](https://nucleartech.wiki/wiki/Cyclotron) · [Revision 25339](https://nucleartech.wiki/w/index.php?oldid=25339) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Cyclotron&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Strange Stone.png](https://nucleartech.wiki/wiki/File:Block_Strange_Stone.png) · Mellow · CC BY-SA 4.0
- [Machine Cyclotron.png](https://nucleartech.wiki/wiki/File:Machine_Cyclotron.png) · Goob · CC BY-SA 4.0
- [GUI Cyclotron.png](https://nucleartech.wiki/wiki/File:GUI_Cyclotron.png) · Purpl3xity · CC BY-SA 4.0
