package space.sableorbit;

import com.ntmspace.tileentity.station.TileEntityOrbitalStationComputer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

final class DerelictMenu extends AbstractContainerMenu {
    private final TileEntityOrbitalStationComputer computer;
    private final ServerSubLevel root;
    private final DataSlot countdown = DataSlot.standalone();

    DerelictMenu(int id, Inventory inventory) {
        this(id, null, null);
    }

    private DerelictMenu(int id, TileEntityOrbitalStationComputer computer, ServerSubLevel root) {
        super(ConsoleMenus.DERELICT.get(), id);
        this.computer = computer;
        this.root = root;
        addDataSlot(countdown);
        if (root != null) countdown.set(DerelictStatus.remaining(root));
    }

    static void open(ServerPlayer player, TileEntityOrbitalStationComputer computer, ServerSubLevel root) {
        player.openMenu(new SimpleMenuProvider((id, inv, pilot) -> new DerelictMenu(id, computer, root),
            Component.translatable("screen.sableorbits.derelict.title")));
    }

    @Override public void broadcastChanges() {
        if (root != null) countdown.set(DerelictStatus.remaining(root));
        super.broadcastChanges();
    }

    int remaining() { return countdown.get(); }

    @Override public boolean stillValid(Player player) {
        return computer == null || DerelictStatus.remaining(root) >= 0
            && PinMenu.inRange(player, computer) && StationAccess.locate(computer).root() == root;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
