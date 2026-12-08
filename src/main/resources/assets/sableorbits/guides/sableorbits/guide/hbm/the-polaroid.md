---
navigation:
  title: "The Polaroid"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:polaroid
---

# The Polaroid

**The Polaroid** is a special item that changes its texture every time the game is loaded. It is a [reference](https://nucleartech.wiki/wiki/References) to the game [The Binding of Isaac](https://en.wikipedia.org/wiki/The_Binding_of_Isaac_%28video_game%29), which features an [item of the same name](https://bindingofisaacrebirth.fandom.com/wiki/The_Polaroid). In the mod, The Polaroid can depict one of 16 different images, each of them complete with their own hover text message.

If [**The Broken Polaroid**](the-polaroid.md#the-broken-polaroid) is depicted, the player's perception of the world changes slightly.

## Crafting

The polaroid can be crafted with the following recipe:

<Recipe id="hbm:polaroid" />

## Effects

When held in the player's inventory, The Polaroid grants  **Resistance III** as long as the player is below 10hp (5 hearts).

The time until an entity explodes into a mini nuke explosion after being hit by the [Dart Gun](https://nucleartech.wiki/w/index.php?title=Dart_Gun&action=edit&redlink=1)'s timed explosive ammo is determined by the selected server-side Polaroid ID in minutes.

## Randomization

> *"Fate chosen"*

Every time the mod is loaded, a random Polaroid ID between 1 and 18 is chosen. If the chosen ID is either 4 or 9, a new random number is generated until the ID is no longer 4 or 9.

A random Polaroid ID is generated both on clients and dedicated servers separately without synchronization, meaning players in the same world may observe different Polaroids. However, on single player worlds *not* opened to LAN, the client-side and integrated-server-side Polaroid IDs will match. On single player worlds opened to LAN, the server-side Polaroid ID will be the host client's Polaroid ID, and on dedicated servers, there is no way to know the server-side ID other than Polaroid ID 11 through the server-side effects of [The Broken Polaroid](the-polaroid.md#the-broken-polaroid).

[The Glitch](glitch.md) uses the Polaroid ID to randomize its texture as well.

### Possible Polaroids

| ID | Texture | Text | Remarks |
| --- | --- | --- | --- |
| 1 | <WikiCellImage file="UG9sYXJvaWRfMS5wbmc" width="46" height="46" /> | ... | White |
| 2 | <WikiCellImage file="UG9sYXJvaWRfMi5wbmc" width="46" height="46" /> | Clear as glass. | An actual hole in the texture |
| 3 | <WikiCellImage file="UG9sYXJvaWRfMy5wbmc" width="46" height="46" /> | 'M | [missingno](https://en.wikipedia.org/wiki/MissingNo.) |
| 4 | <WikiCellImage file="UG9sYXJvaWRfNC5wbmc" width="46" height="46" /> | It's about time. | [Twilight Sparkle](https://en.wikipedia.org/wiki/Twilight_Sparkle) (never chosen) |
| 5 | <WikiCellImage file="UG9sYXJvaWRfNS5wbmc" width="46" height="46" /> | If you stare long into the abyss, the abyss stares back. | Most well known Nietzsche quote |
| 6 | <WikiCellImage file="UG9sYXJvaWRfNi5wbmc" width="46" height="46" /> | `public Party celebration = new Party();` | [Java](https://en.wikipedia.org/wiki/Java_%28programming_language%29) code |
| 7 | <WikiCellImage file="UG9sYXJvaWRfNy5wbmc" width="46" height="46" /> | V urnerq lbh yvxr EBG13! | Polaroid 6 inverted and upside-down, quote translates to: "I heared you like [ROT13](https://en.wikipedia.org/wiki/ROT13)!" |
| 8 | <WikiCellImage file="UG9sYXJvaWRfOC5wbmc" width="46" height="46" /> | 11011100 | A binary image. Converts to 220 or -36 in decimal. |
| 9 | <WikiCellImage file="UG9sYXJvaWRfOS5wbmc" width="46" height="46" /> | Vg'f nobhg gvzr. | Negative of Polaroid 4 (never chosen). Text is a [ROT13 cipher](https://en.wikipedia.org/wiki/ROT13) of the 4th's. |
| 10 | <WikiCellImage file="UG9sYXJvaWRfMTAucG5n" width="46" height="46" /> | Schrabidium dislikes the [breeding reactor](breeding-reactor-deprecated.md). | Euphemium, no longer directly relevant as the breeding reactor has been soft removed |
| 11 | <WikiCellImage file="UG9sYXJvaWRfMTEucG5n" width="46" height="46" /> | yss stares back.6public Party cel | Broken Polaroid 10, quote is a combination of the latter half of the 5th's and first half of the 6th's, has [special in-game effects](the-polaroid.md#the-broken-polaroid) |
| 12 | <WikiCellImage file="UG9sYXJvaWRfMTIucG5n" width="46" height="46" /> | Red streaks. | ? |
| 13 | <WikiCellImage file="UG9sYXJvaWRfMTMucG5n" width="46" height="46" /> | Q1 | Top right part of a [map](the-polaroid.md#special-ore-map), no longer relevant |
| 14 | <WikiCellImage file="UG9sYXJvaWRfMTQucG5n" width="46" height="46" /> | Q4 | Bottom right part of a map, no longer relevant |
| 15 | <WikiCellImage file="UG9sYXJvaWRfMTUucG5n" width="46" height="46" /> | Q3 | Bottom left part of a map, no longer relevant |
| 16 | <WikiCellImage file="UG9sYXJvaWRfMTYucG5n" width="46" height="46" /> | Q2 | Top left part of a map, no longer relevant |
| 17 | <WikiCellImage file="UG9sYXJvaWRfMTcucG5n" width="46" height="46" /> | Two friends before christmas. | ? |
| 18 | <WikiCellImage file="UG9sYXJvaWRfMTgucG5n" width="46" height="46" /> | Duchess of the boxcars. | Littlepip |

## The Broken Polaroid

> *"Oh, and by the way: The polaroid shifts reality. Things can be different if the polaroid is broken."* - [The Glitch](glitch.md)

If the selected Polaroid ID is 11, aka. **The Broken Polaroid**, a few changes, mostly visual, can be observed by the player.

Certain effects depend solely on the server's Polaroid ID, meaning that even if a player perceives The Polaroid as intact, some changes may still apply. This is irrelevant for non-LAN single player worlds, as the integrated server's Polaroid ID will coincide with the client's.

A comprehensive list of these effects follows (server-side dependent changes will be marked as such):

- Special, alternative capes for certain individuals are rendered.
- Additions to the [catalytic reformer](catalytic-reformer.md)'s model
- The [radar](radar.md)'s GUI display name is set to "Reda".
- Some items are no longer hidden from [NEI](https://ftbwiki.org/Not_Enough_Items): [Book of Boxcars](book-of-boxcars-black-book.md), 3-596-50802-9, [burnt bark](https://nucleartech.wiki/w/index.php?title=Burnt_Bark&action=edit&redlink=1), [DFC Core: Thingy](dark-fusion-core.md).
- 3-596-50802-9 appears in the consumables creative inventory tab
- [Mini nuke](https://nucleartech.wiki/w/index.php?title=Mini_Nuke&action=edit&redlink=1) explosions always display as the green [balefire](balefire.md) variant, overriding the usual 1/100 chance *(server-side Polaroid)*.
- The [FEL](fel.md)'s [digamma](digamma-radiation.md) laser replaces blocks with [digamma matter](https://nucleartech.wiki/w/index.php?title=Digamma_Matter&action=edit&redlink=1) instead of [lingering digamma](https://nucleartech.wiki/wiki/Digamma_Fuel#Meltdown) .*(server-side Polaroid)*
- The Thingy [DFC](dark-fusion-core.md) core appears enchanted and shows a different hover text.
- Different display name and hover text for the [Flipped Mare's leg](https://nucleartech.wiki/w/index.php?title=Flipped_Mare%27s_Leg&action=edit&redlink=1).
- Different hover texts for the following items:

  - [B92](https://nucleartech.wiki/w/index.php?title=B92&action=edit&redlink=1) (has additional variant for Polaroid 18)
  - [Bottle of S~Cola](https://nucleartech.wiki/wiki/Nuka_Cola)
  - [Bottle of S~Cola RAD](https://nucleartech.wiki/wiki/Nuka_Cola)
  - [Charred Crystal](virus-blocks.md)
  - [Cracked Key](red-key.md)
  - [Crystal Horn](virus-blocks.md)
  - [Defabricator](https://nucleartech.wiki/w/index.php?title=Defabricator&action=edit&redlink=1)
  - [DFC Core: Thingy](dark-fusion-core.md)
  - [Dust](dust.md)
  - [Flipped Mare's Leg](https://nucleartech.wiki/w/index.php?title=Flipped_Mare%27s_Leg&action=edit&redlink=1)
  - [Neptunium Ingot](neptunium-237.md)
  - [Red Key](red-key.md)
  - [Semi-Stable Lanthanium Ingot](https://nucleartech.wiki/w/index.php?title=Semi-Stable_Lanthanium_Ingot&action=edit&redlink=1)
  - Shimmer Axe
  - Shimmer Sledge
  - [Stylish Flask](stylish-flask.md)
  - [Tantalium](tantalum.md) (ingot, nugget, polycrystal and powder)
  - The First [Fritz Cola](fritz-cola.md)
  - The First [Korl](korl.md)

## Special Ore Map

<WikiImage file="U3BlY2lhbF9PcmVzX01hcC5wbmc" />

Reconstructed map of the special ore deposits

The Polaroids 13, 14, 15 and 16 show parts of a map that used to represent the locations of the different ores of the special metals. All of the ores have been removed from world generation with release `1.0.27X3878`, except for australian ore ([australium](australium.md)).

The map would be a top-down view of the special ore deposit locations with the top being positive X and the right being positive Z. Each pixel is a 100 block step.

Each colored pixel on the map would represent respective ores deposited within the pixel's area, as follows:

| Color | Ore | Metal | Center (X, Z) |
| --- | --- | --- | --- |
| Yellow | Australian Ore | [Australium](australium.md) | -400, -400 |
| Orange | Weidite | Weidanium | 0, 300 |
| Red | Reiite | Reiium | 0, 0 |
| Blue | Brightblende Ore | Unobtainium | 200, 200 |
| Purple | Dellite | Daffergon | 400, -200 |
| Green | Dollar Green Mineral | Verticium | -300, 200 |

## Gallery

## Trivia

- The Polaroid used to be necessary for authenticating the *ZOMG Cannon* as a superuser.

## Wiki attribution

[The Polaroid](https://nucleartech.wiki/wiki/The_Polaroid) · [Revision 24814](https://nucleartech.wiki/w/index.php?oldid=24814) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=The_Polaroid&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Special Ores Map.png](https://nucleartech.wiki/wiki/File:Special_Ores_Map.png) · MartinTheDragon
- [Polaroid 1.png](https://nucleartech.wiki/wiki/File:Polaroid_1.png)
- [Polaroid 10.png](https://nucleartech.wiki/wiki/File:Polaroid_10.png)
- [Polaroid 11.png](https://nucleartech.wiki/wiki/File:Polaroid_11.png)
- [Polaroid 12.png](https://nucleartech.wiki/wiki/File:Polaroid_12.png)
- [Polaroid 13.png](https://nucleartech.wiki/wiki/File:Polaroid_13.png)
- [Polaroid 14.png](https://nucleartech.wiki/wiki/File:Polaroid_14.png)
- [Polaroid 15.png](https://nucleartech.wiki/wiki/File:Polaroid_15.png)
- [Polaroid 16.png](https://nucleartech.wiki/wiki/File:Polaroid_16.png)
- [Polaroid 17.png](https://nucleartech.wiki/wiki/File:Polaroid_17.png)
- [Polaroid 18.png](https://nucleartech.wiki/wiki/File:Polaroid_18.png)
- [Polaroid 2.png](https://nucleartech.wiki/wiki/File:Polaroid_2.png)
- [Polaroid 3.png](https://nucleartech.wiki/wiki/File:Polaroid_3.png)
- [Polaroid 4.png](https://nucleartech.wiki/wiki/File:Polaroid_4.png)
- [Polaroid 5.png](https://nucleartech.wiki/wiki/File:Polaroid_5.png)
- [Polaroid 6.png](https://nucleartech.wiki/wiki/File:Polaroid_6.png)
- [Polaroid 7.png](https://nucleartech.wiki/wiki/File:Polaroid_7.png)
- [Polaroid 8.png](https://nucleartech.wiki/wiki/File:Polaroid_8.png)
- [Polaroid 9.png](https://nucleartech.wiki/wiki/File:Polaroid_9.png)
