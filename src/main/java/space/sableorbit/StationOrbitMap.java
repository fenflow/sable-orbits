package space.sableorbit;

import com.ntmspace.world.SolarSystem;
import dev.golem.core.render.Sky;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import space.sableorbit.mixin.MapSkyAccess;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Projects a schematic set of station orbits around the native NTM planet view. */
final class StationOrbitMap {
    record Contact(UUID id, UUID parent, String name, String action, boolean enabled, boolean own, boolean leave,
                   int remaining, Orbit orbit) {
        Contact(UUID id, UUID parent, String name, String action, boolean enabled, boolean own, boolean leave, int remaining) {
            this(id, parent, name, action, enabled, own, leave, remaining, Orbit.of(parent == null ? id : parent));
        }

        UUID group() { return parent == null ? id : parent; }
        boolean child() { return parent != null; }
        boolean derelict() { return remaining >= 0; }
    }
    record Point(int x, int y) {}
    private record Projection(Point point, double depth) {}
    private record Marker(Contact contact, Point point) {}

    private record Orbit(double radius, double node, double sinInclination, double cosInclination,
                         double phase, double speed) {
        static Orbit of(UUID id) {
            var random = new Random(id.getMostSignificantBits() ^ Long.rotateLeft(id.getLeastSignificantBits(), 17));
            double radius = random.nextDouble(.74, 1);
            double node = random.nextDouble(TURN);
            double inclination = random.nextDouble(.06, .25);
            return new Orbit(radius, node, Math.sin(inclination), Math.cos(inclination),
                random.nextDouble(TURN), .0024 / Math.pow(radius, 1.5));
        }

        double angle(double ticks) { return Math.IEEEremainder(phase + ticks * speed, TURN); }

        double longitude(double ticks) {
            double angle = angle(ticks);
            return node + Math.atan2(Math.sin(angle) * cosInclination, Math.cos(angle));
        }
    }

    private static final double TURN = 2 * Math.PI;
    private static final double SIN_ELEVATION = Math.sin(.37);
    private static final double COS_ELEVATION = Math.cos(.37);
    private static final int ACCENT = 0xff71e3e3;
    static final int DERELICT_COLOR = 0xffffad58;
    private static final Sky.Texture STATION_STAR = Sky.Texture.of("ntmspace", "textures/misc/space/station.png");
    private static final int STAR_RADIUS = 3;
    private static final int SELECTED_STAR_RADIUS = 5;
    private static final int PICK_MARGIN = 2;
    // Golem's textured quads take x, y, z, u, v per corner.
    private static final float[] STAR_QUAD = {
        -1, -1, 0, 0, 0,
        -1,  1, 0, 0, 1,
         1,  1, 0, 1, 1,
         1, -1, 0, 1, 0
    };
    private float[] regularStars = new float[0];
    private float[] derelictStars = new float[0];
    private List<Contact> contacts = List.of();
    private final List<Marker> markers = new ArrayList<>();
    private Contact selected;
    private Orbit home;
    private final StationMapPlanet planet = new StationMapPlanet();
    private boolean hasBody;
    private double mapTicks, viewAngle, turnOffset;
    private long turnStarted;
    private int x, y, width, height;

    void bounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    void update(CompoundTag data) {
        var body = data.contains("body") ? SolarSystem.body(data.getString("body")) : null;
        planet.setBody(body);
        hasBody = body != null;
        var next = new ArrayList<Contact>();
        for (var entry : data.getList("stations", Tag.TAG_COMPOUND)) {
            var row = (CompoundTag)entry;
            if (row.hasUUID("id")) next.add(new Contact(row.getUUID("id"), row.hasUUID("parent") ? row.getUUID("parent") : null,
                row.getString("name"), row.getString("action"), row.getBoolean("enabled"), row.getBoolean("own"),
                row.getBoolean("leave"), row.contains("remaining", Tag.TAG_INT) ? row.getInt("remaining") : -1));
        }
        var previous = selected;
        contacts = List.copyOf(next);
        markers.clear();
        var own = contacts.stream().filter(Contact::own).findFirst().orElse(null);
        home = own == null ? null : own.orbit;
        var focus = contacts.stream().filter(c -> previous != null && c.id.equals(previous.id)).findFirst()
            .or(() -> contacts.stream().filter(c -> own != null && c.id.equals(own.group())).findFirst())
            .orElseGet(() -> contacts.stream().filter(c -> !c.child()).findFirst().orElse(null));
        if (focus != null) select(focus);
        else selected = null;
    }

    List<Contact> contacts() { return contacts; }
    Contact selected() { return selected; }

