package space.sableorbit;

import com.mojang.logging.LogUtils;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.fml.ModList;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import space.sableorbit.mixin.TemplatePaletteAccess;

record StationAssembly(List<StationAssembly.Part> parts, Quaterniondc orientation, List<StationAssembly.Link> links) {
    private static final String DIRECTORY = "station_assembly";
    private static final int VERSION = 1;
    static final int MAX_PARTS = 16;
    private static final int MAX_LINKS = 256;
    private static final int MAX_SPAN = 128;
    private static final long MAX_PART_VOLUME = 262_144;
    private static final long MAX_VOLUME = 1_048_576;
    private static final int MAX_OFFSET = 512;
    private static final long MAX_NBT_SIZE = 64L * 1024 * 1024;

    record Part(String name, StructureTemplate template, CompoundTag data, Vector3dc offset, Quaterniondc rotation) {
        BlockPos pivot() {
            var size = template.getSize();
            return new BlockPos(size.getX() / 2, size.getY() / 2, size.getZ() / 2);
        }
    }

    enum LinkKind { DOCK, STEEL_TETHER, SIMULATED_ROPE }
    record Endpoint(int part, BlockPos block, boolean rear) {
        Endpoint(int part, BlockPos block) { this(part, block, false); }
    }
    record Link(LinkKind kind, Endpoint first, Endpoint second, double length, CompoundTag details) {}
    record LiveLink(LinkKind kind, BlockPos first, BlockPos second, double length) {}
    private record Origin(int index, BlockPos position, BlockPos pivot) {}

    static ResourceLocation resource(ResourceLocation id) {
        return id.withPath(DIRECTORY + "/" + id.getPath() + ".nbt");
    }

    static List<ResourceLocation> list(ServerLevel level) {
        var prefix = DIRECTORY + "/";
        return level.getServer().getResourceManager().listResources(DIRECTORY, id -> id.getPath().endsWith(".nbt"))
            .keySet().stream().map(id -> id.withPath(id.getPath().substring(prefix.length(), id.getPath().length() - 4)))
            .sorted().toList();
    }

    static Optional<StationAssembly> find(ServerLevel level, ResourceLocation id) {
        var resource = level.getServer().getResourceManager().getResource(resource(id));
        if (resource.isEmpty()) return Optional.empty();
        try (var input = resource.get().open()) {
            return Optional.of(read(level, NbtIo.readCompressed(input, NbtAccounter.create(MAX_NBT_SIZE))));
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().warn("Could not load station assembly {}", id, error);
            return Optional.empty();
        }
    }

    static StationAssembly single(ServerLevel level, CompoundTag data, String name) {
        var template = level.getStructureManager().readStructure(data.copy());
        checkVolume(template.getSize());
        cleanTemplate(template);
        return new StationAssembly(List.of(new Part(name, template, template.save(new CompoundTag()), new Vector3d(), new Quaterniond())),
            new Quaterniond(), List.of());
    }

