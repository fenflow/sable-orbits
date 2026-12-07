---
navigation:
  title: "Pollution and exhaust"
  parent: sableorbits:hbm/index.md
  position: 270
item_ids:
  - hbm:pollution_detector
  - hbm:chimney_brick
  - hbm:chimney_industrial
  - hbm:machine_ashpit
  - hbm:machine_drain
  - hbm:powder_ash_misc
  - hbm:powder_ash_fly
---

# Pollution and Exhaust

Industry can foul the area through fuel combustion, exposed machine outputs, and spills. Use a Pollution Detector to identify which pollutant is rising while a particular machine runs.

![Flare Stack](../figures/machine_flare_stack.png)

## Sources

| Pollution | Common in-game source | Why it matters |
| --- | --- | --- |
| Soot | Fossil-fuel combustion and some processing machines | Builds visible smog and changes local mob behavior. |
| Poison | Releasing certain industrial fluids into the environment | Harms players and entities at elevated concentrations. |
| Heavy metal | Burning leaded fuel | Can strengthen mobs and cause harm as concentration rises. |

The [Electric Arc Furnace](arc-furnace.md) can produce soot when a batch completes. Check for exhaust compatibility before assuming every machine can be treated through the same stack.

## Monitoring

Craft the Pollution Detector from Steel Plates, a Charcoal Filter, and a Vacuum Tube.

<Recipe id="hbm:pollution_detector" fallbackText="" />

Measure before commissioning a plant and again with each part active. Flare stacks and drainage pipes can release fluid pollution, even when the original processing machine has no visible leak.

## Mitigation

Connect compatible machine exhaust to an exhaust pipe, then connect it to a port at the base of a Smokestack. The Industrial Smokestack handles exhaust through the same type of connection and provides stronger treatment. Give both machines vertical clearance.

Fit an Ashpit below a compatible stack to collect fly ash. An industrial stack can collect fine soot as well. Remove collected material so the stack can keep operating. The wiki also describes using seeding slurry to recover pollution-damaged ground.

[HBM's Nuclear Tech Wiki — Pollution](https://nucleartech.wiki/wiki/Pollution) · [Smokestacks](https://nucleartech.wiki/wiki/Smokestacks)

Wiki image credits · [Flare Stack, uploaded by IdkAName](https://nucleartech.wiki/wiki/File:Machine_Flare_Stack.png)
