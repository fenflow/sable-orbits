package space.sableorbit;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Split the baked rim at block boundaries so each piece is compiled and culled with its own chunk section. */
@EventBusSubscriber(modid = "sableorbits", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
final class DockingDoorModels {
    private record Cell(Direction facing, Rotation rotation, int section) {}
    private record RimFace(BakedQuad source, List<Vertex> polygon) {}

    @SubscribeEvent static void bakeRims(ModelEvent.ModifyBakingResult event) {
        splitRim(event.getModels(), DockingPorts.DOOR_40.get());
        splitRim(event.getModels(), DockingPorts.DOOR_50.get());
    }

    private static void splitRim(Map<ModelResourceLocation, BakedModel> models, DockingDoorBlock door) {
        var base = models.get(BlockModelShaper.stateToModelLocation(door.defaultBlockState()));
        var rim = base.getQuads(null, null, RandomSource.create(0));
        var cells = new HashMap<Cell, BakedModel>();
        int width = door.width(), cellCount = width * width;
        var slices = sliceRim(rim, width);
        for (var state : door.getStateDefinition().getPossibleStates()) {
            var facing = state.getValue(DockingPortBlock.FACING);
            var rotation = facing.getAxis().isVertical() ? state.getValue(DockingPortBlock.FOOTPRINT_ROTATION) : Rotation.NONE;
            int section = state.getValue(door.sectionProperty());
            var cell = new Cell(facing, rotation, section);
            var model = cells.computeIfAbsent(cell, key -> {
                var parts = section < cellCount ? bakeCell(slices, state, section, width) : List.<BakedQuad>of();
                return new RimCellModel(base, parts);
            });
            models.put(BlockModelShaper.stateToModelLocation(state), model);
        }
    }

    private static List<List<RimFace>> sliceRim(List<BakedQuad> rim, int width) {
        var slices = new ArrayList<List<RimFace>>();
        for (int i = 0; i < width * width; i++) slices.add(new ArrayList<>());
        for (var quad : rim) {
            var original = new ArrayList<Vertex>(4);
            for (int i = 0; i < 4; i++) original.add(Vertex.read(quad, i));
            var normal = quad.getDirection().step();
            for (int x = 0; x < width; x++) {
                float left = x - width * .5f;
                var column = clip(clip(original, 0, left, 1, normal.x), 0, left + 1, -1, normal.x);
                if (column.size() < 3) continue;
                for (int y = 0; y < width; y++) {
                    float bottom = y - width * .5f;
                    var polygon = clip(clip(column, 1, bottom, 1, normal.y), 1, bottom + 1, -1, normal.y);
                    if (polygon.size() >= 3) slices.get(y * width + x).add(new RimFace(quad, polygon));
                }
            }
        }
        return slices;
    }

    private static List<BakedQuad> bakeCell(List<List<RimFace>> slices, BlockState state, int section, int width) {
        var rotation = DockingDoorRenderer.modelRotation(state);
        var diagonal = DockingPortBlock.sectionOffset(state, width * width - 1);
        var offset = DockingPortBlock.sectionOffset(state, section);
        var center = rotation.transformInverse(new Vector3f(offset.getX() - diagonal.getX() * .5f,
            offset.getY() - diagonal.getY() * .5f, offset.getZ() - diagonal.getZ() * .5f));
        int x = Math.round(center.x + (width - 1) * .5f), y = Math.round(center.y + (width - 1) * .5f);
        center.set(x - (width - 1) * .5f, y - (width - 1) * .5f, 0);
        var output = new ArrayList<BakedQuad>();
        var baker = new QuadBakingVertexConsumer();
        for (var part : slices.get(y * width + x)) {
            var quad = part.source;
            var polygon = part.polygon;
            var normal = rotation.transform(new Vector3f(quad.getDirection().step()));
            baker.setSprite(quad.getSprite());
            baker.setDirection(Direction.getNearest(normal.x, normal.y, normal.z));
            baker.setTintIndex(quad.getTintIndex());
            baker.setShade(quad.isShade());
            for (int i = 1; i + 1 < polygon.size(); i++) {
                var a = polygon.getFirst();
                var b = polygon.get(i);
                var c = polygon.get(i + 1);
                if (new Vector3f(b.pos).sub(a.pos).cross(new Vector3f(c.pos).sub(a.pos)).lengthSquared() == 0) continue;
                a.write(baker, rotation, center);
                b.write(baker, rotation, center);
                c.write(baker, rotation, center);
                c.write(baker, rotation, center);
                output.add(baker.bakeQuad());
            }
        }
        return List.copyOf(output);
    }

    private static List<Vertex> clip(List<Vertex> polygon, int axis, float boundary, int side, float normal) {
        if (polygon.isEmpty()) return polygon;
        // Place a face lying on a seam in the cell behind that face.
        if (normal * side > 0 && polygon.stream().allMatch(v -> v.pos.get(axis) == boundary)) return List.of();
        var clipped = new ArrayList<Vertex>();
        var previous = polygon.getLast();
        float before = previous.pos.get(axis) - boundary;
        for (var current : polygon) {
            float after = current.pos.get(axis) - boundary;
            if ((before * side < 0) != (after * side < 0)) {
                clipped.add(previous.lerp(current, before / (before - after)));
            }
            if (after * side >= 0) clipped.add(current);
            previous = current;
            before = after;
        }
        return clipped;
    }

    private record Vertex(Vector3f pos, float u, float v, Vector3f normal) {
        static Vertex read(BakedQuad quad, int vertex) {
            var data = quad.getVertices();
            int start = vertex * IQuadTransformer.STRIDE;
            int p = start + IQuadTransformer.POSITION, t = start + IQuadTransformer.UV0;
            int n = data[start + IQuadTransformer.NORMAL];
            return new Vertex(new Vector3f(value(data, p), value(data, p + 1), value(data, p + 2)), value(data, t),
                value(data, t + 1), new Vector3f((byte)n / 127f, (byte)(n >> 8) / 127f, (byte)(n >> 16) / 127f));
        }

        private static float value(int[] data, int index) { return Float.intBitsToFloat(data[index]); }

        Vertex lerp(Vertex next, float t) {
            return new Vertex(new Vector3f(pos).lerp(next.pos, t), u + (next.u - u) * t, v + (next.v - v) * t,
                new Vector3f(normal).lerp(next.normal, t));
        }

        void write(QuadBakingVertexConsumer baker, Quaternionf rotation, Vector3f center) {
            var local = rotation.transform(new Vector3f(pos).sub(center)).add(.5f, .5f, .5f);
            var direction = rotation.transform(new Vector3f(normal));
            baker.addVertex(local.x, local.y, local.z).setColor(-1).setUv(u, v)
                .setNormal(direction.x, direction.y, direction.z);
        }
    }

    private static final class RimCellModel extends BakedModelWrapper<BakedModel> {
        private final List<BakedQuad> quads;

        RimCellModel(BakedModel base, List<BakedQuad> quads) { super(base); this.quads = quads; }

        @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
            return side == null ? quads : List.of();
        }

        @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data,
                                                 RenderType renderType) {
            return getQuads(state, side, random);
        }
    }
}
