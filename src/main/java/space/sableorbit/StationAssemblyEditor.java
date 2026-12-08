package space.sableorbit;

import com.mojang.logging.LogUtils;
import com.ntmspace.orbit.Orbit;
import com.ntmspace.world.SolarSystem;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniond;
import org.joml.Vector3d;

/** A persistent private construction dimension, outside the station and EVA lifecycle. */
public final class StationAssemblyEditor {
    static final String PREFIX = "station_edit_";
    static final String NAMESPACE = "sableorbits_workshop";
    private static final String SELECTION = "sableorbits_assembly_selection";
    private static final String RETURN = "sableorbits_assembly_return";
    private static final String ACTIVE = "sableorbits_assembly_active";
    private static final Vec3 ORIGIN = new Vec3(512.5, 128.5, 512.5);

    private StationAssemblyEditor() {}

    public static boolean isEditor(Level level) {
        var id = level.dimension().location();
        return id.getNamespace().equals(NAMESPACE) && id.getPath().startsWith(PREFIX);
    }

    static boolean isGeneratedDraft(String name) {
        return name.startsWith(PREFIX) && name.indexOf("_draft_", PREFIX.length()) == PREFIX.length() + 32;
    }

    private static String ownerPrefix(ServerPlayer player) {
        return PREFIX + player.getUUID().toString().replace("-", "") + "_";
    }

    static boolean ownsEditor(ServerPlayer player) {
        return isEditor(player.level()) && player.level().dimension().location().getPath().startsWith(ownerPrefix(player));
    }

    static boolean editing(ServerPlayer player) {
        return StationBuilder.canBuild(player) && ownsEditor(player);
    }

    private static CompoundTag selection(ServerPlayer player) {
        return selection(player, player.serverLevel());
    }

    private static CompoundTag selection(ServerPlayer player, ServerLevel level) {
        var persistent = player.getPersistentData();
        if (!persistent.contains(SELECTION)) persistent.put(SELECTION, new CompoundTag());
        var selections = persistent.getCompound(SELECTION);
        var dimension = level.dimension().location().toString();
        if (!selections.contains(dimension)) selections.put(dimension, new CompoundTag());
        return selections.getCompound(dimension);
    }

    static List<ServerSubLevel> parts(ServerPlayer player) {
        return parts(player, player.serverLevel());
    }

    private static List<ServerSubLevel> parts(ServerPlayer player, ServerLevel level) {
        boolean editor = isEditor(level);
        if (editor && (!StationBuilder.canBuild(player) || !level.dimension().location().getPath().startsWith(ownerPrefix(player))))
            return List.of();
        var selected = selection(player, level).getCompound("Parts");
        return Stations.loaded(level).stream().filter(part -> !part.isRemoved()
            && (editor || selected.contains(part.getUniqueId().toString())) && StationLife.intact(part))
            .sorted(java.util.Comparator.comparing(ServerSubLevel::getUniqueId)).toList();
    }

    private static ServerSubLevel main(ServerPlayer player, List<ServerSubLevel> parts) {
        if (parts.isEmpty()) return null;
        var tag = selection(player, parts.getFirst().getLevel());
        if (tag.hasUUID("Main")) {
            UUID id = tag.getUUID("Main");
            for (var part : parts) if (id.equals(part.getUniqueId())) return part;
        }
        return parts.getFirst();
    }

