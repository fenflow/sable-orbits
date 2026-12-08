---
navigation:
  title: "Guide: Material Safety"
  parent: sableorbits:hbm/index.md
  position: 260
item_ids:
  - hbm:asbestos_boots
  - hbm:asbestos_helmet
  - hbm:asbestos_legs
  - hbm:asbestos_plate
  - hbm:hazmat_boots
  - hbm:hazmat_boots_grey
  - hbm:hazmat_boots_red
  - hbm:hazmat_grey_kit
  - hbm:hazmat_helmet
  - hbm:hazmat_helmet_grey
  - hbm:hazmat_helmet_red
  - hbm:hazmat_kit
  - hbm:hazmat_legs
  - hbm:hazmat_legs_grey
  - hbm:hazmat_legs_red
  - hbm:hazmat_paa_boots
  - hbm:hazmat_paa_helmet
  - hbm:hazmat_paa_legs
  - hbm:hazmat_paa_plate
  - hbm:hazmat_plate
  - hbm:hazmat_plate_grey
  - hbm:hazmat_plate_red
  - hbm:hazmat_red_kit
---

# Guide: Material Safety

Many materials and items in the mod can present hazards to handling, and similarly to real life, some of these hazards are not immediately intuitive. Radiation exposure can silently cripple your character without ways of detecting and mitigating its effects. Hydroreactive elements can violently explode if kept in your inventory and you encounter rain or water. Pyrophoric elements can set your character on fire if you don't have a set of tungsten reachers in your inventory. You can even contract lung illnesses if you don't pack suitable protection against coal fumes and asbestos!

This guide will help protect you from the dangers of the world, and equip you with vital knowledge to master the atom and the rest of the natural world, hazards and all.

## Particulate and Gas

