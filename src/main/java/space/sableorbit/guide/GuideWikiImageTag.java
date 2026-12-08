package space.sableorbit.guide;

import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.compiler.tags.MdxAttrs;
import guideme.document.DefaultStyles;
import guideme.document.LytRect;
import guideme.document.block.LytBlockContainer;
import guideme.document.block.LytImage;
import guideme.document.interaction.GuideTooltip;
import guideme.document.interaction.TextTooltip;
import guideme.layout.LayoutContext;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.render.RenderContext;
import guideme.scene.LytItemImage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.Set;

public final class GuideWikiImageTag extends BlockTagCompiler {
    @Override
    public Set<String> getTagNames() {
        return Set.of("WikiImage", "WikiIcon", "WikiCellImage");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields element) {
        boolean compact = !"WikiImage".equals(element.name());
        String item = element.getAttributeString("item", "");
        if (compact && !item.isEmpty()) {
            var id = ResourceLocation.tryParse(item);
            if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
                var icon = new LytItemImage();
                icon.setItem(new ItemStack(BuiltInRegistries.ITEM.get(id)));
                icon.setScale(1);
                parent.append(icon);
            }
            return;
        }
        String file = element.getAttributeString("file", "");
        int preferredWidth = compact ? Math.clamp(MdxAttrs.getInt(compiler, parent, element, "width", 18), 1, 128) : 240;
        int preferredHeight = compact ? Math.clamp(MdxAttrs.getInt(compiler, parent, element, "height", 18), 1, 128) : 122;
        parent.append(new LytImage() {
            private WikiImages.Image image;

            @Override
            protected LytRect computeLayout(LayoutContext context, int x, int y, int width) {
                int fittedWidth = Math.max(1, Math.min(width, preferredWidth));
                int fittedHeight = compact ? Math.max(1, fittedWidth * preferredHeight / preferredWidth) : preferredHeight;
                return new LytRect(x, y, fittedWidth, fittedHeight);
            }

            @Override
            public void render(RenderContext context) {
                if (!context.intersectsViewport(bounds)) return;
                image = WikiImages.request(file);
                if (image == null || image.texture == null) {
                    if (compact) {
                        if (image != null && !image.pending) {
                            context.renderTextCenteredIn("?", DefaultStyles.BASE_STYLE, bounds);
                        }
                    } else {
                        context.renderText(image != null && !image.pending ? WikiImages.OFFLINE : WikiImages.LOADING,
                            DefaultStyles.BASE_STYLE, bounds.x(), bounds.y());
                    }
                    return;
                }
                float scale = Math.min(1, Math.min((float) bounds.width() / image.width, (float) bounds.height() / image.height));
                context.fillTexturedRect(new LytRect(bounds.x(), bounds.y(), Math.max(1, (int) (image.width * scale)),
                    Math.max(1, (int) (image.height * scale))), image.texture);
            }

            @Override
            public Optional<GuideTooltip> getTooltip(float x, float y) {
                if (compact && (image == null || image.texture == null)) {
                    return Optional.of(new TextTooltip(image != null && !image.pending ? WikiImages.OFFLINE : WikiImages.LOADING));
                }
                return super.getTooltip(x, y);
            }
        });
    }
}
