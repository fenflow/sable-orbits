---
navigation:
  title: Ship Docking Ports
  parent: sableorbits:sable-orbits/index.md
  position: 100
item_ids:
  - sableorbits:docking_port_10
  - sableorbits:docking_port_15
  - sableorbits:docking_port_20
  - sableorbits:docking_door_40
  - sableorbits:docking_door_50
---

> Notice: This item isn't documented on wiki. It's usage have been extrapolated from code by an AI. Information can be incorrect. This entry will be rewritten by a human in the future.

# Ship Docking Ports

Docking ports latch two physical Sable hulls, or one moving hull to a port mounted on terrain. This lets you build a station from separate modules and couple ships after [rendezvous](rendezvous.md).

## Crafting

<Recipe id="sableorbits:docking_port_10" fallbackText="" />

<Recipe id="sableorbits:docking_port_15" fallbackText="" />

<Recipe id="sableorbits:docking_port_20" fallbackText="" />

## Operation

1. Fit **matching sizes** on each side. Size 10 occupies one block. Sizes 15 and 20 each need a 2×2 footprint, with the mating point at the middle of the four sections.
2. Aim the two port faces toward one another and power both with redstone. Any section of a wide port can receive the signal.
3. Fly in slowly. Within four blocks the armed ports can pull toward one another. Once their alignment and relative motion settle, a fixed dock holds the two mounts together.
4. Remove power from either side to release the latch.

For cargo, put a [Docking Port I/O Extender](docking-io.md) behind each port. For native NTM Space Landing Capsules and Drop Pods, use a separate [Orbital Station Port](../space/station-berths.md) as their rocket berth.

## Docking doors

Place the lower corner of the rim on the outside of the hull. Check the outline before placing. Size 40 occupies 4×4 blocks and leaves a 2×2 passage. Size 50 occupies 5×5 blocks and leaves a 3×3 passage.

Power both rims and approach a matching door from either side. The ships align to the nearest quarter turn and lock rotation. Once latched, the panels slide up automatically.

To build a tunnel, put each door on its own Sable hull. A lever on the outer edge of the rim powers both faces, so a middle door can hold a neighbor on each side. Keep the passage clear. Up to 64 doors can open together. Switching off a door releases both of its connections.

You keep your original gravity through the tunnel. Once you cross into the other ship, your view turns to match its deck over 20 ticks. Sneak to drop back through a floor opening.

Two unpressurized cabins can connect. One oxygen-fed [Air Vent](../space/air-vent.md) can supply several docked ships through connected, sealed cabins. Each extra cabin and doorway adds to the volume the vent must fill. A solid wall covering the far opening can seal the end of a tunnel.

If the next cabin leaks, the doors leading into it stay closed. Repair the leak and the doors will check again automatically. Disconnecting the supply leaves cabins beyond that link without oxygen unless another vent can reach them.

<Recipe id="sableorbits:docking_door_40" fallbackText="" />

<Recipe id="sableorbits:docking_door_50" fallbackText="" />
