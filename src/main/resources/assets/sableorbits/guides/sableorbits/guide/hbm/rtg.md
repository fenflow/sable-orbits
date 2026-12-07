---
navigation:
  title: "Radioisotope generators"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:machine_rtg_grey
  - hbm:machine_radiolysis
  - hbm:machine_minirtg
  - hbm:rtg_unit
  - hbm:pellet_rtg_radium
  - hbm:pellet_rtg_weak
  - hbm:pellet_rtg
  - hbm:pellet_rtg_strontium
  - hbm:pellet_rtg_cobalt
  - hbm:pellet_rtg_actinium
  - hbm:pellet_rtg_americium
  - hbm:pellet_rtg_polonium
  - hbm:pellet_rtg_gold
  - hbm:pellet_rtg_lead
  - hbm:pellet_rtg_balefire
---

# Radioisotope generators

![RTG Heat Cap](../figures/rtg_heat_cap.png)

## RT Generator

The RT Generator produces steady HE from installed RTG pellets. Pellet heat determines the rate, and the machine sums the output of the pellets it holds. Use [protective equipment](protection.md) while handling the radioactive fuel.

### Recipe

<MachineRecipe id="hbm:assembly_machine/rtg" />

<MachineRecipe id="hbm:assembly_machine/rtgunit" />

### Usage and pellet choice

Place the generator on the [HE network](power.md), or next to a [Battery Socket](batteries.md). It has an internal buffer but no item battery slot. Add RTG pellets through its GUI. The wiki lists a cap of 600 on the combined heat level, corresponding to 60 kHE/s of generation.

Radium and weak uranium pellets are low-output choices. Higher-output pellets use plutonium, strontium, cobalt, actinium, polonium, gold or lead isotopes. Compare the power level, the radiation shown on each pellet, and how long you need the supply before stocking a generator.

### Radioactive decay

Where pellet decay is enabled, fuel can turn into a weaker or inert pellet over time. Long-lived pellets can be appropriate for installations you rarely visit. Some decay outputs can be recovered as useful alloys or metals. The wiki describes recycling depleted strontium-90 pellets for zirconium, and depleted lead-209 pellets for bismuth. Its two sealed isotope-cell designs are documented as legacy variants.

## Radioisotope Thermoelectric Generator and Radiolysis Chamber

### Crafting

<MachineRecipe id="hbm:assembly_machine/radiolysis" />

### RTG and radiolysis

Put pellets in the right-hand bank. The Radiolysis Chamber can convert the same pellet heat into more HE than a regular RT Generator. It also processes many of the same fluids as the large Catalytic Cracking Tower without a dedicated steam feed. Provide separate [fluid tanks](fluids.md) on its inputs and outputs. The wiki documents a heat requirement above 100 for radiolysis and a water recipe yielding hydrogen peroxide and liquid hydrogen.

### Sterilization

The wiki also documents a sterilization slot between the pellet and cracking controls. It consumes a higher heat budget and can handle one item at a time. Keep experimental processing separate from the slots feeding a permanent power supply.

[HBM's Nuclear Tech Wiki · RT Generator](https://nucleartech.wiki/wiki/RT_Generator) · [Radioisotope Thermoelectric Generator and Radiolysis Chamber](https://nucleartech.wiki/wiki/Radioisotope_Thermoelectric_Generator_and_Radiolysis_Chamber)

Wiki image credits · [RTG Heat Cap, uploaded by Mellow](https://nucleartech.wiki/wiki/File:RTG_Heat_Cap.png)
