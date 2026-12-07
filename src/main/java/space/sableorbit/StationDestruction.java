package space.sableorbit;

import com.hbm.blocks.bomb.BlockCrashedBomb;
import com.hbm.blocks.bomb.BlockFissureBomb;
import com.hbm.config.BombConfig;
import com.hbm.config.MineConfig;
import com.hbm.entity.ModEntities;
import com.hbm.entity.ModNtmEntities;
import com.hbm.entity.effect.EntityBlackHole;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.effect.EntityCloudSolinium;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.effect.EntityQuasar;
import com.hbm.entity.effect.EntityRagingVortex;
import com.hbm.entity.effect.EntityVortex;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.explosion.BlastInfo;
import com.hbm.explosion.ExplosionNukeCustom;
import com.hbm.explosion.ExplosionNukeSmall;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.items.special.ItemCell;
import com.hbm.items.weapon.sedna.factory.XFactoryCatapult;
import com.hbm.main.MainRegistry;
import com.hbm.particle.helper.EntityEffects;
import com.hbm.saveddata.satellites.SatelliteDetector;
import com.hbm.sound.ModSounds;
import com.hbm.tileentity.bomb.TileEntityNukeCustom;
import com.ntmspace.fork.ForkContent;
import com.ntmspace.fork.antimatter.AntimatterBalefire;
import com.ntmspace.fork.antimatter.TileEntityAntimatter;
import dev.golem.core.world.Explosions;
import dev.golem.core.world.Protection;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class StationDestruction {
    enum Kind {
        EXPLOSION("explosion", "Explosion"),
        ANTIMATTER("antimatter", "Antimatter annihilation"),
        ANTIMATTER_CLUSTER("antimatter_cluster", "Antimatter cluster annihilation"),
        NUCLEAR("nuclear", "Nuclear explosion"),
        BLACK_HOLE("black_hole", "Black hole");

        private final String id;
        private final String label;

        Kind(String id, String label) {
            this.id = id;
            this.label = label;
        }

        String id() { return id; }
        String label() { return label; }

        static Kind byId(String id) {
            for (var kind : values()) if (kind.id.equals(id)) return kind;
            return null;
        }
    }

    record Preset(String id, String label) {}

    private static final String CONFIGURED_NUKE = "custom_configured";

    private interface Effect {
        boolean fire(ServerLevel level, Vec3 worldPoint, BlockPos localTarget);
    }

    private record Variant(Preset preset, Effect effect) {
        Variant(String id, String label, BiPredicate<ServerLevel, Vec3> effect) {
            this(new Preset(id, label), (level, point, target) -> effect.test(level, point));
        }
    }

    private static final List<Variant> NUCLEAR = List.of(
        new Variant("little_boy", "Little Boy", (level, point) ->
            nuclear(level, point, BlastInfo.LITTLE_BOY.radius(), true, 0, true)),
        nuke("fat_man", "Fat Man", BlastInfo.FAT_MAN),
        nuke("gadget", "The Gadget", BlastInfo.GADGET),
        nuke("tsar_bomba", "Tsar Bomba", BlastInfo.TSAR),
        nuke("ivy_mike", "Ivy Mike", BlastInfo.IVY_MIKE),
        nuke("n2", "N² Mine", BlastInfo.N2),
        exotic("prototype", "The Prototype", BlastInfo.PROTOTYPE::radius, false),
        exotic("fleija", "F.L.E.I.J.A.", BlastInfo.FLEIJA::radius, false),
        exotic("solinium", "The Blue Rinse (Solinium)", BlastInfo.SOLINIUM::radius, true),
        new Variant("balefire", "Balefire Bomb", (level, point) -> balefire(level, point, BlastInfo.BALEFIRE.radius())),
        new Variant("antimatter_bomb", "Antimatter Bomb (NTM Space)", StationDestruction::antimatterBomb),
        new Variant("custom_fission", "Custom Nuke (fission preset)", StationDestruction::customFission),
        new Variant(new Preset(CONFIGURED_NUKE, "Custom Nuke (marked bomb's configuration)"), StationDestruction::customConfigured),
        new Variant("nuclear_charge", "Nuclear Charge", (level, point) -> nuclear(level, point, BlastInfo.NUCLEAR_CHARGE.radius(), true, 0)),
        new Variant("salted_charge", "Salted Nuclear Charge (NTM Space)", StationDestruction::saltedCharge),
        new Variant("dud_balefire", "Crashed Balefire Bomb", StationDestruction::balefireDud),
        new Variant("dud_nuclear", "Crashed Nuclear Bomb", (level, point) -> nuclearDud(level, point, BlastInfo.DUD_NUKE, 0)),
        new Variant("dud_salted", "Crashed Salted Bomb", (level, point) -> nuclearDud(level, point, BlastInfo.DUD_SALTED, 25)),
        new Variant("fissure_bomb", "Fissure Bomb", StationDestruction::fissureBomb),
        new Variant("fat_mine", "Fat Mine", StationDestruction::fatMine),
        new Variant("nuclear_missile", "Nuclear Missile", (level, point) -> nuclear(level, point, BombConfig.missileRadius, true, 0)),
        new Variant("mirv", "Thermonuclear Missile (MIRV)", (level, point) -> nuclear(level, point, 2 * BombConfig.missileRadius, true, 0)),
        new Variant("n2_missile", "N² Missile", (level, point) -> nuclear(level, point, BlastInfo.n2ChargeRadius() * 5, false, 0)),
        new Variant("doomsday", "Doomsday Missile", (level, point) -> nuclear(level, point, 2 * BombConfig.missileRadius, true, 100)),
        new Variant("doomsday_rusted", "Rusted Doomsday Missile", (level, point) -> nuclear(level, point, BombConfig.missileRadius, true, 100)),
        exotic("schrabidium_missile", "Schrabidium Missile", () -> BombConfig.aSchrabRadius, false),
        mini("mini_nuke_safe", "Mini Nuke (safe)", ExplosionNukeSmall.PARAMS_SAFE),
        mini("mini_nuke_tots", "Mini Nuke (Tiny Tots)", ExplosionNukeSmall.PARAMS_TOTS),
        mini("mini_nuke_low", "Mini Nuke (low)", ExplosionNukeSmall.PARAMS_LOW),
        mini("mini_nuke_medium", "Mini Nuke (medium)", ExplosionNukeSmall.PARAMS_MEDIUM),
        mini("mini_nuke_high", "Mini Nuke (high / Micro Missile)", ExplosionNukeSmall.PARAMS_HIGH)
    );

    private static final List<Variant> BLACK_HOLES = List.of(
        new Variant("black_hole", "Black Hole", (level, point) ->
            blackHole(level, point, new EntityBlackHole(ModEntities.BLACK_HOLE.get(), level, 1.5F))),
        new Variant("vortex", "Vortex", (level, point) ->
            blackHole(level, point, new EntityVortex(ModEntities.VORTEX.get(), level, 1.5F))),
        new Variant("raging_vortex", "Raging Vortex", (level, point) ->
            blackHole(level, point, new EntityRagingVortex(ModEntities.RAGING_VORTEX.get(), level, 3.5F))),
        new Variant("digamma_quasar", "Digamma Quasar", (level, point) ->
            blackHole(level, point, new EntityQuasar(level, 5F))),
        new Variant("canned_black_hole", "Canned Black Hole", (level, point) ->
            blackHole(level, point, new EntityVortex(ModEntities.VORTEX.get(), level, .5F).setShrinkRate(.01F).noBreak()))
    );

    private StationDestruction() {}

    private static List<Variant> variants(Kind kind) {
        return switch (kind) {
            case NUCLEAR -> NUCLEAR;
            case BLACK_HOLE -> BLACK_HOLES;
            default -> List.of();
        };
    }

    static List<Preset> presets(Kind kind) {
        return variants(kind).stream().map(Variant::preset).toList();
    }

    static boolean valid(Kind kind, String preset) {
        if (kind == null) return false;
        var variants = variants(kind);
        return variants.isEmpty() ? preset == null || preset.isBlank()
            : variants.stream().anyMatch(variant -> variant.preset().id().equals(preset));
    }

    static boolean needsConfiguredNuke(Kind kind, String preset) {
        return kind == Kind.NUCLEAR && CONFIGURED_NUKE.equals(preset);
    }

    static boolean fire(ServerLevel level, Vec3 worldPoint, BlockPos localTarget, Kind kind, String preset, float power) {
        if (!valid(kind, preset)) return false;
        var localPoint = Vec3.atCenterOf(localTarget);
        return switch (kind) {
            case EXPLOSION -> {
                if (!Float.isFinite(power) || power < 1F || power > 32F) yield false;
                // Sable processes a vanilla blast supplied in storage coordinates at its world pose as well.
                Explosions.explode(level, null, null, Protection.Source.NONE, localPoint.x, localPoint.y, localPoint.z,
                    power, false, Level.ExplosionInteraction.TNT);
                yield true;
            }
            case ANTIMATTER, ANTIMATTER_CLUSTER -> {
                // The two dropped-item effects share the native Sable-aware VNT allocator.
                float strength = kind == Kind.ANTIMATTER ? ItemCell.antimatterDropStrength : 20F;
                new ExplosionVNT(level, localPoint.x, localPoint.y, localPoint.z, strength).makeAmat().explode();
                yield true;
            }
            case NUCLEAR, BLACK_HOLE -> variants(kind).stream().filter(variant -> variant.preset().id().equals(preset))
                .findFirst().orElseThrow().effect().fire(level, worldPoint, localTarget);
        };
    }

    private static Variant nuke(String id, String label, BlastInfo blast) {
        return new Variant(id, label, (level, point) -> nuclear(level, point, blast.radius(), blast.hasFallout(), 0));
    }

    private static boolean nuclear(ServerLevel level, Vec3 point, int radius, boolean fallout, int extraFallout) {
        return nuclear(level, point, radius, fallout, extraFallout, false);
    }

    private static boolean nuclear(ServerLevel level, Vec3 point, int radius, boolean fallout, int extraFallout, boolean littleBoyCloud) {
        var blast = fallout ? EntityNukeExplosionMK5.statFac(level, radius, point.x, point.y, point.z)
            : EntityNukeExplosionMK5.statFacNoRad(level, radius, point.x, point.y, point.z);
        if (extraFallout > 0) blast.moreFallout(extraFallout);
        if (!spawnNuclear(level, blast)) return false;
        if (BombConfig.enableNukeClouds) {
            var cloud = littleBoyCloud ? EntityNukeTorex.statFacExact(level, point.x, point.y, point.z, 1.5F, 0)
                : EntityNukeTorex.statFac(level, point.x, point.y, point.z, radius);
            spawnCloud(level, cloud);
        }
        return true;
    }

    private static boolean spawnNuclear(ServerLevel level, EntityNukeExplosionMK5 blast) {
        if (!level.addFreshEntity(blast)) return false;
        blast.startChunkLoading();
        return true;
    }

    private static void spawnCloud(ServerLevel level, EntityNukeTorex cloud) {
        if (level.addFreshEntity(cloud)) cloud.startChunkLoading();
    }

    private static Variant exotic(String id, String label, IntSupplier radius, boolean solinium) {
        return new Variant(id, label, (level, point) -> {
            int range = radius.getAsInt();
            var blast = EntityNukeExplosionMK3.statFacFleija(level, point.x, point.y, point.z, range);
            if (solinium) blast.makeSol();
            if (blast.isRemoved()) return true;
            if (!level.addFreshEntity(blast)) return false;
            level.playSound(null, point.x, point.y, point.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1F, 1F);
            level.addFreshEntity(solinium ? EntityCloudSolinium.statFac(level, range, point.x, point.y, point.z)
                : EntityCloudFleija.statFac(level, range, point.x, point.y, point.z));
            return true;
        });
    }

    private static boolean balefire(ServerLevel level, Vec3 point, int radius) {
        if (!spawnBalefire(level, point, radius)) return false;
        spawnCloud(level, EntityNukeTorex.statFacBale(level, point.x, point.y, point.z, radius));
        return true;
    }

    private static boolean spawnBalefire(ServerLevel level, Vec3 point, int radius) {
        var blast = ModNtmEntities.BALEFIRE.get().create(level);
        if (blast == null) return false;
        blast.setPos(point);
        blast.destructionRange = radius;
        return level.addFreshEntity(blast);
    }

    private static boolean antimatterBomb(ServerLevel level, Vec3 point) {
        var blast = ForkContent.ANTIMATTER_BLAST.get().create(level);
        if (blast == null) return false;
        blast.setPos(point);
        blast.destructionRange = TileEntityAntimatter.DESTRUCTION_RANGE;
        if (!level.addFreshEntity(blast)) return false;
        AntimatterBalefire.cloud(level, point.x, point.y, point.z, 1000F);
        return true;
    }

    private static boolean customFission(ServerLevel level, Vec3 point) {
        ExplosionNukeCustom.explodeCustom(level, null, point.x, point.y, point.z, 0F, BlastInfo.LITTLE_BOY.radius(),
            0F, 0F, 0F, 0F, 0F);
        return true;
    }

    private static boolean customConfigured(ServerLevel level, Vec3 worldPoint, BlockPos localTarget) {
        if (!(level.getBlockEntity(localTarget) instanceof TileEntityNukeCustom bomb) || !bomb.isReady()) return false;
        var owner = bomb.placer();
        float tnt = bomb.tnt, nuke = bomb.nuke, hydro = bomb.hydro, amat = bomb.amat;
        float dirty = bomb.dirty, schrab = bomb.schrab, euph = bomb.euph;
        bomb.clearSlots();
        level.removeBlock(localTarget, false);
        ExplosionNukeCustom.explodeCustom(level, owner, worldPoint.x, worldPoint.y, worldPoint.z, tnt, nuke, hydro, amat, dirty, schrab, euph);
        return true;
    }

    private static boolean saltedCharge(ServerLevel level, Vec3 point) {
        int radius = BombConfig.missileRadius;
        var blast = EntityNukeExplosionMK5.statFac(level, radius, point.x, point.y, point.z)
            .falloutLayer(ForkContent.SALTED_FALLOUT.get());
        if (!spawnNuclear(level, blast)) return false;
        spawnCloud(level, EntityNukeTorex.statFac(level, point.x, point.y, point.z, radius));
        return true;
    }

    private static boolean balefireDud(ServerLevel level, Vec3 point) {
        if (!spawnBalefire(level, point, BlastInfo.DUD_BALEFIRE.radius())) return false;
        var block = BlockPos.containing(point);
        BlockCrashedBomb.spawnMush(level, block.getX(), block.getY(), block.getZ(), true);
        return true;
    }

    private static boolean nuclearDud(ServerLevel level, Vec3 point, BlastInfo profile, int extraFallout) {
        var blast = EntityNukeExplosionMK5.statFac(level, profile.radius(), point.x, point.y, point.z);
        if (extraFallout > 0) blast.moreFallout(extraFallout);
        if (!spawnNuclear(level, blast)) return false;
        var block = BlockPos.containing(point);
        BlockCrashedBomb.spawnMush(level, block.getX(), block.getY(), block.getZ(), balefireVisual(level));
        return true;
    }

    private static boolean fissureBomb(ServerLevel level, Vec3 point) {
        ExplosionNukeSmall.explode(level, Protection.Source.NONE, point.x, point.y, point.z, ExplosionNukeSmall.PARAMS_MEDIUM);
        BlockFissureBomb.convertBedrockOres(level, Protection.Source.NONE, point.x, point.y, point.z);
        return true;
    }

    private static boolean fatMine(ServerLevel level, Vec3 point) {
        // Landmine.explode consumes a mine at the center. Use its payload directly for arbitrary targets.
        new ExplosionVNT(level, point.x, point.y, point.z, BlastInfo.FAT_MINE.radius())
            .setBlockAllocator(new BlockAllocatorStandard(64))
            .setBlockProcessor(new BlockProcessorStandard())
            .setEntityProcessor(new EntityProcessorCrossSmooth(2D, MineConfig.MINE_NUKE_DAMAGE).withRangeMod(1.5F))
            .setPlayerProcessor(new PlayerProcessorStandard())
            .explode();
        XFactoryCatapult.irradiate(level, point.x, point.y, point.z, 1.5F);
        EntityEffects.muke(level, point.x, point.y, point.z, false, balefireVisual(level), 250D);
        SatelliteDetector.reportEvent(level, 300, SatelliteDetector.BurstIntensity.LOW, point.x, point.z);
        level.playSound(null, point.x, point.y, point.z, ModSounds.MUKE_EXPLOSION.get(), SoundSource.BLOCKS, 25F, .9F);
        return true;
    }

    private static boolean balefireVisual(ServerLevel level) {
        return MainRegistry.polaroidID == 11 || level.getRandom().nextInt(100) == 0;
    }

    private static Variant mini(String id, String label, ExplosionNukeSmall.MukeParams params) {
        return new Variant(id, label, (level, point) -> {
            ExplosionNukeSmall.explode(level, Protection.Source.NONE, point.x, point.y, point.z, params);
            return true;
        });
    }

    private static boolean blackHole(ServerLevel level, Vec3 point, EntityBlackHole hole) {
        hole.setPos(point);
        return level.addFreshEntity(hole);
    }
}
