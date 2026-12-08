package space.sableorbit.guide;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import rearth.oracle.OracleClient;

/** Keeps a typed fluid destination scoped to Oracle's native tooltip shortcut. */
public final class OracleFluidLookup {
    private static final ThreadLocal<Route> ACTIVE = new ThreadLocal<>();

    private OracleFluidLookup() {}

    public static @Nullable Route enterTooltip() {
        var previous = ACTIVE.get();
        var stack = OracleClient.tooltipStack;
        var page = WikiFluidArticles.page(stack);
        var indexed = page == null ? null : OracleClient.ITEM_LINKS.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (indexed != null && "sableorbits".equals(indexed.wikiId())) {
            var destination = ResourceLocation.fromNamespaceAndPath("oracle_index",
                "books/sableorbits/docs/" + page.getPath() + "x");
            ACTIVE.set(new Route(indexed.linkTarget(), destination));
        } else {
            ACTIVE.remove();
        }
        return previous;
    }

    public static void leaveTooltip(@Nullable Route previous) {
        if (previous == null) ACTIVE.remove();
        else ACTIVE.set(previous);
    }

    public static @Nullable ResourceLocation destination(@Nullable ResourceLocation indexed) {
        var route = ACTIVE.get();
        return route != null && route.indexed().equals(indexed) ? route.destination() : indexed;
    }

    public record Route(ResourceLocation indexed, ResourceLocation destination) {}
}