A hazard that you are going to immediately encounter as you start a new world is coal dust, which can cause [black lung](https://nucleartech.wiki/wiki/Lung_Diseases#Black_Lung). This can wreak havoc on your lungs, causing you to suffer weakness, and begin coughing blood and soot. Protecting yourself from these deadly dust particles is quite simple however. All you need is a simple to craft mask. Cloth can be created from wool and string in the crafting table, and then either dropped in water to soak them, or held and right-clicked to urinate on them. Urine creates a more effective protection against chemical gases, while water only protects against dust.

 Crafting Table

Cloth

Crude Protective Mask

Trench Mask

<Recipe id="hbm:rag" />

<Recipe id="hbm:mask_rag" />

<Recipe id="hbm:mask_piss" />

Note that neither of these will protect against the finer particulates of  [asbestos](asbestos.md), which can cause [mesothelioma](https://nucleartech.wiki/wiki/Lung_Diseases#Mesothelioma). You'll need to find masks that protect against **particulates** (not just **airborne particles**). The earliest way to protect against these particulates is a [gas mask filter](gas-masks-and-filters.md). These filters must be attached to a gas mask by equipping the gas mask, and right-clicking while holding the filter.

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/filtercoal" />

<Recipe id="hbm:gas_mask_filter" />

## Radiation

*Main Page: [Radiation](radiation.md)*

Although 'radiation' can refer to any emission of energy as waves or particles, NTM specifically has [ionizing radiation](https://en.wikipedia.org/wiki/Ionizing_radiation) as its greatest hazard. Radiation is emitted in several different ways and is by far the most dangerous hazard — your radiation dose will not decrease without intervention, and is associated with crippling maluses leading up to death at 1000 RADs absorbed.

<WikiImage file="UmFkX1Byb3RlY3Rpb25fR3JhcGgucG5n" />

A graph showing the relationship between protection level and radiation received. At 0.3 protection, your dose is halved.

### Protection

Thankfully, there are multiple measures that can *generally* reduce your radiation intake. Radiation resistance determines how much is blocked; the actual amount of radiation you absorb is equal to rads×10−resistance. As a result, a little will go a long way at first, but further increases will matter less and less for the less radioactive items. For example, Handling a few ingots of  [plutonium-239](plutonium-239.md) will be dangerous without having a radiation resistance of at least 1, which will reduce their radiation by 90%, or 0.5 RAD/s per ingot, but it won't really change much if you're handling a  [balefire shard](balefire.md) with its 30,000RAD/s, which will require at least a resistance value of 4 to be somewhat safe to handle, which is a difficult task until you have access to some late-game [armors](https://nucleartech.wiki/wiki/Armors) and [armor mods](armor-attachments.md).

Radiation resistance can be improved by:

- Wearing any armor. all armor pieces (especially power armors) have base resistance values, which will form the bulk of your protection.

- Equipping armor mods using the [armor modification table](armor-modifications.md). Claddings are the best way to squeeze additional protection out of an existing armor set. Later on, the  [liquidator medal](armor-attachments.md) can be used to deduct a flat 10 RAD/s from your radiation dosage, practically nullifying radiation with a high-enough resistance.
- Using [Rad-X](rad-x.md). The additional 0.2 resistance is a great help for the early game, as most metal armors have very low protection (\<25%).
- Standing on top of a [player decontaminator](player-decontaminator.md). The decontaminator will subtract 10 RAD/s from your dosage, making it a great choice for handling radioactive items like  [uranium](uranium.md) early-on.

 Crafting Table

**Helmet**

<Recipe id="hbm:liquidator_helmet" />

**Chestplate**

<Recipe id="hbm:liquidator_plate" />

**Leggings**

**Boots**

<Recipe id="hbm:liquidator_boots" />

*Recipe for the liquidator suit, with the highest resistance of any armor before [petroleum processing](petroleum.md), ideal for early game protection.*

<WikiImage file="RGVjb250YW1pbmF0b3JfYW5kX0lvZGluZV9QaWxsLnBuZw" />

Iodine pills can help in a pinch, but the decontaminator is free!

### Exposure

#### Contamination

Certain blocks like [fallout](fallout.md) and the flames from a [balefire explosion](https://nucleartech.wiki/wiki/Balefire_Explosion) will give you (and other mobs) the **contaminated** status effect. It will slowly tick up your contamination by as many RAD/s as the level, e.g. Contaminated 2 gives 2 RAD/s. Items that cure potion effects, like the iodine pill or even a bucket of milk, can remove it; the [player decontaminator](player-decontaminator.md) is usually the best choice though, as it removes the effect on its own.

#### Chunk Radiation

The world itself is governed by a fairly simple, chunk-based radiation system: radioactive blocks will contribute RAD/s to a chunk, which will slowly spread out to other chunks and irradiate any entities present. Additionally, trees and grass will begin to die above 10 RAD/s (for some reason, the config option changing the threshold is unused).

[Radiation absorbers](https://nucleartech.wiki/wiki/Radiation_Absorbers) directly counteract chunk radiation, removing a set amount of rads from their chunk every half second. Although absorbers will eliminate chunk radiation for the most part, most entities will still experience a small trickle of RAD/s.

#### Ray-Cast Radiation

<WikiImage file="RGVtb25fQ29yZV9MYW1wLnBuZw" />

Be wary - some ray-casting sources do *not* burn out.

The most realistic (and scariest) type of radiation present in NTM. Radiation is emitted from the source and directly irradiates mobs and the player, being only partially blocked by blast-resistant blocks. This type of radiation is usually reserved for fatally-radioactive sources, such as the burning debris of an [RBMK](rbmk.md) or a [ZIRNOX](zirnox.md). In either case, being directly exposed will *instantly kill you*, even with the best protection early-on.

There's little that can be done; the best choice is to **avoid** this type. Placing plenty of resistant blocks like concrete between you and the source, as well as standing *far* away from it, will drastically reduce the dosage. For both the [RBMK](rbmk.md) and [ZIRNOX](zirnox.md), you can significantly reduce the radioactivity by extinguishing them with a foam or sand [fire extinguisher](fire-extinguisher.md) or even just letting them burn out with time.

## Other Hazards

*See: [Item Mechanics](https://nucleartech.wiki/wiki/Item_Mechanics)*

### Pyrophoric

These materials will immediately combust the player when held, but this danger can be easily mitigated with a simple tool, a set of **tungsten reachers**. These are crafted fairly easily with just tungsten and latex. These reachers also have the bonus of reducing radiation received by items stored in your inventory down to the square root of their original values, which is a lot more effective when carrying extremely radioactive items.

<Recipe id="hbm:reacher" />

### Hydroreactive

Protecting yourself while handling hydroreactive elements is simple, do not let them contact water! This however may be easier said than done, as being rained upon while carrying these elements in your inventory is enough to cause them to violently react, destroying all hydroreactive items immediately and causing a decent explosion. Make sure to stay under a roof when handling these elements, and do not enter any pools of water. There is no other way to mitigate the danger of hydroreactive elements, so plan ahead when building your workspaces and factories.

### Flammable / Explosive

Similarly to hydroreactive elements, these will immediately combust upon contact with lava or fire (whether that be in the environment, or while inside a players inventory), causing an explosion, holding flammable and pyrophoric elements without a tungsten reacher is a very dangerous combination, so plan accordingly.

### Blinding

Usually caused by  [schrabidium](schrabidium.md) and other [schrabidic](https://nucleartech.wiki/wiki/Category:Schrabidic) compounds. It causes blindness when held due to the bright light emitted, but it goes away after 5 seconds when removed from your inventory. You can also be blinded by an [FEL](fel.md) running with a visible light emitting crystal, however this is permanent, and must be removed by drinking milk or taking an iodine pill.

### Digamma Radiation

*Main Page: [Digamma Radiation](digamma-radiation.md)*

Digamma radiation (DRX) functions similarly to normal radiation, except that instead of increasing radiation level that eventually causes increasingly severe symptoms of radiation sickness until instant death, it slowly reduces your maximum health, until treated or death. Items that emit DRX are usually lategame to endgame, such as the [balefire bomb](balefire-bomb.md), and the effect doesn't travel into the environment very far, so don’t worry about it too much until then.

## Wiki attribution

[Guide: Material Safety](https://nucleartech.wiki/wiki/Guide:_Material_Safety) · [Revision 24083](https://nucleartech.wiki/w/index.php?oldid=24083) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Guide%3A_Material_Safety&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Rad Protection Graph.png](https://nucleartech.wiki/wiki/File:Rad_Protection_Graph.png) · Mellow · CC BY-SA 4.0
- [Decontaminator and Iodine Pill.png](https://nucleartech.wiki/wiki/File:Decontaminator_and_Iodine_Pill.png) · Ithis · CC BY-SA 4.0
- [Demon Core Lamp.png](https://nucleartech.wiki/wiki/File:Demon_Core_Lamp.png) · Ithis · CC BY-SA 4.0
