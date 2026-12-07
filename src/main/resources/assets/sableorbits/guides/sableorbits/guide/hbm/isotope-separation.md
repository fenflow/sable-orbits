---
navigation:
  title: "Gas Centrifuge and SILEX"
  parent: sableorbits:hbm/index.md
  position: 350
item_ids:
  - hbm:machine_gascent
  - hbm:machine_silex
  - hbm:machine_uf6_tank
  - hbm:machine_puf6_tank
---

# Gas Centrifuge and SILEX

Gas Centrifuges and the Laser Isotope Separation Chamber separate useful ingredients from nuclear and mineral feedstocks. Their recipes take different inputs and need different supporting equipment.

![Gas Centrifuge](../figures/machine_gas_centrifuge.png)

## Gas Centrifuge

### Crafting

Build the centrifuge through the [Assembly Machine](assembly.md). It is a fluid-processing machine despite the name. Plan feed and product pipes rather than an item-only production line.

### Usage

Route the indicated gas or fluid into the centrifuge. Some recipes involve more than one centrifuge and require direct connections between neighboring machines to pass intermediate products. Do not assume that every intermediate can travel through a generic duct. Leave space for separate final outputs.

The uranium and plutonium hexafluoride chains are typical uses. The same machine family can also handle some non-gas recipes, such as the poisonous mud loop. Check the recipe viewer for the exact number of centrifuges and any upgrade required for the final separation stage.

## Laser Isotope Separation Chamber

### Crafting

The standard Continuum recipe, `hbm:assembly_machine/silex`, takes 20 seconds at 100 HE/t. Provide 16 Quartz Glass, 8 Cast Steel Plates, 4 Desh Ingots, 8 Rubber Bars, and 8 Steel Pipes.

### Usage

The SILEX uses laser excitation. Connect the laser supply specified by the machine, then select the compatible laser setting and input type. Some recipes take a prepared fluid. Others take a solid feed plus a liquid processing agent such as hydrogen peroxide. Provide collection space for all the products.

Its recipes include isotope recovery and some mineral-powder processes. It also recovers material from certain spent [RBMK fuels](rbmk-fuel.md). Check [spent fuel handling](spent-fuel.md) before connecting this output to general storage.

[HBM's Nuclear Tech Wiki — Gas Centrifuge](https://nucleartech.wiki/wiki/Gas_Centrifuge) · [Laser Isotope Separation Chamber](https://nucleartech.wiki/wiki/Laser_Isotope_Separation_Chamber)

Wiki image credits · [Gas Centrifuge, uploaded by IdkAName](https://nucleartech.wiki/wiki/File:Machine_Gas_Centrifuge.png)
