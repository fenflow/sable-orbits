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

In Creative with operator permissions, take a **Station Builder Wand** and a **Proximity Trigger** from Tools and Utilities. Use the wand in the air to open the workshop. Choose **Select 1st corner** and click a block, then mark the opposite corner. **Select 2nd corner** lets you replace the second mark. **Validate** reports problems to fix before testing or exporting.

Use the wand on a trigger to set its radius from 1 to 256 blocks, line of sight, and repeat rule. **Sight required** lets players trigger an event through glass, panes, and other see-through blocks when they are within range. An opaque wall blocks the event. Add actions in the order they should run. Choose **Add radius** for a separate action sequence. For example, a larger radius can announce a warning and a smaller radius can start a countdown. Sneak-use the wand on a target block, reopen the trigger, then select **Use marked block** in the action. A trigger in **Draft inactive** runs when placed as a wreck or in a playtest. **Starts disabled** lets a second trigger enable the radii configured to start disabled.

Choose **Disguise** to make the trigger look and mine like an ordinary building block and use that block's loot table. Sneak-use the wand on a block before opening the trigger to copy the exact placed state, such as a stair's facing. The wand can still open the trigger editor while the disguise is active.

Choose **Invisible on structures** in the disguise picker to hide the trigger in the live wreck. The normal model is visible while you work on an editable draft. Placing a block in a hidden trigger's space removes the trigger.

To drop an HBM item with its native effects, choose **Drop item (native behavior)** and pick the item, count, and target. **NTM Space sky trait** can use the current orbiting body or a body you select. A playtest reports which body and event the action resolves to. Live wrecks apply the selected trait.

Choose **Destructive event** to trigger an explosion, antimatter annihilation, antimatter cluster annihilation, a nuclear blast, or a black hole. Set **Blast power** for an ordinary explosion. Choose a **Variant** for a nuclear blast or black hole. The effect starts at the center of **This trigger** by default. To place it elsewhere, sneak-use the wand on that block, reopen the trigger editor, and choose **Use marked block**. Destructive events run in playtests and can damage the test wreck.

For **Custom Nuke (marked bomb's configuration)**, mark a stocked Custom Nuke in the wreck. The trigger uses that bomb's configured stages. **Custom Nuke (fission preset)** gives you a preset for any target.

Choose **Convert block or multiblock**, then use the wand on the machine to turn its placed footprint into salvage. Choose **Place floating-item salvage** and hold the display item in your off hand to make a breakable floating display. Add scrap or choose a loot table in the editor that opens.

Choose **Place loot pile** and use the wand on the floor where you want the HBM pile. Pick items or copy your off-hand stack and set their counts. New items get a slight random spread across the floor. Use **Randomize positions** to scatter them again, or select an item and set its X, Y and Z offsets directly. Choose **Save** to apply the pile. Players right-click the pile to scatter its contents as item drops. Use the wand on a pile to edit its contents and positions again.

## Make and check loot

Choose **Create loot table** under Tools, or use the wand directly on an empty chest, barrel, HBM storage crate, or safe. Give the table an ID such as `workshop:chests/crane_parts`. Add a pool, then choose items or copy an off-hand stack. Set count ranges, roll counts, and conditions for the pool or individual items. A weighted pool picks one eligible entry per roll. Higher weights make an entry more common. An independent pool rolls each entry separately using its percentage chance.

**Sample** shows how often each item appeared, total items, and how many samples were empty. Pick a time and weather scenario to check a draft in different conditions. **Save table** writes the table to your world's `datapacks/sableorbits-workshop` folder. **Assign table** binds it to the container you clicked. An authored table can also supply salvage or a **Drop loot** action.

## Test and export

To edit a saved structure, choose it with **Browse** or enter its template ID. Choose **Place .nbt**, then use the wand on the face next to the intended first corner. The draft replaces blocks and fluids throughout its bounding box and selects the new bounds. Its triggers start in **Draft inactive**. **Save .nbt** writes the selection to the same world datapack as your loot tables. The workshop can use saved templates immediately. Run `/reload` to load them and the loot tables into the world's datapack registries. Choose a new ID when saving a copy of an installed datapack template.

**Validate**, **Test in orbit**, and **Test falling** use the saved template at the entered ID when it exists. Choose an unused ID to check the current two-corner selection before saving. In an orbital test you arrive on a 3×3 Sable platform 150 blocks from the moving hull and match its velocity. A falling test places the build in the wreck range as it would appear after impact. Open the wand during a test for **Reset test** and **Leave test**.

Save the template, then choose **Export .nbt to the orbital pack**. Choose **Orbital** or **Falling** and select the planets or moons where the wreck should spawn. The list shows worlds with an NTM Space navigation disk. Falling events also require a surface dimension. Choose **Export** to write the pack. Install the reported folder as a datapack to add the wreck and its referenced authored loot tables to the selected event pools.

## Build an assembly

Open **Assembly** on the wand. **Enter assembly** resumes your private Creative project, and **Leave assembly** returns you to your original location. **Add empty sublevel** creates a hull with one iron block. **Load .nbt as a sublevel** opens the template browser and adds the chosen structure as a separate hull clear of existing parts. **Tools** opens the Templates screen, where **Add .nbt to an assembly** adds the named template to the active project.

Walk and fly as in ordinary Creative. Physics starts frozen. Use **Run physics** to let a docking pair latch or settle a tether, then **Freeze physics** to hold the layout for edits. Open **Hull tools** to select the main hull, preview a part's movement or rotation, or highlight a connection. An existing Sable hull can be picked before you enter your first project. Use **Add two-corner selection** to make a new hull directly from your selection. Right-click a docking port with an empty hand to choose whether it locks rotation. Removing power still releases the dock.

Use a **Steel Tether** on two **Steel Tether Anchors** to connect them. Shears cut the line at either endpoint. With Simulated installed, either type of rope can use a Steel Tether Anchor, and steel tethers can use Simulated rope connectors and winches.

**Validate** checks the working project. **Test in orbit** enters a live copy. **Save draft** writes one assembly NBT with its parts and connections. Choose a saved ID with **Browse** or type it in, then choose **Load** to open a working copy. **Export assembly to the orbital pack** opens the same body picker with the event type fixed to **Orbital**.

Choose **Start new assembly** to create a project with one iron-block hull. In the save prompt, **Yes** saves the current project first, **No** discards the working copy, and **Cancel** returns to the current project. Saving to an existing draft ID asks for overwrite confirmation. Decline that confirmation to choose a different ID.
