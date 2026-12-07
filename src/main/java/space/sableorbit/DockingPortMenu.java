package space.sableorbit;

import dev.golem.core.world.Protection;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import javax.annotation.Nullable;
import java.util.function.Supplier;

final class DockingPortMenu extends AbstractContainerMenu {
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "sableorbits");
    static final Supplier<MenuType<DockingPortMenu>> TYPE = MENUS.register("docking_port",
        () -> new MenuType<>(DockingPortMenu::new, FeatureFlags.DEFAULT_FLAGS));
    static final int UNLOCK = 0;
    static final int LOCK = 1;

    private final DockingPortTile port;
    private final BlockPos anchor;
    private final DataSlot rotation = addDataSlot(DataSlot.standalone());
    private final DataSlot latch = addDataSlot(DataSlot.standalone());

    private DockingPortMenu(int id, Inventory inventory) {
        this(id, null, BlockPos.ZERO);
    }

    private DockingPortMenu(int id, @Nullable DockingPortTile port, BlockPos anchor) {
        super(TYPE.get(), id);
        this.port = port;
        this.anchor = anchor;
        syncPort();
    }

    static boolean open(ServerPlayer player, DockingPortTile port, BlockPos anchor) {
        return mayUse(player, port, anchor) && player.openMenu(new SimpleMenuProvider(
            (id, inventory, pilot) -> new DockingPortMenu(id, port, anchor), port.getBlockState().getBlock().getName())).isPresent();
    }

    private static boolean mayUse(ServerPlayer player, DockingPortTile port, BlockPos anchor) {
        var level = player.serverLevel();
        if (!player.mayBuild() || player.isSpectator() || port.getLevel() != level || DockingPortBlock.tileAt(level, anchor) != port) return false;
        var projectedAnchor = Sable.HELPER.projectOutOfSubLevel(level, anchor.getCenter());
        var projectedPlayer = Sable.HELPER.projectOutOfSubLevel(level, player.position());
        if (projectedPlayer.distanceToSqr(projectedAnchor) > 64) return false;
        var world = BlockPos.containing(projectedAnchor);
        return level.getWorldBorder().isWithinBounds(world) && level.mayInteract(player, world);
    }

    @Override public boolean stillValid(Player player) {
        return port == null || player instanceof ServerPlayer pilot && mayUse(pilot, port, anchor);
    }

    @Override public boolean clickMenuButton(Player player, int button) {
        if ((button != LOCK && button != UNLOCK) || port == null || player.containerMenu != this
                || !(player instanceof ServerPlayer pilot) || !stillValid(pilot)) return false;
        var level = pilot.serverLevel();
        var projectedMaster = BlockPos.containing(Sable.HELPER.projectOutOfSubLevel(level, port.getBlockPos().getCenter()));
        if (!level.getWorldBorder().isWithinBounds(projectedMaster) || !level.mayInteract(pilot, projectedMaster)
                || !Protection.mayAlter(level, projectedMaster, Protection.Source.of(pilot), Protection.Cause.PLACEMENT)) return false;
        return port.setRotationLocked(button == LOCK);
    }

    private void syncPort() {
        if (port == null) return;
        rotation.set(port.rotationLocked() ? LOCK : UNLOCK);
        latch.set(port.partner() == null ? 0 : port.latchRotationLocked() ? 2 : 1);
    }

    @Override public void broadcastChanges() {
        syncPort();
        super.broadcastChanges();
    }

    boolean rotationLocked() { return rotation.get() == LOCK; }
    int latch() { return latch.get(); }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
