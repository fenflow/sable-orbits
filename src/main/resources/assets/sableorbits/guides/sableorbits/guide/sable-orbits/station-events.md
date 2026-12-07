---
navigation:
  title: Derelicts and Falling Wrecks
  parent: sableorbits:sable-orbits/index.md
  position: 130
item_ids:
  - sableorbits:station_builder
  - sableorbits:station_trigger
---

# Derelicts and Falling Wrecks

Old stations sometimes appear in orbit or fall to the surface. The bundled events occur around Kerbin. A server can configure additional bodies with a datapack.

## Visit an orbital derelict

Watch chat for an old station discovery. Its orange marker appears in the **Stations** map, with the time left before it burns up. Use a fueled ship to [rendezvous](rendezvous.md) with the derelict. These visits are public. Bring a filled oxygen supply and leave room in your inventory for salvage.

A derelict lasts between five and fifteen minutes from discovery. Read the current timer on the map, in the HUD or at the derelict's read-only computer. Return to a surviving visiting ship before the hull expires. Without a visitor left in orbit, the event can send remaining crew into reentry.

## Find a fallen wreck

Falling stations use the same warning and impact behavior as NTM Space's meteors. Give an incoming wreck room to land, then look for its containers. A meteor charm can prevent the strike.

Server operators can trigger the same events with `/sableorbits station event loose` and `/sableorbits station event falling`. Loose events require a configured surface or a stable orbit. Falling events require a configured surface.

## Build a wreck

In Creative with operator permissions, take a **Station Builder Wand** and a **Proximity Trigger** from Tools and Utilities. Use the wand in the air to open the workshop. Select two corners around the build. **Validate** lists problems to fix before testing or exporting.

Use the wand on a trigger to set its radius, line of sight, and repeat rule. Add actions in the order they should run. Choose **Add radius** for a separate action sequence. For example, a larger radius can announce a warning and a smaller radius can start a countdown. Sneak-use the wand on a target block, reopen the trigger, then select **Use marked block** in the action. A trigger in **Draft inactive** runs when placed as a wreck or in a playtest. **Starts disabled** lets a second trigger enable the radii configured to start disabled.

Choose **Disguise** to make the trigger look and mine like an ordinary building block and use that block's loot table. Sneak-use the wand on a block before opening the trigger to copy the exact placed state, such as a stair's facing. The wand can still open the trigger editor while the disguise is active.

To drop an HBM item with its native effects, choose **Drop item (native behavior)** and pick the item, count, and target. **NTM Space sky trait** can use the current orbiting body or a body you select. A playtest reports which body and event the action resolves to. Live wrecks apply the selected trait.

Choose **Convert a block or multiblock**, then use the wand on the machine to turn its placed footprint into salvage. Choose **Place floating-item salvage** and hold the display item in your off hand to make a breakable floating display. Add scrap or choose a loot table in the editor that opens. **Place loot pile** creates a stash players can open with a right-click.

## Make and check loot

Choose **Loot tables** in the workshop, or use the wand directly on an empty chest, barrel, HBM storage crate, or safe. Give the table an ID such as `workshop:chests/crane_parts`. Add a pool, then choose items or copy an off-hand stack. Set count ranges, roll counts, and conditions for the pool or individual items. A weighted pool picks one eligible entry per roll. Higher weights make an entry more common. An independent pool rolls each entry separately using its percentage chance.

**Sample** shows how often each item appeared, total items, and how many samples were empty. Pick a time and weather scenario to check a draft in different conditions. **Save draft** stores the table, and **Assign table** binds it to the container you clicked. An authored table can also supply salvage, loot piles, or a **Drop loot** action.

## Test and export

To edit a saved structure, choose it with **Browse** or enter its template ID. Choose **Place for editing**, then use the wand on the face next to the first empty cell. The structure's bounding box becomes your new selection. Its triggers start in **Draft inactive**. Use **Save draft** to save the selection. Choose a new ID when saving a copy of a datapack template.

**Test moving** spawns the selected build as a private, moving derelict. **Test falling** places it in the fallen-wreck range as it would appear after impact. Hold Shift when choosing either button to test the draft ID entered in the workshop. **Reset test** starts a fresh copy, and **Leave test** returns you to the build area.

Set a template ID and **Save draft**. Choose the body and event type, then use **Preview export**. Reopen the workshop to export the pack. The server prints the folder location. Install that folder as a datapack to add the wreck and its referenced authored loot tables to the event pool.
