---
navigation:
  title: "Pressurized Water Reactor"
  parent: sableorbits:hbm/index.md
  position: 310
item_ids:
  - hbm:pwr_casing
  - hbm:pwr_channel
  - hbm:pwr_control
  - hbm:pwr_controller
  - hbm:pwr_fuel
  - hbm:pwr_heatex
  - hbm:pwr_heatsink
  - hbm:pwr_neutron_source
  - hbm:pwr_port
  - hbm:pwr_reflector
  - hbm:pwr_fuel_bfb_am_mix
  - hbm:pwr_fuel_bfb_pu241
  - hbm:pwr_fuel_hea242
  - hbm:pwr_fuel_hen237
  - hbm:pwr_fuel_hep239
  - hbm:pwr_fuel_hep241
  - hbm:pwr_fuel_hes326
  - hbm:pwr_fuel_hes327
  - hbm:pwr_fuel_heu233
  - hbm:pwr_fuel_heu235
  - hbm:pwr_fuel_mea
  - hbm:pwr_fuel_men
  - hbm:pwr_fuel_mep
  - hbm:pwr_fuel_meu
  - hbm:pwr_fuel_mox
---

# Pressurized Water Reactor

A PWR is a modular fission reactor enclosed by a pressure vessel. It can be built vertically and in many shapes. Its internal fuel heats a coolant loop, which supplies a separate heat exchanger or boiler. The controller regulates the rods together.

![Normal PWR](../figures/normal_pwr.png)

## Component Blocks

| Block | Function |
| --- | --- |
| Fuel Rod | Holds fuel for the reactor. Position it so another rod or a reflector is visible along a cardinal axis. |
| Control Rod | Regulates neutron travel between fuel rods and reflectors. |
| Neutron Source | Starts the reactor. It can occupy an interior position away from the fuel. |
| Heat Exchanger | Transfers heat from the core to the reactor hull. |
| Coolant Channel | Pulls hull heat into the cold coolant supply. |
| Heatsink | Adds heat capacity and changes the cooling requirement. |
| Neutron Reflector | Returns neutrons along an axis and forms part of the casing. |
| Pressure Vessel | Seals the interior of the assembled structure. |
| Access Port | Connects external item and fluid routing. |
| Controller | Assembles the reactor and opens the control interface. Use one per shell. |

## Construction

1. Plan the outer casing around the fuel, coolant channels, heat exchangers, and neutron source. Enclose every interior block on every side. The casing can include reflectors, access ports, and the controller.
2. Arrange the fuel paths and control rods. A minimum shell can assemble around one fuel rod and one source, but useful operation also requires a return path for neutrons and equipment that removes heat.
3. Connect the cold and hot sides of the coolant loop to access ports. Route hot coolant into an external heat exchanger. Keep the reactor and the heat exchange circuit loaded together.
4. Right-click the controller. The casing changes to its assembled form. If assembly fails, read the reported block or shell problem and repair it before adding fuel.

## User Interface

The cold and hot coolant gauges identify the two buffers. A valid fluid identifier sets the coolant. The input slot distributes compatible fuel to vacant rods. The fuel display reports the loaded type and count, the activity arrow shows depletion, and hot used fuel goes to the output slot.

Enter the desired withdrawal percentage and apply it. The rods are fully inserted at 0% and fully withdrawn at 100%. The separate core and hull heat gauges help identify whether heat is bottlenecked inside the reactor or in the coolant circuit. Watch total flux while changing the rod position.

## General Operation

### Fuel

An operating PWR holds one type of fuel at a time. Add it in small batches while watching flux. A stack can fill several empty rods at once and sharply increase reactivity. Loaded fuel remains until it is spent. Breaking the controller for disassembly can lose the contents of the reactor, including coolant.

### Cooling

The two coolant buffers exchange fluid through external ducts on an access port. The flow has to carry away the reactor's current heat production. A nearly empty cold buffer can run dry between transfers even when the loop looks full from outside. Heatsinks and extra fuel rods change how much cooling capacity you need.

Look for fluids with **PWR Coolant** in their tooltip. The wiki lists coolant, MUG Root Beer, heavy water, liquid sodium, and liquid thorium salt. The selected fluid can change heat movement or reactivity, and some fluids require additional processing before returning them to the loop.

## Pros and Cons

The PWR suits vertical or irregular builds and gives the pilot a small set of controls. It takes more planning to lay out than a packaged reactor and needs external equipment to turn hot coolant into useful steam. For bismuth production and item irradiation, see the [RBMK](rbmk.md).

[HBM's Nuclear Tech Wiki — PWR](https://nucleartech.wiki/wiki/PWR)

Wiki image credits · [Normal PWR, uploaded by InstantNootles](https://nucleartech.wiki/wiki/File:Normal_PWR.png)
