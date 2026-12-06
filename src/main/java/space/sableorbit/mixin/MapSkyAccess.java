package space.sableorbit.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.golem.core.render.Sky;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = Sky.class, remap = false)
public interface MapSkyAccess {
    @Invoker("<init>")
    static Sky sableorbits$create(ClientLevel level, PoseStack pose, float partialTick, float angle, int moonPhase) {
        throw new AssertionError();
    }

    @Invoker("end") void sableorbits$end();
}
