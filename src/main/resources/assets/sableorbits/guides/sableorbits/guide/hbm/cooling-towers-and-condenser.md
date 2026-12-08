---
navigation:
  title: "Cooling Towers and Condenser"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:machine_condenser
  - hbm:machine_condenser_powered
  - hbm:machine_tower_large
  - hbm:machine_tower_small
---

# Cooling Towers and Condenser

<WikiImage file="Q29vbGluZ190b3dlcl9sYXJnZV9yZW5kZXIucG5n" />

Large, hyperbolic shaped cooling tower

**Cooling towers** are perhaps the most visually iconic part of a nuclear power plant (although they are not technically unique to them). After  [steam](../fluids/steam.md) has completed its cycle of generating electricity, the residual heat and pressure are not sufficient to produce any more, so the waste heat must be released. Cooling towers release this heat into the atmosphere and turn the waste steam back into  [water](../fluids/water.md), completing the [Rankine cycle](https://en.wikipedia.org/wiki/Rankine_cycle).

**Condensers** do the same thing, but not to the same capacity or visual appeal.

## Crafting

Steam condensers use a simple crafting table recipe, which requires the following components:

<Recipe id="hbm:machine_condenser" />

The **Auxiliary Cooling Tower** (which has an appearance closer to a chimney) requires at least a tier 3 [anvil](anvils.md) to make using the following components:

 [Anvil](anvils.md) ([Desh](desh.md) or above)

<MachineRecipe id="hbm:anvil_construction/machine_tower_small" />

The full sized hyperbolic cooling tower requires at least a tier 4 anvil and uses the following recipe:

 [Anvil](anvils.md) ([Ferrouranium](ferrouranium.md) or above)

<MachineRecipe id="hbm:anvil_construction/machine_tower_large" />

The **High-Power Steam Condenser** requires an [assembly machine](assembly.md) to make:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/hpcondenser" />

This condenser also **requires electricity** in order to function, and will drain a small amount of low-pressure steam during operation, requiring an infinite water source in the loop.

## Usage

Simply pipe in low pressure steam and pipe out the cooled water. Multiple adjacent cooling towers share their inputs and outputs.

The following table shows the condesation rates for each condenser:

| Condensation Rate | mB/t | mB/s |
| --- | --- | --- |
| Steam Condenser | 100 | 2000 |
| Auxiliary Cooling Tower | 1000 | 2×104 |
| Cooling Tower | 10⁴ | 2×105 |
| High-Power Steam Condenser | 10⁶ | 2×109 |

Note: Low pressure steam condenses into the same volume as water.

## Trivia

- They emit steam clouds that blow along "fictional" winds where they collect into a cloud. The cloud will eventually dissipate when it stops being fed steam from a tower.
- The auxiliary cooling tower is visually designed after the ones in Chernobyl and the hyperbolic ones are a typical design commonly seen at nuclear or coal plants.

  - The cracked concrete in the former is purely aesthetic.
- The steam clouds used to have a visual glitch where sometimes the clouds will appear either gray or even black instead of the clean white. This has the effect of making them look like chimneys instead of cooling towers.

## Gallery

- Steam condenser.

  Steam condenser.
- Auxiliary cooling tower.

  Auxiliary cooling tower.

## Wiki attribution

[Cooling Towers and Condenser](https://nucleartech.wiki/wiki/Cooling_Towers_and_Condenser) · [Revision 24726](https://nucleartech.wiki/w/index.php?oldid=24726) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Cooling_Towers_and_Condenser&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Cooling tower large render.png](https://nucleartech.wiki/wiki/File:Cooling_tower_large_render.png) · UFFR
