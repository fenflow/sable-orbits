package space.sableorbit;

import com.ntmspace.tileentity.station.TileEntityOrbitalStationComputer;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.Objects;
import java.util.UUID;

final class PinMenu extends AbstractContainerMenu {
    static final String SETUP = "Set a PIN code";
    static final String MANAGE = "Station access";
    static final int MAX_NAME = 48;
    String stationName = "";
    private enum Mode { SETUP, MANAGE, VISIT }
    private final Mode mode;
    private final TileEntityOrbitalStationComputer computer;
    private final ServerSubLevel source, destination;
    private final UUID actor;
    private final DataSlot error = DataSlot.standalone();
    private final DataSlot displayedPin = DataSlot.standalone();
    private final DataSlot publicSetting = DataSlot.standalone();
    private final UUID editingSalt;
    private StationAccess.Location preflightLocation;
    private long nextPreflightCheck;
    private boolean saved;
    private static final java.util.Map<ServerPlayer, Long> retryAfter = new java.util.WeakHashMap<>();

    PinMenu(int id) { this(id, Mode.SETUP, null, null, null, null, null); }

    static PinMenu clientMenu(int id, net.minecraft.world.entity.player.Inventory inventory, RegistryFriendlyByteBuf data) {
        var menu = new PinMenu(id);
        if (data != null && data.isReadable()) menu.stationName = data.readUtf(MAX_NAME);
        return menu;
    }

    private PinMenu(int id, Mode mode, TileEntityOrbitalStationComputer computer, ServerSubLevel source,
                    ServerSubLevel destination, UUID actor, UUID editingSalt) {
        super(ConsoleMenus.PIN.get(), id);
        this.computer = computer;
        this.mode = mode;
        this.editingSalt = editingSalt;
        this.source = source;
        this.destination = destination;
        this.actor = actor;
        addDataSlot(error);
        addDataSlot(displayedPin);
        addDataSlot(publicSetting);
    }

