package space.sableorbit;

import com.hbm.blocks.ModDungeonBlocks;
import com.hbm.blocks.generic.BlockLoot.LootItem;
import com.hbm.blocks.generic.BlockLoot.TileEntityLoot;
import dev.ryanhcode.sable.Sable;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

final class StationLootPiles {
    static final int MAX_STACKS = 24;
    private static final double SPREAD_WIDTH = 0.5;
    private static final double SPREAD_HEIGHT = 0.05;
    private static final int STAGING_FLAGS = Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_INVISIBLE
        | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_MOVE_BY_PISTON;

    private StationLootPiles() {}

    @Nullable static TileEntityLoot tileAt(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TileEntityLoot tile ? tile : null;
    }

    static List<LootItem> items(TileEntityLoot tile) {
        return tile.items.stream().map(StationLootPiles::copy).toList();
    }

    private static LootItem copy(LootItem item) {
        return new LootItem(item.stack().copy(), item.x(), item.y(), item.z());
    }

    static LootItem scatter(ItemStack stack, RandomSource random) {
        return new LootItem(stack.copy(), (random.nextDouble() - 0.5) * SPREAD_WIDTH, random.nextDouble() * SPREAD_HEIGHT,
            (random.nextDouble() - 0.5) * SPREAD_WIDTH);
    }

    static boolean validOffset(double offset) {
        // HBM's renderer converts the native double offsets to floats for its pose matrix.
        return Float.isFinite((float) offset);
    }

    static void writeItems(CompoundTag data, List<LootItem> items, HolderLookup.Provider registries) {
        var entries = new ListTag();
        for (var item : items) {
            var entry = new CompoundTag();
            entry.put("item", item.stack().save(registries));
            entry.putDouble("x", item.x());
            entry.putDouble("y", item.y());
            entry.putDouble("z", item.z());
            entries.add(entry);
        }
        data.put("PileItems", entries);
    }

    static List<LootItem> readItems(CompoundTag data, HolderLookup.Provider registries) {
        var entries = data.getList("PileItems", Tag.TAG_COMPOUND);
        var items = new ArrayList<LootItem>(entries.size());
        for (int index = 0; index < entries.size(); index++) {
            var entry = entries.getCompound(index);
            if (!entry.contains("x", Tag.TAG_ANY_NUMERIC) || !entry.contains("y", Tag.TAG_ANY_NUMERIC)
                    || !entry.contains("z", Tag.TAG_ANY_NUMERIC)) return List.of();
            var stack = ItemStack.parseOptional(registries, entry.getCompound("item"));
            if (stack.isEmpty()) return List.of();
            items.add(new LootItem(stack, entry.getDouble("x"), entry.getDouble("y"), entry.getDouble("z")));
        }
        return List.copyOf(items);
    }

    @Nullable static Component placementError(ServerPlayer player, BlockPos pos) {
        if (!StationSalvage.canEdit(player, pos)) return Component.translatable("sableorbits.salvage.denied");
        if (!inReach(player, pos)) return Component.literal("The loot pile location moved out of reach.");
        var level = player.serverLevel();
        if (!level.getBlockState(pos).canBeReplaced() || !level.getFluidState(pos).isEmpty() || level.getBlockEntity(pos) != null) {
            return Component.translatable("sableorbits.salvage.occupied");
        }
        return null;
    }

    private static boolean inReach(ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        var eye = Sable.HELPER.projectOutOfSubLevel(level, player.getEyePosition());
        return eye.distanceToSqr(StationTrigger.worldPoint(level, pos)) <= 144;
    }

    @Nullable static Component place(ServerPlayer player, BlockPos pos, Direction face, List<LootItem> items) {
        var error = placementError(player, pos);
        if (error != null) return error;
        error = validate(items);
        if (error != null) return error;
        var level = player.serverLevel();
        var snapshot = BlockSnapshot.create(level.dimension(), level, pos, STAGING_FLAGS);
        var state = ModDungeonBlocks.deco_loot.get().defaultBlockState();
        if (!level.setBlock(pos, state, STAGING_FLAGS)) return Component.translatable("sableorbits.salvage.denied");

        // Keep the new pile empty until the placement hook accepts it so rollback cannot drop its loot.
        var tile = tileAt(level, pos);
        if (tile == null || EventHooks.onBlockPlace(player, snapshot, face) || tileAt(level, pos) != tile) {
            RocketPlacement.restore(List.of(snapshot));
            return Component.translatable("sableorbits.salvage.denied");
        }
        configure(tile, items);
        level.markAndNotifyBlock(pos, level.getChunkAt(pos), snapshot.getState(), state, Block.UPDATE_ALL, Block.UPDATE_LIMIT);
        return null;
    }

    @Nullable static Component edit(ServerPlayer player, TileEntityLoot tile, List<LootItem> items) {
        var pos = tile.getBlockPos();
        var level = player.serverLevel();
        if (!StationSalvage.canEdit(player, pos) || tileAt(level, pos) != tile) {
            return Component.translatable("sableorbits.salvage.denied");
        }
        if (!inReach(player, pos)) return Component.literal("The loot pile moved out of reach.");
        var error = validate(items);
        if (error != null) return error;
        configure(tile, items);
        tile.sync();
        return null;
    }

    @Nullable private static Component validate(List<LootItem> items) {
        if (items.isEmpty()) return Component.literal("Choose at least one item for the loot pile.");
        if (items.size() > MAX_STACKS || items.stream().map(LootItem::stack)
                .anyMatch(stack -> stack.isEmpty() || stack.getCount() > stack.getMaxStackSize())) {
            return Component.literal("Choose up to " + MAX_STACKS + " valid item stacks for the loot pile.");
        }
        if (items.stream().anyMatch(item -> !validOffset(item.x()) || !validOffset(item.y()) || !validOffset(item.z()))) {
            return Component.literal("Every loot pile item needs valid X, Y and Z offsets.");
        }
        return null;
    }

    private static void configure(TileEntityLoot tile, List<LootItem> items) {
        var copies = items.stream().map(StationLootPiles::copy).toList();
        tile.items.clear();
        tile.items.addAll(copies);
        tile.setChanged();
    }
}
