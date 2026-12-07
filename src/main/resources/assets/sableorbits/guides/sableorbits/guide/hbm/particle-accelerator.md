---
navigation:
  title: Particle Accelerator
  parent: sableorbits:hbm/index.md
  position: 710
item_ids:
  - hbm:book_guide_hadron
  - hbm:pa_quadrupole
  - hbm:hadron_analysis_glass
  - hbm:hadron_plating_glass
  - hbm:hadron_coil_alloy
  - hbm:hadron_coil_chlorophyte
  - hbm:hadron_coil_gold
  - hbm:hadron_coil_magtung
  - hbm:hadron_coil_mese
  - hbm:hadron_coil_neodymium
  - hbm:hadron_coil_schrabidate
  - hbm:hadron_coil_schrabidium
  - hbm:hadron_coil_starmetal
---

# Particle Accelerator

A particle accelerator produces exotic materials by sending particles through a modular beamline. The reaction at the detector supplies the output. A [Cyclotron](cyclotron.md) serves a different group of recipes, using projectile boxes on element powders.

![Particle Source](../figures/machine_particle_source.png)

## Basics

Accelerators can be straight, or they can use turns to form a square recirculating line. Choose a recipe first so you know the particle, momentum and conditions expected at the detector. Use the in-game manual for the construction controls and observe each test run through the diagnostic windows.

### Power Consumption and Management

Feed the HE distribution network independently from the ingredient supply. Many active components need cold perfluoromethyl. Use a compressor to cool the return fluid and connect it back to the supply. A straight line can establish generation and cooling requirements before you invest in a full ring.

## Components

| Component | Job |
| --- | --- |
| Particle Source | Creates and launches a particle from the recipe input. |
| RF Cavity | Raises particle momentum at the cost of additional defocus. |
| Quadrupole Magnet | Uses its coil to focus the beam again. |
| Dipole or Turn Magnet | Guides a circulating beam around a turn. |
| Momentum-dependent Magnet | Can route the beam based on whether it has reached a threshold. |
| Detector | Receives the particles and carries out the selected reaction. |
| Plating and Analysis Windows | Enclose the line and let you inspect particle behavior. |

### Coil Types

Coils affect the performance and cost of the magnets. Select a grade that keeps the beam focused through the complete line. Replace or add focus stages if the particle is lost after a row of accelerating cavities.

## Recipes

Use the recipe viewer to compare beam and target requirements for the desired material. Confirm the detector conditions before routing output to bulk storage. Repeatable loss at a particular junction usually means the particle reached it with the wrong motion, direction, or focus.

[HBM's Nuclear Tech Wiki — Particle Accelerator](https://nucleartech.wiki/wiki/Particle_Accelerator)

Wiki image credits · [Particle Source, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Machine_Particle_Source.png)
