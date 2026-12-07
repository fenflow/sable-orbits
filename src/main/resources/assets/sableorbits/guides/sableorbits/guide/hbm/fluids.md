---
navigation:
  title: "Fluid ducts, identifiers and storage"
  parent: sableorbits:hbm/index.md
  position: 220
item_ids:
  - hbm:fluid_barrel
  - hbm:fluid_identifier
  - hbm:fluid_identifier_multi
  - hbm:fluid_duct_neo
  - hbm:fluid_duct_neo_silver
  - hbm:fluid_duct_neo_colored
  - hbm:fluid_duct_box_silver_0
  - hbm:fluid_duct_box_silver_1
  - hbm:fluid_duct_box_silver_2
  - hbm:fluid_duct_box_silver_3
  - hbm:fluid_duct_box_silver_4
  - hbm:fluid_duct_box_copper_0
  - hbm:fluid_duct_box_copper_1
  - hbm:fluid_duct_box_copper_2
  - hbm:fluid_duct_box_copper_3
  - hbm:fluid_duct_box_copper_4
  - hbm:fluid_duct_box_white_0
  - hbm:fluid_duct_box_white_1
  - hbm:fluid_duct_box_white_2
  - hbm:fluid_duct_box_white_3
  - hbm:fluid_duct_box_white_4
  - hbm:fluid_duct_paintable
  - hbm:fluid_duct_gauge
  - hbm:fluid_pump
  - hbm:fluid_valve
  - hbm:fluid_counter_valve
  - hbm:fluid_switch
  - hbm:machine_fluidtank
  - hbm:machine_bigasstank
  - hbm:machine_bat9000
  - hbm:barrel_plastic
  - hbm:barrel_steel
  - hbm:barrel_tcalloy
  - hbm:barrel_antimatter
---

# Fluid ducts, identifiers and storage

Fluid transport connects an output to a receiver. A universal duct does not set a machine's input recipe. Configure the machine or buffer with a Fluid Identifier when the interface requires a named fluid.

![Tanks & Barrels I2](../figures/tanks_-26_barrels_i2.png)

## Usage

Put the Fluid Identifier into the tank GUI slot or sneak-use the item on the container to configure its contents. Right-click the mode control to choose whether the tank can receive, receive and export, export only, or disallow duct I/O. Manual fluid containers may still work when ducts are disabled.

Use a Flow Gauge Pipe to observe delivery. Check both sides of valves and pumps, as well as the source's export mode and the receiver's capacity. Leave separate paths for different fluids and keep coproduct outlets open.

## Barrels

Single-block barrels let a factory reserve each input in a separate container. Portable fluid barrels usually contain 16,000 mB and cannot drain into a receiver that has less than that much free capacity.

| Barrel | Wiki capacity | Material compatibility |
| --- | --- | --- |
| Safe Barrel | 12,000 mB | Ordinary fluids |
| Steel Barrel | 16,000 mB | Ordinary, hot, and normally corrosive fluids |
| Technetium Steel Barrel | 24,000 mB | Also accepts highly corrosive fluids |
| Magnetic Antimatter Container | 16,000 mB | Magnetic containment for special fluids including antimatter |

Obtain the correct barrel before filling it. Strongly corrosive fluids can damage standard storage. A static tank or drum that is used as a crafting part has a different role from a barrel with a GUI.

## Tanks

A standard multiblock Tank holds 256,000 mB in the wiki reference. Its four connectors sit near the bottom, with two on each side. Use it for most refinery streams, but choose a resistant tank for strongly corrosive fluids. A ruptured standard tank can be repaired using a blowtorch and steel plates where the installed version supports that repair.

The large bulk tank holds up to 16,000,000 mB and needs a pad of solid foundation blocks. Magnetic Storage holds 512,000 mB and supports antimatter. The two provide different kinds of capacity: a large buffer for a regular factory stream, or a smaller buffer for liquids requiring magnetic containment. Keep tanks close to their consumers, with valves and access around the ports.

[HBM's Nuclear Tech Wiki · Tanks and Barrels](https://nucleartech.wiki/wiki/Tanks_%26_Barrels) · [Automation](https://nucleartech.wiki/wiki/Automation)

Wiki image credits · [Tanks & Barrels I2, uploaded by Halaybasi](https://nucleartech.wiki/wiki/File:Tanks_%26_Barrels_I2.png)