    static void setup(ServerPlayer player, TileEntityOrbitalStationComputer computer, ServerSubLevel source) {
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new PinMenu(id, Mode.SETUP, computer, source, null, player.getUUID(), null),
            Component.literal(SETUP)));
    }

    static void visit(ServerPlayer player, TileEntityOrbitalStationComputer computer, ServerSubLevel source, ServerSubLevel destination) {
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new PinMenu(id, Mode.VISIT, computer, source, destination, player.getUUID(), null),
            Component.literal("Enter rendezvous PIN")));
    }

    static boolean manage(ServerPlayer player, TileEntityOrbitalStationComputer computer) {
        if (!inRange(player, computer)) return false;
        var location = StationAccess.locate(computer);
        var access = location.tag().getCompound(StationAccess.KEY);
        var actor = player.getUUID();
        if (!StationAccess.canManage(access, actor) || EmergencyLandingQueue.pending(location.root())
                || DerelictStatus.remaining(location.root()) >= 0) return false;
        var station = location.root() == null ? null : Stations.nativeStation(location.root());
        String name = station == null ? access.getString("name") : station.name;
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> {
            var menu = new PinMenu(id, Mode.MANAGE, computer, location.root(), null, actor, salt(access));
            var pin = StationAccess.ownerPin(player.getServer(), access, actor);
            menu.displayedPin.set(StationAccess.validPin(pin) ? Integer.parseInt(pin) + 1 : StationAccess.configured(access) ? -1 : 0);
            if (!location.tag().contains(LooseStations.EXPIRES)
                    && computer.getBlockState().is(com.ntmspace.registry.StationBlocks.ORBITAL_STATION_COMPUTER.get()))
                menu.publicSetting.set(StationAccess.publicRendezvous(location.tag()) ? 2 : 1);
            return menu;
        }, Component.literal(MANAGE)), buf -> buf.writeUtf(net.minecraft.util.StringUtil.truncateStringIfNecessary(name, MAX_NAME, false), MAX_NAME));
        return true;
    }

    static boolean inRange(Player player, TileEntityOrbitalStationComputer computer) {
        return !computer.isRemoved() && player.level() == computer.getLevel()
            && Sable.HELPER.distanceSquaredWithSubLevels(player.level(), player.position(), computer.getBlockPos().getCenter()) < 64;
    }

    @Override public boolean stillValid(Player player) {
        if (computer == null) return true;
        return validLocation(player, false) != null;
    }

    private StationAccess.Location validLocation(Player player, boolean action) {
        if (!player.getUUID().equals(actor) || !inRange(player, computer) || source != null && (source.isRemoved()
                || EmergencyLandingQueue.pending(source)
                || DerelictStatus.remaining(source) >= 0)) return null;
        var location = preflightLocation;
        long now = player.level().getGameTime();
        if (action || source != null || location == null || now >= nextPreflightCheck) {
            location = StationAccess.locate(computer);
            if (source == null) {
                preflightLocation = location;
                nextPreflightCheck = now + 20;
            }
        }
        if (location.root() != source) return null;
        if (mode == Mode.VISIT) return StationAccess.member(location.tag(), actor) ? location : null;
        var access = location.tag().getCompound(StationAccess.KEY);
        return StationAccess.canManage(access, actor) && Objects.equals(editingSalt, salt(access)) ? location : null;
    }

    private static UUID salt(net.minecraft.nbt.CompoundTag access) {
        return StationAccess.configured(access) ? access.getUUID("salt") : null;
    }

    boolean controls(ServerPlayer pilot, ServerSubLevel station) {
        return mode == Mode.VISIT && source == station && validLocation(pilot, true) != null;
    }

    int publicSetting() { return publicSetting.get(); }

    static boolean validName(String name) {
        return !name.isBlank() && name.length() <= MAX_NAME && name.codePoints().noneMatch(c ->
            c == 0x00a7 || Character.isISOControl(c) || Character.getType(c) == Character.FORMAT
            || Character.getType(c) == Character.LINE_SEPARATOR || Character.getType(c) == Character.PARAGRAPH_SEPARATOR);
    }

    boolean rename(ServerPlayer player, String value) {
        if (player.containerMenu != this || mode != Mode.MANAGE || !validName(value)) return false;
        var location = validLocation(player, true);
        if (location == null) return false;
        var access = location.tag().getCompound(StationAccess.KEY);
        var station = source == null ? null : Stations.nativeStation(source);
        if (source != null && station == null) return false;
        String name = value.strip();
        access.putString("name", name);
        if (station != null) {
            station.name = name;
            com.ntmspace.orbit.StationData.get(player.getServer()).setDirty();
            Rendezvous.saveRoot(source);
        }
        computer.setChanged();
        error.set(5);
        player.displayClientMessage(Component.literal("Station renamed to " + name), true);
        return true;
    }
    @Override public boolean clickMenuButton(Player player, int id) {
        if (mode != Mode.MANAGE || player.containerMenu != this || id < 0 || id > 1
                || !computer.getBlockState().is(com.ntmspace.registry.StationBlocks.ORBITAL_STATION_COMPUTER.get())) return false;
        var location = validLocation(player, true);
        if (location == null) return false;
        var access = location.tag().getCompound(StationAccess.KEY);
        if (location.tag().contains(LooseStations.EXPIRES)) return false;
        access.putBoolean("publicRendezvous", id == 1);
        publicSetting.set(id + 1);
        computer.setChanged();
        if (source != null) Rendezvous.saveRoot(source);
        return true;
    }

    int error() { return error.get(); }
    boolean legacyPin() { return displayedPin.get() < 0; }
    String displayedPin() {
        return displayedPin.get() <= 0 ? "" : String.format(java.util.Locale.ROOT, "%04d", displayedPin.get() - 1);
    }

    void submit(ServerPlayer player, String pin) {
        if (player.containerMenu != this) return;
        var location = validLocation(player, true);
        if (location == null) { player.closeContainer(); return; }
        if (!StationAccess.validPin(pin)) { error.set(1); return; }
        if (mode == Mode.VISIT) {
            long now = player.getServer().overworld().getGameTime();
            if (retryAfter.getOrDefault(player, 0L) > now) { error.set(4); return; }
            if (!Rendezvous.available(source, destination)) { error.set(3); return; }
            var result = Rendezvous.requestResult(player, source, destination, pin);
            if (result == Rendezvous.RequestResult.JOINED) {
                if (player.containerMenu == this) player.closeContainer();
                return;
            }
            if (result == Rendezvous.RequestResult.UNAVAILABLE) { error.set(6); return; }
            retryAfter.put(player, now + 20);
            error.set(2);
            return;
        }
        var access = location.tag().getCompound(StationAccess.KEY);
        boolean changed = editingSalt == null ? StationAccess.setPin(player.getServer(), access, actor, pin)
            : StationAccess.changePin(player.getServer(), access, actor, editingSalt, pin);
        if (!changed) { error.set(3); return; }
        saved = true;
        computer.setChanged();
        if (source != null) {
            location.tag().remove("decay");
            Rendezvous.saveRoot(source);
        }
        if (mode == Mode.MANAGE) {
            player.closeContainer();
            player.displayClientMessage(Component.literal(editingSalt == null ? "Rendezvous PIN set." : "Rendezvous PIN changed."), true);
        } else if (source != null) Hooks.computer(player, computer.getBlockPos());
        else player.closeContainer();
    }

    @Override public void removed(Player player) {
        super.removed(player);
        if (saved || mode != Mode.SETUP || computer == null || !(player instanceof ServerPlayer pilot)) return;
        if (source != null && !source.isRemoved() && !StationAccess.configured(Stations.info(source).getCompound(StationAccess.KEY)))
            Stations.warnDecay(pilot, Stations.info(source), true);
        else if (source == null)
            dev.golem.core.net.GolemNetwork.sendToPlayer(pilot, com.hbm.packet.PlayerInformPayload.CODEC,
                com.hbm.packet.PlayerInformPayload.of(7342, 1200, net.minecraft.ChatFormatting.YELLOW,
                    "Set a rendezvous PIN to avoid emergency descent after five minutes in orbit."));
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }

    record Rename(int menu, String name) implements CustomPacketPayload {
        private static final Type<Rename> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("sableorbits", "rename_station"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Rename> CODEC = StreamCodec.of(
            (buf, value) -> { buf.writeVarInt(value.menu); buf.writeUtf(value.name, MAX_NAME); },
            buf -> new Rename(buf.readVarInt(), buf.readUtf(MAX_NAME)));
        public Type<Rename> type() { return TYPE; }
        static void register(RegisterPayloadHandlersEvent event) {
            event.registrar("3").playToServer(TYPE, CODEC, (value, ctx) -> {
                if (ctx.player() instanceof ServerPlayer p && p.containerMenu instanceof PinMenu menu && menu.containerId == value.menu)
                    menu.rename(p, value.name);
            });
        }
    }

    record Submit(int menu, String pin) implements CustomPacketPayload {
        static final Type<Submit> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("sableorbits", "station_pin"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Submit> CODEC = StreamCodec.of(
            (buf, value) -> { buf.writeVarInt(value.menu); buf.writeUtf(value.pin, 4); },
            buf -> new Submit(buf.readVarInt(), buf.readUtf(4)));
        public Type<Submit> type() { return TYPE; }
        static void register(RegisterPayloadHandlersEvent event) {
            event.registrar("3").playToServer(TYPE, CODEC, (value, ctx) -> {
                if (ctx.player() instanceof ServerPlayer p && p.containerMenu instanceof PinMenu menu && menu.containerId == value.menu)
                    menu.submit(p, value.pin);
            });
        }
    }
}
