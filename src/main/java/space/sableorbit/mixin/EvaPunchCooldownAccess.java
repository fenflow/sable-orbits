package space.sableorbit.mixin;

import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.UUID;

@Mixin(value = SubLevelPhysicsSystem.class, remap = false)
public interface EvaPunchCooldownAccess {
    @Accessor("punchCooldowns") Object2IntMap<UUID> sableorbits$punchCooldowns();
}
