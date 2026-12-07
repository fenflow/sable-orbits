---
navigation:
  title: "Radiation and detectors"
  parent: sableorbits:hbm/index.md
  position: 250
item_ids:
  - hbm:geiger
  - hbm:geiger_counter
  - hbm:dosimeter
  - hbm:radx
  - hbm:radaway
  - hbm:radaway_strong
  - hbm:radaway_flush
  - hbm:reacher
  - hbm:ore_uranium
  - hbm:ore_uranium_deepslate
  - hbm:ore_uranium_scorched
  - hbm:yellow_barrel
---

# Radiation and Detectors

Radiation affects both the environment and the player. The dose shown for your character and the current rate in RAD/s tell you different things. Check the rate when entering a new area and monitor the accumulated dose after a job.

![Block of Uranium-235](../figures/block_block_of_uranium-235.png)

## Exposure

| Exposure path | Example |
| --- | --- |
| Inventory | Carrying radioactive fuel, used reactor parts, or unshielded radioactive items |
| Environment | Working in a chunk contaminated by waste, spills, or a reactor accident |
| Contamination | A status effect that adds ongoing exposure after contact with contaminated material |
| Direct exposure | Working too close to an intense source such as hot reactor debris |

Chunk radiation can remain when the visible source is gone. Moving within the same chunk may change little. Move away and recheck your reading. Source shielding depends on the configured radiation mechanics.

## Radiation Sickness

As dose accumulates, negative status effects become more severe. Leave the contaminated location before treating the dose. A lower incoming rate does not undo prior exposure. Mobs can respond differently to exposure than players.

## Protection and Treatment

- **Rad-X** temporarily increases resistance to incoming radiation. **RadAway** treats accumulated dose. Remove the source from your inventory and step away before relying on either.
- A **Tungsten Reacher** reduces exposure from radioactive items you carry. Wear appropriate [hazard protection](protection.md) and keep contaminated items out of ordinary storage.
- Protection can also come from a decontamination block, a compatible suit or cladding, and source containment. Verify the dose rate after every change.

## Geiger Counter

Use the handheld form to read local radiation and player contamination. It can also report readings in chat. The block version can monitor a fixed site. The handheld meter continues reporting above the limit of a simple Dosimeter.

## Dosimeter

A basic Dosimeter needs six Planks, a Glass Pane, a Vacuum Tube, and a Beryllium Ingot.

<Recipe id="hbm:dosimeter" fallbackText="" />

It clicks when reading radiation and reports the reading when used. Its range tops out at 3.6 RAD/s. A reading at that ceiling calls for a Geiger Counter to measure the actual rate.

[HBM's Nuclear Tech Wiki — Radiation](https://nucleartech.wiki/wiki/Radiation) · [Geiger Counter](https://nucleartech.wiki/wiki/Geiger_Counter) · [Dosimeter](https://nucleartech.wiki/wiki/Dosimeter)

Wiki image credits · [Block of Uranium-235, uploaded by Halaybasi](https://nucleartech.wiki/wiki/File:Block_Block_of_Uranium-235.png)
