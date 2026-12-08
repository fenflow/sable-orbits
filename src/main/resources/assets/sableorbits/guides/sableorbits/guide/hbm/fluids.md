---
navigation:
  title: "Tanks & Barrels"
  parent: sableorbits:hbm/index.md
  position: 220
item_ids:
  - hbm:barrel_antimatter
  - hbm:barrel_corroded
  - hbm:barrel_plastic
  - hbm:barrel_steel
  - hbm:barrel_tcalloy
  - hbm:fluid_barrel
  - hbm:fluid_counter_valve
  - hbm:fluid_duct_box_copper_0
  - hbm:fluid_duct_box_copper_1
  - hbm:fluid_duct_box_copper_2
  - hbm:fluid_duct_box_copper_3
  - hbm:fluid_duct_box_copper_4
  - hbm:fluid_duct_box_silver_0
  - hbm:fluid_duct_box_silver_1
  - hbm:fluid_duct_box_silver_2
  - hbm:fluid_duct_box_silver_3
  - hbm:fluid_duct_box_silver_4
  - hbm:fluid_duct_box_white_0
  - hbm:fluid_duct_box_white_1
  - hbm:fluid_duct_box_white_2
  - hbm:fluid_duct_box_white_3
  - hbm:fluid_duct_box_white_4
  - hbm:fluid_duct_gauge
  - hbm:fluid_duct_neo
  - hbm:fluid_duct_neo_colored
  - hbm:fluid_duct_neo_silver
  - hbm:fluid_duct_paintable
  - hbm:fluid_identifier
  - hbm:fluid_pump
  - hbm:fluid_switch
  - hbm:fluid_valve
  - hbm:machine_bat9000
  - hbm:machine_bigasstank
  - hbm:machine_fluidtank
  - hbm:machine_orbus
  - hbm:taint_barrel
---

# Tanks & Barrels

<WikiImage file="VGFua3NfJl9CYXJyZWxzX0kyLnBuZw" />

Tanks and barrels.

**Tanks & Barrels** are useful storage devices that can hold various fluids in various amounts. Each tank and barrel supports holding different types of corrosive, hot, or exotic fluids, and knowing which ones can hold your desired fluids can be vital to your fluid processing and storage facilities.

## Usage

<WikiImage file="VGFua19HVUkucG5n" />

A tank filled about halfway with [diesel](../fluids/diesel.md).

Set the fluid by putting a fluid ID in the top slot of the GUI, or crouch right-click the container while holding a fluid ID, then fill it up with slippery goodness. Fluid containers are set to input mode by default, clicking through the button will switch between input, buffer (input and output), output, and no duct access (which will make it only possible to access the fluid with item containers) modes.

## Barrels

These single block barrels can store reasonable amounts of fluids, with varying capacities and capabilities. Note that the *item* fluid barrel containers hold **16,000mB** and cannot be partially filled, and therefore need to be placed in a barrel at least as large as a steel barrel to extract their fluid.

### Safe Barrel

<ItemImage id="hbm:barrel_plastic" />

The **Safe Barrel** can only store **regular** fluids, and has a capacity of **12,000 mB**.

<Recipe id="hbm:barrel_plastic" />

### Corroded Barrel (LEGACY)

<ItemImage id="hbm:barrel_corroded" />

The **Corroded Barrel** is what old iron barrels used to turn into when they were filled with corrosive fluids. It has a capacity of **6,000mB** and it will constantly leak fluids until it is repaired. They used to be repaired by combining one with tar in the crafting table.

### Steel Barrel

<ItemImage id="hbm:barrel_steel" />

The **Steel Barrel** can store **regular**, **hot**, and **corrosive** fluids (but not highly corrosive fluids), and has a capacity of **16,000 mB**.

<Recipe id="hbm:barrel_steel" />

### Technetium Steel Barrel

<ItemImage id="hbm:barrel_tcalloy" />

The **Technetium Barrel** can store **regular**, **hot**, and both **corrosive** and **highly corrosive** fluids, and has a capacity of **24,000 mB.**

