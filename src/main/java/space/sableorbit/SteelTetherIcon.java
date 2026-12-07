package space.sableorbit;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;

@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
final class SteelTetherIcon implements SpriteSource {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("sableorbits", "steel_tether_icon");
    private static final ResourceLocation SPRITE = ResourceLocation.fromNamespaceAndPath("sableorbits", "item/steel_tether");
    private static final ResourceLocation HBM_ROPE = ResourceLocation.fromNamespaceAndPath("hbm", "textures/items/plant_item.rope.png");
    private static final SpriteSourceType TYPE = new SpriteSourceType(MapCodec.unit(new SteelTetherIcon()));

    @SubscribeEvent
    static void register(RegisterSpriteSourceTypesEvent event) {
        event.register(ID, TYPE);
    }

    @Override public SpriteSourceType type() {
        return TYPE;
    }

    @Override public void run(ResourceManager resources, Output output) {
        resources.getResource(HBM_ROPE).ifPresent(rope -> output.add(SPRITE, loader ->
            loader.loadSprite(SPRITE, rope, (name, size, image, metadata) -> {
                image.applyToAllPixels(SteelTetherIcon::grayscale);
                return new SpriteContents(name, size, image, metadata);
            })));
    }

    private static int grayscale(int abgr) {
        int red = abgr & 255;
        int green = (abgr >>> 8) & 255;
        int blue = (abgr >>> 16) & 255;
        int gray = (54 * red + 183 * green + 19 * blue + 128) >>> 8;
        return (abgr & 0xFF000000) | gray * 0x010101;
    }
}
