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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import java.util.*;

@EventBusSubscriber(modid="sableorbits",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class ConsoleScreen extends AbstractContainerScreen<ChestMenu> {
    private final Map<Integer,Button> controls = new HashMap<>();
    private final List<String> rows = new ArrayList<>();
    private List<String> previous = List.of();
    private boolean flight;
    private ItemLore fuelLore = ItemLore.EMPTY;
    private List<List<FormattedCharSequence>> fuelPages = List.of();
    private int fuelPage;
    private Button previousFuelPage, nextFuelPage;
    public ConsoleScreen(ChestMenu menu,Inventory inventory,Component title) {
        super(menu,inventory,title);
        imageWidth = 360;
        imageHeight = 224;
    }
    @SubscribeEvent public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(RocketPlacementOutline::init);
    }
    @SubscribeEvent public static void engines(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(Engines.TILE.get(),ctx -> new EngineRenderer());
        e.registerBlockEntityRenderer(Engines.WHEEL_TILE.get(), ctx -> new ReactionWheelRenderer(ctx.getBlockRenderDispatcher()));
        e.registerBlockEntityRenderer(Fuselages.TILE.get(), ctx -> new FuselageRenderer());
        e.registerBlockEntityRenderer(Fuselages.SOLID_TILE.get(), ctx -> new FuselageRenderer());
    }
    @SubscribeEvent public static void register(RegisterMenuScreensEvent e) {
        e.register(ConsoleMenus.PIN.get(),PinScreen::new);
        e.register(ConsoleMenus.TYPE.get(),ConsoleScreen::new);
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
        if (snapshot.equals(previous) && fuelLore.equals(lore)) return;
        if (previous.isEmpty() || !snapshot.get(Console.FUEL_PREVIEW).equals(previous.get(Console.FUEL_PREVIEW))) fuelPage = 0;
        fuelLore = lore;
        fuelPages = paginateFuel(lore);
        fuelPage = Math.min(fuelPage, lastFuelPage());
        clearWidgets();
        previous = snapshot;
        controls.clear(); rows.clear();
        flight = menu.getSlot(19).getItem().is(Items.WRITABLE_BOOK);
        int tabWidth = (imageWidth-16)/5;
        button(0,8,17,tabWidth-2,"Flight");
        button(1,8+tabWidth,17,tabWidth-2,"Stations");
        button(2,8+2*tabWidth,17,tabWidth-2,"Rendezvous");
        button(3,8+3*tabWidth,17,tabWidth-2,"Team");
        if (!label(4).isEmpty()) button(4,8+4*tabWidth,17,tabWidth-2,"Access");
        if (flight) {
            button(19,8,57,94,"Write station disk");
            button(20,104,57,64,"Land at disk");
            button(21,8,76,160,"Transfer to planet");
            if (lastFuelPage() > 0) {
                previousFuelPage = fuelPageButton(180, "Back", -1);
                nextFuelPage = fuelPageButton(imageWidth-52, "Next", 1);
                updateFuelPageButtons();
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
    private boolean visibleSlot(Slot s) { return s.index >= 54 || (flight && s.index == 10); }
    @Override protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType clickType) {
        if (slot == null || visibleSlot(slot)) super.slotClicked(slot,slotId,mouseButton,clickType);
    }
    @Override protected void renderSlot(GuiGraphics g, Slot s) { if (visibleSlot(s)) super.renderSlot(g,s); }
    @Override protected void renderSlotHighlight(GuiGraphics g,Slot s,int x,int y,float t) {
        if (visibleSlot(s)) super.renderSlotHighlight(g,s,x,y,t);
    }
    @Override protected void renderBg(GuiGraphics g,float t,int mx,int my) {
        int x=leftPos,y=topPos;
        g.fill(x-1,y-1,x+imageWidth+1,y+imageHeight+1,0xff758696);
        g.fill(x,y,x+imageWidth,y+imageHeight,0xff202934);
        g.fill(x+5,y+34,x+(flight ? 171 : imageWidth-5),y+125,0xff111920);
        if (flight && !fuelPages.isEmpty()) g.fill(x+174,y+34,x+imageWidth-5,y+218,0xff111920);
        for (var s : menu.slots) if (visibleSlot(s)) {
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
        } else {
            for (int i=0;i<rows.size();i++) g.drawString(font,font.plainSubstrByWidth(rows.get(i),154),10,40+17*i,0xffe3ebee,false);
            if (rows.isEmpty()) g.drawString(font,"No stations listed in this orbit.",10,43,0xffb9cad3,false);
        }
        g.drawString(font,playerInventoryTitle,8,128,0xffb9cad3,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float t) {
        super.render(g,mx,my,t);
        if (hoveredSlot != null && visibleSlot(hoveredSlot)) renderTooltip(g,mx,my);
    }
}

