package space.sableorbit.guide;

import com.google.gson.JsonParser;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.ItemFluidBucket;
import com.hbm.items.machine.ItemFluidIDMulti;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.items.machine.ItemFluidId;
import com.hbm.items.machine.ItemFluidTank;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class WikiFluidArticles {
    private static volatile Map<String, ResourceLocation> articles = Map.of();

    private WikiFluidArticles() {}

    @SubscribeEvent
    public static void load(FMLClientSetupEvent event) {
        try (var input = WikiFluidArticles.class.getResourceAsStream("/assets/sableorbits/wiki/fluid_articles.json")) {
            if (input == null) throw new IOException("Missing guide fluid article index");
            var entries = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
            var pages = new HashMap<String, ResourceLocation>();
            entries.entrySet().forEach(entry -> pages.put(entry.getKey(),
                ResourceLocation.fromNamespaceAndPath("sableorbits", entry.getValue().getAsString())));
            articles = Map.copyOf(pages);
        } catch (IOException | RuntimeException failure) {
            LogUtils.getLogger().warn("Could not load Sable Orbits fluid articles", failure);
        }
    }

    public static @Nullable ResourceLocation page(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        FluidType fluid = switch (stack.getItem()) {
            case ItemFluidIcon ignored -> ItemFluidIcon.getFluid(stack);
            case ItemFluidBucket ignored -> ItemFluidBucket.getFluid(stack);
            case ItemFluidTank ignored -> ItemFluidTank.getType(stack);
            case ItemFluidId ignored -> ItemFluidId.getFluid(stack);
            case ItemFluidIDMulti ignored -> ItemFluidIDMulti.getType(stack, true);
            default -> null;
        };
        if (fluid == null) return null;
        String name = fluid.getRegistryName();
        return name == null ? null : articles.get(name);
    }
}
