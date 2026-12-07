package space.sableorbit;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.ClientLevelRopeManager;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.ClientRopePoint;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.ClientRopeStrand;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.RopeStrandRenderer;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.ZiplineClientManager;
import dev.simulated_team.simulated.content.items.rope.RopeItem.RopeItem;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Adapts client geometry to Simulated's picking and riding, with rendering owned by the addon. */
final class SimulatedTetherClient {
    private static final Set<UUID> STEEL = new HashSet<>();
    private static ClientLevel level;

    static boolean hovered(UUID id) { return id.equals(ZiplineClientManager.hoveringRope); }

    static boolean canAttach(Level level, BlockPos first, BlockPos second) {
        return RopeItem.isValidRopeAttachment(level, second)
            && !(SimulatedTetherAnchor.isWinch(level.getBlockEntity(first))
                && SimulatedTetherAnchor.isWinch(level.getBlockEntity(second)));
    }

    static void update(ClientLevel clientLevel, List<TetherSync.Strand> strands) {
        if (level != clientLevel) {
            clear();
            level = clientLevel;
        }
        var manager = ClientLevelRopeManager.getOrCreate(level);
        if (manager == null) return;
        var remaining = new HashSet<>(STEEL);
        for (var strand : strands) {
            remaining.remove(strand.id());
            var proxy = manager.getStrand(strand.id());
            if (proxy == null) {
                proxy = new ClientRopeStrand(strand.id());
                manager.addStrand(proxy);
            }
            var points = proxy.getPoints();
            while (points.size() > strand.points().size()) points.removeLast();
            for (int i = 0; i < strand.points().size(); i++) {
                var point = strand.points().get(i);
                if (i == points.size()) {
                    points.add(new ClientRopePoint(new Vector3d(point.x, point.y, point.z),
                        new Vector3d(point.x, point.y, point.z), new ObjectArrayList<>()));
                } else {
                    var current = points.get(i);
                    current.previousPosition().set(current.position());
                    current.position().set(point.x, point.y, point.z);
                }
            }
            STEEL.add(strand.id());
        }
        for (var id : remaining) {
            manager.removeStrand(id);
            STEEL.remove(id);
        }
    }

    static void clear() {
        if (level != null && !STEEL.isEmpty()) {
            var manager = ClientLevelRopeManager.getOrCreate(level);
            if (manager != null) STEEL.forEach(manager::removeStrand);
        }
        STEEL.clear();
        level = null;
    }

    static BlockEntityRenderer<BlockEntity> ordinaryRopes() {
        return new BlockEntityRenderer<>() {
            @Override public boolean shouldRenderOffScreen(BlockEntity tile) { return true; }

            @Override public boolean shouldRender(BlockEntity tile, Vec3 camera) {
                // As with the native connector, the owning block may be far
                // from the other end of a strand that is in view.
                return tile instanceof SimulatedTetherAnchor anchor && anchor.getBehavior().ownsRope()
                    && anchor.getBehavior().getClientStrand() != null;
            }

            @Override public void render(BlockEntity tile, float partialTick, PoseStack poses, MultiBufferSource buffers,
                                         int light, int overlay) {
                if (tile instanceof SimulatedTetherAnchor anchor && anchor.getBehavior().ownsRope()) {
                    RopeStrandRenderer.render(anchor, anchor.getBehavior(), partialTick, poses, buffers);
                }
            }
        };
    }
}
