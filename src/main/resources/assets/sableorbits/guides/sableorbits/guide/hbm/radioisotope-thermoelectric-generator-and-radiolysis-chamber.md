---
navigation:
  title: "Radioisotope Thermoelectric Generator and Radiolysis Chamber"
  parent: sableorbits:hbm/index.md
  position: 100
item_ids:
  - hbm:machine_radiolysis
---

# Radioisotope Thermoelectric Generator and Radiolysis Chamber

<WikiImage file="TWFjaGluZV9SYWRpb2lzb3RvcGVfVGhlcm1vZWxlY3RyaWNfR2VuZXJhdG9yX2FuZF9SYWRpb2x5c2lzX0NoYW1iZXIucG5n" />

The radiolysis machine itself.

The **Radioisotope Thermoelectric Generator and Radiolysis Chamber**, or just the **Radiolysis Chamber** for simplicity, is one of the most efficient RTGs in the mod.

## Crafting

It is made in the assembly machine:

<MachineRecipe id="hbm:assembly_machine/radiolysis" />

## RTG

<WikiImage file="R3VpX3JhZGlvbHlzaXMucG5n" />

The GUI for the radiolysis machine.

It is the most efficient RTG in the mod. It makes twice as much energy as the [RT generator](rtg.md) if the same pellets are used (eg: a single [polonium](polonium-210.md) RTG pellet makes 10 kHE/s in the radiolysis chamber compared to 5 kHE/s with the RT generator.)

In the GUI, the slots for the pellets are found at the right side of it.

## Radiolysis

Its most interesting feature is that it is able to do cracking recipes, just like the [catalytic cracking tower](catalytic-cracking-tower.md).

It can do the same recipes as the cracking tower and at the same quantities, but with the advantage of being much smaller than the cracking tower and not requiring a steam input.

It also has its own unique recipe, there 100 mB of [water](../fluids/water.md) give 80 mB of [hydrogen peroxide](../fluids/hydrogen-peroxide.md) and 20 mB of [liquid hydrogen](../fluids/liquid-hydrogen.md).

The fluid inputs and outputs need to be managed externally, via [barrels](fluids.md) or [tanks](fluids.md).

However, the radiolysis chamber requires at least a heat level of over 100 in order to be able to perform the recipes, otherwise it won't work.

## Sterilization

The sterilization slot (found between the RTG pellet slots and the cracking slots) is used to remove the "Contagion" NBT tag from any item, which only comes from the [MKUNICORN](mkunicorn.md) virus, which can help prevent its spread. This process requires at least 200 heat, and will only sterilize one item every 5 seconds. While it can sterilize food items, it will always void a single item every sterilization cycle, and then if more food is left it will sterilize that if contaminated with the virus.

## Pros and Cons

A comparison between the radiolysis camber and the cracking tower:

### Pros:

- It is a lot smaller than the cracking tower, making it suitable for underground bases;
- With strong RTG pellets, the radiolysis machine can become faster than the cracking tower;
- It produces energy as an added bonus.

### Cons:

- It is more expensive than the cracking tower, requiring [technetium steel](technetium-steel.md) and many thermoelectric elements.

## Wiki attribution

[Radioisotope Thermoelectric Generator and Radiolysis Chamber](https://nucleartech.wiki/wiki/Radioisotope_Thermoelectric_Generator_and_Radiolysis_Chamber) · [Revision 19724](https://nucleartech.wiki/w/index.php?oldid=19724) · [Contributors and revision history](https://nucleartech.wiki/w/index.php?title=Radioisotope_Thermoelectric_Generator_and_Radiolysis_Chamber&action=history)

Text by HBM's Nuclear Tech Wiki contributors, under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Layout adapted for the in-game guide. [Wiki copyright information](https://nucleartech.wiki/wiki/Nuclear_Tech_Wiki:Copyrights).

Image credits

- [Machine Radioisotope Thermoelectric Generator and Radiolysis Chamber.png](https://nucleartech.wiki/wiki/File:Machine_Radioisotope_Thermoelectric_Generator_and_Radiolysis_Chamber.png) · IdkAName · CC BY-SA 4.0
- [Gui radiolysis.png](https://nucleartech.wiki/wiki/File:Gui_radiolysis.png) · Systemcombine · CC BY-SA 4.0