    @Nullable
    static StationAssembly capture(ServerLevel level, List<ServerSubLevel> parts, ServerSubLevel main, List<String> errors) {
        if (main == null || parts.isEmpty() || parts.size() > MAX_PARTS || !parts.contains(main)
                || new HashSet<>(parts).size() != parts.size()) {
            errors.add("Select a main hull and up to " + MAX_PARTS + " distinct hulls.");
            return null;
        }
        var ordered = new ArrayList<>(parts);
        ordered.remove(main);
        ordered.addFirst(main);
        var origins = new LinkedHashMap<ServerSubLevel, Origin>();
        long totalVolume = 0;
        try {
            for (var part : ordered) {
                if (part.getLevel() != level || part.isRemoved() || part.getPlot().getBoundingBox() == null)
                    throw new IllegalArgumentException("Every selected hull must be loaded in this level and contain blocks.");
                var bounds = part.getPlot().getBoundingBox();
                var size = new Vec3i(bounds.width(), bounds.height(), bounds.length());
                totalVolume += checkVolume(size);
                if (totalVolume > MAX_VOLUME) throw new IllegalArgumentException("The assembled hulls contain too many blocks.");
                var origin = new BlockPos(bounds.minX(), bounds.minY(), bounds.minZ());
                origins.put(part, new Origin(origins.size(), origin, origin.offset(size.getX() / 2, size.getY() / 2, size.getZ() / 2)));
            }
        } catch (IllegalArgumentException invalid) {
            errors.add(invalid.getMessage());
            return null;
        }
        var orientation = new Quaterniond(main.logicalPose().orientation()).normalize();
        var inverse = new Quaterniond(orientation).conjugate();
        var sceneOrigin = main.logicalPose().transformPosition(origins.get(main).pivot().getCenter());
        var captured = new ArrayList<Part>();
        for (var hull : ordered) {
            var origin = origins.get(hull);
            var bounds = hull.getPlot().getBoundingBox();
            var template = new StructureTemplate();
            template.fillFromWorld(level, origin.position(), new Vec3i(bounds.width(), bounds.height(), bounds.length()), false, Blocks.AIR);
            var name = hull.getName();
            if (name == null || name.isBlank()) name = hull == main ? "Main hull" : "Hull " + (origin.index() + 1);
            else if (name.length() > 128) name = name.substring(0, 128);
            var worldPivot = hull.logicalPose().transformPosition(origin.pivot().getCenter());
            var offset = inverse.transform(new Vector3d(worldPivot.x - sceneOrigin.x, worldPivot.y - sceneOrigin.y, worldPivot.z - sceneOrigin.z));
            if (!offset.isFinite() || offset.lengthSquared() > MAX_OFFSET * MAX_OFFSET)
                errors.add(name + " is more than " + MAX_OFFSET + " blocks from the main hull.");
            var rotation = new Quaterniond(inverse).mul(hull.logicalPose().orientation()).normalize();
            cleanTemplate(template);
            var data = StationWorkshop.prepareTemplate(level, template, origin.position(), errors);
            captured.add(new Part(name, level.getStructureManager().readStructure(data.copy()), data, offset, rotation));
        }
        var links = new ArrayList<Link>();
        var storedPositions = new HashSet<Endpoint>();
        for (var live : connections(ordered, errors)) {
            var first = endpoint(level, origins, live.first(), live.second());
            var second = endpoint(level, origins, live.second(), live.first());
            if (first == null || second == null || !storedPositions.add(first) || !storedPositions.add(second)) {
                errors.add("Conflicting links at " + live.first().toShortString() + " and " + live.second().toShortString() + ".");
                continue;
            }
            try {
                var details = live.kind() == LinkKind.SIMULATED_ROPE
                    ? SimulatedAssemblyRope.captureShape(level, live.first(), inverse, sceneOrigin) : new CompoundTag();
                if (live.kind() == LinkKind.SIMULATED_ROPE && !SimulatedAssemblyRope.valid(details))
                    throw new IllegalArgumentException("The Simulated rope is too long or has an invalid shape.");
                links.add(new Link(live.kind(), first, second, live.length(), details));
            } catch (IllegalArgumentException invalid) {
                errors.add(live.first().toShortString() + " " + invalid.getMessage());
            }
        }
        if (links.size() > MAX_LINKS) errors.add("An assembly may contain up to " + MAX_LINKS + " connections.");
        return errors.isEmpty() ? new StationAssembly(List.copyOf(captured), orientation, List.copyOf(links)) : null;
    }

    private static @Nullable Endpoint endpoint(ServerLevel level, Map<ServerSubLevel, Origin> origins, BlockPos pos, BlockPos other) {
        var origin = origins.get(Sable.HELPER.getContaining(level, pos));
        var rear = level.getBlockEntity(pos) instanceof DockingDoorTile door ? door.partner(true) : null;
        return origin == null ? null : new Endpoint(origin.index(), pos.subtract(origin.position()),
            rear != null && rear.getBlockPos().equals(other));
    }

