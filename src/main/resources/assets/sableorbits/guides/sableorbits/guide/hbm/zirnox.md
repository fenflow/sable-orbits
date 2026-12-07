---
navigation:
  title: "ZIRNOX Nuclear Reactor"
  parent: sableorbits:hbm/index.md
  position: 300
item_ids:
  - hbm:machine_zirnox
  - hbm:rod_zirnox_empty
  - hbm:rod_zirnox_tritium
  - hbm:rod_zirnox_les_fuel
  - hbm:rod_zirnox_lithium_fuel
  - hbm:rod_zirnox_mox_fuel
  - hbm:rod_zirnox_natural_uranium_fuel
  - hbm:rod_zirnox_plutonium_fuel
  - hbm:rod_zirnox_th232_fuel
  - hbm:rod_zirnox_thorium_fuel
  - hbm:rod_zirnox_u233_fuel
  - hbm:rod_zirnox_u235_fuel
  - hbm:rod_zirnox_uranium_fuel
  - hbm:rod_zirnox_zfb_mox_fuel
---

# ZIRNOX Nuclear Reactor

The ZIRNOX is a gas-cooled reactor that places as a single machine. Its compact layout and support for natural uranium make it useful early in the nuclear progression. It produces steam and can also breed isotopes. Larger reactors are a better match for a base that has outgrown its cooling and pressure limits.

![ZIRNOX GUI](../figures/zirnox_gui.png)

## Crafting

Make the reactor in an [Assembly Machine](assembly.md). Prepare zirconium fuel rods separately and fill them with the specific fuel you want to run. Review the recipe viewer for available rods. Fuel types supported by a later reactor need their own matching cladding and recipes.

<Recipe id="hbm:rod_zirnox_empty" fallbackText="" />

## GUI and Operation

- The **fuel assembly** holds the rods. Fuel near other fuel rods can react more rapidly. Breeding rods have different rules.
- The **control-rod button** enables or stops the reaction. Stored heat remains after shutdown.
- The **temperature** and **pressure** gauges show separate limits. Monitor both when changing fuel or adding rods.
- Route water and carbon dioxide to their matching inputs. Bring up the steam consumer and condensate return before inserting fuel. An [industrial turbine](steam.md) consumes steam and a condenser can complete the water loop.

Begin with a small load and check whether the network can remove steam as fast as the reactor makes it. Stronger fuel can exceed the loop's capacity even when the original batch ran steadily.

## Fuel Reprocessing

Remove depleted rods by hand from the menu or send them through an extractor. Depleted fuel is radioactive, and some used fuel is pyrophoric. Route it away from occupied rooms, use [radiation protection](protection.md), and look up the [processing route](spent-fuel.md) for the exact rod and resulting isotope.

## Meltdown

Reaching either the temperature or pressure limit can destroy the reactor and scatter radioactive debris. After an accident, keep away from the exposed core and contaminated chunks. Clear the debris with suitable protection and deal with the damaged reactor, which can continue releasing gas.

## Efficiency and Applications

Natural uranium avoids an early enrichment line. Higher-reactivity fuels can raise steam output, but pressure and cooling still cap sustained power. The machine remains useful for irradiation and breeding after a larger reactor takes over base electricity.

[HBM's Nuclear Tech Wiki — ZIRNOX](https://nucleartech.wiki/wiki/ZIRNOX) · [Recycling Depleted Fuel](https://nucleartech.wiki/wiki/Guide%3A_Recycling_Depleted_Fuel)

Wiki image credits · [ZIRNOX GUI, uploaded by InstantNootles](https://nucleartech.wiki/wiki/File:ZIRNOX_GUI.png)
