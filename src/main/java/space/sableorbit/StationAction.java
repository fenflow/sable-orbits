package space.sableorbit;

import com.hbm.api.energymk2.IEnergyHandlerMK2;
import com.hbm.blocks.multiblock.MultiblockCoreIndex;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.tileentity.bomb.TileEntityCharge;
import com.hbm.tileentity.machine.TileEntityLockableBase;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.ntmspace.orbit.Orbit;
import com.ntmspace.trait.CBT_Destroyed;
import com.ntmspace.trait.CBT_Impact;
import com.ntmspace.trait.CBT_Lights;
import com.ntmspace.trait.CelestialBodyTrait;
import com.ntmspace.trait.CelestialTraits;
import com.ntmspace.world.NukeShocks;
import com.ntmspace.world.SolarSystem;
import dev.golem.core.world.Protection;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

record StationAction(StationAction.Type type, CompoundTag data) {
    enum Result { DONE, WAIT, FAILED }
    enum Audience { ACTIVATOR, NEARBY, DIMENSION }
    enum Kind { TEXT, INTEGER, LONG, DECIMAL, BOOLEAN, TARGET, AUDIENCE, SOUND_ID, PARTICLE_ID,
        BLOCK_ID, ITEM_ID, LOOT_ID, ENTITY_ID, BODY, SKY_TRAIT, DESTRUCTION, DESTRUCTION_PRESET }

    enum Field {
        TARGET("target", "Target block", Kind.TARGET, ""),
        TEXT("text", "Message", Kind.TEXT, ""),
        AUDIENCE("audience", "Audience", Kind.AUDIENCE, "activator"),
        SOUND("sound", "Sound", Kind.SOUND_ID, "minecraft:block.note_block.pling"),
        VOLUME("volume", "Volume", Kind.DECIMAL, "1"),
        PITCH("pitch", "Pitch", Kind.DECIMAL, "1"),
        PARTICLE("particle", "Particle", Kind.PARTICLE_ID, "minecraft:smoke"),
        COUNT("count", "Count", Kind.INTEGER, "1"),
        TICKS("ticks", "Ticks", Kind.INTEGER, "20"),
        BLOCK("block", "Block or block state", Kind.BLOCK_ID, "minecraft:air"),
        HE("he", "Required HE", Kind.LONG, "500000"),
        CONSUME("consume", "Consume HE", Kind.BOOLEAN, "false"),
        ITEM("item", "Item", Kind.ITEM_ID, ""),
        LOOT("loot", "Loot table", Kind.LOOT_ID, ""),
        ENTITY("entity", "Entity", Kind.ENTITY_ID, ""),
        ENABLED("enabled", "Enabled", Kind.BOOLEAN, "true"),
        BODY("body", "Body (current or name)", Kind.BODY, "current"),
        TRAIT("trait", "Sky trait event", Kind.SKY_TRAIT, "lights"),
        CLEAR_TRAIT("clear_trait", "Trait ID to clear", Kind.TEXT, "lights"),
        LIGHTS("lights", "Lights intensity", Kind.INTEGER, "128"),
        RADIUS("radius", "Sky flash radius", Kind.DECIMAL, "1"),
        DESTRUCTION("destruction", "Effect", Kind.DESTRUCTION, "explosion"),
        DESTRUCTION_PRESET("destruction_preset", "Variant", Kind.DESTRUCTION_PRESET, ""),
        BLAST_POWER("blast_power", "Blast power (1–32)", Kind.DECIMAL, "4"),
        CHANCE("chance", "Chance to skip (%)", Kind.DECIMAL, "50"),
        SKIP("skip", "Actions to skip", Kind.INTEGER, "1");

        private final String key;
        private final String label;
        private final Kind kind;
        private final String defaultValue;

        Field(String key, String label, Kind kind, String defaultValue) {
            this.key = key;
            this.label = label;
            this.kind = kind;
            this.defaultValue = defaultValue;
        }

        String key() { return key; }
        String label() { return label; }
        Kind kind() { return kind; }
    }

