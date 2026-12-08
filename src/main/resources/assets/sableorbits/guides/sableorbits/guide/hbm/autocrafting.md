---
navigation:
  title: "Automatic Crafting Table"
  parent: sableorbits:hbm/index.md
  position: 430
item_ids:
  - hbm:machine_autocrafter
---

# Automatic Crafting Table

| Automatic Crafting Table |  |
| --- | --- |
| <WikiCellImage item="hbm:machine_autocrafter" /> |  |
| Information |  |
| Category | Utility |
| Dimensions | 1x1x1 |
| Consumption | **100 HEs per operation** |
| Progression Tier | [Earlygame](https://nucleartech.wiki/wiki/Earlygame) |
| Relative Effort | Low |

The **Automatic Crafting Table** is a cheap, powered machine that performs crafting operations automatically.

## Crafting

<Recipe id="hbm:machine_autocrafter" />

## Usage

The recipe is set by placing ingredients into the blue crafting grid according to the desired recipe. When items are input by inserted funnels or other [automation](automation.md), they go into the gray crafting grid and will be consumed, with the product appearing in the gray output slot. It consumes 100 [HE](power.md) per operation, and performs one operation per tick. For 3x3 and 2x2 crafts where the ingredients are all the same item, see the [combinator funnel](combinator-funnel.md).

## History

- [1.0.27\_X5425](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5425)

  - Now correctly supports [RBMK](rbmk.md) fuel of one type of any depletion level, yielding the correct recycling pellets.

- [1.0.27\_X5313](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5313)

  - [Pneumatic tubes](automation.md) now have a special case when supplying automatic crafting tables, they will only send single items since larger stacks are not accepted.

- [1.0.27\_X5771](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5771)

  - Inputs are now limited to 4 items per slot.
  - Now can receive stacked items again if they do not exceed the 4 item threshold (except for items with containers).

- [1.0.27\_X5027](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5027)

  - Now no longer accepts stacks with a stack size higher than 1 via [automation](automation.md). Items will still accumulate and form stacks inside the it, however inserters/hoppers may not transfer larger stacks in a single operation.

- [1.0.27\_X4980](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X4980)

  - Now uses [vacuum tubes](electronics.md) instead of [microchips](electronics.md).

- [1.0.27X4251](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/MEMEPACK-9) MEMEPACK-9

  - Introduced.

## Wiki attribution

[Automatic Crafting Table](https://nucleartech.wiki/wiki/Automatic_Crafting_Table) · [Revision 24898](https://nucleartech.wiki/w/index.php?oldid=24898) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Automatic_Crafting_Table&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Automatic Crafting Table.png](https://nucleartech.wiki/wiki/File:Block_Automatic_Crafting_Table.png) · IdkAName · CC BY-SA 4.0
