---
navigation:
  title: "Fracking Tower"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:machine_fracking_tower
---

# Fracking Tower

<WikiImage file="TWFjaGluZV9GcmFja2luZ19Ub3dlci5wbmc" />

Fracking tower

The **Hydraulic Fracking Tower** is an oil extracting machine that is capable of extracting [crude oil](../fluids/crude-oil.md) from [bedrock oil](fracking-tower.md) deposits infinitely when provided with [fracking solution](../fluids/fracking-solution.md) and power. It is also capable of extracting crude oil from deposits at a 10x multiplier, but still requiring fracking solution to operate, which make this not usually preferred.

## Crafting

The hydraulic fracking tower can be made in an assembly machine with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/fracker" />

## Locating Bedrock Oil

<WikiImage file="QmVkcm9ja19vaWwucG5n" />

A Bedrock Oil Deposit.

Bedrock oil deposits are [crude oil](../fluids/crude-oil.md) deposits which can never be depleted. Deposits can be located by the presence of dead and oily dirt on the surface. A survey scanner or a [Neutrino Lens](armor-attachments.md) linked to a [satellite with a depth-resource scanning module](../space/satellites.md) may also be used to find these deposits.

## Usage

Once the hydraulic fracking tower drills to a bedrock or standard oil deposit and it is provided with fracking solution and power, it will begin to extract oil from the deposit.

The tower can be easily made self-sustaining via various methods to produce sulfur and petroleum gas. Notable methods of sulfur positive production include:

- [Coking](coker-unit.md)  [sour gas](../fluids/sour-gas.md) to produce sulfur.
- [Hydrotreating](hydrotreater.md) various products.
- [Refining](oil-refinery.md) regular  [crude oil](../fluids/crude-oil.md) for sulfuric byproduct

| Speed Upgrade Level | Overdrive Upgrade Level | Crude Oil Production / mB/s | Average Natural Gas Production / mB/s | Power Consumption / kHE/ s | Fracking Solution Consumption / mB/s |
| --- | --- | --- | --- | --- | --- |
| 0 | 0 | 100 | 60 | 100 | 10 |
| 1 | 0 | 150 | 90 | 125 | 15 |
| 2 | 0 | 200 | 120 | 150 | 20 |
| 3 | 0 | 400 | 240 | 175 | 40 |
| 3 | 1 | 1,000 | 600 | 350 | 100 |
| 3 | 2 | 2,000 | 1200 | 525 | 200 |
| 3 | 3 | 2,000 | 1200 | 700 | 200 |

Note that in the above table, speed 3 overdrive 3 does not yield more crude oil per second than speed 3 overdrive 2. This is because at the latter upgrade level, the fracking tower reaches a rate of oil extraction of once per tick and thus cannot extract any faster.

## Pollution

Every time oil is extracted, a grass, stone, or dirt block that is exposed to the sky is selected by a normal distribution and converted into a dead or oily version of itself. These block variations can support mustard willows but will kill any other plants on them and are affected by gravity like sand or gravel.

The normal distribution that is used to calculate which blocks are chosen uses a standard deviation of 75, meaning that 68.26% of affected blocks will be within a 75 radius circle around the tower, 95.44% will be in a 150 radius circle, and 99.72% will be in a 225 radius circle. Effectively, this means that the fracking tower by default has a pollution radius of 300 blocks after which point any polluted blocks will be extremely rare.

## Wiki attribution

[Fracking Tower](https://nucleartech.wiki/wiki/Fracking_Tower) · [Revision 23742](https://nucleartech.wiki/w/index.php?oldid=23742) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Fracking_Tower&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Bedrock oil.png](https://nucleartech.wiki/wiki/File:Bedrock_oil.png) · Sebnation76 · CC BY-SA 4.0
- [Machine Fracking Tower.png](https://nucleartech.wiki/wiki/File:Machine_Fracking_Tower.png) · UFFR
