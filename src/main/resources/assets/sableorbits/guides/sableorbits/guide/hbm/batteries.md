---
navigation:
  title: "Batteries & Capacitors"
  parent: sableorbits:hbm/index.md
  position: 150
item_ids:
  - hbm:battery_lead
  - hbm:battery_lithium
  - hbm:battery_quantum
  - hbm:battery_redstone
  - hbm:battery_schrabidium
  - hbm:battery_sodium
  - hbm:battery_spark
  - hbm:battery_trixite
  - hbm:capacitor_bismuth
  - hbm:capacitor_copper
  - hbm:capacitor_gold
  - hbm:capacitor_niobium
  - hbm:capacitor_schrabidate
  - hbm:capacitor_spark
  - hbm:capacitor_tantalium
  - hbm:capacitor_tantalum
  - hbm:machine_battery_redd
  - hbm:machine_battery_socket
---

# Batteries & Capacitors

Storing power in NTM can be done in two similar but somewhat distinct manners, in batteries, and in capacitors, each of these coming with their own strengths and weaknesses, making them capable of covering many use cases.

<ItemImage id="hbm:machine_battery_socket" />

A battery socket.

In general, the rule of thumb for power storage is:

- Batteries store a lot of power, but discharge it very slowly. This makes them ideal for baseline power load, ensuring that a network has at least minimal power for long periods of time, even after power generation stops.
- Capacitors store less power, but can discharge it rapidly. This makes them useful for high-power scenarios, like [welding](arc-welder.md), where a huge amount of power is required in short bursts, which may overwhelm certain power generation options.

Batteries and capacitors can be placed directly into battery slots on machines in order to provide power to machines that consume it, or receive power from machines that generate it. However, this is a manual process, and it is more ideal to connect power storage to the grid using **battery sockets**.

## Connecting Storage to the Grid

