---
navigation:
  title: "AUTOCAL"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:radio_autocal
---

# AUTOCAL

|  |  |
| --- | --- |
| <WikiCellImage file="T2lsX3JlZmluZXJ5X2J1cnN0X3JlbmRlci5wbmc" width="19" height="35" /> | **This page/section is severely lacking in information as it is unfinished.** Click here to help with its completion. |

| AUTOCAL |  |
| --- | --- |
| <WikiCellImage item="hbm:radio_autocal" /> |  |
| Information |  |
| Category | Utility |
| Dimensions | 1x1x2 |
| Progression Tier | [Earlygame](https://nucleartech.wiki/wiki/Earlygame) |
| Relative Effort | Medium |

The **AUTOCAL** or "Automatic calculator" is a machine that can parse and run MS-ES1 code to do math and interface with [Redstone-over-Radio](radio-controls.md) signals. The AUTOCAL is especially useful for communicating with and controlling [satellites](../space/satellites.md).

## Crafting

**Crafting Table**

## Usage

*Also see: [Guide: AUTOCAL Cheatsheet](https://nucleartech.wiki/wiki/Guide:_AUTOCAL_Cheatsheet)*

The AUTOCAL has six buttons in its user interface.

**ON/OFF** starts the program at the first line, or terminates the program immediately if it is running.

**Ignore Errors** allows the program to continue running even if it encounters an error.

**Automatic Reboot** forces the AUTOCAL to immediately restart the program if it ever terminates.

**Upload Program**: sends the script located in the file .minecraft/hbmComputerUpload/script.txt to the AUTOCAL.

**Open Program File**: opens the script.txt file as if it were being opened in a file explorer.

**Download Program**: deletes the script.txt file and replaces it with the program currently loaded to the AUTOCAL. As of version 1.0.27\_X5771 this button lacks functionality.

**Open Documentation**: opens the documenation markdown file for the AUTOCAL and MS-ES1 as if it were being opened in a file explorer.

## History

- [1.0.27\_X5844](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5844)

  - Upon erroring with error ignore enabled, AUTOCALs now save the error name to a variable called `last_error`.

- [1.0.27\_X5842](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5842)

  - AUTOCAL max buffer size and max stack size are now configurable via `/ntmserver`.

- [1.0.27\_X5771](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5771)

  - AUTOCAL's `first` and `last` instructions now support variable substitution

- [1.0.27\_X5751](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5751)

  - The AUTOCAL's buffer is now limited to 256 characters instead of being infinite.
  - Now can send [RoR](radio-controls.md) commands using calculated values directly without the use of `round` or `evalr`.
  - The AUTOCAL's script interpreter now runs **MS-ES v1.1**.

- [1.0.27\_X5714](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5714)

  - Introduced.

## Wiki attribution

[AUTOCAL](https://nucleartech.wiki/wiki/AUTOCAL) · [Revision 24895](https://nucleartech.wiki/w/index.php?oldid=24895) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=AUTOCAL&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block AUTOCAL.png](https://nucleartech.wiki/wiki/File:Block_AUTOCAL.png) · C2Games · CC BY-SA 4.0
- [Oil refinery burst render.png](https://nucleartech.wiki/wiki/File:Oil_refinery_burst_render.png) · UFFR
