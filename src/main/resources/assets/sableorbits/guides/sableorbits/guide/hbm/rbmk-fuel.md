---
navigation:
  title: "RBMK fuel and pellets"
  parent: sableorbits:hbm/index.md
  position: 330
item_ids:
  - hbm:rbmk_fuel_balefire
  - hbm:rbmk_fuel_balefire_gold
  - hbm:rbmk_fuel_drx
  - hbm:rbmk_fuel_empty
  - hbm:rbmk_fuel_flashlead
  - hbm:rbmk_fuel_hea241
  - hbm:rbmk_fuel_hea242
  - hbm:rbmk_fuel_heaus
  - hbm:rbmk_fuel_hen
  - hbm:rbmk_fuel_hes
  - hbm:rbmk_fuel_hep
  - hbm:rbmk_fuel_hep241
  - hbm:rbmk_fuel_heu233
  - hbm:rbmk_fuel_heu235
  - hbm:rbmk_fuel_lea
  - hbm:rbmk_fuel_leaus
  - hbm:rbmk_fuel_lep
  - hbm:rbmk_fuel_les
  - hbm:rbmk_fuel_mea
  - hbm:rbmk_fuel_men
  - hbm:rbmk_fuel_mep
  - hbm:rbmk_fuel_mes
  - hbm:rbmk_fuel_meu
  - hbm:rbmk_fuel_mox
  - hbm:rbmk_fuel_po210be
  - hbm:rbmk_fuel_pu238be
  - hbm:rbmk_fuel_ra226be
  - hbm:rbmk_fuel_thmeu
  - hbm:rbmk_fuel_ueu
  - hbm:rbmk_fuel_uzh
  - hbm:rbmk_fuel_zfb_am_mix
  - hbm:rbmk_fuel_zfb_bismuth
  - hbm:rbmk_fuel_zfb_pu241
  - hbm:rbmk_pellet_balefire
  - hbm:rbmk_pellet_balefire_gold
  - hbm:rbmk_pellet_drx
  - hbm:rbmk_pellet_flashlead
  - hbm:rbmk_pellet_hea241
  - hbm:rbmk_pellet_hea242
  - hbm:rbmk_pellet_heaus
  - hbm:rbmk_pellet_hen
  - hbm:rbmk_pellet_hep
  - hbm:rbmk_pellet_hep241
  - hbm:rbmk_pellet_heu233
  - hbm:rbmk_pellet_heu235
  - hbm:rbmk_pellet_hes
  - hbm:rbmk_pellet_lea
  - hbm:rbmk_pellet_leaus
  - hbm:rbmk_pellet_lep
  - hbm:rbmk_pellet_les
  - hbm:rbmk_pellet_mea
  - hbm:rbmk_pellet_men
  - hbm:rbmk_pellet_mep
  - hbm:rbmk_pellet_mes
  - hbm:rbmk_pellet_meu
  - hbm:rbmk_pellet_mox
  - hbm:rbmk_pellet_po210be
  - hbm:rbmk_pellet_pu238be
  - hbm:rbmk_pellet_ra226be
  - hbm:rbmk_pellet_thmeu
  - hbm:rbmk_pellet_ueu
  - hbm:rbmk_pellet_uzh
  - hbm:rbmk_pellet_zfb_am_mix
  - hbm:rbmk_pellet_zfb_bismuth
  - hbm:rbmk_pellet_zfb_pu241
---

# RBMK Fuel and Pellets

Fuel pellets are components for making [RBMK rods](rbmk.md). A finished rod goes into an RBMK fuel channel and consumes a portion of its useful life as it reacts. Different rods respond to flux differently. Swapping rod families can change cooling needs even with the same reactor layout.

![RBMK Fuel Rod](../figures/icon_rbmk_fuel_rod.png)

## Fuel Rod

| Read the tooltip for | Meaning |
| --- | --- |
| Neutron behavior | What kind of neutrons the rod receives most effectively and what kind it emits |
| Flux function | How the rod changes incoming flux into its own neutron output |
| Function parameters | The strength and shape of that response for the particular fuel |
| Heat and diffusion | How fast heat forms and how fast it transfers to the rod surface |
| Melting point | The surface limit before a rod can catastrophically release heat into its column |
| Xenon | How buildup and burnoff affect the currently loaded rod |
| Depletion | How much useful material remains |

## Neutron Sources

Most loaded rods need a stream from another column to start. A designated source begins emitting without relying on a running chain reaction. Put it where the stream reaches the intended first rod, with moderator and control columns as required by the fuel type.

## Fuel Selection

Choose a recipe the reactor can supply consistently. A weak startup response can stem from an obstructed or incorrectly moderated path. A strong response can cause overheating before the average temperature reading catches up. Keep isotope return, shielding and coolant capacity in mind when replacing a fuel family.

## Spent Fuel

Use the crane or autoloader where available, then route the used rod to the correct [processing machine](spent-fuel.md). Keep radioactive inventory away from shared storage and check [radiation controls](radiation.md) before manual handling.

[HBM's Nuclear Tech Wiki — RBMK fuel and rod mechanics](https://nucleartech.wiki/wiki/RBMK) · [Designing an RBMK Reactor](https://nucleartech.wiki/wiki/Guide%3A_Designing_an_RBMK_Reactor)

Wiki image credits · [RBMK Fuel Rod, uploaded by Mellow](https://nucleartech.wiki/wiki/File:Icon_RBMK_Fuel_Rod.png)
