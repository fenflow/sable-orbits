package space.sableorbit;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.*;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

final class ConsoleMenus {
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU,"sableorbits");
    static final Supplier<MenuType<ConsoleInventory>> TYPE = MENUS.register("station_computer",
        () -> new MenuType<>(ConsoleInventory::new, FeatureFlags.DEFAULT_FLAGS));
    static final Supplier<MenuType<PinMenu>> PIN = MENUS.register("station_pin",
        () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(PinMenu::clientMenu));
    static final Supplier<MenuType<DerelictMenu>> DERELICT = MENUS.register("derelict_computer",
        () -> new MenuType<>(DerelictMenu::new, FeatureFlags.DEFAULT_FLAGS));
}