    enum Type {
        MESSAGE("Send message", Field.TEXT, Field.AUDIENCE),
        ACTION_BAR("Show action-bar hint", Field.TEXT, Field.AUDIENCE),
        TITLE("Show title", Field.TEXT, Field.AUDIENCE),
        SOUND("Play sound", Field.TARGET, Field.SOUND, Field.AUDIENCE, Field.VOLUME, Field.PITCH),
        STOP_SOUND("Stop sound", Field.TARGET, Field.SOUND, Field.AUDIENCE),
        PARTICLE("Emit particles", Field.TARGET, Field.PARTICLE, Field.COUNT, Field.AUDIENCE),
        REDSTONE("Pulse redstone", Field.TICKS),
        REDSTONE_ON("Switch redstone on"),
        REDSTONE_OFF("Switch redstone off"),
        REDSTONE_OCCUPIED("Power while occupied"),
        SET_BLOCK("Set block", Field.TARGET, Field.BLOCK),
        REMOVE_BLOCK("Remove block", Field.TARGET),
        OPEN("Open door or gate", Field.TARGET),
        CLOSE("Close door or gate", Field.TARGET),
        UNLOCK("Unlock HBM container", Field.TARGET),
        LOCK("Lock HBM container", Field.TARGET),
        ARM_CHARGE("Start HBM charge", Field.TARGET, Field.TICKS),
        WAIT_FOR_HE("Wait for HBM energy", Field.TARGET, Field.HE, Field.CONSUME),
        DROP_ITEM("Drop item (native behavior)", Field.TARGET, Field.ITEM, Field.COUNT),
        LOOT("Drop loot", Field.TARGET, Field.LOOT),
        SPAWN("Spawn entity", Field.TARGET, Field.ENTITY, Field.COUNT),
        DELAY("Wait for delay", Field.TICKS),
        SKIP("Skip actions", Field.SKIP),
        RANDOM_SKIP("Chance to skip actions", Field.CHANCE, Field.SKIP),
        ENABLE_TRIGGER("Set another trigger enabled", Field.TARGET, Field.ENABLED),
        SKY_TRAIT("NTM Space sky trait", Field.BODY, Field.TRAIT, Field.CLEAR_TRAIT, Field.LIGHTS, Field.TARGET, Field.RADIUS),
        DESTRUCTIVE("Destructive event", Field.DESTRUCTION, Field.DESTRUCTION_PRESET, Field.BLAST_POWER, Field.TARGET);

        private final String label;
        private final List<Field> fields;

        Type(String label, Field... fields) {
            this.label = label;
            this.fields = List.of(fields);
        }

        String label() { return label; }
        List<Field> fields() { return fields; }

        CompoundTag defaults() {
            var tag = new CompoundTag();
            for (var field : fields) {
                if (field.kind == Kind.TARGET) tag.put(field.key, new CompoundTag());
                else if (field.kind == Kind.BOOLEAN) tag.putBoolean(field.key, Boolean.parseBoolean(defaultValue(field)));
                else tag.putString(field.key, defaultValue(field));
            }
            return tag;
        }

        private String defaultValue(Field field) {
            if (field == Field.TICKS && this == ARM_CHARGE) return "100";
            if (field == Field.COUNT && this == PARTICLE) return "10";
            if (field == Field.AUDIENCE && (this == SOUND || this == STOP_SOUND || this == PARTICLE)) return "nearby";
            return field.defaultValue;
        }
    }

    record Context(ServerLevel level, BlockPos origin, ServerPlayer player, double radius, int elapsed,
                   IntConsumer setRedstone, BiConsumer<BlockPos, Boolean> setTrigger, boolean preview) {
        Context(ServerLevel level, BlockPos origin, ServerPlayer player, double radius, int elapsed,
                IntConsumer setRedstone, BiConsumer<BlockPos, Boolean> setTrigger) {
            this(level, origin, player, radius, elapsed, setRedstone, setTrigger, false);
        }
    }

    StationAction {
        var fields = new CompoundTag();
        for (var field : type.fields()) {
            var value = data.get(field.key());
            if (value != null) fields.put(field.key(), value.copy());
        }
        data = fields;
    }

