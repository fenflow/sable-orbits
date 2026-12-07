---
navigation:
  title: Atmospheric Liquefaction and Cryogenic Distillation
  parent: sableorbits:space/index.md
  position: 120
item_ids:
  - ntmspace:machine_atmo_tower
  - ntmspace:machine_cryo_distill
---
# Atmospheric Liquefaction and Cryogenic Distillation

![Atmospheric Liquefaction Tower](../figures/machine_atmospheric_liquefaction_tower.png)

![Cryogenic Distillation Machine](../figures/machine_cryogenic_distillation_machine.png)

## Atmospheric Liquefaction Tower

The tower collects local atmosphere as a mixed fluid. The body determines its composition. Pipe the mixture to tanks for transport or straight into a Cryogenic Distillation Machine.

<MachineRecipe id="ntmspace:anvil_construction/machine_atmo_tower" />

## Cryogenic Distillation Machine

### Crafting

<MachineRecipe id="ntmspace:assembly_machine/cryodistil" />

### Usage

Use a multifluid identifier to configure the input, then supply HE and feed the mixture through its fluid ports or container slot. The screen shows the input, the identifier and battery slots, and four outputs. Each output has a container slot for filling a portable tank or barrel. Give every active output a destination. A full buffer stops processing even while the other three have room.

### Recipes

NTM Space 1.0.2 produces the following amounts in mB per 1,000 mB of feed. These are separation yields, independent of breathing pressure on the surface.

| Feed | Four output streams |
| --- | --- |
| Earth air | 600 nitrogen, 250 oxygen, 100 krypton, 50 carbon dioxide |
| Duna air | 700 carbon dioxide, 150 nitrogen, 100 argon, 50 oxygen |
| Eve air | 400 potassium permanganate solution, 350 mercury, 150 xenon, 100 ammonia |
| Jool gas | 400 helium-3, 300 hydrogen, 200 chlorine, 100 neon |
| Sarnus gas | 450 hydrogen, 350 helium-3, 150 natural gas, 50 nitrogen |
| Tekto air | 550 chloromethane, 250 chlorine, 150 natural gas, 50 hydrochloric acid |
| Neidon air | 450 natural gas, 250 ammonia, 150 unsaturated hydrocarbons, 150 xenon |
| Urlum air | 450 oxygen, 250 nitrogen, 150 methanol, 150 aromatics |

The Jool and Tekto figures follow the installed recipes where the upstream solar-system table differs.

Kerbin’s atmosphere offers oxygen and nitrogen through this route. Duna air has a different mix, and the [Gas Giant Harvester](gas-giant-harvester.md) supplies Jool gas for more exotic fractions. Check the recipe viewer before plumbing a new mixture. The [Atmospheric Compressor](atmosphere-tools.md) can instead collect a single gas directly on a suitable body.

[NTM: Space machines](https://nucleartech.wiki/wiki/NTM%3A_Space#New_Machines) and [Cryogenic Distillation Machine](https://nucleartech.wiki/wiki/Cryogenic_Distillation_Machine_%28NTM%3A_Space%29).

Wiki image credits · [Atmospheric Liquefaction Tower, uploaded by Alurgix](https://nucleartech.wiki/wiki/File:Machine_Atmospheric_Liquefaction_Tower.png) · [Cryogenic Distillation Machine, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Machine_Cryogenic_Distillation_Machine.png)
