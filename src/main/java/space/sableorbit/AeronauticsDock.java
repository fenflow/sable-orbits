package space.sableorbit;

import net.minecraft.core.BlockPos;

import java.util.UUID;

/** The optional Simulated docking connector mixin exposes its saved partner and live joint. */
public interface AeronauticsDock {
    UUID sableorbits$peerPlot();
    BlockPos sableorbits$peerPosition();
    boolean sableorbits$locked();
    boolean sableorbits$hasJoint();
    void sableorbits$release(boolean reciprocal);
}
