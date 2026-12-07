package space.sableorbit.mixin;

import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import space.sableorbit.StationLootContainers;

@Mixin(RandomizableContainerBlockEntity.class)
public abstract class WorkshopVanillaLootMixin implements RandomizableContainer {
    @Override public void unpackLootTable(Player player) {
        if (!StationLootContainers.unpackVanillaPreview(this, player)) RandomizableContainer.super.unpackLootTable(player);
    }
}
