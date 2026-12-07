---
navigation:
  title: Cyclotron
  parent: sableorbits:hbm/index.md
  position: 700
item_ids:
  - hbm:machine_cyclotron
---

# Cyclotron

The Cyclotron takes a projectile element box and a target material, then produces other elements. It supplies material for Nitanium, Desh and other rare recipes. Certain runs also make antimatter. The machine consumes substantial electricity and water, and insufficient cooling can destroy it.

![Cyclotron interface](../figures/gui_cyclotron.png)

## Crafting

Build it in the [Assembly Machine](assembly.md). The standard Continuum recipe, `hbm:assembly_machine/cyclotron`, takes 30 seconds at 100 HE/t.

| Ingredient | Count |
| --- | ---: |
| Lithium-Ion Battery | 1 |
| Dense Neodymium Wire | 32 |
| Cast Steel Plate | 16 |
| Plastic Bar | 24 |
| Rubber Bar | 24 |
| Basic Circuit Board | 16 |

The expensive recipe setting changes the components.

## Usage

1. Connect a dedicated HE feed and a water supply. Provide a separate output for steam.
2. Select an element box and compatible target using the recipe viewer. Projectile choices include lithium, beryllium, carbon, copper, and plutonium. Make the boxes from their element in the Assembly Machine.
3. Place up to three compatible target stacks in the processing slots. Check the output destination for each recipe before starting. Using parallel slots shares the run's cooling and electricity costs.
4. Watch the water buffer and keep the outlet clear. Disconnect the run if the water supply or steam removal falls behind.

### Antimatter

Antimatter is a secondary liquid output for supported recipes. Its amount depends on the projectile. Provide a suitable dedicated output line if the selected run produces it.

## Power Consumption

Connect sufficient generation and reserve storage for a whole run. Speed upgrades can place a heavier load on the water system even if a recipe still needs the same active power level. Check the machine's current recipe and supply under load when changing upgrades.

[HBM's Nuclear Tech Wiki — Cyclotron](https://nucleartech.wiki/wiki/Cyclotron)

Wiki image credits · [Cyclotron interface, uploaded by Purpl3xity](https://nucleartech.wiki/wiki/File:GUI_Cyclotron.png)
