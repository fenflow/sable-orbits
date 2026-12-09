package space.sableorbit;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

final class DockingPorts {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("sableorbits");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("sableorbits");
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "sableorbits");

    static final Supplier<DockingPortBlock> PORT_10 = BLOCKS.register("docking_port_10", () -> new DockingPortBlock(10));
    static final Supplier<DockingPortBlock> PORT_15 = BLOCKS.register("docking_port_15", () -> new DockingPortBlock(15));
    static final Supplier<DockingPortBlock> PORT_20 = BLOCKS.register("docking_port_20", () -> new DockingPortBlock(20));
    static final Supplier<DockingDoorBlock> DOOR_40 = BLOCKS.register("docking_door_40", () -> new DockingDoorBlock(40));
    static final Supplier<DockingDoorBlock> DOOR_50 = BLOCKS.register("docking_door_50", () -> new DockingDoorBlock(50));
    static final Supplier<BlockEntityType<DockingDoorTile>> DOOR_ENTITY = TYPES.register("docking_door",
        () -> BlockEntityType.Builder.of(DockingDoorTile::new, DOOR_40.get(), DOOR_50.get()).build(null));
    static final Supplier<DockingPortExtenderBlock> EXTENDER = BLOCKS.register("docking_port_io_extender", DockingPortExtenderBlock::new);
    static final Supplier<BlockEntityType<DockingPortTile>> PORT_ENTITY = TYPES.register("docking_port",
        () -> BlockEntityType.Builder.of(DockingPortTile::new, PORT_10.get(), PORT_15.get(), PORT_20.get()).build(null));
    static final Supplier<BlockEntityType<DockingPortExtenderTile>> EXTENDER_ENTITY = TYPES.register("docking_port_io_extender",
        () -> BlockEntityType.Builder.of(DockingPortExtenderTile::new, EXTENDER.get()).build(null));

    private static final Supplier<BlockItem> PORT_10_ITEM = ITEMS.registerSimpleBlockItem("docking_port_10", PORT_10);
    private static final Supplier<BlockItem> PORT_15_ITEM = ITEMS.registerSimpleBlockItem("docking_port_15", PORT_15);
    private static final Supplier<BlockItem> PORT_20_ITEM = ITEMS.registerSimpleBlockItem("docking_port_20", PORT_20);
    private static final Supplier<BlockItem> DOOR_40_ITEM = ITEMS.registerSimpleBlockItem("docking_door_40", DOOR_40);
    private static final Supplier<BlockItem> DOOR_50_ITEM = ITEMS.registerSimpleBlockItem("docking_door_50", DOOR_50);
    private static final Supplier<BlockItem> EXTENDER_ITEM = ITEMS.register("docking_port_io_extender", () ->
        new BlockItem(EXTENDER.get(), new Item.Properties()) {
            @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
                super.appendHoverText(stack, context, tooltip, flag);
                tooltip.add(Component.translatable("tooltip.sableorbits.docking_port_io_extender"));
                tooltip.add(Component.translatable("tooltip.sableorbits.docking_port_io_extender.chain", DockingPortExtenderTile.MAX_CHAIN_LENGTH));
            }
        });

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        DockingSearch.register(bus);
        DockingPortMenu.MENUS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() != CreativeModeTabs.REDSTONE_BLOCKS) return;
            event.accept(PORT_10_ITEM.get());
            event.accept(PORT_15_ITEM.get());
            event.accept(PORT_20_ITEM.get());
            event.accept(DOOR_40_ITEM.get());
            event.accept(DOOR_50_ITEM.get());
            event.accept(EXTENDER_ITEM.get());
        });
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EXTENDER_ENTITY.get(), DockingPortExtenderTile::itemHandler);
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, EXTENDER_ENTITY.get(), DockingPortExtenderTile::fluidHandler);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, EXTENDER_ENTITY.get(), DockingPortExtenderTile::energyHandler);
        });
    }

    static DockingPortBlock widePort(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof DockingPortBlock port && port.wide() ? port : null;
    }

    static void place(UseItemOnBlockEvent event) {
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK || event.getPlayer() == null) return;
        var port = widePort(event.getItemStack());
        if (port == null) return;
        var placement = RocketPlacement.dock(port, event.getUseOnContext());
        event.cancelWithResult(ItemInteractionResult.FAIL);
        if (!placement.placeable()) return;
        if (event.getLevel() instanceof ServerLevel server) {
            if (!port.place(server, event.getPlayer(), placement)) return;
            event.getItemStack().consume(1, event.getPlayer());
        }
        event.setCancellationResult(ItemInteractionResult.sidedSuccess(event.getLevel().isClientSide));
    }
}
