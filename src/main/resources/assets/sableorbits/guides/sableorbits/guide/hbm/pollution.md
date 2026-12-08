---
navigation:
  title: "Pollution"
  parent: sableorbits:hbm/index.md
  position: 270
item_ids:
  - hbm:machine_ashpit
  - hbm:pollution_detector
  - hbm:powder_ash_fly
  - hbm:powder_ash_misc
---

# Pollution

**Pollution** is a mechanic added to version `1.0.27X4627` affecting several machines related to industrialization. It must be properly mitigated, lest suffer the consequences of a polluted world.

There are 3 subtypes of pollution, all of which can be tracked with a monitor:

- Soot is most common, produced by fossil fuel burning and some other sources. It increases generic mob health and strength. At high enough levels, it becomes visible as smog.

  - Highest amount of soot that can be generated per [mB](https://nucleartech.wiki/wiki/Units#Volume_%28mB%29) by burning fluids:

When burned:  - 0.00400 SOOT per mB

- Poison harms unprotected entities at high enough levels, and is produced exclusively as the consequence from spilling fluids such as [CO2](../fluids/carbon-dioxide.md) or various oil products.

  - Highest amount of poison that can be generated per mB by spilling fluids:

When spilled:  - 0.00005 POISON per mB

- Heavy metal comes from the combustion of [leaded](lead.md) fuels. It also increases mob strength, but also harms them at high enough levels.

It can also be harmful to entities and players if they aren't wearing gas protection.

## Sources

Values are multiplied with a standard baseline multiplier for each type.

- Soot: 1/25 per second
- Heavy metal: 1/50 per second

| Machine | Soot | Heavy Metal | Can Use [Exhaust Pipes](exhaust-pipe.md)? |
| --- | --- | --- | --- |
| <WikiCellImage file="TWFjaGluZV9Db2tlcl9Vbml0LnBuZw" width="20" height="20" /> [Coker Unit](coker-unit.md) | 20/s |  |  |
| <WikiCellImage file="TWFjaGluZV9GbGFyZV9TdGFjay5wbmc" width="20" height="20" /> [Flare Stack](flare-stack.md) | 5/s | 5/s if leaded |  |
| <WikiCellImage item="hbm:machine_refinery" /> [Oil Refinery](oil-refinery.md) | 5/s, 70/s if on fire |  |  |
| <WikiCellImage file="TWFjaGluZV9UYW5rLnBuZw" width="20" height="20" /> [Tank](fluids.md) | 50/s if on fire | 50/s if on fire and leaded |  |
| <WikiCellImage file="TWFjaGluZV9Db21iaW5hdGlvbl9PdmVuLnBuZw" width="20" height="20" /> [Combination Oven](combination-oven.md) | 3/s |  | Yes |
| <WikiCellImage file="TWFjaGluZV9Jcm9uX0Z1cm5hY2UucG5n" width="20" height="20" /> [Iron Furnace](furnaces.md) | 1/s |  |  |
| <WikiCellImage file="TWFjaGluZV9TdGVlbF9GdXJuYWNlLnBuZw" width="20" height="20" /> [Steel Furnace](furnaces.md) | 2/s |  |  |
| <WikiCellImage file="TWFjaGluZV9DcnVjaWJsZS5wbmc" width="20" height="20" /> [Crucible](foundry.md) | 0.5/s if filled |  |  |
| <WikiCellImage file="TWFjaGluZV9CbGFzdF9GdXJuYWNlLnBuZw" width="20" height="20" /> [Blast Furnace](blast-furnace.md) | See: [Flue Gas](../fluids/flue-gas.md) |  |  |
| <WikiCellImage file="TWFjaGluZV9Sb3RhcnlfRnVybmFjZS5wbmc" width="20" height="20" /> [Rotary Furnace](rotary-furnace.md) | 2.5/s |  | Yes |
| <WikiCellImage file="TWFjaGluZV9GaXJlYm94LnBuZw" width="20" height="20" /> [Firebox](firebox-heating-oven.md) | 3/s |  | Yes |
| <WikiCellImage file="TWFjaGluZV9GbHVpZF9CdXJuZXIucG5n" width="20" height="20" /> [Fluid Burner](fluid-burner.md) | 0.025/s | 0.025/s if leaded | Yes |
| <WikiCellImage file="TWFjaGluZV9Xb29kLUJ1cm5pbmdfR2VuZXJhdG9yLnBuZw" width="20" height="20" /> [Wood-Burning Generator](early-generators.md) | 1/s |  |  |
| <WikiCellImage file="TWFjaGluZV9JbmR1c3RyaWFsX0NvbWJ1c3Rpb25fRW5naW5lLnBuZw" width="20" height="20" /> [Industrial Combustion Engine](fuel-generators.md) | 0.025/s | 0.025/s if leaded | Yes |
| <WikiCellImage file="TWFjaGluZV9EaWVzZWxfR2VuZXJhdG9yLnBuZw" width="20" height="20" /> [Diesel Generator](diesel-generator.md) | 0.025/s | 0.025/s if leaded | Yes |
| <WikiCellImage file="TWFjaGluZV9Db21iaW5lZF9DeWNsZV9HYXNfVHVyYmluZS5wbmc" width="20" height="20" /> [Combined Cycle Gas Turbine](combined-cycle-gas-turbine.md) | 0.25/s |  |  |
| <WikiCellImage file="TWFjaGluZV9UdXJib2Zhbi5wbmc" width="20" height="20" /> [Turbofan](turbofan.md) | 0.05/s |  | Yes |
| <WikiCellImage file="TWFjaGluZV9QeXJvbHlzaXNfT3Zlbi5wbmc" width="20" height="20" /> [Pyrolysis Oven](pyrolysis-oven.md) | 10/s |  | Yes |

The  [arc furnace](arc-furnace.md) produces 10 soot per operation and does not follow standard conventions for pollution, as what it emits is a single static impulse of pollution at the end of an operation and not spread throughout, it also cannot connect to exhaust pipes.

Pollution can also be emitted by spilling various fluids via the [flare stack](flare-stack.md) or [drainage pipe](drainage-pipe.md).

## Mitigation

Compatible machines can be connected to special exhaust pipes, which are effectively specialized box-ducts, to output to a smokestack or industrial smokestack to reduce the amount of pollution. Dead dirt can be restored to [grass](https://minecraft.wiki/w/Grass_Block) via spraying [seeding slurry](../fluids/seeding-slurry.md) with a [chemthrower](chemthrower.md)

Mitigating pollution with a smokestack on top of an ashpit will produce fly ash, in addition to [fine soot](fine-soot.md) if an industrial smokestack is instead used.

## Tips

The Combination Ovens pollution output is not dictated by processing speed nor recipe; as such an array of combination ovens on top of fireboxes processing whatever a player has on hand is a quick and dirty way to produce the fine soot [required](../fluids/fullerene-solution.md) for a [pyrolysis oven](pyrolysis-oven.md) if a player has not been stockpiling fine soot by the time they're able to process it.

## Wiki attribution

[Pollution](https://nucleartech.wiki/wiki/Pollution) · [Revision 24788](https://nucleartech.wiki/w/index.php?oldid=24788) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Pollution&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Blast Furnace.png](https://nucleartech.wiki/wiki/File:Machine_Blast_Furnace.png) · TheDogOfChaos · CC BY-SA 4.0
- [Machine Coker Unit.png](https://nucleartech.wiki/wiki/File:Machine_Coker_Unit.png)
- [Machine Combination Oven.png](https://nucleartech.wiki/wiki/File:Machine_Combination_Oven.png)
- [Machine Combined Cycle Gas Turbine.png](https://nucleartech.wiki/wiki/File:Machine_Combined_Cycle_Gas_Turbine.png)
- [Machine Crucible.png](https://nucleartech.wiki/wiki/File:Machine_Crucible.png)
- [Machine Diesel Generator.png](https://nucleartech.wiki/wiki/File:Machine_Diesel_Generator.png)
- [Machine Firebox.png](https://nucleartech.wiki/wiki/File:Machine_Firebox.png) · Mellow · CC BY-SA 4.0
- [Machine Flare Stack.png](https://nucleartech.wiki/wiki/File:Machine_Flare_Stack.png) · IdkAName · CC BY-SA 4.0
- [Machine Fluid Burner.png](https://nucleartech.wiki/wiki/File:Machine_Fluid_Burner.png) · Mellow · CC BY-SA 4.0
- [Machine Industrial Combustion Engine.png](https://nucleartech.wiki/wiki/File:Machine_Industrial_Combustion_Engine.png)
- [Machine Iron Furnace.png](https://nucleartech.wiki/wiki/File:Machine_Iron_Furnace.png)
- [Machine Pyrolysis Oven.png](https://nucleartech.wiki/wiki/File:Machine_Pyrolysis_Oven.png) · Mellow · CC BY-SA 4.0
- [Machine Rotary Furnace.png](https://nucleartech.wiki/wiki/File:Machine_Rotary_Furnace.png)
- [Machine Steel Furnace.png](https://nucleartech.wiki/wiki/File:Machine_Steel_Furnace.png)
- [Machine Tank.png](https://nucleartech.wiki/wiki/File:Machine_Tank.png) · Mellow · CC BY-SA 4.0
- [Machine Turbofan.png](https://nucleartech.wiki/wiki/File:Machine_Turbofan.png)
- [Machine Wood-Burning Generator.png](https://nucleartech.wiki/wiki/File:Machine_Wood-Burning_Generator.png) · Mellow · CC BY-SA 4.0
- [Slot Oil Refinery.png](https://nucleartech.wiki/wiki/File:Slot_Oil_Refinery.png)
