package space.sableorbit;

import com.ntmspace.rocket.ItemVOTVdrive;
import dev.golem.core.world.Compat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

class ConsoleInventory extends AbstractContainerMenu {
    static final int FLIGHT = 0, STATIONS = 1, RENDEZVOUS = 2, TEAM = 3;
    static final int DRIVE = 10;
    static final int PANEL_SLOTS = 54;
    private static final int HOTBAR = PANEL_SLOTS + 27;
    private static final ResourceLocation BLANK_DRIVE = ResourceLocation.fromNamespaceAndPath("ntmspace", "hard_drive");
    private final SimpleContainer panel = new SimpleContainer(PANEL_SLOTS);
    private final DataSlot activeTab = DataSlot.standalone();

    ConsoleInventory(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(1));
    }

    ConsoleInventory(int id, Inventory inventory, Container computer) {
        super(ConsoleMenus.TYPE.get(), id);
        addDataSlot(activeTab);
        for (int index = 0; index < PANEL_SLOTS; index++) {
            if (index == DRIVE) {
                addSlot(new Slot(computer, 0, 26, 36) {
                    @Override public boolean isActive() { return flightTab(); }
                    @Override public boolean mayPickup(Player player) { return isActive(); }
                    @Override public boolean mayPlace(ItemStack stack) {
                        return isActive() && (stack.getItem() instanceof ItemVOTVdrive
                            || BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(BLANK_DRIVE));
                    }
                    @Override public int getMaxStackSize() { return 1; }
                });
            } else {
                // These slots carry menu text and controls through vanilla container synchronization.
                addSlot(new Slot(panel, index, 0, 0) {
                    @Override public boolean isActive() { return false; }
                    @Override public boolean mayPlace(ItemStack stack) { return false; }
                    @Override public boolean mayPickup(Player player) { return false; }
                });
            }
        }
        Compat.addPlayerInventory(this::addSlot, inventory, 8, 140);
    }

    SimpleContainer getContainer() { return panel; }
    int tab() { return activeTab.get(); }
    void setTab(int tab) { activeTab.set(tab); }
    boolean flightTab() { return tab() == FLIGHT; }
    @Override public boolean stillValid(Player player) { return true; }

    @Override public void clicked(int index, int button, ClickType click, Player player) {
        if (index >= 0 && (index >= slots.size() || !slots.get(index).isActive())) return;
        super.clicked(index, button, click, player);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        var source = getSlot(index);
        if (!source.isActive() || !source.hasItem()) return ItemStack.EMPTY;
        var stack = source.getItem();
        var original = stack.copy();
        boolean moved;
        if (index == DRIVE) {
            moved = moveItemStackTo(stack, PANEL_SLOTS, slots.size(), true);
        } else if (getSlot(DRIVE).mayPlace(stack)) {
            moved = moveItemStackTo(stack, DRIVE, DRIVE + 1, false);
        } else if (index < HOTBAR) {
            moved = moveItemStackTo(stack, HOTBAR, slots.size(), false);
        } else {
            moved = moveItemStackTo(stack, PANEL_SLOTS, HOTBAR, false);
        }
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) source.setByPlayer(ItemStack.EMPTY);
        else source.setChanged();
        source.onTake(player, stack);
        return original;
    }
}
