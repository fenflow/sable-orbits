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
import java.util.UUID;

/** Stations are spaced schematically around the native NTM view of the orbiting body. */
final class StationOrbitMap {
    record Contact(UUID id, String name, String action, boolean enabled, boolean own, boolean leave) {}
    record Point(int x, int y) {}
    private static final double TURN = 2 * Math.PI;
    private static final double ELEVATION = .32, ROLL = .12;
    private static final int ACCENT = 0xff71e3e3;
    private static final Sky.Texture STATION_STAR = Sky.Texture.of("ntmspace", "textures/misc/space/station.png");
    private static final int STAR_RADIUS = 8;
    // Golem's textured quads take x, y, z, u, v per corner.
    private static final float[] STAR_QUAD = {
        -STAR_RADIUS, -STAR_RADIUS, 0, 0, 0,
        -STAR_RADIUS,  STAR_RADIUS, 0, 0, 1,
         STAR_RADIUS,  STAR_RADIUS, 0, 1, 1,
         STAR_RADIUS, -STAR_RADIUS, 0, 1, 0
    };
    private float[] starVertices = new float[0];
    private List<Contact> contacts = List.of();
    private Contact selected;
    private final StationMapPlanet planet = new StationMapPlanet();
    private double homeAngle;
    private double startAngle, targetAngle;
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
        var next = new ArrayList<Contact>();
        for (var entry : data.getList("stations", Tag.TAG_COMPOUND)) {
            var row = (CompoundTag)entry;
            if (row.hasUUID("id")) next.add(new Contact(row.getUUID("id"), row.getString("name"), row.getString("action"),
                row.getBoolean("enabled"), row.getBoolean("own"), row.getBoolean("leave")));
        }
        var previous = selected;
        contacts = List.copyOf(next);
        if (starVertices.length != contacts.size() * STAR_QUAD.length) {
            starVertices = new float[contacts.size() * STAR_QUAD.length];
            for (int offset = 0; offset < starVertices.length; offset += STAR_QUAD.length)
                System.arraycopy(STAR_QUAD, 0, starVertices, offset, STAR_QUAD.length);
        }
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).own()) homeAngle = TURN * i / contacts.size();
        }
        var focus = contacts.stream().filter(c -> previous != null && c.id.equals(previous.id)).findFirst()
            .or(() -> contacts.stream().filter(Contact::own).findFirst()).orElse(contacts.isEmpty() ? null : contacts.getFirst());
        if (focus != null) select(focus);
        else selected = null;
    }

    List<Contact> contacts() { return contacts; }
    Contact selected() { return selected; }

    void select(Contact contact) {
        double phase = TURN * contacts.indexOf(contact) / contacts.size();
        if (selected == null) startAngle = targetAngle = phase;
        else if (Math.abs(Math.IEEEremainder(phase - targetAngle, TURN)) > 1e-8) {
            startAngle = camera();
            targetAngle = startAngle + Math.IEEEremainder(phase - startAngle, TURN);
            turnStarted = Util.getMillis();
        }
        selected = contact;
    }

    private double camera() {
        double t = Math.clamp((Util.getMillis() - turnStarted) / 460.0, 0, 1);
        return startAngle + (targetAngle - startAngle) * t * t * (3 - 2*t);
    }

    private double radius() { return Math.min(width*.45, height*.44); }
    private int centerX() { return x + width/2; }
    private int centerY() { return y + height/2; }
    private double bodyX() { return centerX() + radius()*ELEVATION*ROLL; }
    private double bodyY() { return centerY() - radius()*ELEVATION; }
    private Point project(double horizontal, double vertical) {
        return new Point((int)Math.round(bodyX() + horizontal - ROLL*vertical),
            (int)Math.round(bodyY() + vertical + ROLL*horizontal));
    }
    private Point orbit(double theta) {
        return project(radius()*Math.sin(theta), radius()*ELEVATION*Math.cos(theta));
    }
    Point marker(int index) { return orbit(TURN * index / contacts.size() - camera()); }

    Contact pick(double mx, double my) {
        if (mx < x || mx >= x + width || my < y || my >= y + height) return null;
        Contact best = null;
        double distance = STAR_RADIUS * STAR_RADIUS;
        for (int i=0; i<contacts.size(); i++) {
            var pos = marker(i);
            double squared = (mx-pos.x)*(mx-pos.x) + (my-pos.y)*(my-pos.y);
            if (squared <= distance) {
                distance = squared;
                best = contacts.get(i);
            }
        }
        return best;
    }

    Point popup(int cardWidth) {
        var pos = marker(contacts.indexOf(selected));
        int left = Math.clamp(pos.x - cardWidth/2, x+2, x+width-cardWidth-2);
        return new Point(left, Math.clamp(pos.y - 37, y+2, y+height-33));
    }

    int cardWidth(Font font) {
        return Math.min(width-6, Math.max(64, Math.max(font.width(selected.name), font.width(selected.action))+12));
    }

    void draw(GuiGraphics g, Font font, double ticks, double mx, double my) {
        g.enableScissor(x, y, x+width, y+height);
        g.drawManaged(() -> {
            g.fill(x, y, x+width, y+height, 0xff070d16);
            for (int i=0; i<54; i++) {
                int sx = x + Math.floorMod(i*109 + i*i*13 + 11, width);
                int sy = y + Math.floorMod(i*53 + i*i*7 + 31, height);
                g.fill(sx, sy, sx+1, sy+1, i%5 == 0 ? 0xff8597a9 : 0xff394557);
            }
            arc(g, Math.PI/2, 3*Math.PI/2, 0xff235159);
        });
        double yaw = camera();
        float partialTick = (float)(ticks - Math.floor(ticks));
        planet.draw(g, bodyX(), bodyY(), radius() * .61, yaw - homeAngle, partialTick);
        var hovered = pick(mx,my);
        g.drawManaged(() -> arc(g, -Math.PI/2, Math.PI/2, 0xff408d98));
        drawStationStars(g, partialTick);
        g.drawManaged(() -> {
            for (int i=0; i<contacts.size(); i++) {
                var contact = contacts.get(i);
                if (!contact.equals(selected) && !contact.equals(hovered)) continue;
                var p = marker(i);
                for (int sx : new int[]{-1,1}) for (int sy : new int[]{-1,1}) {
                    g.hLine(p.x+sx*STAR_RADIUS,p.x+sx*(STAR_RADIUS-2),p.y+sy*STAR_RADIUS,ACCENT);
                    g.vLine(p.x+sx*STAR_RADIUS,p.y+sy*(STAR_RADIUS-2),p.y+sy*STAR_RADIUS,ACCENT);
                }
            }
        });
        if (selected != null) {
            int w = cardWidth(font);
            var box = popup(w);
            g.fill(box.x, box.y, box.x+w, box.y+29, 0xf01c2b38);
            g.hLine(box.x, box.x+w-1, box.y, ACCENT);
            String name = font.plainSubstrByWidth(selected.name,w-6);
            g.drawString(font,name,box.x+(w-font.width(name))/2,box.y+3,0xffeff6fa,false);
        }
        g.disableScissor();
    }

    private void drawStationStars(GuiGraphics g, float partialTick) {
        if (contacts.isEmpty()) return;
        for (int i = 0; i < contacts.size(); i++) {
            var p = marker(i);
            int offset = i * STAR_QUAD.length;
            for (int corner = 0; corner < STAR_QUAD.length; corner += 5) {
                starVertices[offset + corner] = p.x + STAR_QUAD[corner];
                starVertices[offset + corner + 1] = p.y + STAR_QUAD[corner + 1];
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

    private void arc(GuiGraphics g, double from, double to, int color) {
        var a = orbit(from);
        for (int i=1; i<=48; i++) {
            var b = orbit(from + (to-from)*i/48);
            int steps = Math.max(Math.abs(b.x-a.x), Math.abs(b.y-a.y));
            for (int j=0; j<steps; j++) {
                int px = a.x + Math.round((b.x-a.x)*(float)j/steps);
                int py = a.y + Math.round((b.y-a.y)*(float)j/steps);
                g.fill(px,py,px+1,py+1,color);
            }
            a = b;
        }
    }

}
