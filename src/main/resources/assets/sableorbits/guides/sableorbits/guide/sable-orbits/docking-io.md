---
navigation:
  title: Docking Port I/O Extender
  parent: sableorbits:sable-orbits/index.md
  position: 110
item_ids:
  - sableorbits:docking_port_io_extender
---

> Notice: This item isn't documented on wiki. It's usage have been extrapolated from code by an AI. Information can be incorrect. This entry will be rewritten by a human in the future.

# Docking Port I/O Extender

Use extenders to send items, fluids and power through a physically [latched dock](docking-ports.md).

## Crafting

<Recipe id="sableorbits:docking_port_io_extender" fallbackText="" />

## Installation and use

1. Place an extender against the **back** of a port. On a wide port, use the back of one section. Mount an extender on each side.
2. To bring the endpoint inside the ship, extend it with an unbranched chain of up to five adjacent extenders. The chain can turn. Avoid loops, branches and connections to another port.
3. Connect an inserter, fluid pipe or power cable to an exposed face. When the dock is latched, input can enter through any extender in the chain and arrives in the last extender on the receiving side.
4. Extract deliveries from that last extender. The buffer is stored on the block where it arrived. After undocking or moving the endpoint, you can still extract a previous delivery from the original last extender.

HBM ducts and wiring use native fluid and HE contacts. Compatible automation can also use NeoForge item, fluid and energy capabilities. Wire up the sender and receiver before docking and test a small transfer in each direction.