    void select(Contact contact) {
        double longitude = contact.orbit.longitude(mapTicks);
        if (selected == null) {
            viewAngle = longitude;
            turnOffset = 0;
        } else if (!contact.group().equals(selected.group())) {
            turnOffset = Math.IEEEremainder(viewAngle - longitude, TURN);
            turnStarted = Util.getMillis();
        }
        selected = contact;
    }

    void advance(double ticks) {
        mapTicks = ticks;
        if (selected != null) {
            double t = Math.clamp((Util.getMillis() - turnStarted) / 460.0, 0, 1);
            viewAngle = selected.orbit.longitude(ticks) + turnOffset * (1 - t * t * (3 - 2 * t));
        }
        markers.clear();
        for (var contact : contacts) {
            if (contact.child()) continue;
            var point = marker(contact);
            if (point != null) markers.add(new Marker(contact, point));
        }
    }

    private double radius() { return Math.min(width*.45, height*.44); }
    private int bodyX() { return x + width/2; }
    private double bodyY() { return y + height/2.0 - radius()*SIN_ELEVATION; }
    private double bodyHalfSize() { return radius() * .61; }
    private boolean focused(Contact contact) { return selected != null && contact.group().equals(selected.group()); }
    private int starRadius(Contact contact) { return focused(contact) ? SELECTED_STAR_RADIUS : STAR_RADIUS; }

    private Projection project(Orbit orbit, double angle) {
        double radius = radius() * orbit.radius;
        double alongNode = radius * Math.cos(angle);
        double acrossNode = radius * Math.sin(angle);
        double node = orbit.node - viewAngle;
        double horizontal = alongNode * Math.sin(node) + acrossNode * orbit.cosInclination * Math.cos(node);
        double towardsCamera = alongNode * Math.cos(node) - acrossNode * orbit.cosInclination * Math.sin(node);
        double up = acrossNode * orbit.sinInclination;
        double vertical = towardsCamera * SIN_ELEVATION - up * COS_ELEVATION;
        var point = new Point((int)Math.round(bodyX() + horizontal), (int)Math.round(bodyY() + vertical));
        return new Projection(point, towardsCamera * COS_ELEVATION + up * SIN_ELEVATION);
    }

    Point marker(Contact contact) {
        var projected = project(contact.orbit, contact.orbit.angle(mapTicks));
        var point = projected.point;
        // The native planet's opaque surface is a square. Keep a rear star's whole sprite clear of it.
        double rim = bodyHalfSize() + starRadius(contact);
        return hasBody && projected.depth < 0 && Math.abs(point.x - bodyX()) <= rim
            && Math.abs(point.y - bodyY()) <= rim ? null : point;
    }

    Contact pick(double mx, double my) {
        if (mx < x || mx >= x + width || my < y || my >= y + height) return null;
        Contact best = null;
        double distance = Double.POSITIVE_INFINITY;
        for (var marker : markers) {
            var pos = marker.point;
            int radius = starRadius(marker.contact) + PICK_MARGIN;
            double squared = (mx-pos.x)*(mx-pos.x) + (my-pos.y)*(my-pos.y);
            if (squared <= radius * radius && squared <= distance) {
                distance = squared;
                best = marker.contact;
            }
        }
        return best;
    }

    Point popup(int cardWidth) {
        var pos = marker(selected);
        if (pos == null) return null;
        int left = Math.clamp(pos.x - cardWidth/2, x+2, x+width-cardWidth-2);
        int cardHeight = selected.derelict() ? 39 : 29;
        return new Point(left, Math.clamp(pos.y - cardHeight - 8, y+2, y+height-cardHeight-4));
    }

    int cardWidth(Font font) {
        int content = Math.max(font.width(selected.name), font.width(selected.action));
        if (selected.derelict()) content = Math.max(content, font.width(remainingLabel(selected)));
        return Math.min(width-6, Math.max(64, content+12));
    }

    static String remainingLabel(Contact contact) { return "Falls in " + DerelictStatus.formatTime(contact.remaining); }