    static List<LiveLink> connections(List<ServerSubLevel> parts, List<String> errors) {
        var result = new ArrayList<LiveLink>();
        var selected = Set.copyOf(parts);
        var seenDocks = new HashSet<Set<BlockPos>>();
        boolean simulated = ModList.get().isLoaded("simulated");
        for (var part : parts) {
            var level = part.getLevel();
            for (var holder : part.getPlot().getLoadedChunks()) {
                for (var tile : holder.getChunk().getBlockEntities().values()) {
                    var pos = tile.getBlockPos();
                    if (tile instanceof DockingPortTile port) {
                        for (var socket : port.sockets()) {
                            var peer = socket.partner();
                            if (peer != null && seenDocks.add(Set.of(pos, peer.getBlockPos())))
                                addLive(result, errors, selected, level, LinkKind.DOCK, pos, peer.getBlockPos(), 0);
                        }
                    }
                    if (tile instanceof AeronauticsDock dock && dock.sableorbits$locked())
                        errors.add("Unlock the Simulated docking connector at " + pos.toShortString()
                            + " before saving, or replace it with a Sable Orbits dock.");
                    var steel = SteelTethers.capture(tile);
                    if (steel != null) {
                        addLive(result, errors, selected, level, LinkKind.STEEL_TETHER, pos, steel.end(), steel.length());
                    } else {
                        var other = SteelTethers.otherEndpoint(tile);
                        if (other != null && !selectedAt(level, selected, other))
                            errors.add("The steel tether at " + pos.toShortString() + " connects to an unselected part.");
                    }
                    if (simulated) {
                        var rope = SimulatedAssemblyRope.inspect(tile);
                        if (rope != null && rope.first().equals(pos)) {
                            addLive(result, errors, selected, level, LinkKind.SIMULATED_ROPE, pos, rope.second(), rope.length());
                        } else if (rope != null && !selectedAt(level, selected, rope.first())) {
                            errors.add("The Simulated rope at " + pos.toShortString() + " connects to an unselected part.");
                        }
                    }
                }
            }
        }
        return result;
    }

    private static void addLive(List<LiveLink> links, List<String> errors, Set<ServerSubLevel> selected, ServerLevel level,
                                LinkKind kind, BlockPos first, BlockPos second, double length) {
        if (!selectedAt(level, selected, second)) {
            errors.add("The " + kind.name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ') + " at "
                + first.toShortString() + " connects to an unselected part.");
            return;
        }
        if (!validLength(kind, length)) errors.add("Invalid rope length at " + first.toShortString() + ".");
        else links.add(new LiveLink(kind, first, second, length));
    }

    private static boolean selectedAt(ServerLevel level, Set<ServerSubLevel> selected, BlockPos pos) {
        return Sable.HELPER.getContaining(level, pos) instanceof ServerSubLevel part && selected.contains(part);
    }

    private static boolean validLength(LinkKind kind, double length) {
        return Double.isFinite(length) && (kind == LinkKind.DOCK ? length == 0 : length > 0 && length <= 1024);
    }

    // Part templates are portable block data. Live attachment identities are recreated from the link list.
    private static void cleanTemplate(StructureTemplate template) {
        for (var palette : ((TemplatePaletteAccess)template).sableorbits$palettes()) {
            for (var block : palette.blocks()) {
                if (block.nbt() == null) continue;
                var tile = block.nbt();
                var id = tile.getString("id");
                if (block.state().getBlock() instanceof DockingPortBlock) {
                    tile.remove("dockedPeer");
                    tile.remove("dockedRearPeer");
                }
                if (id.equals("sableorbits:station_trigger")) {
                    tile.remove("Draft");
                    tile.remove("Runtime");
                }
                if (id.startsWith("simulated:") || id.startsWith("sableorbits:")) {
                    tile.remove("Strand");
                    tile.remove("OwnStrand");
                    tile.remove("HasRopeAttached");
                }
                if (id.equals("simulated:docking_connector")) {
                    tile.remove("OtherConnector");
                    tile.remove("OtherConnectorSubLevelId");
                }
                if (id.startsWith("hbm:") && tile.contains("conCount")) {
                    for (var key : List.copyOf(tile.getAllKeys())) {
                        if (key.equals("conCount") || key.startsWith("con") && key.length() > 3
                                && key.substring(3).chars().allMatch(Character::isDigit)) tile.remove(key);
                    }
                }
            }
        }
    }

