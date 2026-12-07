---
navigation:
  title: Station Builder Tools
  parent: sableorbits:station-workshop/index.md
  position: 10
item_ids:
  - sableorbits:station_builder
  - sableorbits:station_trigger
  - sableorbits:steel_tether
  - sableorbits:steel_tether_anchor
---

# Station Builder Tools

## Build a wreck

In Creative with operator permissions, take a **Station Builder Wand** and a **Proximity Trigger** from Tools and Utilities. Use the wand in the air to open the workshop. Select two corners around the build. **Validate** lists problems to fix before testing or exporting.

Use the wand on a trigger to set its radius from 1 to 256 blocks, line of sight, and repeat rule. **Sight required** lets players trigger an event through glass, panes, and other see-through blocks when they are within range. An opaque wall blocks the event. Add actions in the order they should run. Choose **Add radius** for a separate action sequence. For example, a larger radius can announce a warning and a smaller radius can start a countdown. Sneak-use the wand on a target block, reopen the trigger, then select **Use marked block** in the action. A trigger in **Draft inactive** runs when placed as a wreck or in a playtest. **Starts disabled** lets a second trigger enable the radii configured to start disabled.

Choose **Disguise** to make the trigger look and mine like an ordinary building block and use that block's loot table. Sneak-use the wand on a block before opening the trigger to copy the exact placed state, such as a stair's facing. The wand can still open the trigger editor while the disguise is active.

Choose **Invisible on structures** in the disguise picker to hide the trigger in the live wreck. The normal model is visible while you work on an editable draft. Placing a block in a hidden trigger's space removes the trigger.

To drop an HBM item with its native effects, choose **Drop item (native behavior)** and pick the item, count, and target. **NTM Space sky trait** can use the current orbiting body or a body you select. A playtest reports which body and event the action resolves to. Live wrecks apply the selected trait.

Choose **Destructive event** to trigger an explosion, antimatter annihilation, antimatter cluster annihilation, a nuclear blast, or a black hole. Set **Blast power** for an ordinary explosion. Choose a **Variant** for a nuclear blast or black hole. The effect starts at the center of **This trigger** by default. To place it elsewhere, sneak-use the wand on that block, reopen the trigger editor, and choose **Use marked block**. Destructive events run in playtests and can damage the test wreck.

For **Custom Nuke (marked bomb's configuration)**, mark a stocked Custom Nuke in the wreck. The trigger uses that bomb's configured stages. **Custom Nuke (fission preset)** gives you a preset for any target.

Choose **Convert a block or multiblock**, then use the wand on the machine to turn its placed footprint into salvage. Choose **Place floating-item salvage** and hold the display item in your off hand to make a breakable floating display. Add scrap or choose a loot table in the editor that opens. **Place loot pile** lays out a small cluster of items on the floor. Players right-click the pile to scatter its contents as item drops. Use the off-hand display item or pick one in the pile editor to represent rewards drawn from a loot table.

## Make and check loot

Choose **Loot tables** in the workshop, or use the wand directly on an empty chest, barrel, HBM storage crate, or safe. Give the table an ID such as `workshop:chests/crane_parts`. Add a pool, then choose items or copy an off-hand stack. Set count ranges, roll counts, and conditions for the pool or individual items. A weighted pool picks one eligible entry per roll. Higher weights make an entry more common. An independent pool rolls each entry separately using its percentage chance.

**Sample** shows how often each item appeared, total items, and how many samples were empty. Pick a time and weather scenario to check a draft in different conditions. **Save table** writes the table to your world's `datapacks/sableorbits-workshop` folder. **Assign table** binds it to the container you clicked. An authored table can also supply salvage, loot piles, or a **Drop loot** action.

## Test and export

To edit a saved structure, choose it with **Browse** or enter its template ID. Choose **Place for editing**, then use the wand on the face next to the intended first corner. The draft replaces existing blocks and fluids throughout the structure's bounding box. That box becomes your new selection. Its triggers start in **Draft inactive**. **Save draft** writes the structure to the same world datapack as your loot tables. The workshop can use saved drafts immediately. Run `/reload` to load the current templates and loot tables into the world's datapack registries. Choose a new ID when saving a copy of an installed datapack template.

**Test moving** spawns the selected build as a private, moving derelict. You arrive on a 3×3 Sable platform 150 blocks from its hull, moving alongside it as in a rendezvous. **Test falling** places the build in the fallen-wreck range as it would appear after impact. Hold Shift when choosing either button to test the draft ID entered in the workshop. **Reset test** starts a fresh copy, and **Leave test** returns you to the build area.

Set a template ID and **Save draft**. Choose the body and event type, then use **Preview export**. Reopen the workshop to export the pack. The server prints the folder location. Install that folder as a datapack to add the wreck and its referenced authored loot tables to the event pool.

## Build an assembly

Open **Assembly** on the wand. Choose **Add part** and use the wand on each assembled Sable hull you want to include, then select the main hull. **Enter edit orbit** copies the selection to your private Creative space. An empty selection starts with a small hull. Use **New hull** to make another part. **Tools** opens the regular corner, trigger, loot, and salvage tools. A two-corner selection can also become a new hull with **Add two-corner selection**.

Walk and fly as in ordinary Creative. Physics starts frozen. Choose a part and enter movement or rotation relative to the main hull, then inspect the preview outline before applying it. Select a connection to highlight its endpoints. Use **Run physics** to let a docking pair latch or settle a tether. Right-click a docking port with an empty hand to choose whether it locks rotation. Removing power still releases the dock.

Use a **Steel Tether** on two **Steel Tether Anchors** to connect them. Shears cut the line at either endpoint. With Simulated installed, either type of rope can use a Steel Tether Anchor, and steel tethers can use Simulated rope connectors and winches.

**Save draft** writes one assembly NBT with its parts and connections. **Test moving** enters a live copy. **Leave test** returns you to the edit orbit, and **Leave edit orbit** returns to your original world location. Choose a body and **Export orbital pack** to add the saved assembly to that body's event pool. Install the exported pack and run `/reload` to make it available to orbital events.

To clear the workspace for another project, choose **Start new Assembly**. **Yes** saves the current project under the entered ID before opening a fresh edit orbit. **No** discards the working copy and keeps earlier saved drafts. **Cancel** returns to the current project. Use **Browse** and **Open saved assembly** to return to a saved project.