<Recipe id="hbm:barrel_tcalloy" />

### Magnetic Antimatter Container

<ItemImage id="hbm:barrel_antimatter" />

The **Magnetic Antimatter Container** can store **any** fluid, with the downside of being very expensive to craft, with a capacity of **16,000 mB**.

<Recipe id="hbm:barrel_antimatter" />

### Steel Tanks & Static Fluid Barrels

Steel tanks are used in many crafting recipes, and can also be used to place tanks of  [diesel](../fluids/diesel.md) and  [kerosene](../fluids/kerosene.md) into the world that can be shot at, causing them to explode.  [LOX](../fluids/liquid-oxygen.md) tanks will freeze the enviroment and [radioactive](https://nucleartech.wiki/wiki/Nuclear_Waste_%28Generic%29) barrels will release fallout when shot at. The tanks can be filled with 10,000 mB of the chosen fluid, and they can also be emptied to retrieve that fuel by placing them in a barrel with a capacity higher than 10,000 mB.

<Recipe id="hbm:tank_steel" />

Steel tanks can also be crafted into radioactive barrels and vitrified nuclear waste barrels at an anvil or assembly machine:

 [Anvil](anvils.md) ([Desh](desh.md) or above)

<MachineRecipe id="hbm:anvil_construction/yellow_barrel" />

<MachineRecipe id="hbm:anvil_construction/vitrified_barrel" />

### IMP Residue Barrel

<ItemImage id="hbm:taint_barrel" />

The **IMP Residue Barrel** is an [unobtainable](https://nucleartech.wiki/wiki/Category:Unobtainable_items) barrel that spawns  [taint](taint.md) across the explosion area when destroyed by an explosive. They can't get destroyed by guns.

#### Gallery

- Explosive Barrel (Diesel).

  Explosive Barrel (Diesel).
- Kerosene barrel.

  Kerosene barrel.
- LOX barrel (Liquid Oxygen).

  LOX barrel (Liquid Oxygen).
- Radioactive barrel.

  Radioactive barrel.
- Vitrified nuclear waste drum.

  Vitrified nuclear waste drum.
<ItemImage id="hbm:taint_barrel" />

IMP residue barrel.

## Tanks

Tanks are multiblock methods of fluid storage, capable of storing fluids considerably more efficiently than barrels, making them the ideal way of storing or processing bulk quantities of fluids.

### Standard Tank

<WikiImage file="TWFjaGluZV9UYW5rLnBuZw" />

A tank.

The **tank** is likely the first multiblock fluid storage device a player will make in their survival playthrough. It can store **256,000 mB** of most fluids except for:

- [Strongly corrosive fluids](https://nucleartech.wiki/wiki/Category:Strongly_corrosive_fluids)
- [Antimatter](https://nucleartech.wiki/wiki/Category:Antimatter_fluids)

The tank has two access ports available on both sides of the tank near the bottom, for a total of 4 ports. Crafting the tank requires an assembly machine and the following materials:

[Assembly Machine](assembly.md)

#### Notes

- The ladder is usable, even though it was thought to not be possible to implement previously.

  - Stopping midway is somewhat broken, but is a minor problem.
- When shot with an explosive or filled with strongly corrosive fluid, tanks will get damaged and burst, but can be repaired with a blowtorch and [steel plates](steel.md).

### Big-Ass Tank

<WikiImage file="TWFjaGluZV9CaWctQXNzX1RhbmsucG5n" />

A Big-Ass Tank.

The **Big-Ass Tank** is the largest fluid storage container available in the mod, capable of storing **16,000,000 mB** of fluid. Like the deprecated Big-Ass Tank 9000, it is also capable of holding **strongly corrosive fluids**, but **antimatter** will cause the destruction of the tank. Unlike its predecessor, the tank has two ports, located on opposite sides of the tank, and will sink into the ground if it is not placed on a suitable surface. The tank requires a pad of fully solid blocks underneath, with an explosion resistance of stone or greater. For example, the tank will sink when placed on sand, sandstone, and others; a suitable use of material is concrete.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/bigasstank" />

### Heavy Magnetic Storage Tank

<WikiImage file="TWFjaGluZV9IZWF2eV9NYWduZXRpY19TdG9yYWdlX1RhbmsucG5n" />

A heavy magnetic storage tank.

The **heavy magnetic storage tank** is the only multiblock tank capable of holding **512,000 mB** of **any** fluid, including **antimatter**. However, it is, again, very expensive to manufacture.

This tank has four ports on both the top and bottom for inserting and extracting fluids, and can be crafted in an assembly machine with the following recipe:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/orbus" />

### Big-Ass Tank 9000 (LEGACY)

<WikiImage file="TWFjaGluZV9CaWctQXNzX1RhbmtfOTAwMC5wbmc" />

A Big-Ass Tank 9000.

The old **Big-Ass Tank 9000** was the largest fluid storage container available in the mod, capable of storing **2,048,000 mB** of fluid. Due to the technetium/cadmium steel present in its construction, it was able to hold **strongly corrosive fluids**, while **antimatter** caused the destruction of the tank. This tank had two access ports available on each side, for a total of 8 ports. The recipe was removed, and the tank was deprecated, in version [1.0.27\_X5714](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases/tag/1.0.27_X5714).

## Notes

- A tank may also be a massive, muscular zombie that threatens to kill your three teammates in a single blow.

  - May also be an armored fighting vehicle intended as a primary offense weapon in the frontlines.
- Used to use a slot for a fuse, it no longer uses a fuse so it won't do anything, but fuses from previous versions from the tank can be recovered.
- Can fill/empty all of its contents at once.

## Wiki attribution

[Tanks & Barrels](https://nucleartech.wiki/wiki/Tanks_%26_Barrels) · [Revision 24821](https://nucleartech.wiki/w/index.php?oldid=24821) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Tanks_%26_Barrels&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Tanks & Barrels I2.png](https://nucleartech.wiki/wiki/File:Tanks_%26_Barrels_I2.png) · Halaybasi · CC BY-SA 4.0
- [Tank GUI.png](https://nucleartech.wiki/wiki/File:Tank_GUI.png) · Mellow · CC BY-SA 4.0
- [Block Safe Barrel.png](https://nucleartech.wiki/wiki/File:Block_Safe_Barrel.png) · Mellow · CC BY-SA 4.0
- [Block Corroded Barrel.png](https://nucleartech.wiki/wiki/File:Block_Corroded_Barrel.png) · Mellow · CC BY-SA 4.0
- [Block Steel Barrel.png](https://nucleartech.wiki/wiki/File:Block_Steel_Barrel.png) · Mellow · CC BY-SA 4.0
- [Block Technetium Steel Barrel.png](https://nucleartech.wiki/wiki/File:Block_Technetium_Steel_Barrel.png) · Mellow · CC BY-SA 4.0
- [Block Magnetic Antimatter Container.png](https://nucleartech.wiki/wiki/File:Block_Magnetic_Antimatter_Container.png) · Goob · CC BY-SA 4.0
- [Block IMP Residue Barrel.png](https://nucleartech.wiki/wiki/File:Block_IMP_Residue_Barrel.png) · Halaybasi · CC BY-SA 4.0
- [Machine Tank.png](https://nucleartech.wiki/wiki/File:Machine_Tank.png) · Mellow · CC BY-SA 4.0
- [Machine Big-Ass Tank.png](https://nucleartech.wiki/wiki/File:Machine_Big-Ass_Tank.png) · Mellow · CC BY-SA 4.0
- [Machine Heavy Magnetic Storage Tank.png](https://nucleartech.wiki/wiki/File:Machine_Heavy_Magnetic_Storage_Tank.png) · Halaybasi · CC BY-SA 4.0
- [Machine Big-Ass Tank 9000.png](https://nucleartech.wiki/wiki/File:Machine_Big-Ass_Tank_9000.png) · Mellow · CC BY-SA 4.0
