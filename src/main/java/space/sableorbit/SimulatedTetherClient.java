package space.sableorbit;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.ClientLevelRopeManager;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.ClientRopePoint;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.ClientRopeStrand;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.ZiplineClientManager;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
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
            @Override public int getViewDistance() { return 128; }

            @Override public void render(BlockEntity tile, float partialTick, PoseStack poses, MultiBufferSource buffers,
                                         int light, int overlay) {
                if (!(tile instanceof SimulatedTetherAnchor anchor)) return;
                var holder = anchor.getBehavior();
                var strand = holder.getClientStrand();
                if (!holder.ownsRope() || strand == null) return;
                var part = Sable.HELPER.getContaining(tile) instanceof ClientSubLevel plot ? plot.renderPose() : null;
                var points = strand.getPoints();
                var previous = new Vector3d();
                var current = new Vector3d();
                var position = Vec3.atLowerCornerOf(tile.getBlockPos());
                var vertices = buffers.getBuffer(TetherRenderer.ORDINARY);
                double width = hovered(strand.getUuid()) ? .058 : .043;
                for (int i = 1; i < points.size(); i++) {
                    points.get(i - 1).renderPos(partialTick, previous);
                    points.get(i).renderPos(partialTick, current);
                    if (part != null) {
                        part.transformPositionInverse(previous);
                        part.transformPositionInverse(current);
                    }
                    var a = new Vec3(previous.x, previous.y, previous.z).subtract(position);
                    var b = new Vec3(current.x, current.y, current.z).subtract(position);
                    TetherRenderer.drawSegment(poses.last(), vertices, a, b, width, light);
                }
            }
        };
    }
}
