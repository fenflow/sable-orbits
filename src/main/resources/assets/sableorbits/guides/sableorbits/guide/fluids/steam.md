---
navigation:
  title: "Steam"
  parent: sableorbits:fluids/index.md
  position: 1280
---

# Steam

| Steam |  |
| --- | --- |
| <WikiCellImage file="U2xvdF9TdGVhbS5wbmc" width="20" height="20" /> |  |
| Properties |  |
| Type | Gas |
| Difficulty of Production | Easy |
| Exists in Reality | Yes |
| Can Be Placed | No |
| Temperature | 100°C |
| Renewable? | Yes |
| Tooltip |  |
| Steam 100°C Thermal capacity: 2 TU per 10mB \[Boilable\] Efficiency 100% \[Heatable\] Efficiency 25% Thermal capacity: 200 TU per 100mB \[Turbine Steam\] Efficiency 100% \[Coolable\] Efficiency 50% \[Gaseous\] \[Ignored by siphon\] Hbm's Nuclear Tech |  |

**Steam** is a **[gas](https://nucleartech.wiki/wiki/Category:Gases)** that can be obtained by boiling [water](water.md). It can be used for [power generation,](../hbm/steam-turbines.md) as well as some chemical processes (notably [oil cracking](cracked-oil.md)).

Higher densities of steam in the [RBMK](../hbm/rbmk.md) will produce more power, up to a 25% bonus at Ultra Dense Steam. Each steam variant is denser than the one before it by 10 times, except for low pressure steam which is 100 times less dense than standard steam.

## Production

- Steam is generated from multiple sources, including [boilers](../hbm/steam.md) and [RBMK steam columns](../hbm/rbmk.md), and can be produced with varying levels of compression.

- When 1mB of water receives 200TU of heat energy, it turns into 100mB of steam.

## Uses

- Apart from its uses in power production, steam is a vital part of [hydrocarbon cracking](../hbm/catalytic-cracking-tower.md).
- Higher levels of dense steam can be stepped down into less dense variants by piping it through a [steam turbine](https://nucleartech.wiki/wiki/Steam_Turbine), [industrial steam turbine](../hbm/steam-turbines.md), or [leviathan steam turbine](../hbm/steam-turbines.md), producing power and increasing the volume of steam by 10x for each stage. The final stage after all the useful energy has been extracted is low-pressure steam, which must be condensed back into [water](water.md) in a [cooling tower](../hbm/cooling-towers-and-condenser.md) or similar.

## Types of Steam

| Dense Steam |  |
| --- | --- |
| <WikiCellImage file="U2xvdF9EZW5zZV9TdGVhbS5wbmc" width="20" height="20" /> |  |
| Properties |  |
| Can Be Placed | No |
| Temperature | 300°C |
| Tooltip |  |
| Dense Steam 300°C Thermal capacity: 18 TU per 10mB \[Boilable\] Efficiency 100% \[Heatable\] Efficiency 25% Thermal capacity: 2 TU per 1mB \[Turbine Steam\] Efficiency 100% \[Coolable\] Efficiency 50% \[Gaseous\] \[Ignored by siphon\] Hbm's Nuclear Tech |  |

### Dense Steam

By applying 2TU of heat energy to 10mB of steam, it will turn into 1mB of dense steam, and increase in temperature to 300°C.

| Super Dense Steam |  |
| --- | --- |
| <WikiCellImage file="U2xvdF9TdXBlcl9EZW5zZV9TdGVhbS5wbmc" width="20" height="20" /> |  |
| Properties |  |
| Temperature | 450°C |
| Tooltip |  |
| Super Dense Steam 450°C Thermal capacity: 120 TU per 10mB \[Boilable\] Efficiency 100% \[Heatable\] Efficiency 25% Thermal capacity: 18 TU per 1mB \[Turbine Steam\] Efficiency 100% \[Coolable\] Efficiency 50% \[Gaseous\] \[Ignored by siphon\] Hbm's Nuclear Tech |  |

### Super Dense Steam

By applying 18TU more heat energy to 10mB of dense steam, it will turn into 1mB of super dense steam, increasing in temperature yet again to 450°C. This is the steam stage output by the [ZIRNOX](../hbm/zirnox.md) and [Fusion boiler](https://nucleartech.wiki/w/index.php?title=Fusion_boiler&action=edit&redlink=1), which can't be modified. This means that to return water back to one of these reactors for a closed loop, you'll require 3 steam turbines and one condenser.

| Ultra Dense Steam |  |
| --- | --- |
| <WikiCellImage file="U2xvdF9VbHRyYV9EZW5zZV9TdGVhbS5wbmc" width="20" height="20" /> |  |
| Properties |  |
| Temperature | 600°C |
| Tooltip |  |
| Ultra Dense Steam 600°C Thermal capacity: 120 TU per 1mB \[Turbine Steam\] Efficiency 100% \[Coolable\] Efficiency 50% \[Gaseous\] \[Ignored by siphon\] Hbm's Nuclear Tech |  |

### Ultra Dense Steam

The final and densest steam stage, which can be reached by applying 120TU of heat energy to 10mB of super dense steam, producing 1mB of ultra dense steam.

| Low-Pressure Steam |  |
| --- | --- |
| <WikiCellImage file="U2xvdF9Mb3ctUHJlc3N1cmVfU3RlYW0ucG5n" width="20" height="20" /> |  |
| Properties |  |
| Can Be Placed | No |
| Temperature | ~20°C |
| Tooltip |  |
| Low-Pressure Steam \[Gaseous\] Hbm's Nuclear Tech |  |

### Low-Pressure Steam

Low-pressure steam is created as an output product when standard steam is fed into a turbine. This steam type cannot be used to generate power, and instead needs to be cooled in a [cooling tower or steam condenser.](../hbm/cooling-towers-and-condenser.md) This will output water at a 1 to 1 ratio, allowing for a closed loop where the recycled water is fed back into a boiler.

## Trivia

- Ultra dense steam, along with the other densities were added due to the second iteration of the fusion reactor making too much steam to fit inside its internal tank.
- In older versions of NTM, after the steam densities were added, lower steam densities in the old Nuclear Reactor would produce exponentionally less energy.
- Low pressure steam was added after steam because cooling towers look cool.

## Wiki attribution

[Steam](https://nucleartech.wiki/wiki/Steam) · [Revision 17825](https://nucleartech.wiki/w/index.php?oldid=17825) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Steam&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Slot Steam.png](https://nucleartech.wiki/wiki/File:Slot_Steam.png) · Mellow · CC BY-SA 4.0
- [Slot Dense Steam.png](https://nucleartech.wiki/wiki/File:Slot_Dense_Steam.png) · Mellow · CC BY-SA 4.0
- [Slot Super Dense Steam.png](https://nucleartech.wiki/wiki/File:Slot_Super_Dense_Steam.png) · Mellow · CC BY-SA 4.0
- [Slot Ultra Dense Steam.png](https://nucleartech.wiki/wiki/File:Slot_Ultra_Dense_Steam.png) · Mellow · CC BY-SA 4.0
- [Slot Low-Pressure Steam.png](https://nucleartech.wiki/wiki/File:Slot_Low-Pressure_Steam.png) · Mellow · CC BY-SA 4.0
