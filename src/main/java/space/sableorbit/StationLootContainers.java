package space.sableorbit;

import com.hbm.tileentity.machine.storage.TileEntityCrate;
import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.hbm.tileentity.machine.storage.TileEntityCrateTungsten;
import com.hbm.tileentity.machine.storage.TileEntitySafe;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.neoforged.neoforge.event.level.BlockEvent;

public final class StationLootContainers {
    private static final String CRATE_LOOT = "sableorbits_workshop_loot";
    private static final String VANILLA_DRAFT = "sableorbits_workshop_vanilla_loot";

    static boolean supported(BlockEntity tile) {
        return tile instanceof RandomizableContainerBlockEntity || crate(tile);
    }

    private static boolean crate(BlockEntity tile) {
        return tile instanceof TileEntityCrate || tile instanceof TileEntityCrateTungsten || tile instanceof TileEntitySafe;
    }

    static void preventLockedMining(LeftClickBlock event) {
        // HBM tools can change a native lock without immediately syncing the client copy.
        if (event.getAction() != LeftClickBlock.Action.START || !(event.getLevel() instanceof ServerLevel level)) return;
        var pos = event.getPos();
        if (level.hasChunkAt(pos) && lockedCrate(level.getBlockEntity(pos))) event.setCanceled(true);
    }

    static void preventLockedBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level && lockedCrate(level.getBlockEntity(event.getPos()))) {
            event.setCanceled(true);
        }
    }

    private static boolean lockedCrate(BlockEntity tile) {
        return tile instanceof TileEntityCrateBase storage && storage.isLocked();
    }

    static ResourceLocation table(BlockEntity tile) {
        if (tile instanceof RandomizableContainerBlockEntity vanilla) {
            var draft = draftTable(vanilla.getPersistentData());
            if (draft != null) return draft;
            return vanilla.getLootTable() == null ? null : vanilla.getLootTable().location();
        }
        return crate(tile) ? crateTable(tile.getPersistentData()) : null;
    }

    static ResourceLocation templateTable(CompoundTag tile) {
        var vanilla = tile.getString(RandomizableContainer.LOOT_TABLE_TAG);
        if (!vanilla.isEmpty()) return ResourceLocation.tryParse(vanilla);
        var data = tile.getCompound("NeoForgeData");
        var draft = draftTable(data);
        return draft != null ? draft : crateTable(data);
    }

    static boolean prepareTemplate(CompoundTag tile) {
        var data = tile.getCompound("NeoForgeData");
        var draft = draftTable(data);
        if (draft == null) return true;
        if (!tile.getList("Items", Tag.TAG_COMPOUND).isEmpty()) return false;
        data.remove(VANILLA_DRAFT);
        tile.putString(RandomizableContainer.LOOT_TABLE_TAG, draft.toString());
        return true;
    }

    static void restoreDraftBinding(ServerLevel level, CompoundTag tile) {
        var name = tile.getString(RandomizableContainer.LOOT_TABLE_TAG);
        if (name.isEmpty()) return;
        var id = ResourceLocation.tryParse(name);
        if (id == null || !StationLootTables.hasDraft(level, id)) return;
        var data = tile.getCompound("NeoForgeData");
        data.putString(VANILLA_DRAFT, name);
        tile.put("NeoForgeData", data);
        tile.remove(RandomizableContainer.LOOT_TABLE_TAG);
        tile.remove("LootTableSeed");
    }

    private static ResourceLocation draftTable(CompoundTag data) {
        var table = data.getString(VANILLA_DRAFT);
        return table.isEmpty() ? null : ResourceLocation.tryParse(table);
    }

    private static ResourceLocation crateTable(CompoundTag data) {
        var table = data.getCompound(CRATE_LOOT).getString("Table");
        return table.isEmpty() ? null : ResourceLocation.tryParse(table);
    }

    static boolean configure(ServerLevel level, BlockEntity tile, ResourceLocation id) {
        if (!supported(tile) || (id != null && StationLootTables.resolve(level, id, true) == LootTable.EMPTY)) return false;
        if (tile instanceof RandomizableContainerBlockEntity vanilla) {
            if (id != null && vanilla.getLootTable() == null && !vanilla.isEmpty()) return false;
            var persistent = vanilla.getPersistentData();
            persistent.remove(VANILLA_DRAFT);
            if (id != null && StationLootTables.hasDraft(level, id)) {
                // Let the builder open the source safely. A copied template receives native chest loot.
                persistent.putString(VANILLA_DRAFT, id.toString());
                vanilla.setLootTable(null, 0);
            } else {
                vanilla.setLootTable(id == null ? null : ResourceKey.create(Registries.LOOT_TABLE, id), 0);
            }
        } else {
            var crate = (TileEntityCrateBase)tile;
            if (id != null && table(crate) == null && !crate.isEmpty()) return false;
            if (id == null) {
                crate.getPersistentData().remove(CRATE_LOOT);
            } else {
                var pending = new CompoundTag();
                pending.putString("Table", id.toString());
                crate.getPersistentData().put(CRATE_LOOT, pending);
            }
        }
        tile.setChanged();
        return true;
    }

    public static boolean unpackVanillaPreview(RandomizableContainer container, Player player) {
        var key = container.getLootTable();
        if (key == null || !(container.getLevel() instanceof ServerLevel level)
            || !StationWorkshop.isPreview(level)
            || !StationLootTables.hasDraft(level, key.location())) return false;
        var loot = StationLootTables.resolve(level, key.location(), true);
        if (loot == LootTable.EMPTY) return true;
        var tile = (BlockEntity)container;
        var seed = container.getLootTableSeed();
        container.setLootTable(null);
        tile.setChanged();
        loot.fill(container, params(level, tile, player), seed);
        return true;
    }

    public static void unpackCrate(TileEntityCrateBase crate, Player player) {
        if (crate.isLocked() || !(crate.getLevel() instanceof ServerLevel level)) return;
        var id = table(crate);
        if (id == null) return;
        var loot = StationLootTables.resolve(level, id, StationWorkshop.isPreview(level));
        if (loot == LootTable.EMPTY) return;
        crate.getPersistentData().remove(CRATE_LOOT);
        crate.setChanged();
        loot.fill(crate, params(level, crate, player), 0);
    }

    private static LootParams params(ServerLevel level, BlockEntity tile, Player player) {
        var params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, StationTrigger.worldPoint(level, tile.getBlockPos()));
        if (player != null) params.withParameter(LootContextParams.THIS_ENTITY, player).withLuck(player.getLuck());
        return params.create(LootContextParamSets.CHEST);
    }
}
