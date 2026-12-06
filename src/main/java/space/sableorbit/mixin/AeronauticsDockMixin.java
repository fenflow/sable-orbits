package space.sableorbit.mixin;

import dev.ryanhcode.sable.api.physics.constraint.FixedConstraintHandle;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import space.sableorbit.AeronauticsDock;

import java.util.UUID;

@Pseudo
@Mixin(targets = "dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorBlockEntity", remap = false)
abstract class AeronauticsDockMixin implements AeronauticsDock {
    @Shadow public UUID otherConnectorSubLevelId;
    @Shadow public BlockPos otherConnectorPosition;
    @Shadow private FixedConstraintHandle constraintHandle;
    @Shadow public abstract boolean isLocked();
    @Shadow public abstract void unDock();

    @Override public UUID sableorbits$peerPlot() { return otherConnectorSubLevelId; }
    @Override public BlockPos sableorbits$peerPosition() { return otherConnectorPosition; }
    @Override public boolean sableorbits$locked() { return isLocked(); }
    @Override public boolean sableorbits$hasJoint() { return constraintHandle != null && constraintHandle.isValid(); }

    @Override public void sableorbits$release(boolean reciprocal) {
        // The native lookup is keyed solely by coordinates. A copied endpoint must not disconnect
        // an unrelated connector that happens to use the old partner's position in its new orbit.
        if (!reciprocal) otherConnectorPosition = null;
        unDock();
    }
}
