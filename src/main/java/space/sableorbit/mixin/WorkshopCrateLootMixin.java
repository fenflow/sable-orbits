package space.sableorbit.mixin;

import com.hbm.tileentity.machine.storage.TileEntityCrate;
import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.hbm.tileentity.machine.storage.TileEntityCrateTungsten;
import com.hbm.tileentity.machine.storage.TileEntitySafe;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import space.sableorbit.StationLootContainers;

@Mixin(value = {TileEntityCrate.class, TileEntityCrateTungsten.class, TileEntitySafe.class}, remap = false)
public abstract class WorkshopCrateLootMixin {
    @Inject(method = "createMenu", at = @At("HEAD"))
    private void sableorbits$unpackLoot(int syncId, Inventory inventory, Player player,
                                        CallbackInfoReturnable<AbstractContainerMenu> cir) {
        StationLootContainers.unpackCrate((TileEntityCrateBase)(Object)this, player);
    }
}
