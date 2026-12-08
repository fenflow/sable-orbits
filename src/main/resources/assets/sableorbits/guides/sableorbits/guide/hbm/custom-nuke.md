---
navigation:
  title: "Custom Nuke"
  parent: sableorbits:hbm/index.md
  position: 200
item_ids:
  - hbm:nuke_custom
---

# Custom Nuke

A **Custom Nuke** allows the player to predefine various explosive and environmental parameters within a customized bomb. Common versatile materials or custom nuke rods/charges are used to fuel and adjust the differing 'stages' within the weapon, allowing its power and scope to be more granularly defined.

<WikiImage file="Q3VzdG9tX251a2UucG5n" />

The custom nuke

<WikiImage file="Q3VzdG9tX251a2VfZ3VpLnBuZw" />

The GUI of a custom nuke at the nuclear stage. Two custom nuke rods, an explosive charge, and a redstone block are used here.

## Crafting

The custom nuke can be crafted in the assembly machine with the following materials:

[Assembly Machine](assembly.md)

<MachineRecipe id="hbm:assembly_machine/customnuke" />

## Stages

- **Conventional Explosives** - The first stage which is necessary for later stages. This stage can accept any material that increases or multiplies the custom nuke conventional explosives stage, such as gunpowder, redstone, TNT, explosive charges, etc. At TNT level 75 and above, it creates a mushroom cloud upon detonating but will not create any [radiation](radiation.md).
- **Nuclear** (requires at least Conventional Explosives level 16) - Can take most radioisotopes and radioactive elements. [uranium-235](uranium-235.md), [neptunium](neptunium-237.md), and [plutonium-239](plutonium-239.md) are examples of what could be used.
- **Thermonuclear/Hydrogen** (requires at least nuclear level 100) - Greatly increases yield and fallout. This stage can take [deuterium](../fluids/deuterium.md) and [tritium](../fluids/tritium.md) cells, as well as [lithium](lithium.md) and tritium-deuterium cakes. Having the hydrogen/thermonuclear stage reduces the effects of the salted stage by 75%.
- **Salted** (requires the nuclear stage) - Increases radiation caused by the nuclear and hydrogen/thermonuclear stages. The salted stage accepts generic [nuclear waste](nuclear-waste.md) and [tungsten](tungsten.md) to mention a few items.
- **Antimatter** (also known as balefire, requires at least nuclear level 50) - The antimatter stage turns the custom nuke into a [balefire](balefire.md) bomb, which can be used in euphemium production much like a dud. The antimatter stage accepts [antimatter](../fluids/antimatter.md) cells, balefire shards, and balefire eggs.
- **Schrabidium** (requires at least nuclear level 50) - Creates a Fölkvanger field that ignores blast resistance and leaves behind no radiation. The schrabidium stage takes any [schrabidium](schrabidium.md) item, including [antischrabidium](../fluids/antischrabidium.md).
- **Anti-mass** (requires the Schrabidium stage) - The final stage of a custom nuke. This stage takes [euphemium](euphemium.md) nuggets and euphemium ingots. As both have the same effective magnitude, nuggets are preferred. Upon detonating, around 100 negative energy rays are shot out of the bomb in random directions, all at once, which delete anything in their path. The range of one of these rays is around 80 blocks, depending on its speed which is also random just like the direction.

## Notes

- Stages determined by prior stages get stronger/more efficient the more powerful the previous stage is. Examples:

  - A better TNT stage results in a higher nuclear efficiency therefore yield.
  - A better nuclear stage increases the effects of a thermonuclear stage.
- This bomb is among the strongest in the entire mod when it is used to its fullest potential.
- There exists a "custom nuke drop upgrade" which causes the bomb to become an entity and drop towards the ground upon activation, detonating when it hits a solid block. This could be utilized on plane structures or even a custom nuke cannon, which works much like the classic TNT cannon.
- The anti-mass stage is rather as labeled as "Ice cream, level unknown."
- The Custom Nuke Kit will only provide a set of Custom Nuke Rods/Charges.

## Wiki attribution

[Custom Nuke](https://nucleartech.wiki/wiki/Custom_Nuke) · [Revision 23947](https://nucleartech.wiki/w/index.php?oldid=23947) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Custom_Nuke&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Custom nuke.png](https://nucleartech.wiki/wiki/File:Custom_nuke.png) · RadiumMarshmallows · CC BY-SA 4.0
- [Custom nuke gui.png](https://nucleartech.wiki/wiki/File:Custom_nuke_gui.png) · RadiumMarshmallows · CC BY-SA 4.0
