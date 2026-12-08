---
navigation:
  title: Reaction Wheels
  parent: sableorbits:sable-orbits/index.md
  position: 90
item_ids:
  - sableorbits:reaction_wheel
  - sableorbits:reaction_wheel_15
  - sableorbits:reaction_wheel_20
---

> Notice: This item isn't documented on wiki. It's usage have been extrapolated from code by an AI. Information can be incorrect. This entry will be rewritten by a human in the future.

# Reaction Wheels

A powered Reaction Wheel reduces the spin of an assembled ship. Use it while lifting a station or maneuvering in orbit. A moving ship can still drift after its spin stops.

## Crafting

<Recipe id="sableorbits:reaction_wheel" fallbackText="" />

<Recipe id="sableorbits:reaction_wheel_15" fallbackText="" />

<Recipe id="sableorbits:reaction_wheel_20" fallbackText="" />

## Mount and power a wheel

Place the wheel against a face perpendicular to the axis you want to steer around. For yaw on an upright deck, mount it with its flat faces up and down. Connect an HBM HE cable to a flat face. With charge and no redstone input, the wheel damps rotation. Each wheel holds 8,000 HE and spends 80 HE on a tick when its motor applies a correction.

Apply a redstone signal along the rim to turn toward that side around the axle. Stronger inputs give a faster turn. Power an exposed flat end with redstone to disable correction, then remove the signal to resume damping.

## Build a stronger stack

Put wheels flat face to flat face on the same axis. A centered stack shares both charge and steering input. Size 15 and Size 20 wheels occupy a 2×2 face and can stack together. They supply four and six times the Size 10 wheel's torque, respectively. Leave room for the full footprint and connect rim signals where they will not also power a flat end.