    static StationAction decode(CompoundTag tag) {
        try {
            var type = Type.valueOf(tag.getString("type").toUpperCase(Locale.ROOT));
            return new StationAction(type, tag.getCompound("data"));
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    CompoundTag encode() {
        var tag = new CompoundTag();
        tag.putString("type", type.name().toLowerCase(Locale.ROOT));
        tag.put("data", data.copy());
        return tag;
    }

    BlockPos offset() {
        var target = data.getCompound(Field.TARGET.key);
        return new BlockPos(target.getInt("x"), target.getInt("y"), target.getInt("z"));
    }

    Result execute(Context context) {
        var shift = offset();
        if (Math.abs((long)shift.getX()) > 1024 || Math.abs((long)shift.getY()) > 1024
                || Math.abs((long)shift.getZ()) > 1024) return Result.FAILED;
        var pos = context.origin.offset(shift);
        var hull = Sable.HELPER.getContaining(context.level, context.origin);
        if (type.fields.contains(Field.TARGET)) {
            if (!validTarget(context.level, pos, hull)) return Result.FAILED;
            if (!context.level.hasChunkAt(pos)) return Result.WAIT;
        }
        return switch (type) {
            case MESSAGE, ACTION_BAR, TITLE -> message(context, worldPoint(hull, Vec3.atCenterOf(context.origin)));
            case SOUND -> sound(context, worldPoint(hull, Vec3.atCenterOf(pos)));
            case STOP_SOUND -> stopSound(context, worldPoint(hull, Vec3.atCenterOf(pos)));
            case PARTICLE -> particles(context, worldPoint(hull, Vec3.atCenterOf(pos)));
            case REDSTONE -> {
                context.setRedstone.accept(ticks());
                yield Result.DONE;
            }
            case REDSTONE_ON, REDSTONE_OFF, REDSTONE_OCCUPIED -> {
                context.setRedstone.accept(type == Type.REDSTONE_ON ? Integer.MAX_VALUE : type == Type.REDSTONE_OFF ? 0 : -1);
                yield Result.DONE;
            }
            case SET_BLOCK, REMOVE_BLOCK, OPEN, CLOSE, UNLOCK, LOCK, ARM_CHARGE -> editBlock(context, pos);
            case WAIT_FOR_HE -> waitForEnergy(context.level, pos, hull);
            case DROP_ITEM -> dropItem(context, dropPoint(context.level, hull, pos));
            case LOOT -> dropLoot(context, dropPoint(context.level, hull, pos));
            case SPAWN -> spawn(context.level, dropPoint(context.level, hull, pos));
            case DESTRUCTIVE -> destroy(context.level, pos, worldPoint(hull, Vec3.atCenterOf(pos)));
            case DELAY -> context.elapsed >= ticks() ? Result.DONE : Result.WAIT;
            case SKIP, RANDOM_SKIP -> Result.DONE;
            case ENABLE_TRIGGER -> {
                context.setTrigger.accept(pos, flag(Field.ENABLED));
                yield Result.DONE;
            }
            case SKY_TRAIT -> skyTrait(context, hull instanceof ServerSubLevel serverHull ? serverHull : null,
                worldPoint(hull, Vec3.atCenterOf(pos)));
        };
    }

    private static boolean validTarget(ServerLevel level, BlockPos pos, SubLevel hull) {
        return !level.isOutsideBuildHeight(pos) && Sable.HELPER.getContaining(level, pos) == hull
            && (hull != null || level.getWorldBorder().isWithinBounds(pos));
    }

    StationDestruction.Kind destructionKind() {
        return StationDestruction.Kind.byId(text(Field.DESTRUCTION));
    }

    String destructionPreset() {
        return text(Field.DESTRUCTION_PRESET);
    }

    boolean validDestruction() {
        var kind = destructionKind();
        return kind != null && StationDestruction.valid(kind, destructionPreset());
    }

    private Result destroy(ServerLevel level, BlockPos local, Vec3 point) {
        if (!validDestruction() || (OrbitHazards.manages(level) && level.players().isEmpty())) return Result.FAILED;
        var world = BlockPos.containing(point);
        if (level.isOutsideBuildHeight(world) || !level.getWorldBorder().isWithinBounds(world)) return Result.FAILED;
        if (!level.hasChunkAt(world)) return Result.WAIT;
        if (!Protection.mayAlter(level, local, Protection.Source.NONE, Protection.Cause.EXPLOSION)
                || (!world.equals(local) && !Protection.mayAlter(level, world, Protection.Source.NONE, Protection.Cause.EXPLOSION))) {
            return Result.FAILED;
        }
        return success(StationDestruction.fire(level, point, local, destructionKind(), destructionPreset(),
            (float)decimal(Field.BLAST_POWER, 1, 32)));
    }

    private Result message(Context context, Vec3 point) {
        var message = text(Field.TEXT);
        if (message.isBlank() || message.length() > 512) return Result.FAILED;
        var component = Component.literal(message);
        switch (type) {
            case ACTION_BAR -> audience(context, point, player -> player.displayClientMessage(component, true));
            case TITLE -> audience(context, point, player -> player.connection.send(new ClientboundSetTitleTextPacket(component)));
            default -> audience(context, point, player -> player.sendSystemMessage(component));
        }
        return Result.DONE;
    }

    private Result sound(Context context, Vec3 point) {
        var sound = lookup(BuiltInRegistries.SOUND_EVENT, Field.SOUND);
        if (sound == null) return Result.FAILED;
        var packet = new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.BLOCKS,
            point.x, point.y, point.z, (float)decimal(Field.VOLUME, 0, 4), (float)decimal(Field.PITCH, .01, 2),
            context.level.random.nextLong());
        audience(context, point, player -> player.connection.send(packet));
        return Result.DONE;
    }

    private Result stopSound(Context context, Vec3 point) {
        var sound = ResourceLocation.tryParse(text(Field.SOUND));
        if (sound == null || !BuiltInRegistries.SOUND_EVENT.containsKey(sound)) return Result.FAILED;
        var packet = new ClientboundStopSoundPacket(sound, SoundSource.BLOCKS);
        audience(context, point, player -> player.connection.send(packet));
        return Result.DONE;
    }

    private Result particles(Context context, Vec3 point) {
        if (!(lookup(BuiltInRegistries.PARTICLE_TYPE, Field.PARTICLE) instanceof SimpleParticleType particle)) {
            return Result.FAILED;
        }
        int amount = count(200);
        audience(context, point, player -> context.level.sendParticles(player, particle, true,
            point.x, point.y, point.z, amount, .15, .15, .15, .04));
        return Result.DONE;
    }

    private void audience(Context context, Vec3 point, Consumer<ServerPlayer> send) {
        String value = text(Field.AUDIENCE);
        if (value.equalsIgnoreCase(Audience.ACTIVATOR.name())) {
            if (context.player != null && context.player.serverLevel() == context.level) send.accept(context.player);
            return;
        }
        double radiusSquared = context.radius * context.radius;
        for (var player : context.level.players()) {
            if (value.equalsIgnoreCase(Audience.DIMENSION.name()) || player.distanceToSqr(point) <= radiusSquared) {
                send.accept(player);
            }
        }
    }

    private Result editBlock(Context context, BlockPos pos) {
        var world = context.level;
        var state = world.getBlockState(pos);
        if (!mayEditBlock(world, pos, state)) return Result.FAILED;
        var tile = world.getBlockEntity(pos);
        return switch (type) {
            case SET_BLOCK -> setBlock(world, pos);
            case REMOVE_BLOCK -> success(state.isAir() || world.removeBlock(pos, false));
            case OPEN, CLOSE -> {
                boolean open = type == Type.OPEN;
                if (state.getBlock() instanceof DoorBlock door) door.setOpen(context.player, world, state, pos, open);
                else if (state.hasProperty(BlockStateProperties.OPEN)) {
                    world.setBlock(pos, state.setValue(BlockStateProperties.OPEN, open), Block.UPDATE_ALL);
                } else yield Result.FAILED;
                yield Result.DONE;
            }
            case UNLOCK, LOCK -> {
                if (!(tile instanceof TileEntityLockableBase lockable)) yield Result.FAILED;
                if (type == Type.UNLOCK) lockable.unlock(); else lockable.lock();
                lockable.networkPackNT();
                yield Result.DONE;
            }
            case ARM_CHARGE -> {
                if (!(tile instanceof TileEntityCharge charge)) yield Result.FAILED;
                if (!charge.started) {
                    charge.timer = ticks();
                    charge.started = true;
                    charge.setChanged();
                    charge.networkPackNT();
                }
                yield Result.DONE;
            }
            default -> Result.FAILED;
        };
    }

    private Result waitForEnergy(ServerLevel level, BlockPos pos, SubLevel hull) {
        var state = level.getBlockState(pos);
        if (!mayEditBlock(level, pos, state)) return Result.FAILED;
        var energyPos = pos;
        if (MultiblockSurface.isFoldedCell(state)) {
            long owner = MultiblockCoreIndex.lookup(level, pos);
            if (owner == Long.MIN_VALUE) return Result.FAILED;
            energyPos = BlockPos.of(owner);
            if (!validTarget(level, energyPos, hull)) return Result.FAILED;
            if (!level.hasChunkAt(energyPos)) return Result.WAIT;
            if (!MultiblockSurface.coreClaims(level, energyPos, pos)
                    || !mayEditBlock(level, energyPos, level.getBlockState(energyPos))) return Result.FAILED;
        }

        var tile = level.getBlockEntity(energyPos);
        if (!(tile instanceof IEnergyHandlerMK2 energy)) return Result.FAILED;
        long required = Math.max(1, integer(Field.HE));
        if (energy.getPower() < required) return Result.WAIT;
        if (flag(Field.CONSUME)) {
            energy.usePower(required);
            tile.setChanged();
        }
        return Result.DONE;
    }

    private static boolean mayEditBlock(ServerLevel level, BlockPos pos, BlockState state) {
        return state.getDestroySpeed(level, pos) >= 0
            && Protection.mayAlter(level, pos, Protection.Source.NONE, Protection.Cause.PLACEMENT);
    }

    private Result setBlock(ServerLevel level, BlockPos pos) {
        try {
            var blockLookup = level.registryAccess().lookupOrThrow(Registries.BLOCK);
            var state = BlockStateParser.parseForBlock(blockLookup, text(Field.BLOCK), false).blockState();
            return success(level.getBlockState(pos) == state || level.setBlock(pos, state, Block.UPDATE_ALL));
        } catch (CommandSyntaxException invalid) {
            return Result.FAILED;
        }
    }

    private Result dropItem(Context context, Vec3 point) {
        var item = lookup(BuiltInRegistries.ITEM, Field.ITEM);
        if (item == null) return Result.FAILED;
        if (!context.level.hasChunkAt(BlockPos.containing(point))) return Result.WAIT;
        var stack = new ItemStack(item);
        if (stack.isEmpty()) return Result.FAILED;
        stack.setCount(count(stack.getMaxStackSize()));
        return success(addDrop(context.level, point, stack, context.preview));
    }

    private Result dropLoot(Context context, Vec3 point) {
        var id = ResourceLocation.tryParse(text(Field.LOOT));
        if (id == null) return Result.FAILED;
        if (!context.level.hasChunkAt(BlockPos.containing(point))) return Result.WAIT;
        var table = StationLootTables.resolve(context.level, id, context.preview);
        if (table == LootTable.EMPTY) return Result.FAILED;
        var params = new LootParams.Builder(context.level).withParameter(LootContextParams.ORIGIN, point)
            .withOptionalParameter(LootContextParams.THIS_ENTITY, context.player)
            .withLuck(context.player == null ? 0 : context.player.getLuck())
            .create(LootContextParamSets.CHEST);
        table.getRandomItems(params).forEach(stack -> addDrop(context.level, point, stack, false));
        return Result.DONE;
    }

    private static boolean addDrop(ServerLevel level, Vec3 point, ItemStack stack, boolean previewHazard) {
        // HBM and NTM Space run the stack's ordinary dropped-item hooks when this entity ticks.
        var item = new ItemEntity(level, point.x, point.y, point.z, stack, 0, 0, 0);
        if (previewHazard) item.setNeverPickUp();
        else item.setDefaultPickUpDelay();
        if (stack.getItem().hasCustomEntity(stack)) {
            var custom = stack.getItem().createEntity(level, item, stack);
            if (previewHazard && custom instanceof ItemEntity drop) drop.setNeverPickUp();
            if (custom != null) return level.addFreshEntity(custom);
        }
        return level.addFreshEntity(item);
    }

    private Result spawn(ServerLevel level, Vec3 point) {
        var type = lookup(BuiltInRegistries.ENTITY_TYPE, Field.ENTITY);
        if (type == null || !type.canSummon() || type == EntityType.PLAYER) return Result.FAILED;
        var block = BlockPos.containing(point);
        if (!level.hasChunkAt(block) || !level.getWorldBorder().isWithinBounds(block)) return Result.FAILED;
        int number = count(16);
        boolean spawned = false;
        for (int i = 0; i < number; i++) {
            var entity = type.create(level, null, block, MobSpawnType.STRUCTURE, false, false);
            if (entity == null) break;
            entity.moveTo(point.x, point.y, point.z, entity.getYRot(), entity.getXRot());
            spawned |= level.tryAddFreshEntityWithPassengers(entity);
        }
        return success(spawned);
    }

    private Result skyTrait(Context context, ServerSubLevel hull, Vec3 point) {
        String bodyName = text(Field.BODY).toLowerCase(Locale.ROOT);
        SolarSystem.Body body;
        if (bodyName.equals("current") || bodyName.isBlank()) {
            if (Orbit.inOrbit(context.level)) {
                var root = hull == null ? null : Stations.root(hull);
                var station = root == null ? null : Stations.nativeStation(root);
                body = station == null ? null : station.orbiting;
            } else {
                body = StationWorkshop.previewBody(context.level, context.player);
                if (body == null) body = Orbit.bodyOf(context.level);
            }
        } else body = SolarSystem.body(bodyName);
        if (body == null) return Result.FAILED;
        String event = text(Field.TRAIT).toLowerCase(Locale.ROOT);
        if (context.preview) {
            if (!List.of("lights", "impact", "destroyed", "infected", "battle", "nuke", "clear").contains(event)
                    || (event.equals("clear") && CelestialBodyTrait.byId(text(Field.CLEAR_TRAIT)) == null)) {
                return Result.FAILED;
            }
            if (context.player != null) context.player.sendSystemMessage(Component.literal(
                "Workshop preview would run the " + event + " sky trait event on " + body.name + "."));
            return Result.DONE;
        }
        switch (event) {
            case "lights" -> CelestialTraits.modifyTraits(body.name,
                new CBT_Lights((int)Mth.clamp(integer(Field.LIGHTS), 0, Integer.MAX_VALUE)));
            case "impact" -> CelestialTraits.modifyTraits(body.name, new CBT_Impact(context.level.getGameTime()));
            case "destroyed" -> CelestialTraits.modifyTraits(body.name, new CBT_Destroyed());
            case "infected" -> CelestialTraits.modifyTraits(body.name, new CelestialBodyTrait.CBT_Compromised());
            case "battle" -> CelestialTraits.modifyTraits(body.name, new CelestialBodyTrait.CBT_Battlefield());
            case "nuke" -> NukeShocks.trigger(body.name, context.level.getServer(), context.level.getGameTime(),
                point.x, point.z, (float)decimal(Field.RADIUS, 0, 10000));
            case "clear" -> {
                var trait = CelestialBodyTrait.byId(text(Field.CLEAR_TRAIT));
                if (trait == null) return Result.FAILED;
                var traits = CelestialTraits.getTraits(body.name);
                traits.remove(trait.type);
                CelestialTraits.setTraits(body.name, traits);
            }
            default -> { return Result.FAILED; }
        }
        return Result.DONE;
    }

    private static Vec3 dropPoint(ServerLevel level, SubLevel hull, BlockPos pos) {
        var point = level.getBlockState(pos).isAir() ? Vec3.atCenterOf(pos) : Vec3.atBottomCenterOf(pos).add(0, 1.05, 0);
        return worldPoint(hull, point);
    }

    private static Vec3 worldPoint(SubLevel hull, Vec3 point) {
        return hull == null ? point : hull.logicalPose().transformPosition(point);
    }

    private <T> T lookup(Registry<T> registry, Field field) {
        var id = ResourceLocation.tryParse(text(field));
        return id == null ? null : registry.getOptional(id).orElse(null);
    }

    private String text(Field field) {
        return data.contains(field.key, Tag.TAG_STRING) ? data.getString(field.key) : type.defaultValue(field);
    }

    private long integer(Field field) {
        if (data.contains(field.key, Tag.TAG_ANY_NUMERIC)) return data.getLong(field.key);
        try {
            return Long.parseLong(text(field));
        } catch (NumberFormatException invalid) {
            return Long.parseLong(type.defaultValue(field));
        }
    }

    private double decimal(Field field, double min, double max) {
        double value;
        try {
            value = data.contains(field.key, Tag.TAG_ANY_NUMERIC) ? data.getDouble(field.key) : Double.parseDouble(text(field));
        } catch (NumberFormatException invalid) {
            value = Double.parseDouble(type.defaultValue(field));
        }
        return Double.isFinite(value) ? Mth.clamp(value, min, max) : Double.parseDouble(type.defaultValue(field));
    }

    private boolean flag(Field field) {
        return data.contains(field.key, Tag.TAG_ANY_NUMERIC) ? data.getBoolean(field.key) : Boolean.parseBoolean(text(field));
    }

    private int ticks() { return (int)Mth.clamp(integer(Field.TICKS), 1, 20 * 60 * 60); }
    private int count(int max) { return (int)Mth.clamp(integer(Field.COUNT), 1, max); }
    int skip(RandomSource random) {
        return type == Type.SKIP || (type == Type.RANDOM_SKIP && random.nextDouble() * 100 < decimal(Field.CHANCE, 0, 100))
            ? (int)Mth.clamp(integer(Field.SKIP), 0, StationTrigger.MAX_ACTIONS) : 0;
    }
    private static Result success(boolean done) { return done ? Result.DONE : Result.FAILED; }
}
