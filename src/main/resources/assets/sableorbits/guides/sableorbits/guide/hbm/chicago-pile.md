---
navigation:
  title: "Chicago Pile"
  parent: sableorbits:hbm/index.md
  position: 290
item_ids:
  - hbm:pile_block
  - hbm:pile_brick
  - hbm:pile_loader
  - hbm:pile_vent
  - hbm:pile_control
  - hbm:pile_rod_mk2_ra226be
  - hbm:pile_rod_mk2_po210be
  - hbm:pile_rod_mk2_zr
  - hbm:pile_rod_mk2_nu
  - hbm:pile_rod_mk2_pu239
  - hbm:pile_rod_mk2_rgp
  - hbm:pile_rod_mk2_waste
  - hbm:pile_rod_mk2_thorium
  - hbm:pile_rod_mk2_thorium_fuel
---

# Chicago Pile

The Chicago Pile is a graphite reactor for converting rods into new isotopes. Build it before attempting the more elaborate steam and coolant networks of the [ZIRNOX](zirnox.md) or [RBMK](rbmk.md). Continuum has its own Chicago Pile graphite bricks and rod family.

![5x5x5 chicago pile](../figures/5x5x5_chicago_pile.png)

## Construction

Build a rectangular solid from Chicago Pile graphite bricks. The wiki describes side lengths from 5 to 15 blocks. Use a hand drill on the interior of a side face to establish the core. The side you drill establishes the direction of the fuel channels. Drill further holes from the appropriate faces and lay out each path so it does not cross another channel.

| Channel | Face to drill | What it connects |
| --- | --- | --- |
| Fuel | Side faces aligned with the core | Fuel loading port to fuel ejection port |
| Ventilation | Side faces perpendicular to the fuel direction | Air inlet to air outlet |
| Control | Top or bottom | Control rods to the graphite pile |

### Components

- Attach a **Fuel Loader** at a fuel inlet. Right-click with a rod to stage it, then interact again or send a redstone signal to push it into the channel. A channel holds one rod per block of length. Adding a rod to a full channel ejects the last one at the opposite end. The loader display reports channel temperature and the rod at that end.
- Attach a **Vent** to each active cooling inlet. Feed compressed air and check the spinning fan and outlet effects before loading fuel. A vent acts on nearby fuel channels above and below it, so cooling paths need to be part of the original layout.
- Fit a **Control Rod** to the top or bottom control channel. At 0% withdrawal it suppresses interactions most strongly. At 100% withdrawal it is out. Redstone can switch between those positions and a [radio controller](radio-controls.md) can request a particular setting.

### Recipes

Look up the Pile's Fuel Loader, Vent, and Control Rod individually. They are installed onto the graphite structure after drilling. The drill is also used for the graphite itself, so make it before sealing the reactor into an enclosure.

## Fuel

The core can have several active fuel channels at once. Some rods supply starter neutrons and others need exposure in order to breed. A uranium rod can become a plutonium rod after enough flux. Loading every channel at the start makes changes in heat harder to manage, especially after a breeder rod changes type.

### Recipes and processing

Choose a rod from the Chicago Pile family. The recipe viewer shows how to make starter rods and how to process bred rods. Some outputs belong in [PUREX](spent-fuel.md). Give the ejection port a clear destination and use [radiation protection](radiation.md) when retrieving irradiated rods.

## Trivia

The name comes from Chicago Pile-1, the first artificial reactor to sustain a nuclear chain reaction.

[HBM's Nuclear Tech Wiki — Chicago Pile](https://nucleartech.wiki/wiki/Chicago_Pile)

Wiki image credits · [5x5x5 chicago pile, uploaded by IdkAName](https://nucleartech.wiki/wiki/File:5x5x5_chicago_pile.png)