    private static long checkVolume(Vec3i size) {
        long volume = (long) size.getX() * size.getY() * size.getZ();
        if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0 || size.getX() > MAX_SPAN || size.getY() > MAX_SPAN
                || size.getZ() > MAX_SPAN || volume > MAX_PART_VOLUME) {
            throw new IllegalArgumentException("Each hull may span up to " + MAX_SPAN + " blocks and " + MAX_PART_VOLUME + " cells.");
        }
        return volume;
    }

    CompoundTag save() {
        var result = new CompoundTag();
        result.putInt("version", VERSION);
        result.put("orientation", rotationTag(orientation));
        var partTags = new ListTag();
        for (var part : parts) {
            var tag = new CompoundTag();
            tag.putString("name", part.name());
            tag.put("offset", vectorTag(part.offset()));
            tag.put("rotation", rotationTag(part.rotation()));
            tag.put("template", part.data().copy());
            partTags.add(tag);
        }
        result.put("parts", partTags);
        var linkTags = new ListTag();
        for (var link : links) {
            var tag = new CompoundTag();
            tag.putString("kind", link.kind().name());
            tag.put("first", endpointTag(link.first()));
            tag.put("second", endpointTag(link.second()));
            tag.putDouble("length", link.length());
            if (!link.details().isEmpty()) tag.put("details", link.details().copy());
            linkTags.add(tag);
        }
        result.put("links", linkTags);
        return result;
    }

    static StationAssembly read(ServerLevel level, CompoundTag data) {
        if (data.getInt("version") != VERSION) throw new IllegalArgumentException("Unsupported station assembly version.");
        var orientation = readRotation(data.getList("orientation", Tag.TAG_DOUBLE));
        var inputs = data.getList("parts", Tag.TAG_COMPOUND);
        if (inputs.isEmpty() || inputs.size() > MAX_PARTS) throw new IllegalArgumentException("Invalid assembly part count.");
        var parts = new ArrayList<Part>();
        long total = 0;
        for (var element : inputs) {
            var tag = (CompoundTag) element;
            var name = tag.getString("name");
            if (name.isBlank() || name.length() > 128) throw new IllegalArgumentException("Invalid assembly part name.");
            var templateData = tag.getCompound("template");
            var size = templateData.getList("size", Tag.TAG_INT);
            if (size.size() != 3) throw new IllegalArgumentException("Missing assembly part size for " + name + ".");
            total += checkVolume(new Vec3i(size.getInt(0), size.getInt(1), size.getInt(2)));
            if (total > MAX_VOLUME) throw new IllegalArgumentException("The assembled hulls contain too many blocks.");
            validatePalette(templateData.getList("palette", Tag.TAG_COMPOUND));
            for (var palette : templateData.getList("palettes", Tag.TAG_LIST)) validatePalette((ListTag)palette);
            var template = level.getStructureManager().readStructure(templateData.copy());
            cleanTemplate(template);
            var offset = readVector(tag.getList("offset", Tag.TAG_DOUBLE));
            if (offset.lengthSquared() > MAX_OFFSET * MAX_OFFSET) throw new IllegalArgumentException("Assembly span exceeds " + MAX_OFFSET + " blocks.");
            parts.add(new Part(name, template, template.save(new CompoundTag()), offset, readRotation(tag.getList("rotation", Tag.TAG_DOUBLE))));
        }
        if (!(data.get("links") instanceof ListTag linkInputs) || !linkInputs.isEmpty() && linkInputs.getElementType() != Tag.TAG_COMPOUND)
            throw new IllegalArgumentException("Invalid assembly links list.");
        if (linkInputs.size() > MAX_LINKS) throw new IllegalArgumentException("Too many assembly links.");
        var links = new ArrayList<Link>();
        var linked = new HashSet<Endpoint>();
        for (var element : linkInputs) {
            var tag = (CompoundTag) element;
            var kind = LinkKind.valueOf(tag.getString("kind"));
            var first = readEndpoint(parts, tag.getCompound("first"));
            var second = readEndpoint(parts, tag.getCompound("second"));
            var length = tag.getDouble("length");
            var details = tag.getCompound("details").copy();
            if (!linked.add(first) || !linked.add(second) || !validLength(kind, length)
                    || kind != LinkKind.DOCK && (first.rear() || second.rear()))
                throw new IllegalArgumentException("Conflicting or invalid assembly links.");
            if (kind == LinkKind.SIMULATED_ROPE && (!ModList.get().isLoaded("simulated") || !SimulatedAssemblyRope.valid(details)))
                throw new IllegalArgumentException("This assembly requires Simulated and a valid Simulated rope.");
            links.add(new Link(kind, first, second, length, details));
        }
        return new StationAssembly(List.copyOf(parts), orientation, List.copyOf(links));
    }

    private static void validatePalette(ListTag palette) {
        for (var raw : palette) {
            var state = (CompoundTag)raw;
            var id = ResourceLocation.tryParse(state.getString("Name"));
            if (id == null || !BuiltInRegistries.BLOCK.containsKey(id))
                throw new IllegalArgumentException("This assembly requires the unavailable block " + state.getString("Name") + ".");
        }
    }

    private static CompoundTag endpointTag(Endpoint endpoint) {
        var tag = new CompoundTag();
        tag.putInt("part", endpoint.part());
        if (endpoint.rear()) tag.putBoolean("rear", true);
        tag.putLong("block", endpoint.block().asLong());
        return tag;
    }

    private static Endpoint readEndpoint(List<Part> parts, CompoundTag tag) {
        var index = tag.getInt("part");
        if (!tag.contains("part", Tag.TAG_INT) || !tag.contains("block", Tag.TAG_LONG) || index < 0 || index >= parts.size())
            throw new IllegalArgumentException("Invalid assembly link endpoint.");
        var block = BlockPos.of(tag.getLong("block"));
        var size = parts.get(index).template().getSize();
        if (block.getX() < 0 || block.getY() < 0 || block.getZ() < 0
                || block.getX() >= size.getX() || block.getY() >= size.getY() || block.getZ() >= size.getZ())
            throw new IllegalArgumentException("An assembly link endpoint is outside its part.");
        return new Endpoint(index, block, tag.getBoolean("rear"));
    }

    static ListTag vectorTag(Vector3dc point) {
        return doubles(point.x(), point.y(), point.z());
    }

    static Vector3d readVector(ListTag values) {
        if (values.size() != 3) throw new IllegalArgumentException("Invalid assembly position.");
        var point = new Vector3d(values.getDouble(0), values.getDouble(1), values.getDouble(2));
        if (!point.isFinite()) throw new IllegalArgumentException("Nonfinite assembly position.");
        return point;
    }

    private static ListTag rotationTag(Quaterniondc rotation) {
        return doubles(rotation.x(), rotation.y(), rotation.z(), rotation.w());
    }

    private static Quaterniond readRotation(ListTag values) {
        if (values.size() != 4) throw new IllegalArgumentException("Invalid assembly rotation.");
        var rotation = new Quaterniond(values.getDouble(0), values.getDouble(1), values.getDouble(2), values.getDouble(3));
        if (!rotation.isFinite() || Math.abs(rotation.lengthSquared() - 1) > .01)
            throw new IllegalArgumentException("Invalid assembly rotation.");
        return rotation.normalize();
    }

    private static ListTag doubles(double... values) {
        var list = new ListTag();
        for (var value : values) list.add(DoubleTag.valueOf(value));
        return list;
    }
}
