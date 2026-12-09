package space.sableorbit.guide;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** An on-demand, in-memory cache shared by both client guide viewers. */
@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT)
public final class WikiImages {
    public static final String OFFLINE = "[Images require internet to load them from the wiki]";
    public static final String LOADING = "Loading wiki image…";
    private static final int MAX_BYTES = 4 * 1024 * 1024;
    private static final int MAX_IDLE_ENTRIES = 128;
    private static final int TEXTURE_BUDGET = 32 * 1024 * 1024;
    private static final int WORKERS = 2;
    private static final LinkedHashMap<String, Image> CACHE = new LinkedHashMap<>(32, 0.75f, true);
    private static final LinkedHashMap<String, Image> waiting = new LinkedHashMap<>();
    private static final ThreadPoolExecutor DOWNLOADS = new ThreadPoolExecutor(WORKERS, WORKERS, 30, TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(16), task -> {
            var thread = new Thread(task, "Sable Orbits wiki images");
            thread.setDaemon(true);
            return thread;
        }, new ThreadPoolExecutor.AbortPolicy());
    private static int nextTexture;
    private static long frame;
    private static long textureBytes;
    private static int activeDownloads;

    static {
        DOWNLOADS.allowCoreThreadTimeOut(true);
    }

    private WikiImages() {}

    public static Image request(String key) {
        if (key.isEmpty() || key.length() > 512) return null;
        var image = CACHE.computeIfAbsent(key, unused -> new Image());
        image.lastFrame = frame;
        if (image.texture == null && !image.pending && Util.getMillis() >= image.retryAfter) {
            image.pending = true;
            waiting.put(key, image);
            startDownloads();
        }
        return image;
    }

    private static void startDownloads() {
        while (activeDownloads < WORKERS && !waiting.isEmpty()) {
            var entry = waiting.pollFirstEntry();
            var image = entry.getValue();
            image.downloading = true;
            activeDownloads++;
            DOWNLOADS.execute(() -> download(entry.getKey(), image));
        }
    }

    @SubscribeEvent static void endFrame(RenderFrameEvent.Post event) {
        if (textureBytes > TEXTURE_BUDGET || CACHE.size() > MAX_IDLE_ENTRIES) {
            var entries = CACHE.entrySet().iterator();
            while (entries.hasNext() && (textureBytes > TEXTURE_BUDGET || CACHE.size() > MAX_IDLE_ENTRIES)) {
                var entry = entries.next();
                var image = entry.getValue();
                if (image.lastFrame == frame || image.downloading) continue;
                if (image.texture == null && CACHE.size() <= MAX_IDLE_ENTRIES) continue;
                waiting.remove(entry.getKey());
                image.pending = false;
                if (image.texture != null) {
                    Minecraft.getInstance().getTextureManager().release(image.texture);
                    textureBytes -= 4L * image.width * image.height;
                    image.texture = null;
                }
                entries.remove();
            }
        }
        frame++;
    }

    private static void download(String key, Image image) {
        NativeImage pixels = null;
        try {
            var filename = new String(Base64.getUrlDecoder().decode(key), StandardCharsets.UTF_8);
            if (!filename.matches("[^/\\\\\\p{Cntrl}]+\\.(?i:png|jpe?g|gif|webp|svg)")) return;
            var target = imageUrl(filename);
            if (target == null) return;
            var original = load(target);
            pixels = original == null && !target.getPath().endsWith("thumb.php")
                ? load(thumbnail(filename)) : original;
        } catch (java.io.IOException | IllegalArgumentException ignored) {
            // The viewers display the offline message when an illustration is unavailable.
        } finally {
            var decoded = pixels;
            Minecraft.getInstance().execute(() -> {
                activeDownloads--;
                image.downloading = false;
                image.pending = false;
                if (decoded == null) image.retryAfter = Util.getMillis() + 60_000;
                else upload(image, decoded);
                startDownloads();
            });
        }
    }

    private static URI imageUrl(String filename) throws java.io.IOException {
        var escaped = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        if (filename.toLowerCase(java.util.Locale.ROOT).endsWith(".webp")) {
            // MediaWiki provides PNG thumbnails for WebP, which the JDK cannot decode itself.
            return thumbnail(filename);
        }
        var source = URI.create("https://nucleartech.wiki/wiki/Special:Redirect/file/" + escaped);
        var redirect = open(source);
        try {
            int status = redirect.getResponseCode();
            var location = redirect.getHeaderField("Location");
            if (status < 300 || status >= 400 || location == null) return null;
            var target = source.resolve(location);
            return "https".equals(target.getScheme()) && "nucleartech.wiki".equals(target.getHost())
                && target.getUserInfo() == null && target.getPort() == -1
                && target.getPath().startsWith("/w/images/") ? target : null;
        } finally {
            redirect.disconnect();
        }
    }

    private static URI thumbnail(String filename) {
        return URI.create("https://nucleartech.wiki/w/thumb.php?f="
            + URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20") + "&width=480");
    }

    private static NativeImage load(URI target) throws java.io.IOException {
        var connection = open(target);
        try {
            if (connection.getContentLengthLong() > MAX_BYTES) return null;
            try (var stream = connection.getInputStream()) {
                var data = stream.readNBytes(MAX_BYTES + 1);
                return data.length > MAX_BYTES ? null : decode(data);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection open(URI uri) throws java.io.IOException {
        var connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(3500);
        connection.setReadTimeout(3500);
        connection.setRequestProperty("User-Agent", "SableOrbits (Minecraft guide illustration)");
        return connection;
    }

    private static NativeImage decode(byte[] data) throws java.io.IOException {
        try (var input = new javax.imageio.stream.MemoryCacheImageInputStream(new ByteArrayInputStream(data))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) return null;
            var reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > 8192 || height > 8192) return null;
                int step = Math.max(1, Math.ceilDiv(Math.max(width, height), 640));
                var parameters = reader.getDefaultReadParam();
                parameters.setSourceSubsampling(step, step, 0, 0);
                var raster = reader.read(0, parameters);
                width = raster.getWidth();
                height = raster.getHeight();
                var pixels = new NativeImage(width, height, false);
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int argb = raster.getRGB(x, y);
                        pixels.setPixelRGBA(x, y, (argb & 0xff00ff00) | ((argb & 0xff) << 16) | ((argb >> 16) & 0xff));
                    }
                }
                return pixels;
            } finally {
                reader.dispose();
            }
        }
    }

    private static void upload(Image image, NativeImage pixels) {
        image.width = pixels.getWidth();
        image.height = pixels.getHeight();
        image.texture = ResourceLocation.fromNamespaceAndPath("sableorbits", "wiki_image/" + nextTexture++);
        Minecraft.getInstance().getTextureManager().register(image.texture, new DynamicTexture(pixels));
        textureBytes += 4L * image.width * image.height;
    }

    public static final class Image {
        public ResourceLocation texture;
        public int width;
        public int height;
        public boolean pending;
        private boolean downloading;
        private long lastFrame;
        private long retryAfter;
    }
}