    static void pick(ServerPlayer player, BlockPos pos) {
        if (!StationBuilder.canBuild(player) || isEditor(player.level()) && !editing(player)
                || !(Sable.HELPER.getContaining(player.level(), pos) instanceof ServerSubLevel part)
                || !StationLife.intact(part) || player.getEyePosition().distanceToSqr(StationTrigger.worldPoint(player.serverLevel(), pos))
                    > Math.pow(player.blockInteractionRange() + 1, 2)) {
            tell(player, "Click a nearby block on a Sable hull.");
            return;
        }
        var tag = selection(player);
        var selected = tag.getCompound("Parts");
        if (!ownsEditor(player) && selected.size() >= StationAssembly.MAX_PARTS && !selected.contains(part.getUniqueId().toString())) {
            tell(player, "An assembly supports up to " + StationAssembly.MAX_PARTS + " parts.");
            return;
        }
        selected.putBoolean(part.getUniqueId().toString(), true);
        tag.put("Parts", selected);
        if (!tag.hasUUID("Main")) tag.putUUID("Main", part.getUniqueId());
        tag.putUUID("Focus", part.getUniqueId());
    }

    static Optional<StationAssembly> capture(ServerPlayer player) {
        return capture(player, player.serverLevel());
    }

    static boolean hasDraft(ServerPlayer player) {
        var level = draftLevel(player);
        return isEditor(level) && !plotsReady(level) || !parts(player, level).isEmpty();
    }

    static Optional<StationAssembly> captureDraft(ServerPlayer player) {
        return capture(player, draftLevel(player), false);
    }

    private static Optional<StationAssembly> capture(ServerPlayer player, ServerLevel level) {
        return capture(player, level, true);
    }

    private static Optional<StationAssembly> capture(ServerPlayer player, ServerLevel level, boolean reportEmpty) {
        if (!StationBuilder.canBuild(player)) return Optional.empty();
        if (isEditor(level) && (!level.dimension().location().getPath().startsWith(ownerPrefix(player))
                || !recoverPlots(player, level))) return Optional.empty();
        var parts = parts(player, level);
        if (parts.isEmpty()) {
            if (reportEmpty) tell(player, "Add a Sable hull with the Station Builder Wand first.");
            return Optional.empty();
        }
        var errors = new ArrayList<String>();
        var assembly = StationAssembly.capture(level, parts, main(player, parts), errors);
        errors.stream().distinct().limit(12).forEach(error -> tell(player, error));
        return errors.isEmpty() ? Optional.ofNullable(assembly) : Optional.empty();
    }

