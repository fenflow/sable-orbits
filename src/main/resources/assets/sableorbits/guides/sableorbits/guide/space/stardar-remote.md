---
navigation:
  title: StarDar Remote Access Console
  parent: sableorbits:space/index.md
  position: 240
item_ids:
  - ntmspace:dish_control
---

> Notice: This item isn't documented on wiki. It's usage have been extrapolated from code by an AI. Information can be incorrect. This entry will be rewritten by a human in the future.

# StarDar Remote Access Console

Use the console to access a nearby installation’s [StarDar](stardar.md) from a separate block on the same level. Use a Reactor Remote Sensor on the StarDar, then use that sensor on the console to record the link. Interact with the linked console to open the associated controls. If the console reports a missing target, check that the linked dish is still present and loaded. The drive belongs in the linked dish.

## Crafting

<MachineRecipe id="ntmspace:anvil_construction/dish_control" />

Implementation in NTM Space 1.0.4 `MachineDishControl`, `TileEntityDishControl` and `StardarSensorLink`.
