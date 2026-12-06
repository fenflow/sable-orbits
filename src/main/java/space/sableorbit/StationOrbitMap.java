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
    record Contact(UUID id, String name, String action, boolean enabled, boolean own, boolean leave, Orbit orbit) {
        Contact(UUID id, String name, String action, boolean enabled, boolean own, boolean leave) {
            this(id, name, action, enabled, own, leave, Orbit.of(id));
        }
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
    private float[] starVertices = new float[0];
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
            if (row.hasUUID("id")) next.add(new Contact(row.getUUID("id"), row.getString("name"), row.getString("action"),
                row.getBoolean("enabled"), row.getBoolean("own"), row.getBoolean("leave")));
        }
        var previous = selected;
        contacts = List.copyOf(next);
        markers.clear();
        home = contacts.stream().filter(Contact::own).map(Contact::orbit).findFirst().orElse(null);
        var focus = contacts.stream().filter(c -> previous != null && c.id.equals(previous.id)).findFirst()
            .or(() -> contacts.stream().filter(Contact::own).findFirst()).orElse(contacts.isEmpty() ? null : contacts.getFirst());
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
        } else if (!contact.id.equals(selected.id)) {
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
            var point = marker(contact);
            if (point != null) markers.add(new Marker(contact, point));
        }
    }

    private double radius() { return Math.min(width*.45, height*.44); }
    private int bodyX() { return x + width/2; }
    private double bodyY() { return y + height/2.0 - radius()*SIN_ELEVATION; }
    private double bodyHalfSize() { return radius() * .61; }
    private int starRadius(Contact contact) { return contact.equals(selected) ? SELECTED_STAR_RADIUS : STAR_RADIUS; }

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
        return new Point(left, Math.clamp(pos.y - 37, y+2, y+height-33));
    }

    int cardWidth(Font font) {
        return Math.min(width-6, Math.max(64, Math.max(font.width(selected.name), font.width(selected.action))+12));
    }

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
                if (!contact.equals(selected) && !contact.equals(hovered)) continue;
                var p = marker.point;
                int radius = starRadius(contact);
                for (int sx : new int[]{-1,1}) for (int sy : new int[]{-1,1}) {
                    g.hLine(p.x+sx*radius,p.x+sx*(radius-2),p.y+sy*radius,ACCENT);
                    g.vLine(p.x+sx*radius,p.y+sy*(radius-2),p.y+sy*radius,ACCENT);
                }
            }
        });
        if (selected != null) {
            int w = cardWidth(font);
            var box = popup(w);
            if (box != null) {
                g.fill(box.x, box.y, box.x+w, box.y+29, 0xf01c2b38);
                g.hLine(box.x, box.x+w-1, box.y, ACCENT);
                String name = font.plainSubstrByWidth(selected.name,w-6);
                g.drawString(font,name,box.x+(w-font.width(name))/2,box.y+3,0xffeff6fa,false);
            }
        }
        g.disableScissor();
    }

    private void drawStationStars(GuiGraphics g, float partialTick) {
        if (markers.isEmpty()) return;
        if (starVertices.length != markers.size() * STAR_QUAD.length) {
            starVertices = new float[markers.size() * STAR_QUAD.length];
            for (int offset = 0; offset < starVertices.length; offset += STAR_QUAD.length)
                System.arraycopy(STAR_QUAD, 0, starVertices, offset, STAR_QUAD.length);
        }
        for (int i = 0; i < markers.size(); i++) {
            var marker = markers.get(i);
            var p = marker.point;
            int radius = starRadius(marker.contact);
            int offset = i * STAR_QUAD.length;
            for (int corner = 0; corner < STAR_QUAD.length; corner += 5) {
                starVertices[offset + corner] = p.x + radius * STAR_QUAD[corner];
                starVertices[offset + corner + 1] = p.y + radius * STAR_QUAD[corner + 1];
            }
        }
        // Use the same texture, additive shader and tint as CelestialSkyObjects.station.
        var level = Minecraft.getInstance().level;
        var sky = MapSkyAccess.sableorbits$create(level, g.pose(), partialTick, level.getTimeOfDay(partialTick), level.getMoonPhase());
        try {
            sky.texturedQuads(STATION_STAR, Sky.Blend.ADDITIVE, .8f, 1, 1, 1, starVertices);
        } finally {
            ((MapSkyAccess)(Object)sky).sableorbits$end();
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
