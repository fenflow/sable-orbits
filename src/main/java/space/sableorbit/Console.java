package space.sableorbit;

import com.ntmspace.orbit.*;
import com.ntmspace.rocket.ItemVOTVdrive;
import com.ntmspace.tileentity.station.TileEntityOrbitalStationComputer;
import com.ntmspace.world.SolarSystem;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import java.util.*;

final class Console extends ConsoleInventory {
    private final ServerPlayer pilot;
    private final ServerSubLevel root;
    private final TileEntityOrbitalStationComputer computer;
    private final UUID verifiedSalt;
    private final Map<Integer,Runnable> buttons = new HashMap<>();
    private int tab, page;
    static final int FLIGHT_MESSAGE = 22;
    static final int FUEL_PREVIEW = 23;
    static final int MAP = 6;
    private Component flightMessage;
    private SolarSystem.Body quotedOrigin, quotedTarget;
    private long nextFuelCheck;
    private TripFuel.Quote cachedQuote;
    static void open(ServerPlayer player, ServerSubLevel root, TileEntityOrbitalStationComputer computer, UUID verifiedSalt) {
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new Console(id, player, root, computer, verifiedSalt),
            computer.getBlockState().getBlock().getName()));
    }

    private Console(int id, ServerPlayer player, ServerSubLevel root, TileEntityOrbitalStationComputer computer, UUID verifiedSalt) {
        super(id, player.getInventory(), computer);
        this.pilot = player;
        this.root = root;
        this.computer = computer;
        this.verifiedSalt = verifiedSalt;
        refresh();
    }
    @Override public boolean stillValid(Player player) {
        return player == pilot && !root.isRemoved() && DerelictStatus.remaining(root) < 0 && PinMenu.inRange(player, computer)
            && StationAccess.canOperate(Stations.info(root), pilot.getUUID(), verifiedSalt) && StationAccess.locate(computer).root() == root;
    }
    private void button(int slot, Item icon, String label, Runnable action) {
        var stack = new ItemStack(icon);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(label));
        getContainer().setItem(slot, stack);
        buttons.put(slot, action);
    }
    private void refresh() {
        getContainer().clearContent();
        buttons.clear();
        var station = Stations.nativeStation(root);
        if (station == null) return;
        button(0, Items.COMPASS, "Flight · " + station.orbiting.name, () -> { tab = 0; page = 0; });
        button(1, Items.SPYGLASS, "Stations around " + station.orbiting.name, () -> { tab = 1; page = 0; });
        button(2, Items.CHAIN, "Connected stations", () -> { tab = 2; page = 0; });
        button(3, Items.PLAYER_HEAD, "Team", () -> { tab = 3; page = 0; });
        if (StationAccess.canManage(Stations.info(root).getCompound(StationAccess.KEY), pilot.getUUID()))
            button(4, Items.TRIPWIRE_HOOK, PinMenu.MANAGE, () -> PinMenu.manage(pilot, computer));
        if (tab == 3) { team(); return; }
        if (tab == 0) {
            showFuel(station);
            button(9, Items.PAPER, "Insert navigation disk in the next slot →", () -> {});
            button(19, Items.WRITABLE_BOOK, "Write station disk", this::writeDisk);
            button(20, Items.ELYTRA, "Land at disk coordinates", this::land);
            button(21, Items.FIREWORK_ROCKET, "Travel to disk planet", this::travel);
            if (flightMessage != null) {
                var status = new ItemStack(Items.PAPER);
                status.set(DataComponents.CUSTOM_NAME, flightMessage);
                getContainer().setItem(FLIGHT_MESSAGE, status);
            }
            return;
        }
        showDirectory(station);
    }

    private record MapAction(String caption, boolean enabled, boolean leave) {}

    private MapAction actionFor(ServerSubLevel other, Rendezvous.DistanceChecks checks) {
        if (other == root) return new MapAction("Your station", false, false);
        if (related(other)) {
            boolean guest = Stations.info(root).hasUUID("host");
            if (!guest && !Rendezvous.owner(pilot, root)) return new MapAction("Owner controls departure", false, true);
            return Rendezvous.canLeave(root, other, checks)
                ? new MapAction("End rendezvous", true, true) : new MapAction("Undock to separate", false, true);
        }
        if (Stations.info(other).hasUUID("host")) return new MapAction("In rendezvous", false, false);
        if (!Rendezvous.available(root, other)) return new MapAction("Unavailable", false, false);
        var tag = Stations.info(other);
        if (StationAccess.admits(tag, pilot.getUUID())) return new MapAction("Rendezvous", true, false);
        if (StationAccess.configured(tag.getCompound(StationAccess.KEY))) return new MapAction("Enter PIN", true, false);
        return new MapAction("Awaiting PIN setup", false, false);
    }

    private void showDirectory(OrbitalStation station) {
        var directory = new CompoundTag();
        directory.putInt("tab", tab);
        directory.putString("body", station.orbiting.name);
        var known = new TreeMap<UUID, ServerSubLevel>();
        for (var contact : Rendezvous.stations(pilot.getServer())) {
            if (contact.getLevel() == pilot.serverLevel() || !StationWorkshop.isPreviewOrbit(contact.getLevel())) {
                known.put(contact.getUniqueId(), contact);
            }
        }
        var ownGroup = directoryHost(root, known);
        var checks = new Rendezvous.DistanceChecks(root.getLevel());
        var rows = new ListTag();
        boolean canStart = false;
        for (var other : known.values()) {
            var target = Stations.nativeStation(other);
            var host = directoryHost(other, known);
            var orbit = Stations.nativeStation(host);
            if (host != ownGroup && (orbit.orbiting != station.orbiting || orbit.state != OrbitalStation.StationState.ORBIT)) continue;
            var row = new CompoundTag();
            var action = actionFor(other, checks);
            canStart |= action.enabled && !action.leave;
            row.putUUID("id", other.getUniqueId());
            if (host != other) row.putUUID("parent", host.getUniqueId());
            row.putString("name", target.name);
            row.putBoolean("own", other == root);
            row.putString("action", action.caption);
            row.putBoolean("enabled", action.enabled);
            row.putBoolean("leave", action.leave);
            int remaining = DerelictStatus.remaining(other);
            if (remaining >= 0) row.putInt("remaining", remaining);
            rows.add(row);
        }
        directory.put("stations", rows);
        if (canStart) directory.putString("rendezvousQuote", rendezvousQuote());
        var map = new ItemStack(Items.MAP);
        map.set(DataComponents.CUSTOM_DATA, CustomData.of(directory));
        getContainer().setItem(MAP, map);
    }

    private String rendezvousQuote() {
        var quote = TripFuel.rendezvousPreview(root).quote();
        var lines = new ArrayList<String>();
        for (var row : quote.rows()) {
            lines.add(String.format(Locale.ROOT, "%s · %,d / %,d %s required / available",
                row.name().getString(), row.required(), row.available(), row.unit()));
            if (row.missing() > Math.max(0, row.required() - row.available()))
                lines.add(String.format(Locale.ROOT, "Short by %,d %s at the thrusters", row.missing(), row.unit()));
        }
        if (quote.note() != null) lines.add(quote.note().getString());
        return String.join("\n", lines);
    }

    private static ServerSubLevel directoryHost(ServerSubLevel station, Map<UUID, ServerSubLevel> known) {
        var tag = Stations.info(station);
        if (!tag.hasUUID("host")) return station;
        var host = known.get(tag.getUUID("host"));
        return host != null && isVisiting(station, host) ? host : station;
    }

    void selectStation(ServerPlayer player, UUID id, boolean leave) {
        if (player.containerMenu != this || !stillValid(player) || (tab != 1 && tab != 2)) return;
        var other = Rendezvous.stations(player.getServer()).stream().filter(s -> s.getUniqueId().equals(id)).findFirst().orElse(null);
        if (other == null) return;
        var action = actionFor(other, new Rendezvous.DistanceChecks(root.getLevel()));
        if (!action.enabled || action.leave != leave) return;
        if (leave) result(Rendezvous.leave(player, root, other));
        else if (StationAccess.admits(Stations.info(other), player.getUUID())) Rendezvous.request(player, root, other);
        else PinMenu.visit(player, computer, root, other, verifiedSalt);
        if (player.containerMenu == this && stillValid(player)) refresh();
    }
    private void team() {
        var access = Stations.info(root).getCompound(StationAccess.KEY);
        var members = access.getCompound("team");
        record Row(String name, String action, Runnable select) {}
        var rows = new ArrayList<Row>();
        if (access.hasUUID("owner")) {
            var owner = pilot.getServer().getProfileCache().get(access.getUUID("owner"));
            rows.add(new Row(owner.map(com.mojang.authlib.GameProfile::getName).orElse("Station owner"), "Owner", () -> {}));
        }
        var invited = access.getCompound("invited");
        if (invited.contains(pilot.getUUID().toString())) {
            rows.add(new Row("Team invitation", "Accept", () -> result(StationAccess.answer(pilot, root, true))));
            rows.add(new Row("Team invitation", "Decline", () -> result(StationAccess.answer(pilot, root, false))));
        }
        for (var id : members.getAllKeys()) rows.add(new Row(members.getString(id), "Member", () -> {}));
        if (Rendezvous.owner(pilot, root)) for (var candidate : Flight.crew(Flight.group(root))) {
            if (StationAccess.member(Stations.info(root), candidate.getUUID())) continue;
            String name = candidate.getGameProfile().getName();
            if (invited.contains(candidate.getUUID().toString())) rows.add(new Row(name, "Invited", () -> {}));
            else rows.add(new Row(name, "Invite", () -> result(StationAccess.invite(pilot, root, candidate))));
        }
        rows.sort(Comparator.comparing(Row::name));
        page = Math.clamp(page, 0, Math.max(0, (rows.size()-1)/5));
        for (int i = page*5; i < Math.min(rows.size(), page*5+5); i++) {
            var row = rows.get(i);
            button(9+(i%5)*3, Items.PLAYER_HEAD, row.name + " · " + row.action, row.select);
        }
        pages(rows.size());
    }
    private void pages(int count) {
        if (page > 0) button(45, Items.ARROW, "Previous page", () -> page--);
        if ((page+1)*5 < count) button(53, Items.ARROW, "Next page", () -> page++);
    }
    private boolean related(ServerSubLevel other) {
        return isVisiting(root, other) || isVisiting(other, root);
    }
    private static boolean isVisiting(ServerSubLevel guest, ServerSubLevel host) {
        if (guest == host || guest.getLevel() != host.getLevel()) return false;
        var visit = Stations.info(guest);
        var group = Stations.info(host);
        return visit.hasUUID("host") && visit.getUUID("host").equals(host.getUniqueId()) && !group.hasUUID("host")
            && group.getCompound("guests").getBoolean(guest.getUniqueId().toString());
    }
    boolean controls(Set<ServerSubLevel> parts) { return parts.contains(root) && stillValid(pilot); }
    private void result(boolean ok) {
        if (!ok) {
            var message = Component.literal("Station operation unavailable. Check ownership, orbit, drive and destination.");
            if (tab == 0) flightMessage = message;
            pilot.displayClientMessage(message, false);
        }
    }
    private void writeDisk() {
        flightMessage = null;
        var disk = computer.getItem(0);
        if (!BuiltInRegistries.ITEM.getKey(disk.getItem()).toString().equals("ntmspace:hard_drive") || disk.getCount() != 1) { result(false); return; }
        var station = Stations.nativeStation(root);
        var output = NavDrives.FACTORIES.invoker().create(station.dX, station.dZ, station.name);
        if (!output.isEmpty()) { computer.setItem(0, output); computer.setChanged(); }
    }
    private void land() {
        flightMessage = null;
        var disk = computer.getItem(0);
        var dest = NavDrives.destination(disk);
        var station = Stations.nativeStation(root);
        if (dest == null || dest.isOrbit() || !ItemVOTVdrive.getProcessed(disk) || !station.orbiting.name.equalsIgnoreCase(dest.body())) { result(false); return; }
        result(Stations.land(root, dest.x(), dest.z()));
    }
    private boolean outOfRange(OrbitalStation station, SolarSystem.Body body) {
        return computer.getBlockState().is(BasicStationComputer.BLOCK.get()) && body.getPlanet() != station.orbiting.getPlanet();
    }

    private Component transferRestriction() {
        if (DockedTravel.active(root)) return Component.literal("This station is already travelling.");
        if (DockedTravel.plan(root) != null) return null;
        return Component.literal(Rendezvous.linked(Stations.info(root)) ? "Dock with a rendezvous station before transferring."
            : "This station cannot start a transfer.");
    }

    private void showFuel(OrbitalStation station) {
        var disk = computer.getItem(0);
        var dest = NavDrives.destination(disk);
        var body = dest == null || dest.isOrbit() ? null : SolarSystem.body(dest.body());
        if (body == null || station.state != OrbitalStation.StationState.ORBIT) return;

        var lines = new ArrayList<Component>();
        var restriction = outOfRange(station, body) ? Component.literal("This planet is too far for this computer.")
            : body == station.orbiting ? Component.literal("Already orbiting this body.") : transferRestriction();
        if (restriction != null) lines.add(restriction);
        else {
            long now = root.getLevel().getGameTime();
            if (cachedQuote == null || quotedOrigin != station.orbiting || quotedTarget != body || now >= nextFuelCheck) {
                cachedQuote = TripFuel.preview(root, body);
                quotedOrigin = station.orbiting;
                quotedTarget = body;
                nextFuelCheck = now + 20;
            }
            if (!cachedQuote.rows().isEmpty()) lines.add(Component.literal("Required / available").withStyle(ChatFormatting.GRAY));
            for (var row : cachedQuote.rows()) {
                var entry = Component.empty().append(row.name()).append("\n");
                entry.append(Component.literal(String.format(Locale.ROOT, "%,d / %,d %s", row.required(), row.available(), row.unit()))
                    .withStyle(row.missing() > 0 ? ChatFormatting.GOLD : ChatFormatting.GREEN));
                if (row.missing() > Math.max(0, row.required() - row.available()))
                    entry.append("\n").append(Component.literal(String.format(Locale.ROOT, "Short by %,d %s at the thrusters", row.missing(), row.unit()))
                        .withStyle(ChatFormatting.GOLD));
                lines.add(entry);
            }
            if (cachedQuote.note() != null) lines.add(cachedQuote.note());
            if (!ItemVOTVdrive.getProcessed(disk)) lines.add(Component.literal("Process the disk before transferring."));
        }
        var preview = new ItemStack(Items.PAPER);
        String bodyName = body.name.substring(0, 1).toUpperCase(Locale.ROOT) + body.name.substring(1);
        preview.set(DataComponents.CUSTOM_NAME, Component.literal("Trip fuel · " + bodyName));
        preview.set(DataComponents.LORE, new ItemLore(lines));
        getContainer().setItem(FUEL_PREVIEW, preview);
    }
    private void travel() {
        flightMessage = null;
        var disk = computer.getItem(0);
        var dest = NavDrives.destination(disk);
        if (dest == null || dest.isOrbit()) { result(false); return; }
        var station = Stations.nativeStation(root);
        var body = SolarSystem.body(dest.body());
        if (station == null || body == null) { result(false); return; }
        if (outOfRange(station, body)) {
            flightMessage = Component.literal("This planet is too far for this computer.");
            pilot.displayClientMessage(flightMessage, false);
            return;
        }
        if (body == station.orbiting || station.state != OrbitalStation.StationState.ORBIT
                || !ItemVOTVdrive.getProcessed(disk)) { result(false); return; }
        var restriction = transferRestriction();
        if (restriction != null) {
            flightMessage = restriction;
            pilot.displayClientMessage(restriction, false);
            return;
        }
        station.travelTo(root.getLevel(), body);
        if (station.state == OrbitalStation.StationState.ORBIT) {
            var errors = new ArrayList<Component>();
            for (var engine : station.engines()) {
                if (station.errorsAt.contains(engine.getBlockEntity().getBlockPos())) engine.addErrors(errors);
            }
            if (errors.isEmpty()) result(false);
            else {
                flightMessage = errors.getFirst();
                errors.stream().distinct().forEach(message -> pilot.displayClientMessage(message, false));
            }
        }
    }
    @Override public void clicked(int index, int mouse, ClickType type, Player player) {
        if (player.containerMenu != this) return;
        if (!stillValid(player)) { player.closeContainer(); return; }
        var previousDisk = computer.getItem(0).copy();
        super.clicked(index, mouse, type, player);
        if (!ItemStack.matches(previousDisk, computer.getItem(0))) {
            flightMessage = null;
            refresh();
        }
    }
    @Override public boolean clickMenuButton(Player player,int id) {
        if (player.containerMenu != this || !stillValid(player)) return false;
        var action = buttons.get(id);
        if (action == null) return false;
        action.run();
        if (player.containerMenu == this) {
            if (stillValid(player)) refresh();
            else player.closeContainer();
        }
        return true;
    }
    private int refreshTicks;
    @Override public void broadcastChanges() {
        if (++refreshTicks >= 20 && stillValid(pilot)) { refreshTicks = 0; refresh(); }
        super.broadcastChanges();
    }
}