    static int enter(ServerPlayer player, ResourceLocation id) {
        if (!canChangeProject(player)) return 0;
        if (ownsEditor(player) && id == null) {
            if (!recoverPlots(player, player.serverLevel())) return 0;
            tell(player, "This is your edit orbit.");
            return 1;
        }
        if (id != null && id.getNamespace().equals(NAMESPACE) && id.getPath().startsWith(ownerPrefix(player))) {
            var preserved = player.getServer().getLevel(OrbitSpaces.key(id.getPath()));
            if (preserved != null) return enter(player, id.getPath(), null, false);
        }
        String name = id == null ? activeName(player) : ownerPrefix(player)
            + UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8)).toString().replace("-", "");
        var existing = player.getServer().getLevel(OrbitSpaces.key(name));
        boolean occupied = existing != null && !OrbitSpaces.noPlots(existing);
        StationAssembly asset = null;
        if (!occupied) {
            if (id != null) {
                asset = StationWorkshop.findAssembly(player.serverLevel(), id).orElse(null);
                if (asset == null) return tell(player, "No assembly named " + id + ".");
            } else if (!parts(player).isEmpty()) {
                asset = capture(player).orElse(null);
                if (asset == null) return 0;
            } else if (StationWorkshop.bounds(player).isPresent()) {
                asset = StationWorkshop.captureAssemblySelection(player).orElse(null);
                if (asset == null) return 0;
            }
        }
        return enter(player, name, asset, !occupied);
    }

    private static String activeName(ServerPlayer player) {
        var active = player.getPersistentData().getString(ACTIVE);
        return active.startsWith(ownerPrefix(player)) ? active : ownerPrefix(player) + "new";
    }

    private static ServerLevel activeEditor(ServerPlayer player) {
        return ownsEditor(player) ? player.serverLevel() : player.getServer().getLevel(OrbitSpaces.key(activeName(player)));
    }

    private static ServerLevel draftLevel(ServerPlayer player) {
        var editor = activeEditor(player);
        return editor != null && !OrbitSpaces.noPlots(editor) ? editor : player.serverLevel();
    }

    private static boolean plotsReady(ServerLevel level) {
        var container = SubLevelContainer.getContainer(level);
        // Sable retains the occupied slot for an unloaded hull, including hulls without a ticket.
        return container != null && container.getOccupancy().cardinality() == container.getLoadedCount()
            && container.getAllTickets().keySet().stream().allMatch(uuid -> container.getSubLevel(uuid) != null);
    }

    private static boolean recoverPlots(ServerPlayer player, ServerLevel level) {
        if (plotsReady(level)) return true;
        var plots = SubLevelContainer.getContainer(level);
        boolean restored = plots != null && AssemblyPlotRecovery.restore(plots);
        if (plotsReady(level)) return true;
        if (restored) {
            tell(player, "Sable's save is missing hull records for this assembly.");
        } else {
            tell(player, "Sable could not read all the hulls for this assembly. See the game log for details.");
        }
        return false;
    }

    private static void keptEditor(ServerPlayer player, ServerLevel level) {
        String command = "/sableorbits station workshop assembly edit " + level.dimension().location();
        player.sendSystemMessage(Component.literal("The previous edit orbit was kept. Click here to reopen it.")
            .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command))));
    }

    static int load(ServerPlayer player, ResourceLocation id) {
        if (!canChangeProject(player)) return 0;
        var asset = StationWorkshop.findAssembly(player.serverLevel(), id).orElse(null);
        if (asset == null) return tell(player, "No assembly named " + id + ".");
        return enter(player, newProjectName(player), asset, true);
    }

    private static boolean canChangeProject(ServerPlayer player) {
        if (!StationBuilder.canBuild(player) || isEditor(player.level()) && !ownsEditor(player)) return false;
        if (StationWorkshop.isPreviewOrbit(player.serverLevel()) || StationWorkshop.hasPlaytest(player)) {
            tell(player, "Leave the playtest before opening an assembly.");
            return false;
        }
        return true;
    }

    private static String newProjectName(ServerPlayer player) {
        return ownerPrefix(player) + "draft_" + UUID.randomUUID().toString().replace("-", "");
    }

    static int startNew(ServerPlayer player, boolean save, ResourceLocation id) {
        if (!canChangeProject(player)) return 0;
        var oldOrbit = activeEditor(player);
        if (oldOrbit != null && oldOrbit.players().stream().anyMatch(other -> other != player))
            return tell(player, "Ask the other players to leave your edit orbit first.");
        boolean complete = oldOrbit == null || recoverPlots(player, oldOrbit);
        if (save) {
            if (!complete) return 0;
            if (id == null) return tell(player, "Enter a valid assembly ID.");
            var draft = capture(player, draftLevel(player));
            if (draft.isEmpty() || StationWorkshop.saveAssembly(player, id, draft.get()) != 1) return 0;
        }
        var oldPlots = oldOrbit != null && complete ? List.copyOf(Stations.loaded(oldOrbit)) : List.<ServerSubLevel>of();
        if (enter(player, newProjectName(player), null, true) != 1) return 0;
        if (oldOrbit != null && complete) {
            oldPlots.forEach(StationAssemblyPlacement::discard);
            player.getPersistentData().getCompound(SELECTION).remove(oldOrbit.dimension().location().toString());
            OrbitSpaces.retireEditor(oldOrbit);
        } else if (oldOrbit != null) keptEditor(player, oldOrbit);
        return 1;
    }

    private static int enter(ServerPlayer player, String name, StationAssembly asset, boolean initializing) {
        var level = OrbitSpaces.open(player.getServer(), name);
        var plots = SubLevelContainer.getContainer(level);
        if (plots == null) return entryFailed(player, level, initializing, "The workshop Sable container is unavailable.");
        if (!initializing) recoverPlots(player, level);
        var previous = player.getPersistentData().getCompound(RETURN);
        var from = player.serverLevel();
        var feet = player.position();
        var yaw = player.getYRot();
        var pitch = player.getXRot();
        boolean flying = player.getAbilities().flying;
        var body = body(player);
        if (body == null) body = SolarSystem.body("kerbin");
        StationAssemblyPlacement.Placed copy = asset == null ? null : StationAssemblyPlacement.place(level, asset, ORIGIN, true);
        if (asset != null && copy == null)
            return entryFailed(player, level, initializing, "Could not place the assembly in the edit orbit.");
        ServerSubLevel starter = initializing && copy == null ? createStarter(level, 1) : null;
        if (initializing && copy == null && starter == null)
            return entryFailed(player, level, initializing, "Could not create the starter hull.");
        var arrival = starter == null ? nextPosition(level) : ORIGIN;
        level.getChunkAt(BlockPos.containing(arrival));
        player.teleportTo(level, arrival.x, arrival.y, arrival.z, 90, 0);
        if (player.serverLevel() != level || player.position().distanceToSqr(arrival) > 1) {
            if (copy != null) StationAssemblyPlacement.remove(copy);
            if (starter != null) StationAssemblyPlacement.discard(starter);
            return entryFailed(player, level, initializing, "Could not enter the edit orbit.");
        }
        if (!isEditor(from)) {
            previous = new CompoundTag();
            previous.putString("Dimension", from.dimension().location().toString());
            previous.putDouble("X", feet.x);
            previous.putDouble("Y", feet.y);
            previous.putDouble("Z", feet.z);
            previous.putFloat("Yaw", yaw);
            previous.putFloat("Pitch", pitch);
            previous.putBoolean("Flying", flying);
            if (body != null) previous.putString("Body", body.name);
            player.getPersistentData().put(RETURN, previous);
        }
        fly(player, true);
        player.getPersistentData().putString(ACTIVE, name);
        if (copy != null) selection(player).putUUID("Main", copy.root().getUniqueId());
        if (starter != null) selectStarter(player, starter, true);
        StationBuilder.refreshOverlay(player);
        tell(player, "Edit orbit ready. Use the wand in the air to reopen Assembly.");
        return 1;
    }

    private static int entryFailed(ServerPlayer player, ServerLevel level, boolean initializing, String reason) {
        if (initializing) OrbitSpaces.retireEditor(level);
        return tell(player, reason);
    }

    static SolarSystem.Body body(ServerPlayer player) {
        if (isEditor(player.level())) return SolarSystem.body(player.getPersistentData().getCompound(RETURN).getString("Body"));
        return Orbit.inOrbit(player.level()) ? LooseStations.orbitingBody(player) : Orbit.bodyOf(player.level());
    }

    static int leave(ServerPlayer player) {
        if (!ownsEditor(player)) return 0;
        var from = player.getPersistentData().getCompound(RETURN);
        var id = ResourceLocation.tryParse(from.getString("Dimension"));
        var server = player.getServer();
        var target = id == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        var arrival = target == null ? Vec3.atBottomCenterOf(server.overworld().getSharedSpawnPos())
            : new Vec3(from.getDouble("X"), from.getDouble("Y"), from.getDouble("Z"));
        if (target == null) target = server.overworld();
        player.teleportTo(target, arrival.x, arrival.y, arrival.z, from.getFloat("Yaw"), from.getFloat("Pitch"));
        if (player.serverLevel() != target || player.position().distanceToSqr(arrival) > 1)
            return tell(player, "Could not return from the edit orbit.");
        player.getPersistentData().remove(RETURN);
        fly(player, from.getBoolean("Flying"));
        return 1;
    }

    static void fly(ServerPlayer player, boolean flying) {
        player.getAbilities().flying = flying && player.getAbilities().mayfly;
        player.onUpdateAbilities();
    }

    private static Vec3 nextPosition(ServerLevel level) {
        double x = ORIGIN.x;
        for (var part : Stations.loaded(level)) {
            if (!part.isRemoved()) x = Math.max(x, part.boundingBox().maxX() + 6);
        }
        return ORIGIN.add(x - ORIGIN.x, 0, 0);
    }

    private static void addStarter(ServerPlayer player) {
        var level = player.serverLevel();
        if (!recoverPlots(player, level)) return;
        var parts = parts(player);
        if (parts.size() >= StationAssembly.MAX_PARTS) {
            tell(player, "An assembly supports up to " + StationAssembly.MAX_PARTS + " parts.");
            return;
        }
        var part = createStarter(level, parts.size() + 1);
        if (part == null) tell(player, "Could not create the starter hull.");
        else selectStarter(player, part, parts.isEmpty());
    }

    private static ServerSubLevel createStarter(ServerLevel level, int number) {
        var plots = SubLevelContainer.getContainer(level);
        if (plots == null) return null;
        var position = nextPosition(level).add(0, -3, 0);
        var anchor = BlockPos.containing(position);
        if (!level.isInWorldBounds(anchor) || !level.getWorldBorder().isWithinBounds(anchor)) return null;
        var occupied = StationAssemblyPlacement.occupied(level);
        int side = 1 << plots.getLogSideLength();
        int slot = occupied.previousClearBit(side * side - 1);
        if (slot < 0) return null;
        level.getChunkAt(anchor);
        var pose = new Pose3d();
        pose.position().set(position.x, position.y, position.z);
        var part = (ServerSubLevel)plots.allocateSubLevel(UUID.randomUUID(), slot % side, slot / side, pose);
        boolean ready = false;
        try {
            var center = part.getPlot().getCenterBlock();
            part.getPlot().newEmptyChunk(new ChunkPos(center));
            if (!level.setBlockAndUpdate(center, Blocks.IRON_BLOCK.defaultBlockState())) return null;
            var mass = part.getMassTracker().getCenterOfMass();
            if (mass == null) return null;
            var actual = part.logicalPose();
            actual.rotationPoint().set(mass);
            actual.position().set(pose.position());
            plots.physicsSystem().getPipeline().teleport(part, actual.position(), actual.orientation());
            part.getPlot().updateBoundingBox();
            part.updateBoundingBox();
            part.forceUpdateGlobalBounds();
            part.updateLastPose();
            part.setName("Hull " + number);
            ready = true;
            return part;
        } catch (RuntimeException error) {
            LogUtils.getLogger().warn("Could not create a starter hull in {}", level.dimension().location(), error);
            return null;
        } finally {
            if (!ready) StationAssemblyPlacement.discard(part);
        }
    }

    private static void selectStarter(ServerPlayer player, ServerSubLevel part, boolean first) {
        var tag = selection(player);
        if (first) tag.putUUID("Main", part.getUniqueId());
        tag.putUUID("Focus", part.getUniqueId());
    }

    static int add(ServerPlayer player, StationAssembly assembly) {
        if (!editing(player)) return 0;
        return add(player, assembly, player.serverLevel());
    }

    static int addTemplate(ServerPlayer player, ResourceLocation id) {
        if (!canChangeProject(player)) return 0;
        StationAssembly assembly;
        try {
            var template = StationWorkshop.findTemplate(player.serverLevel(), id).orElse(null);
            if (template == null) return tell(player, "No structure named " + id + ".");
            String name = id.getPath();
            assembly = StationAssembly.single(player.serverLevel(), template.save(new CompoundTag()),
                name.length() > 128 ? name.substring(0, 128) : name);
        } catch (IllegalArgumentException invalid) {
            return tell(player, "Could not add structure " + id + ". " + invalid.getMessage());
        } catch (RuntimeException error) {
            LogUtils.getLogger().warn("Could not read workshop template {}", id, error);
            return tell(player, "Could not read structure " + id + ".");
        }
        var current = activeEditor(player);
        if (current != null) {
            if (recoverPlots(player, current)) return add(player, assembly, current);
            int result = enter(player, newProjectName(player), assembly, true);
            if (result == 1) keptEditor(player, current);
            return result;
        }
        var level = OrbitSpaces.open(player.getServer(), activeName(player));
        int result = add(player, assembly, level);
        if (result != 1) OrbitSpaces.retireEditor(level);
        return result;
    }

    private static int add(ServerPlayer player, StationAssembly assembly, ServerLevel level) {
        if (!recoverPlots(player, level)) return 0;
        var parts = parts(player, level);
        if (parts.size() + assembly.parts().size() > StationAssembly.MAX_PARTS)
            return tell(player, "An assembly supports up to " + StationAssembly.MAX_PARTS + " parts.");
        var copy = placeBeside(level, assembly);
        if (copy == null) return tell(player, "Could not place the new assembly part.");
        if (player.serverLevel() != level && enter(player, level.dimension().location().getPath(), null, false) != 1) {
            StationAssemblyPlacement.remove(copy);
            return 0;
        }
        var tag = selection(player);
        if (parts.isEmpty()) tag.putUUID("Main", copy.root().getUniqueId());
        tag.putUUID("Focus", copy.root().getUniqueId());
        StationBuilder.refreshOverlay(player);
        tell(player, "Added a separate Sable hull to the assembly.");
        return 1;
    }

    static @javax.annotation.Nullable StationAssemblyPlacement.Placed placeBeside(ServerLevel level, StationAssembly assembly) {
        double margin = 0;
        for (var part : assembly.parts()) {
            var pivot = part.pivot();
            // The circumscribed radius clears even rotated hulls around the template pivot.
            var extents = new Vector3d(pivot.getX() + .5, pivot.getY() + .5, pivot.getZ() + .5);
            var offset = assembly.orientation().transform(part.offset(), new Vector3d());
            margin = Math.max(margin, extents.length() - offset.x);
        }
        return StationAssemblyPlacement.place(level, assembly, nextPosition(level).add(margin, 0, 0), true);
    }

    static CompoundTag screen(ServerPlayer player) {
        var data = new CompoundTag();
        var level = player.serverLevel();
        var parts = parts(player);
        var main = main(player, parts);
        var tag = selection(player);
        var rows = new ListTag();
        for (var part : parts) {
            var row = new CompoundTag();
            row.putUUID("Id", part.getUniqueId());
            row.putString("Name", part.getName() == null || part.getName().isBlank() ? "Hull " + (rows.size() + 1) : part.getName());
            row.putBoolean("Main", part == main);
            rows.add(row);
        }
        data.put("Parts", rows);
        if (tag.hasUUID("Focus")) data.putUUID("Focus", tag.getUUID("Focus"));
        var links = new ListTag();
        for (var link : StationAssembly.connections(parts, new ArrayList<>())) {
            var row = new CompoundTag();
            row.putString("Kind", link.kind().toString());
            row.putLong("First", link.first().asLong());
            row.putLong("Second", link.second().asLong());
            row.putDouble("Length", link.length());
            links.add(row);
        }
        data.put("Links", links);
        data.putBoolean("Editing", editing(player));
        data.putBoolean("PendingPose", tag.contains("PendingPose"));
        var physics = dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem.get(level);
        data.putBoolean("Frozen", physics != null && physics.getPaused());
        return data;
    }

    static void overlay(ServerPlayer player, CompoundTag data) {
        var tag = selection(player);
        var parts = new ListTag();
        for (var part : parts(player)) {
            var bounds = part.getPlot().getBoundingBox();
            var item = new CompoundTag();
            item.putLong("Min", new BlockPos(bounds.minX(), bounds.minY(), bounds.minZ()).asLong());
            item.putLong("Max", new BlockPos(bounds.maxX(), bounds.maxY(), bounds.maxZ()).asLong());
            item.putBoolean("Focus", tag.hasUUID("Focus") && tag.getUUID("Focus").equals(part.getUniqueId()));
            parts.add(item);
        }
        data.put("AssemblyParts", parts);
        if (tag.contains("Endpoints")) data.putLongArray("Endpoints", tag.getLongArray("Endpoints"));
        if (tag.contains("Ghost")) data.put("Ghost", tag.get("Ghost").copy());
    }

    static void inspect(ServerPlayer player, long first, long second) {
        var links = StationAssembly.connections(parts(player), new ArrayList<>());
        for (var link : links) if (link.first().asLong() == first && link.second().asLong() == second) {
            selection(player).putLongArray("Endpoints", new long[]{first, second});
            return;
        }
        selection(player).remove("Endpoints");
    }

    static void apply(ServerPlayer player, CompoundTag request) {
        var parts = parts(player);
        var tag = selection(player);
        ServerSubLevel part = request.hasUUID("Part") ? parts.stream()
            .filter(candidate -> candidate.getUniqueId().equals(request.getUUID("Part"))).findFirst().orElse(null) : null;
        String operation = request.getString("AssemblyOp");
        if (part != null && operation.equals("focus")) {
            tag.putUUID("Focus", part.getUniqueId());
            clearPreview(tag);
        }
        if (part != null && operation.equals("main")) {
            tag.putUUID("Main", part.getUniqueId());
            clearPreview(tag);
        }
        if (part != null && operation.equals("remove") && !isEditor(player.level())) {
            tag.getCompound("Parts").remove(part.getUniqueId().toString());
            if (tag.hasUUID("Main") && tag.getUUID("Main").equals(part.getUniqueId())) tag.remove("Main");
            if (tag.hasUUID("Focus") && tag.getUUID("Focus").equals(part.getUniqueId())) tag.remove("Focus");
        }
        if (operation.equals("inspect")) inspect(player, request.getLong("First"), request.getLong("Second"));
        if (!editing(player)) return;
        if (operation.equals("new_part")) addStarter(player);
        if (operation.equals("name") && part != null) {
            String name = request.getString("Name").strip();
            if (!name.isBlank() && name.length() <= 32) part.setName(name);
        }
        var physics = dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem.get(player.level());
        if (physics == null) return;
        if (operation.equals("physics")) {
            clearPreview(tag);
            physics.setPaused(!physics.getPaused());
        }
        if (!physics.getPaused()) return;
        if (operation.equals("preview_pose")) {
            clearPreview(tag);
            if (part != null) move(player, parts, part, request, physics, true);
        } else if (operation.equals("apply_pose") && tag.contains("PendingPose")) {
            var pending = tag.getCompound("PendingPose");
            clearPreview(tag);
            if (pending.hasUUID("Part")) parts.stream().filter(candidate -> candidate.getUniqueId().equals(pending.getUUID("Part")))
                .findFirst().ifPresent(candidate -> move(player, parts, candidate, pending, physics, false));
        } else if (operation.equals("cancel_pose")) clearPreview(tag);
    }

    private static void move(ServerPlayer player, List<ServerSubLevel> parts, ServerSubLevel part, CompoundTag request,
                             dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem physics, boolean preview) {
        if (part == main(player, parts)) {
            tell(player, "The main hull is the assembly origin. Select another main hull to move this one.");
            return;
        }
        var links = StationAssembly.connections(parts, new ArrayList<>());
        var connected = links.stream().filter(link -> Sable.HELPER.getContaining(player.level(), link.first()) == part
            || Sable.HELPER.getContaining(player.level(), link.second()) == part).toList();
        if (connected.stream().anyMatch(link -> link.kind() == StationAssembly.LinkKind.DOCK)) {
            tell(player, "Release this hull's dock before repositioning it.");
            return;
        }
        var translation = new Vector3d(request.getDouble("X"), request.getDouble("Y"), request.getDouble("Z"));
        var angle = new Vector3d(request.getDouble("Pitch"), request.getDouble("Yaw"), request.getDouble("Roll"));
        if (!translation.isFinite() || translation.lengthSquared() > 64 * 64 || !angle.isFinite() || angle.lengthSquared() > 180 * 180)
            return;
        var reference = main(player, parts).logicalPose();
        reference.orientation().transform(translation);
        var actual = part.logicalPose();
        var candidate = new Pose3d(actual);
        candidate.position().add(translation);
        var delta = new Quaterniond(reference.orientation()).rotateYXZ(Math.toRadians(angle.y), Math.toRadians(angle.x),
            Math.toRadians(angle.z)).mul(new Quaterniond(reference.orientation()).conjugate());
        candidate.orientation().premul(delta).normalize();
        if (candidate.position().distanceSquared(reference.position()) > 512 * 512
                || candidate.position().y < player.level().getMinBuildHeight() + 4
                || candidate.position().y > player.level().getMaxBuildHeight() - 4) {
            tell(player, "Keep parts within the edit orbit's build area.");
            return;
        }
        for (var link : connected) {
            var first = Sable.HELPER.getContaining(player.level(), link.first());
            var second = Sable.HELPER.getContaining(player.level(), link.second());
            if (first == null || second == null) continue;
            var a = (first == part ? candidate : first.logicalPose()).transformPosition(Vec3.atCenterOf(link.first()));
            var b = (second == part ? candidate : second.logicalPose()).transformPosition(Vec3.atCenterOf(link.second()));
            if (link.length() > 0 && a.distanceTo(b) > link.length() + .125) {
                tell(player, "That move would stretch a tether past its paid-out length.");
                return;
            }
        }
        var before = new Pose3d(actual);
        actual.position().set(candidate.position());
        actual.orientation().set(candidate.orientation());
        var moved = HullDistance.hull(List.of(part));
        var others = HullDistance.hull(parts.stream().filter(other -> other != part).toList());
        var collision = HullDistance.closest(moved, others, Vec3.ZERO, 0);
        actual.position().set(before.position());
        actual.orientation().set(before.orientation());
        if (collision != null) {
            tell(player, "The selected hull would touch another hull. Leave a small gap and use the dock to settle.");
            return;
        }
        if (preview) {
            var bounds = part.getPlot().getBoundingBox();
            var ghost = new ListTag();
            for (int corner = 0; corner < 8; corner++) {
                var point = candidate.transformPosition(new Vec3(
                    (corner & 1) == 0 ? bounds.minX() : bounds.maxX() + 1,
                    (corner & 2) == 0 ? bounds.minY() : bounds.maxY() + 1,
                    (corner & 4) == 0 ? bounds.minZ() : bounds.maxZ() + 1));
                ghost.add(DoubleTag.valueOf(point.x));
                ghost.add(DoubleTag.valueOf(point.y));
                ghost.add(DoubleTag.valueOf(point.z));
            }
            selection(player).put("Ghost", ghost);
            selection(player).put("PendingPose", request.copy());
            tell(player, "Inspect the preview outline, then reopen Assembly to apply the move.");
            return;
        }
        player.serverLevel().getChunkAt(BlockPos.containing(candidate.position().x, candidate.position().y, candidate.position().z));
        actual.position().set(candidate.position());
        actual.orientation().set(candidate.orientation());
        physics.getPipeline().teleport(part, actual.position(), actual.orientation());
        physics.getPipeline().resetVelocity(part);
        part.updateBoundingBox();
        part.forceUpdateGlobalBounds();
        part.updateLastPose();
    }

    private static void clearPreview(CompoundTag tag) {
        tag.remove("PendingPose");
        tag.remove("Ghost");
    }

    private static int tell(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal(text));
        return 0;
    }
}
