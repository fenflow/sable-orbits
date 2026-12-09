package space.sableorbit;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.client.gui.components.Tooltip;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import java.util.*;

@EventBusSubscriber(modid="sableorbits",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class ConsoleScreen extends AbstractContainerScreen<ConsoleInventory> {
    private final Map<Integer,Button> controls = new HashMap<>();
    private final List<String> rows = new ArrayList<>();
    private List<String> previous = List.of();
    private boolean flight;
    private final StationOrbitMap map = new StationOrbitMap();
    private final Map<StationOrbitMap.Contact,Button> contactButtons = new LinkedHashMap<>();
    private List<StationOrbitMap.Contact> directoryRows = List.of();
    private CustomData mapData = CustomData.EMPTY;
    private UUID expandedGroup;
    private String rendezvousQuote = "";
    private boolean directory;
    private int directoryOffset;
    private Button mapAction;
    private int activeTab = -1;
    private static final int ROWS = 4;
    private ItemLore fuelLore = ItemLore.EMPTY;
    private List<List<FormattedCharSequence>> fuelPages = List.of();
    private int fuelPage;
    private Button previousFuelPage, nextFuelPage;
    public ConsoleScreen(ConsoleInventory menu,Inventory inventory,Component title) {
        super(menu,inventory,title);
        imageWidth = 360;
        imageHeight = 224;
    }
    @SubscribeEvent public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(RocketPlacementOutline::init);
    }
    @SubscribeEvent public static void engines(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(DockingPorts.DOOR_ENTITY.get(), ctx -> new DockingDoorRenderer());
        e.registerBlockEntityRenderer(Engines.TILE.get(),ctx -> new EngineRenderer());
        e.registerBlockEntityRenderer(Engines.WHEEL_TILE.get(), ctx -> new ReactionWheelRenderer(ctx.getBlockRenderDispatcher()));
        e.registerBlockEntityRenderer(Fuselages.TILE.get(), ctx -> new FuselageRenderer());
        e.registerBlockEntityRenderer(Fuselages.SOLID_TILE.get(), ctx -> new FuselageRenderer());
    }
    @SubscribeEvent public static void register(RegisterMenuScreensEvent e) {
        e.register(ConsoleMenus.PIN.get(),PinScreen::new);
        e.register(ConsoleMenus.TYPE.get(),ConsoleScreen::new);
        e.register(ConsoleMenus.DERELICT.get(),DerelictScreen::new);
        e.register(FuselageMenu.TYPE.get(), FuselageScreen::new);
        e.register(SolidFuselageMenu.TYPE.get(), SolidFuselageScreen::new);
    }
    @Override protected void init() {
        imageWidth = Math.min(360, width - 4);
        super.init();
        previous = List.of();
        rebuild();
    }
    @Override protected void containerTick() { rebuild(); }
    private String label(int i) {
        var item = menu.getSlot(i).getItem();
        return item.isEmpty() ? "" : item.getHoverName().getString();
    }
    private void button(int slot,int x,int y,int width,String caption) {
        var b = Button.builder(Component.literal(caption),w -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId,slot))
            .bounds(leftPos+x,topPos+y,width,16).build();
        controls.put(slot,addRenderableWidget(b));
    }
    private void rebuild() {
        var snapshot = new ArrayList<String>(54);
        for (int i=0;i<54;i++) snapshot.add(label(i));
        var preview = menu.getSlot(Console.FUEL_PREVIEW).getItem();
        var lore = preview.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        var data = menu.getSlot(Console.MAP).getItem().getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY);
        if (activeTab == menu.tab() && snapshot.equals(previous) && fuelLore.equals(lore) && data.equals(mapData)) return;
        if (previous.isEmpty() || !snapshot.get(Console.FUEL_PREVIEW).equals(previous.get(Console.FUEL_PREVIEW))) fuelPage = 0;
        fuelLore = lore;
        fuelPages = paginateFuel(lore);
        fuelPage = Math.min(fuelPage, lastFuelPage());
        clearWidgets();
        previous = snapshot;
        controls.clear(); rows.clear(); contactButtons.clear(); mapAction = null;
        flight = menu.flightTab();
        mapData = data;
        activeTab = menu.tab();
        directory = activeTab == ConsoleInventory.STATIONS || activeTab == ConsoleInventory.RENDEZVOUS;
        var directoryTag = data.copyTag();
        map.update(directoryTag);
        rendezvousQuote = directoryTag.getString("rendezvousQuote");
        if (!directory) {
            directoryOffset = 0;
            expandedGroup = null;
        }
        int tabWidth = (imageWidth-16)/5;
        button(0,8,17,tabWidth-2,"Flight");
        button(1,8+tabWidth,17,tabWidth-2,"Stations");
        button(2,8+2*tabWidth,17,tabWidth-2,"Rendezvous");
        button(3,8+3*tabWidth,17,tabWidth-2,"Team");
        if (!label(4).isEmpty()) button(4,8+4*tabWidth,17,tabWidth-2,"Access");
        controls.get(activeTab).setFGColor(0x71e3e3);
        if (flight) {
            button(19,8,57,94,"Write station disk");
            button(20,104,57,64,"Land at disk");
            button(21,8,76,160,"Transfer to planet");
            if (lastFuelPage() > 0) {
                previousFuelPage = fuelPageButton(180, "Back", -1);
                nextFuelPage = fuelPageButton(imageWidth-52, "Next", 1);
                updateFuelPageButtons();
            }
        } else if (directory) {
            map.bounds(leftPos+174, topPos+35, imageWidth-180, 182);
            directoryRows = visibleContacts();
            directoryOffset = Math.clamp(directoryOffset, 0, lastDirectoryOffset());
            for (int i=directoryOffset; i<Math.min(directoryRows.size(), directoryOffset+ROWS); i++) {
                var contact = directoryRows.get(i);
                int indent = contact.child() ? 12 : 0;
                int width = 159-indent;
                var row = Button.builder(Component.literal(contactLabel(contact, width)), b -> selectContact(contact))
                    .bounds(leftPos+8+indent,topPos+46+(i-directoryOffset)*16,width,15)
                    .tooltip(Tooltip.create(contactTooltip(contact))).build();
                contactButtons.put(contact,addRenderableWidget(row));
            }
            if (directoryRows.size()>ROWS) {
                mapPageButton(8, "Back", -ROWS).active = directoryOffset>0;
                mapPageButton(120, "Next", ROWS).active = directoryOffset<lastDirectoryOffset();
            }
            if (map.selected()!=null) {
                mapAction = addRenderableWidget(Button.builder(Component.empty(),b -> {
                    var station = map.selected();
                    if (station != null && station.enabled()) ConsoleTarget.send(menu.containerId,station.id(),station.leave());
                }).size(80,15).build());
                updateSelection();
            }
        } else {
            for (int i=0;i<5;i++) {
                int slot = 9+3*i;
                String label = label(slot);
                if (label.isEmpty()) continue;
                int split = label.lastIndexOf(" · ");
                rows.add(split < 0 ? label : label.substring(0,split));
                button(slot,170,36+i*17,125,split < 0 ? "Select" : label.substring(split+3));
                controls.get(slot).active = !label.endsWith(" · Owner") && !label.endsWith(" · Member") && !label.endsWith(" · Invited") && !menu.getSlot(slot).getItem().is(Items.GRAY_DYE);
            }
            if (!label(45).isEmpty()) button(45,imageWidth-116,125,50,"Back");
            if (!label(53).isEmpty()) button(53,imageWidth-62,125,54,"Next");
        }
    }
    private List<StationOrbitMap.Contact> visibleContacts() {
        var ownGroup = map.contacts().stream().filter(StationOrbitMap.Contact::own)
            .map(StationOrbitMap.Contact::group).findFirst().orElse(null);
        var byName = Comparator.comparing(StationOrbitMap.Contact::name, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(StationOrbitMap.Contact::id);
        var parents = map.contacts().stream().filter(c -> !c.child())
            .sorted(Comparator.comparing((StationOrbitMap.Contact c) -> !c.id().equals(ownGroup)).thenComparing(byName)).toList();
        var visible = new ArrayList<StationOrbitMap.Contact>();
        for (var parent : parents) {
            visible.add(parent);
            if (parent.id().equals(expandedGroup)) map.contacts().stream()
                .filter(c -> parent.id().equals(c.parent())).sorted(byName).forEach(visible::add);
        }
        return visible;
    }
    private boolean hasChildren(StationOrbitMap.Contact contact) {
        return !contact.child() && map.contacts().stream().anyMatch(c -> contact.id().equals(c.parent()));
    }
    private String contactLabel(StationOrbitMap.Contact contact, int width) {
        String prefix = hasChildren(contact) ? (contact.id().equals(expandedGroup) ? "▾ " : "▸ ") : "";
        String suffix = contact.derelict() ? " · " + DerelictStatus.formatTime(contact.remaining()) : "";
        return prefix + font.plainSubstrByWidth(contact.name(), width-8-font.width(prefix)-font.width(suffix)) + suffix;
    }
    private Component contactTooltip(StationOrbitMap.Contact contact) {
        var tooltip = Component.literal(contact.name()).append("\n").append(contact.action());
        if (contact.derelict()) tooltip.append("\n").append(StationOrbitMap.remainingLabel(contact));
        if (contact.enabled() && !contact.leave() && !rendezvousQuote.isEmpty()) tooltip.append("\n").append(rendezvousQuote);
        return tooltip;
    }
    private int lastDirectoryOffset() { return Math.max(0,directoryRows.size()-ROWS); }
    private Button mapPageButton(int x, String caption, int step) {
        return addRenderableWidget(Button.builder(Component.literal(caption), b -> {
            directoryOffset += step;
            previous = List.of();
            rebuild();
        }).bounds(leftPos+x, topPos+112, 47, 14).build());
    }
    private void selectContact(StationOrbitMap.Contact contact) {
        var previousGroup = expandedGroup;
        if (contact.child()) expandedGroup = contact.group();
        else if (hasChildren(contact) && (!contact.id().equals(expandedGroup) || !contact.equals(map.selected())))
            expandedGroup = contact.id();
        else expandedGroup = null;

        map.select(contact);
        boolean changedGroup = !Objects.equals(previousGroup, expandedGroup);
        if (changedGroup) directoryRows = visibleContacts();
        int index = directoryRows.indexOf(contact);
        int offset = directoryOffset;
        if (changedGroup && contact.id().equals(expandedGroup)) offset = index;
        else if (index < offset) offset = index;
        else if (index >= offset+ROWS) offset = index-ROWS+1;
        offset = Math.clamp(offset, 0, lastDirectoryOffset());
        if (changedGroup || offset != directoryOffset) {
            directoryOffset = offset;
            previous = List.of();
            rebuild();
        } else updateSelection();
    }
    private void updateSelection() {
        var selected = map.selected();
        if (selected == null || mapAction == null) return;
        contactButtons.forEach((contact,b) -> b.setFGColor(contact.derelict() ? StationOrbitMap.DERELICT_COLOR
            : contact.equals(selected) ? 0x71e3e3 : 0xffffff));
        mapAction.setMessage(Component.literal(selected.action()));
        mapAction.setTooltip(Tooltip.create(contactTooltip(selected)));
        mapAction.active = selected.enabled() && !selected.own();
        positionMapAction();
    }
    private void positionMapAction() {
        int w = map.cardWidth(font);
        var box = map.popup(w);
        mapAction.visible = box != null;
        if (box == null) return;
        mapAction.setWidth(w-4);
        mapAction.setPosition(box.x()+2,box.y()+(map.selected().derelict() ? 22 : 12));
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (directory && button == 0 && (mapAction == null || !mapAction.isMouseOver(x,y))) {
            var hit = map.pick(x,y);
            if (hit != null) {
                selectContact(hit);
                return true;
            }
        }
        return super.mouseClicked(x,y,button);
    }
    private List<List<FormattedCharSequence>> paginateFuel(ItemLore lore) {
        if (lore.lines().isEmpty()) return List.of();
        var entries = lore.lines().stream().map(entry -> font.split(entry, imageWidth-192)).toList();
        var all = entries.stream().flatMap(List::stream).toList();
        if (all.size() <= 16) return List.of(all);

        // Leave room for the buttons. Keep each resource with its quantities and repeat the column heading.
        var pages = new ArrayList<List<FormattedCharSequence>>();
        var heading = entries.getFirst();
        var page = new ArrayList<>(heading);
        for (int i=1;i<entries.size();i++) {
            var entry = entries.get(i);
            if (page.size() > heading.size() && page.size() + entry.size() > 14) {
                pages.add(page);
                page = new ArrayList<>(heading);
            }
            page.addAll(entry);
        }
        pages.add(page);
        return pages;
    }
    private int lastFuelPage() { return Math.max(0, fuelPages.size()-1); }
    private Button fuelPageButton(int x, String name, int step) {
        return addRenderableWidget(Button.builder(Component.literal(name), pressed -> {
            fuelPage += step;
            updateFuelPageButtons();
        }).bounds(leftPos+x, topPos+198, 44, 16).build());
    }
    private void updateFuelPageButtons() {
        previousFuelPage.active = fuelPage > 0;
        nextFuelPage.active = fuelPage < lastFuelPage();
    }
    @Override protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType clickType) {
        super.slotClicked(slot,slotId,mouseButton,clickType);
    }
    @Override protected void renderBg(GuiGraphics g,float t,int mx,int my) {
        int x=leftPos,y=topPos;
        g.fill(x-1,y-1,x+imageWidth+1,y+imageHeight+1,0xff758696);
        g.fill(x,y,x+imageWidth,y+imageHeight,0xff202934);
        g.fill(x+5,y+34,x+(flight || directory ? 171 : imageWidth-5),y+127,0xff111920);
        if (flight && !fuelPages.isEmpty()) g.fill(x+174,y+34,x+imageWidth-5,y+218,0xff111920);
        if (directory) {
            g.fill(x+173,y+34,x+imageWidth-5,y+218,0xff455866);
            map.draw(g,font,minecraft.level.getGameTime()+t,mx,my);
            if (mapAction != null) positionMapAction();
        }
        for (var s : menu.slots) if (s.isActive()) {
            g.fill(x+s.x-1,y+s.y-1,x+s.x+17,y+s.y+17,0xff617280);
            g.fill(x+s.x,y+s.y,x+s.x+16,y+s.y+16,0xff293540);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        String orbit = label(0).replace("Flight · ","");
        g.drawString(font,title,8,5,0xffeef4f6,false);
        g.drawString(font,orbit,imageWidth-8-font.width(orbit),5,0xff9edcc7,false);
        if (flight) {
            g.drawString(font,"Navigation disk",47,41,0xffbacbd6,false);
            var message = font.split(Component.literal(label(Console.FLIGHT_MESSAGE)),158);
            for (int i=0;i<Math.min(message.size(),3);i++) g.drawString(font,message.get(i),10,96+9*i,0xffffbd84,false);
            if (!fuelPages.isEmpty()) {
                g.drawString(font,label(Console.FUEL_PREVIEW),180,40,0xff9edcc7,false);
                var lines = fuelPages.get(fuelPage);
                for (int n=0;n<lines.size();n++) g.drawString(font,lines.get(n),180,55+n*10,0xffe3ebee,false);
                if (lastFuelPage()>0) {
                    String count = (fuelPage+1) + "/" + (lastFuelPage()+1);
                    g.drawCenteredString(font,count,(174+imageWidth-5)/2,202,0xffbacbd6);
                }
            }
        } else if (directory) {
            g.drawString(font,activeTab == ConsoleInventory.RENDEZVOUS ? "Rendezvous contacts" : "Stations in orbit",9,36,0xffbacbd6,false);
            if (directoryRows.size()>ROWS) g.drawCenteredString(font,
                (directoryOffset+1) + "–" + Math.min(directoryRows.size(), directoryOffset+ROWS) + " / " + directoryRows.size(),
                88,115,0xffbacbd6);
        } else {
            for (int i=0;i<rows.size();i++) g.drawString(font,font.plainSubstrByWidth(rows.get(i),154),10,40+17*i,0xffe3ebee,false);
            if (rows.isEmpty()) g.drawString(font,"No team members listed.",10,43,0xffb9cad3,false);
        }
        g.drawString(font,playerInventoryTitle,8,128,0xffb9cad3,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float t) {
        super.render(g,mx,my,t);
        renderTooltip(g,mx,my);
    }
}

