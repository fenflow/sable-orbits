---
navigation:
  title: "Foundry and casting"
  parent: sableorbits:hbm/index.md
  position: 60
item_ids:
  - hbm:machine_crucible
  - hbm:foundry_basin
  - hbm:foundry_channel
  - hbm:foundry_mold
  - hbm:foundry_outlet
  - hbm:foundry_slagtap
  - hbm:foundry_tank
  - hbm:mold_base
  - hbm:mold_billet
  - hbm:mold_blade
  - hbm:mold_blades
  - hbm:mold_block
  - hbm:mold_ingot
  - hbm:mold_ingots
  - hbm:mold_nugget
  - hbm:mold_pipe
  - hbm:mold_pipes
  - hbm:mold_plate
  - hbm:mold_plate_cast
  - hbm:mold_plates
  - hbm:mold_plates_cast
  - hbm:mold_stamp
  - hbm:mold_wire
  - hbm:mold_wire_dense
  - hbm:mold_wires_dense
---

# Foundry and casting

The Crucible supplies molten metal for ore processing, alloying, and casting. Set it directly on a [heat source](steam.md) such as a Firebox or Heating Oven. The wiki lists a 50,000 TU working threshold. The Crucible produces soot while operating.

![Crucible render](../figures/crucible_render.png)

The green product outlet receives ingredients used by the selected alloy recipe. The red outlet handles other material and byproducts. With no recipe selected, material takes the green path. Keep each route accessible for clearing a mismatch.

## Crucible crafting

<MachineRecipe id="hbm:anvil_construction/machine_crucible" />

## Metallurgy

| Unit | Conversion |
| --- | --- |
| Block | 9 ingots |
| Ingot | 9 nuggets |
| Nugget | 8 quanta |
| Quantum | 1/72 of an ingot |

Foundry metal is counted in these units. Use a shovel to recover foundry scrap where supported. Scrap can be remelted or used to specify a material filter.

## Foundry blocks

### Foundry Channel

Connect channels along the path from the Crucible to the mold. A channel runs melt at its own level, while an outlet pours to a lower layer.

<Recipe id="hbm:foundry_channel" fallbackText="" />

### Shallow Foundry Basin

Fit a mold before filling. A shallow basin accepts melt from the side or from an outlet above. The mold starts to cool when enough metal has reached it. Right-click to collect the cast item, or extract it with a hopper or [conveyor ejector](automation.md). It cannot start another casting sequence while the finished item is still in place.

<Recipe id="hbm:foundry_mold" fallbackText="" />

### Foundry Basin

The deep basin receives molten material through an outlet directly above it. Fit a bulk mold when making blocks or a set of plates, ingots, pipes, or dense wires. A Storage Basin holds melt between processing and casting.

<Recipe id="hbm:foundry_basin" fallbackText="" />

### Foundry Outlet and Spill Outlet

The normal outlet pours into a lower channel, mold, or tank. Apply redstone to stop the pour, or change the response by interacting with the outlet. Set a metal filter with scrap. Sneak-use a screwdriver to clear the filter or use a hand drill to change it to an exclusion filter.

The spill outlet can pour over empty space where a normal outlet would require a receiving block. Contain the discharge because large spills can spread across the floor.

<Recipe id="hbm:foundry_outlet" fallbackText="" />

<Recipe id="hbm:foundry_slagtap" fallbackText="" />

## Foundry molds

Use the two workpiece slots in an [anvil](anvils.md) to combine a Blank Foundry Mold with a sample of the desired shape. Place the finished mold in the corresponding basin. A screwdriver removes it. Shallow molds handle individual nuggets, billets, plates, ingots, wires, blades and other small components. Bulk molds use a sample such as nine ingots, nine plates or a metal block.

## First cast copper plate

1. Prepare a heater, a Crucible, a Shallow Foundry Basin and a Cast Plate Mold. The mold uses a Cast Iron Plate as its shaping sample. You can make the first sample in a crafting table using three iron plates and six steel bolts.
2. Place the heater underneath the Crucible and the shallow basin below the green outlet. Insert the mold into the basin.
3. Give the heater fuel and put copper in the Crucible. The cast plate uses three ingots' worth of material. Once the mold fills, wait for the metal to set and remove the plate so the cycle can repeat.

<Recipe id="hbm:plate_cast_iron" fallbackText="" />

[HBM's Nuclear Tech Wiki · Crucible](https://nucleartech.wiki/wiki/Crucible) · [Crucible Smelting Tutorial](https://nucleartech.wiki/wiki/Tutorial%3A_Crucible_Smelting)

Wiki image credits · [Crucible render, uploaded by UFFR](https://nucleartech.wiki/wiki/File:Crucible_render.png)
