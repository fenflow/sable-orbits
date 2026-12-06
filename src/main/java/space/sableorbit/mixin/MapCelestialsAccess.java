package space.sableorbit.mixin;

import com.ntmspace.client.MunSky;
import com.ntmspace.world.SolarSystem;
import dev.golem.core.render.Sky;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = MunSky.class, remap = false)
public interface MapCelestialsAccess {
    @Invoker("renderCelestials")
    static void sableorbits$render(Sky sky, List<SolarSystem.AstroMetric> metrics, Vec3 tint, float visibility,
            float blend, float maximumSize, SolarSystem.Body orbiting, double worldTime) {
        throw new AssertionError();
    }
}