    void draw(GuiGraphics g, Font font, double ticks, double mx, double my) {
        advance(ticks);
        g.enableScissor(x, y, x+width, y+height);
        g.drawManaged(() -> {
            g.fill(x, y, x+width, y+height, 0xff070d16);
            for (int i=0; i<54; i++) {
                int sx = x + Math.floorMod(i*109 + i*i*13 + 11, width);
                int sy = y + Math.floorMod(i*53 + i*i*7 + 31, height);
                g.fill(sx, sy, sx+1, sy+1, i%5 == 0 ? 0xff8597a9 : 0xff394557);
            }
            if (selected != null) arc(g, false, 0xff235159);
        });
        float partialTick = (float)(ticks - Math.floor(ticks));
        double homeAngle = home == null ? 0 : home.longitude(ticks);
        planet.draw(g, bodyX(), bodyY(), bodyHalfSize(), viewAngle - homeAngle, partialTick);
        var hovered = pick(mx,my);
        if (selected != null) g.drawManaged(() -> arc(g, true, 0xff408d98));
        drawStationStars(g, partialTick);
        g.drawManaged(() -> {
            for (var marker : markers) {
                var contact = marker.contact;
                if (!focused(contact) && !contact.equals(hovered)) continue;
                var p = marker.point;
                int radius = starRadius(contact);
                int tint = contact.derelict() ? DERELICT_COLOR : ACCENT;
                for (int sx : new int[]{-1,1}) for (int sy : new int[]{-1,1}) {
                    g.hLine(p.x+sx*radius,p.x+sx*(radius-2),p.y+sy*radius,tint);
                    g.vLine(p.x+sx*radius,p.y+sy*(radius-2),p.y+sy*radius,tint);
                }
            }
        });
        if (selected != null) {
            int w = cardWidth(font);
            var box = popup(w);
            if (box != null) {
                boolean derelict = selected.derelict();
                g.fill(box.x, box.y, box.x+w, box.y+(derelict ? 39 : 29), 0xf01c2b38);
                g.hLine(box.x, box.x+w-1, box.y, derelict ? DERELICT_COLOR : ACCENT);
                String name = font.plainSubstrByWidth(selected.name,w-6);
                g.drawCenteredString(font,name,box.x+w/2,box.y+3,derelict ? DERELICT_COLOR : 0xffeff6fa);
                if (derelict) g.drawCenteredString(font,remainingLabel(selected),box.x+w/2,box.y+13,DERELICT_COLOR);
            }
        }
        g.disableScissor();
    }

    private void drawStationStars(GuiGraphics g, float partialTick) {
        if (markers.isEmpty()) return;
        int derelictCount = 0;
        for (var marker : markers) if (marker.contact.derelict()) derelictCount++;
        int regularLength = (markers.size()-derelictCount)*STAR_QUAD.length;
        int derelictLength = derelictCount*STAR_QUAD.length;
        if (regularStars.length != regularLength) regularStars = new float[regularLength];
        if (derelictStars.length != derelictLength) derelictStars = new float[derelictLength];
        int regularOffset = 0, derelictOffset = 0;
        for (var marker : markers) {
            if (marker.contact.derelict()) {
                placeStar(marker, derelictStars, derelictOffset);
                derelictOffset += STAR_QUAD.length;
            } else {
                placeStar(marker, regularStars, regularOffset);
                regularOffset += STAR_QUAD.length;
            }
        }
        // Share the station skybox texture and batch each tint.
        var level = Minecraft.getInstance().level;
        var sky = MapSkyAccess.sableorbits$create(level, g.pose(), partialTick, level.getTimeOfDay(partialTick), level.getMoonPhase());
        try {
            if (regularStars.length > 0) sky.texturedQuads(STATION_STAR, Sky.Blend.ADDITIVE, .8f, 1, 1, 1, regularStars);
            if (derelictStars.length > 0) sky.texturedQuads(STATION_STAR, Sky.Blend.ADDITIVE, 1, .55f, .22f, 1, derelictStars);
        } finally {
            ((MapSkyAccess)(Object)sky).sableorbits$end();
        }
    }

    private void placeStar(Marker marker, float[] vertices, int offset) {
        System.arraycopy(STAR_QUAD, 0, vertices, offset, STAR_QUAD.length);
        var p = marker.point;
        int radius = starRadius(marker.contact);
        for (int corner = 0; corner < STAR_QUAD.length; corner += 5) {
            vertices[offset + corner] = p.x + radius * STAR_QUAD[corner];
            vertices[offset + corner + 1] = p.y + radius * STAR_QUAD[corner + 1];
        }
    }

    private void arc(GuiGraphics g, boolean front, int color) {
        var a = project(selected.orbit, 0);
        for (int i = 1; i <= 96; i++) {
            var b = project(selected.orbit, TURN * i / 96);
            if ((a.depth + b.depth >= 0) == front) line(g, a.point, b.point, color);
            a = b;
        }
    }

    private static void line(GuiGraphics g, Point a, Point b, int color) {
        int steps = Math.max(Math.abs(b.x-a.x), Math.abs(b.y-a.y));
        for (int j=0; j<steps; j++) {
            int px = a.x + Math.round((b.x-a.x)*(float)j/steps);
            int py = a.y + Math.round((b.y-a.y)*(float)j/steps);
            g.fill(px,py,px+1,py+1,color);
        }
    }

}