Batteries and capacitors can be connected to an energy transmission grid (transmitted by cables and electrical connectors), via a **battery socket**. These sockets are crafted in a [crafting table](https://minecraft.wiki/w/Crafting_Table) with the following recipes:

<Recipe id="hbm:machine_battery_socket" />

Non-battery items can also be charged in these sockets, including [electric tools](mining-tools.md) and [powered armor](https://nucleartech.wiki/wiki/Category:Armor).

## Batteries

Batteries come in many tiers, from simple redstone batteries, all the way up to quantum batteries. As mentioned before, the discharge rates of batteries are generally quite poor for their tier, but they store a good deal of charge.

### Redstone Battery

<ItemImage id="hbm:battery_redstone" />

Battery Stats

| Capacity | 1.8MHE |
| --- | --- |
| Charge rate | 1.0kHE/t |
| Discharge rate | 100HE/t |

<Recipe id="hbm:battery_redstone" />

### Lead-Acid Battery

<ItemImage id="hbm:battery_lead" />

Battery Stats

| Capacity | 18.0MHE |
| --- | --- |
| Charge rate | 10.0kHE/t |
| Discharge rate | 1.0kHE/t |

[Chemical Plant](chemistry.md)

<MachineRecipe id="hbm:chemical_plant/batterylead" />

### Lithium-Ion Battery

<ItemImage id="hbm:battery_lithium" />

Battery Stats

| Capacity | 180.0MHE |
| --- | --- |
| Charge rate | 100.0kHE/t |
| Discharge rate | 10.0kHE/t |

[Chemical Plant](chemistry.md)

<MachineRecipe id="hbm:chemical_plant/batterylithium" />

### Sodium-Iron Battery

<ItemImage id="hbm:battery_sodium" />

Battery Stats

| Capacity | 900.0MHE |
| --- | --- |
| Charge rate | 500.0kHE/t |
| Discharge rate | 50.0kHE/t |

[Chemical Plant](chemistry.md)

<MachineRecipe id="hbm:chemical_plant/batterysodium" />

### Schrabidium Battery

<ItemImage id="hbm:battery_schrabidium" />

Battery Stats

| Capacity | 4.5GHE |
| --- | --- |
| Charge rate | 2.5MHE/t |
| Discharge rate | 250.0kHE/t |

[Chemical Plant](chemistry.md)

<MachineRecipe id="hbm:chemical_plant/batteryschrabidium" />

### Quantum Battery

<ItemImage id="hbm:battery_quantum" />

Battery Stats

| Capacity | 72.0GHE |
| --- | --- |
| Charge rate | 10.0MHE/t |
| Discharge rate | 1.0MHE/t |

[Chemical Plant](chemistry.md)

<MachineRecipe id="hbm:chemical_plant/batteryquantum" />

## Capacitors

Capacitors are the workhorse power storage option, capable of discharging a lot of power rapidly, making them vital for power banks for high-power operations. They also come in many tiers

### Copper Capacitor

<ItemImage id="hbm:capacitor_copper" />

Capacitor Stats

| Capacity | 600.0kHE |
| --- | --- |
| Charge rate | 1.0kHE/t |
| Discharge rate | 1.0kHE/t |

<Recipe id="hbm:capacitor_copper" />

### Gold Capacitor

<ItemImage id="hbm:capacitor_gold" />

Capacitor Stats

| Capacity | 6.0MHE |
| --- | --- |
| Charge rate | 10.0kHE/t |
| Discharge rate | 10.0kHE/t |

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/capacitorgold" />

### Niobium Capacitor

<ItemImage id="hbm:capacitor_niobium" />

Capacitor Stats

| Capacity | 60.0MHE |
| --- | --- |
| Charge rate | 100.0kHE/t |
| Discharge rate | 100.0kHE/t |

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/capacitorniobium" />

### Tantalum Capacitor

<ItemImage id="hbm:capacitor_tantalum" />

Capacitor Stats

| Capacity | 300.0MHE |
| --- | --- |
| Charge rate | 500.0kHE/t |
| Discharge rate | 500.0kHE/t |

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/capacitortantalum" />

### Bismuth Capacitor

<ItemImage id="hbm:capacitor_bismuth" />

Capacitor Stats

| Capacity | 1.5GHE |
| --- | --- |
| Charge rate | 2.5MHE/t |
| Discharge rate | 2.5MHE/t |

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/capacitorbismuth" />

### Spark Capacitor

<ItemImage id="hbm:capacitor_spark" />

Capacitor Stats

| Capacity | 6.0GHE |
| --- | --- |
| Charge rate | 10.0MHE/t |
| Discharge rate | 10.0MHE/t |

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/capacitorspark" />

## Self-Charging Batteries

*See: [Self-Charging Battery](https://nucleartech.wiki/wiki/Self-Charging_Battery)*

Batteries also come in a self charging form, useful in machines. Note that these will cause devastating static discharges when used in battery sockets, it is highly recommended that they are only used directly in machine battery slots instead.


## Ferriswheel Electronium Storage Unit (FEnSU)

<ItemImage id="hbm:machine_battery_redd" />

The **FEnSU** is the greatest energy storage device in the mod as it can hold a **([practically](https://docs.oracle.com/javase/8/docs/api/java/math/BigInteger.html)) infinite amount of energy**. Its charge and discharge rate is extremely high. FEnSU is a big multiblock and it is the most expensive [endgame](https://nucleartech.wiki/wiki/Guide:_Endgame#FEnSU) item in the mod. It's forged in the [plasma forge](plasma-forge.md) with the following recipe:

[Plasma Forge](plasma-forge.md)

FEnSU

Duration: 300.0s
 Consumption: 1.0GHE/s
 **Total:** 300.0GHE
 Plasma Input Energy: 50.0MTU/t

<MachineRecipe id="hbm:plasma_forge/fensusan" />

### Animation

<WikiImage file="RkVuU1VfU21hbGxfRW5lcmd5LmpwZw" />

A FEnSU with low amounts of energy will spin slowly. It's lamps will glow yellow and energy bolts will generate.

<WikiImage file="RkVuU1VfSGlnaF9FbmVyZ3kuanBn" />

A FEnSU with extreme amounts of energy will spin rapidly and glow bright purple in the middle.

## Wiki attribution

[Batteries & Capacitors](https://nucleartech.wiki/wiki/Batteries_%26_Capacitors) · [Revision 24874](https://nucleartech.wiki/w/index.php?oldid=24874) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Batteries_%26_Capacitors&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Block Battery Socket.png](https://nucleartech.wiki/wiki/File:Block_Battery_Socket.png) · Halaybasi · CC BY-SA 4.0
- [Block Redstone Battery.png](https://nucleartech.wiki/wiki/File:Block_Redstone_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Lead-Acid Battery.png](https://nucleartech.wiki/wiki/File:Block_Lead-Acid_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Lithium-Ion Battery.png](https://nucleartech.wiki/wiki/File:Block_Lithium-Ion_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Sodium-Iron Battery.png](https://nucleartech.wiki/wiki/File:Block_Sodium-Iron_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Schrabidium Battery.png](https://nucleartech.wiki/wiki/File:Block_Schrabidium_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Quantum Battery.png](https://nucleartech.wiki/wiki/File:Block_Quantum_Battery.png) · Mellow · CC BY-SA 4.0
- [Block Copper Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Copper_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Gold Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Gold_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Niobium Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Niobium_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Tantalum Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Tantalum_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Bismuth Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Bismuth_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block Spark Capacitor.png](https://nucleartech.wiki/wiki/File:Block_Spark_Capacitor.png) · Mellow · CC BY-SA 4.0
- [Block FEnSU.png](https://nucleartech.wiki/wiki/File:Block_FEnSU.png) · Halaybasi · CC BY-SA 4.0
- [FEnSU Small Energy.jpg](https://nucleartech.wiki/wiki/File:FEnSU_Small_Energy.jpg) · Halaybasi · CC BY-SA 4.0
- [FEnSU High Energy.jpg](https://nucleartech.wiki/wiki/File:FEnSU_High_Energy.jpg) · Halaybasi · CC BY-SA 4.0
