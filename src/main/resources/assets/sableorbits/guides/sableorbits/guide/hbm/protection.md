---
navigation:
  title: "Hazmat suits, masks and filters"
  parent: sableorbits:hbm/index.md
  position: 260
item_ids:
  - hbm:hazmat_helmet
  - hbm:hazmat_plate
  - hbm:hazmat_legs
  - hbm:hazmat_boots
  - hbm:hazmat_helmet_grey
  - hbm:hazmat_plate_grey
  - hbm:hazmat_legs_grey
  - hbm:hazmat_boots_grey
  - hbm:hazmat_helmet_red
  - hbm:hazmat_plate_red
  - hbm:hazmat_legs_red
  - hbm:hazmat_boots_red
  - hbm:hazmat_paa_helmet
  - hbm:hazmat_paa_plate
  - hbm:hazmat_paa_legs
  - hbm:hazmat_paa_boots
  - hbm:hazmat_kit
  - hbm:hazmat_red_kit
  - hbm:hazmat_grey_kit
  - hbm:gas_mask
  - hbm:gas_mask_filter
  - hbm:gas_mask_filter_combo
  - hbm:gas_mask_filter_mono
  - hbm:gas_mask_filter_piss
  - hbm:gas_mask_filter_rag
  - hbm:gas_mask_m65
  - hbm:gas_mask_mono
  - hbm:gas_mask_olde
  - hbm:mask_piss
  - hbm:mask_rag
  - hbm:ore_asbestos
  - hbm:ore_asbestos_deepslate
  - hbm:asbestos_helmet
  - hbm:asbestos_plate
  - hbm:asbestos_legs
  - hbm:asbestos_boots
---

# Hazmat Suits, Masks and Filters

Choose equipment for the specific hazard. A suit that reduces the dose from radioactive material can still need a compatible mask and filter before it is useful in a gas-filled room.

![Rad Protection Graph](../figures/rad_protection_graph.png)

## Particulate and Gas

| Protection | Use |
| --- | --- |
| Crude Protective Mask or Trench Mask | Starting equipment for selected hazards such as coal dust. Check the tooltip before relying on either in a gas cloud. |
| Gas Mask | Hosts an appropriate filter and may protect the eyes. |
| Half Mask | Fits some equipment and compatible filters, with less coverage than a full mask. |
| Hazmat Helmet or powered suit helmet | Can offer built-in protections. The filter slot and coverage depend on the actual helmet. |

The basic Gas Mask uses five Steel Plates, two Glass Panes, and an Iron Plate.

<Recipe id="hbm:gas_mask" fallbackText="" />

Filters add specific categories of protection. A basic filter uses an Iron Plate above a Charcoal Filter.

<Recipe id="hbm:gas_mask_filter" fallbackText="" />

Equip a compatible mask and use the selected filter to fit it. Inspect the resulting tooltip to confirm protection against the named hazard. An ordinary dust mask has limited value around fine asbestos particles or chemical gases. Higher-grade filters can cover additional hazards. Replace depleted filters and remove an old one before fitting a new one.

## Radiation

Use [detectors](radiation.md) to check the environment and your personal dose. Suit pieces and [armor cladding](armor-protection.md) can reduce exposure, but a high-rate source may still overwhelm them. Use suitable storage and keep distance from hot debris. A decontamination station helps treat ongoing exposure and contamination after an incident.

## Other Hazards

Some reactive items ignite when kept in inventory or react with water. Check the item's hazard information before moving or storing it. A protective method good for one type of hazard can be ineffective against another.

### Orbital Work

Vacuum and pressure require [space life support](../space/life-support.md). Plan radiation or gas protection separately when working on a contaminated orbital hull.

[HBM's Nuclear Tech Wiki — Material Safety](https://nucleartech.wiki/wiki/Guide%3A_Material_Safety) · [Gas Masks and Filters](https://nucleartech.wiki/wiki/Gas_Masks_and_Filters)

Wiki image credits · [Rad Protection Graph, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Rad_Protection_Graph.png)
