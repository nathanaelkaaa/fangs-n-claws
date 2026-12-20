package net.raptorzizi.fangs_n_claws.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.raptorzizi.fangs_n_claws.entity.chimera_shield.ChimeraShieldSnakeEntity;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.entity.evil_bat.EvilBatEntity;
import net.raptorzizi.fangs_n_claws.entity.evil_eye.EvilEyeProjectile;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.AcidCloudEntity;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleWormArmEntity;
import net.raptorzizi.fangs_n_claws.entity.velocity_arrow.VelocityArrowEntity;
import net.raptorzizi.fangs_n_claws.entity.crossbow_ammo.BlackHornProjectile;
import net.raptorzizi.fangs_n_claws.entity.crossbow_ammo.LongFangProjectile;
import net.raptorzizi.fangs_n_claws.entity.projectile.FeatherProjectileEntity;
import net.raptorzizi.fangs_n_claws.entity.ghost.GhostEntity;
import net.raptorzizi.fangs_n_claws.entity.mimic.MimicEntity;
import net.raptorzizi.fangs_n_claws.entity.fire_ghost.FireGhostEntity;
import net.raptorzizi.fangs_n_claws.entity.scorpion.DesertScorpionEntity;
import net.raptorzizi.fangs_n_claws.entity.scorpion.FrostScorpionEntity;
import net.raptorzizi.fangs_n_claws.entity.scorpion.NetherScorpionEntity;
import net.raptorzizi.fangs_n_claws.entity.dart_goblin.DartGoblinEntity;
import net.raptorzizi.fangs_n_claws.entity.projectile.PoisonousDartEntity;
import net.raptorzizi.fangs_n_claws.entity.goblin.GoblinEntity;
import net.raptorzizi.fangs_n_claws.entity.fire_pitchfork.FirePitchforkEntity;
import net.raptorzizi.fangs_n_claws.entity.fire_pitchfork.HellFirePitchforkEntity;
import net.raptorzizi.fangs_n_claws.entity.imp.ImpEntity;
import net.raptorzizi.fangs_n_claws.entity.minotaur.MinotaurEntity;
import net.raptorzizi.fangs_n_claws.entity.rat.RatEntity;
import net.raptorzizi.fangs_n_claws.entity.watcher.WatcherEntity;
import net.raptorzizi.fangs_n_claws.entity.end_beetle.EndBeetleEntity;
import net.raptorzizi.fangs_n_claws.entity.chimera.ChimeraEntity;
import net.raptorzizi.fangs_n_claws.entity.chimera.SoulChimeraEntity;
import net.raptorzizi.fangs_n_claws.entity.projectile.ChimeraFireballProjectile;
import net.raptorzizi.fangs_n_claws.entity.ent.BirchEntEntity;
import net.raptorzizi.fangs_n_claws.entity.ent.EntEntity;
import net.raptorzizi.fangs_n_claws.entity.golem.GolemEntity;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleSeraphEntity;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleGrubEntity;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleHeraldEntity;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleWormEntity;
import net.raptorzizi.fangs_n_claws.entity.ice_golem.IceGolemEntity;
import net.raptorzizi.fangs_n_claws.entity.cave_ogre.CaveOgreEntity;
import net.raptorzizi.fangs_n_claws.entity.hell_ogre.HellOgreEntity;
import net.raptorzizi.fangs_n_claws.entity.ogre.OgreEntity;
import net.raptorzizi.fangs_n_claws.entity.projectile.BlockProjectile;
import net.raptorzizi.fangs_n_claws.entity.owlbear.OwlbearEntity;
import net.raptorzizi.fangs_n_claws.entity.owlbear.BabyOwlbearEntity;
import net.raptorzizi.fangs_n_claws.entity.shrike.ShrikeEntity;
import net.raptorzizi.fangs_n_claws.entity.shrike.BabyShrikeEntity;
import net.raptorzizi.fangs_n_claws.entity.frozen_box.FrozenBoxEntity;
import net.raptorzizi.fangs_n_claws.entity.horse_bat.HorseBatEntity;
import net.raptorzizi.fangs_n_claws.entity.nightmare_horse.NightmareHorseEntity;
import net.raptorzizi.fangs_n_claws.entity.undead_horse.SkeletonHorseMob;
import net.raptorzizi.fangs_n_claws.entity.undead_horse.ZombieHorseMob;
import net.raptorzizi.fangs_n_claws.entity.carnivorous_plant.CarnivorousPlantSproutEntity;
import net.raptorzizi.fangs_n_claws.entity.carnivorous_plant.CarnivorousPlantEntity;
import net.raptorzizi.fangs_n_claws.entity.grappling_claw.GrapplingClawEntity;
import net.raptorzizi.fangs_n_claws.entity.hyena.HyenaEntity;
import net.raptorzizi.fangs_n_claws.entity.hyena.BabyHyenaEntity;
import net.raptorzizi.fangs_n_claws.entity.wild_wolf.BabyWildWolfEntity;
import net.raptorzizi.fangs_n_claws.entity.skull.FireSkullEntity;
import net.raptorzizi.fangs_n_claws.entity.skull.AcidSkullEntity;
import net.raptorzizi.fangs_n_claws.entity.wild_wolf.WildWolfEntity;
import net.raptorzizi.fangs_n_claws.entity.scorpion.ScorpionEntity;
import net.raptorzizi.fangs_n_claws.entity.scorpion.BabyScorpionEntity;
import net.raptorzizi.fangs_n_claws.entity.silver_skeleton.SilverSkeletonEntity;
import net.raptorzizi.fangs_n_claws.entity.vampire.VampireEntity;
import net.raptorzizi.fangs_n_claws.entity.vampire.VampireBatEntity;
import net.raptorzizi.fangs_n_claws.entity.werewolf.WerewolfEntity;
import net.raptorzizi.fangs_n_claws.entity.werevillager.WerevillagerEntity;
import net.raptorzizi.fangs_n_claws.entity.projectile.AcidSplitProjectile;
import net.raptorzizi.fangs_n_claws.entity.tomahawk.TomahawkProjectile;

public class EntityRegistry {

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, FangsClawsMod.MOD_ID);

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }

    public static final DeferredHolder<EntityType<?>, EntityType<GolemEntity>> GOLEM =
            ENTITIES.register("golem", () -> EntityType.Builder.of(GolemEntity::new, MobCategory.MONSTER)
                    .sized(1.95F, 2.6F)
                    .build("golem"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntEntity>> ENT =
            ENTITIES.register("ent", () -> EntityType.Builder.of(EntEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 3.9F)
                    .spawnDimensionsScale(0.25F)
                    .clientTrackingRange(10)
                    .build("ent"));

    public static final DeferredHolder<EntityType<?>, EntityType<BirchEntEntity>> BIRCH_ENT =
            ENTITIES.register("birch_ent", () -> EntityType.Builder.of(BirchEntEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 3.9F)
                    .spawnDimensionsScale(0.25F)
                    .clientTrackingRange(10)
                    .build("birch_ent"));

    public static final DeferredHolder<EntityType<?>, EntityType<AcidSplitProjectile>> ACID_SPLIT =
            ENTITIES.register("acid_split", () -> EntityType.Builder
                    .<AcidSplitProjectile>of(
                            AcidSplitProjectile::new, MobCategory.MISC)
                    .sized(1.5F, 1.5F)
                    .clientTrackingRange(64)
                    .build("acid_split"));

    public static final DeferredHolder<EntityType<?>, EntityType<PurpleWormEntity>> PURPLE_WORM =
            ENTITIES.register("purple_worm", () -> EntityType.Builder.of(PurpleWormEntity::new, MobCategory.MONSTER)
                    .sized(3.0F, 5.0F)
                    .clientTrackingRange(10)
                    .fireImmune()
                    .build("purple_worm"));

    public static final DeferredHolder<EntityType<?>, EntityType<PurpleWormArmEntity>> PURPLE_WORM_ARM =
            ENTITIES.register("purple_worm_arm", () -> EntityType.Builder.of(
                            PurpleWormArmEntity::new, MobCategory.MONSTER)
                    .sized(1.5F, 7.0F)
                    .clientTrackingRange(10)
                    .fireImmune()
                    .build("purple_worm_arm"));

    public static final DeferredHolder<EntityType<?>, EntityType<AcidCloudEntity>> ACID_CLOUD =
            ENTITIES.register("acid_cloud", () -> EntityType.Builder.of(
                            AcidCloudEntity::new, MobCategory.MISC)
                    .sized(12.0F, 6.0F)
                    .clientTrackingRange(64)
                    .fireImmune()
                    .build("acid_cloud"));

    public static final DeferredHolder<EntityType<?>, EntityType<IceGolemEntity>> ICE_GOLEM =
            ENTITIES.register("ice_golem", () -> EntityType.Builder.of(IceGolemEntity::new, MobCategory.MONSTER)
                    .sized(1.95F, 2.6F)
                    .build("ice_golem"));

    public static final DeferredHolder<EntityType<?>, EntityType<OgreEntity>> OGRE =
            ENTITIES.register("ogre", () -> EntityType.Builder.of(OgreEntity::new, MobCategory.MONSTER)
                    .sized(1.95F, 2.95F)
                    .build("ogre"));

    public static final DeferredHolder<EntityType<?>, EntityType<CaveOgreEntity>> CAVE_OGRE =
            ENTITIES.register("cave_ogre", () -> EntityType.Builder.of(CaveOgreEntity::new, MobCategory.MONSTER)
                    .sized(1.95F, 2.95F)
                    .build("cave_ogre"));

    public static final DeferredHolder<EntityType<?>, EntityType<HellOgreEntity>> HELL_OGRE =
            ENTITIES.register("hell_ogre", () -> EntityType.Builder.of(HellOgreEntity::new, MobCategory.MONSTER)
                    .sized(1.95F, 2.95F)
                    .fireImmune()
                    .build("hell_ogre"));

    public static final DeferredHolder<EntityType<?>, EntityType<WerewolfEntity>> WEREWOLF =
            ENTITIES.register("werewolf", () -> EntityType.Builder.of(WerewolfEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 1.95F)
                    .build("werewolf"));

    public static final DeferredHolder<EntityType<?>, EntityType<OwlbearEntity>> OWLBEAR =
            ENTITIES.register("owlbear", () -> EntityType.Builder.of(OwlbearEntity::new, MobCategory.MONSTER)
                    .sized(1.95F, 1.95F)
                    .build("owlbear"));

    public static final DeferredHolder<EntityType<?>, EntityType<BabyOwlbearEntity>> BABY_OWLBEAR =
            ENTITIES.register("baby_owlbear", () -> EntityType.Builder.of(BabyOwlbearEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 0.9F)
                    .build("baby_owlbear"));

    public static final DeferredHolder<EntityType<?>, EntityType<ShrikeEntity>> SHRIKE =
            ENTITIES.register("shrike", () -> EntityType.Builder.of(ShrikeEntity::new, MobCategory.MONSTER)
                    .sized(1.95F, 1.95F)
                    .build("shrike"));

    public static final DeferredHolder<EntityType<?>, EntityType<BabyShrikeEntity>> BABY_SHRIKE =
            ENTITIES.register("baby_shrike", () -> EntityType.Builder.of(BabyShrikeEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 0.9F)
                    .build("baby_shrike"));

    public static final DeferredHolder<EntityType<?>, EntityType<SilverSkeletonEntity>> SILVER_SKELETON =
            ENTITIES.register("silver_skeleton", () -> EntityType.Builder.of(SilverSkeletonEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .build("silver_skeleton"));

    public static final DeferredHolder<EntityType<?>, EntityType<VampireEntity>> VAMPIRE =
            ENTITIES.register("vampire", () -> EntityType.Builder.of(VampireEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build("vampire"));

    public static final DeferredHolder<EntityType<?>, EntityType<VampireBatEntity>> VAMPIRE_BAT =
            ENTITIES.register("vampire_bat", () -> EntityType.Builder.of(VampireBatEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 0.9F)
                    .clientTrackingRange(8)
                    .build("vampire_bat"));

    public static final DeferredHolder<EntityType<?>, EntityType<EvilBatEntity>> EVIL_BAT =
            ENTITIES.register("evil_bat", () -> EntityType.Builder.of(EvilBatEntity::new, MobCategory.AMBIENT)
                    .sized(0.5F, 0.9F)
                    .clientTrackingRange(5)
                    .build("evil_bat"));

    public static final DeferredHolder<EntityType<?>, EntityType<GhostEntity>> GHOST =
            ENTITIES.register("ghost", () -> EntityType.Builder.of(GhostEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 1.6F)
                    .clientTrackingRange(8)
                    .build("ghost"));

    public static final DeferredHolder<EntityType<?>, EntityType<MimicEntity>> MIMIC =
            ENTITIES.register("mimic", () -> EntityType.Builder.of(MimicEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(8)
                    .build("mimic"));

    public static final DeferredHolder<EntityType<?>, EntityType<FireGhostEntity>> FIRE_GHOST =
            ENTITIES.register("fire_ghost", () -> EntityType.Builder.of(FireGhostEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 1.6F)
                    .clientTrackingRange(8)
                    .fireImmune()
                    .build("fire_ghost"));

    public static final DeferredHolder<EntityType<?>, EntityType<FirePitchforkEntity>> FIRE_PITCHFORk_ENTITY =
            ENTITIES.register("fire_pitchfork", () -> EntityType.Builder
                    .<FirePitchforkEntity>of(FirePitchforkEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(64)
                    .updateInterval(20)
                    .build("fire_pitchfork"));

    public static final DeferredHolder<EntityType<?>, EntityType<HellFirePitchforkEntity>> HELLFIRE_PITCHFORK_ENTITY =
            ENTITIES.register("hellfire_pitchfork", () -> EntityType.Builder
                    .<HellFirePitchforkEntity>of(HellFirePitchforkEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(64)
                    .updateInterval(20)
                    .build("hellfire_pitchfork"));

    public static final DeferredHolder<EntityType<?>, EntityType<ImpEntity>> IMP =
            ENTITIES.register("imp", () -> EntityType.Builder.of(ImpEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 1.2F)
                    .clientTrackingRange(8)
                    .build("imp"));

    public static final DeferredHolder<EntityType<?>, EntityType<RatEntity>> RAT =
            ENTITIES.register("rat", () -> EntityType.Builder.of(RatEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 0.4F)
                    .clientTrackingRange(8)
                    .build("rat"));

    public static final DeferredHolder<EntityType<?>, EntityType<WatcherEntity>> WATCHER =
            ENTITIES.register("watcher", () -> EntityType.Builder.of(WatcherEntity::new, MobCategory.MONSTER)
                    .sized(1.9F, 1.9F)
                    .eyeHeight(WatcherEntity.EYE_HEIGHT)
                    .clientTrackingRange(10)
                    .build("watcher"));

    public static final DeferredHolder<EntityType<?>, EntityType<EndBeetleEntity>> END_BEETLE =
            ENTITIES.register("end_beetle", () -> EntityType.Builder.of(EndBeetleEntity::new, MobCategory.AMBIENT)
                    .sized(EndBeetleEntity.SIZE, EndBeetleEntity.SIZE)
                    .eyeHeight(EndBeetleEntity.SIZE / 2.0F)
                    .clientTrackingRange(8)
                    .build("end_beetle"));

    public static final DeferredHolder<EntityType<?>, EntityType<ChimeraEntity>> CHIMERA =
            ENTITIES.register("chimera", () -> EntityType.Builder.of(ChimeraEntity::new, MobCategory.MONSTER)
                    .sized(1.95F, 2.1F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("chimera"));

    public static final DeferredHolder<EntityType<?>, EntityType<SoulChimeraEntity>> SOUL_CHIMERA =
            ENTITIES.register("soul_chimera", () -> EntityType.Builder.of(SoulChimeraEntity::new, MobCategory.MONSTER)
                    .sized(1.95F, 2.1F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("soul_chimera"));

    public static final DeferredHolder<EntityType<?>, EntityType<ChimeraFireballProjectile>> CHIMERA_FIREBALL =
            ENTITIES.register("chimera_fireball", () -> EntityType.Builder
                    .<ChimeraFireballProjectile>of(ChimeraFireballProjectile::new, MobCategory.MISC)
                    .sized(0.75F, 0.75F)
                    .fireImmune()
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("chimera_fireball"));

    public static final DeferredHolder<EntityType<?>, EntityType<ChimeraShieldSnakeEntity>> CHIMERA_SHIELD_SNAKE =
            ENTITIES.register("chimera_shield_snake", () -> EntityType.Builder
                    .<ChimeraShieldSnakeEntity>of(ChimeraShieldSnakeEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .fireImmune()
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("chimera_shield_snake"));

    public static final DeferredHolder<EntityType<?>, EntityType<MinotaurEntity>> MINOTAUR =
            ENTITIES.register("minotaur", () -> EntityType.Builder.of(MinotaurEntity::new, MobCategory.MONSTER)
                    .sized(1.9F, 2.9F)
                    .clientTrackingRange(10)
                    .build("minotaur"));

    public static final DeferredHolder<EntityType<?>, EntityType<GoblinEntity>> GOBLIN =
            ENTITIES.register("goblin", () -> EntityType.Builder.of(GoblinEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.4F)
                    .clientTrackingRange(8)
                    .build("goblin"));

    public static final DeferredHolder<EntityType<?>, EntityType<DartGoblinEntity>> DART_GOBLIN =
            ENTITIES.register("dart_goblin", () -> EntityType.Builder.of(DartGoblinEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.4F)
                    .clientTrackingRange(8)
                    .build("dart_goblin"));

    public static final DeferredHolder<EntityType<?>, EntityType<PoisonousDartEntity>> POISONOUS_DART =
            ENTITIES.register("poisonous_dart", () -> EntityType.Builder
                    .<PoisonousDartEntity>of(PoisonousDartEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(64)
                    .updateInterval(20)
                    .build("poisonous_dart"));

    public static final DeferredHolder<EntityType<?>, EntityType<WerevillagerEntity>> WEREVILLAGER =
            ENTITIES.register("werevillager", () -> EntityType.Builder
                    .<WerevillagerEntity>of((type, level) -> new WerevillagerEntity(type, level), MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build("werevillager"));

    public static final DeferredHolder<EntityType<?>, EntityType<GrapplingClawEntity>> GRAPPLING_CLAW =
            ENTITIES.register("grappling_claw", () -> EntityType.Builder
                    .<GrapplingClawEntity>of(GrapplingClawEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("grappling_claw"));

    public static final DeferredHolder<EntityType<?>, EntityType<EvilEyeProjectile>> EVIL_EYE_PROJECTILE =
            ENTITIES.register("evil_eye_projectile", () -> EntityType.Builder
                    .<EvilEyeProjectile>of(EvilEyeProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(64)
                    .build("evil_eye_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<TomahawkProjectile>> TOMAHAWK_PROJECTILE =
            ENTITIES.register("tomahawk_projectile", () -> EntityType.Builder
                    .<TomahawkProjectile>of(
                            TomahawkProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(64)
                    .build("tomahawk_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<VelocityArrowEntity>> VELOCITY_ARROW_ENTITY =
            ENTITIES.register("velocity_arrow", () -> EntityType.Builder
                    .<VelocityArrowEntity>of(VelocityArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(64)
                    .updateInterval(20)
                    .build("velocity_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<LongFangProjectile>> LONG_FANG_PROJECTILE =
            ENTITIES.register("long_fang_projectile", () -> EntityType.Builder
                    .<LongFangProjectile>of(LongFangProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .eyeHeight(0.13F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("long_fang_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<BlackHornProjectile>> BLACK_HORN_PROJECTILE =
            ENTITIES.register("black_horn_projectile", () -> EntityType.Builder
                    .<BlackHornProjectile>of(BlackHornProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .eyeHeight(0.13F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("black_horn_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<FeatherProjectileEntity>> FEATHER_PROJECTILE =
            ENTITIES.register("feather_projectile", () -> EntityType.Builder
                    .<FeatherProjectileEntity>of(FeatherProjectileEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(64)
                    .updateInterval(20)
                    .build("feather_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<BlockProjectile>> BLOCK_PROJECTILE =
            ENTITIES.register("block_projectile", () -> EntityType.Builder
                    .<BlockProjectile>of(BlockProjectile::new, MobCategory.MISC)
                    .sized(1.5F, 1.5F)
                    .clientTrackingRange(64)
                    .build("block_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<ScorpionEntity>> SCORPION =
            ENTITIES.register("scorpion", () -> EntityType.Builder
                    .<ScorpionEntity>of((type, level) -> new ScorpionEntity(type, level), MobCategory.MONSTER)
                    .sized(1.4F, 0.9F)
                    .clientTrackingRange(8)
                    .build("scorpion"));

    public static final DeferredHolder<EntityType<?>, EntityType<DesertScorpionEntity>> DESERT_SCORPION =
            ENTITIES.register("desert_scorpion", () -> EntityType.Builder
                    .<DesertScorpionEntity>of((type, level) -> new DesertScorpionEntity(type, level), MobCategory.MONSTER)
                    .sized(1.4F, 0.9F)
                    .clientTrackingRange(8)
                    .build("desert_scorpion"));

    public static final DeferredHolder<EntityType<?>, EntityType<FrostScorpionEntity>> FROST_SCORPION =
            ENTITIES.register("frost_scorpion", () -> EntityType.Builder
                    .<FrostScorpionEntity>of((type, level) -> new FrostScorpionEntity(type, level), MobCategory.MONSTER)
                    .sized(1.4F, 0.9F)
                    .clientTrackingRange(8)
                    .build("frost_scorpion"));

    public static final DeferredHolder<EntityType<?>, EntityType<NetherScorpionEntity>> NETHER_SCORPION =
            ENTITIES.register("nether_scorpion", () -> EntityType.Builder
                    .<NetherScorpionEntity>of((type, level) -> new NetherScorpionEntity(type, level), MobCategory.MONSTER)
                    .sized(1.4F, 0.9F)
                    .clientTrackingRange(8)
                    .fireImmune()
                    .build("nether_scorpion"));

    public static final DeferredHolder<EntityType<?>, EntityType<BabyScorpionEntity>> BABY_SCORPION =
            ENTITIES.register("baby_scorpion", () -> EntityType.Builder
                    .<BabyScorpionEntity>of((type, level) -> new BabyScorpionEntity(type, level), MobCategory.MONSTER)
                    .sized(0.6F, 0.4F)
                    .clientTrackingRange(8)
                    .build("baby_scorpion"));

    public static final DeferredHolder<EntityType<?>, EntityType<HorseBatEntity>> HORSE_BAT =
            ENTITIES.register("horse_bat", () -> EntityType.Builder
                    .<HorseBatEntity>of((type, level) -> new HorseBatEntity(type, level), MobCategory.MONSTER)
                    .sized(1.4F, 1.6F)
                    .eyeHeight(1.52F)
                    .passengerAttachments(1.35F)
                    .clientTrackingRange(8)
                    .build("horse_bat"));

    public static final DeferredHolder<EntityType<?>, EntityType<NightmareHorseEntity>> NIGHTMARE_HORSE =
            ENTITIES.register("nightmare_horse", () -> EntityType.Builder
                    .<NightmareHorseEntity>of((type, level) -> new NightmareHorseEntity(type, level), MobCategory.MONSTER)
                    .sized(1.4F, 1.6F)
                    .eyeHeight(1.52F)
                    .passengerAttachments(1.35F)
                    .fireImmune()
                    .clientTrackingRange(8)
                    .build("nightmare_horse"));

    public static final DeferredHolder<EntityType<?>, EntityType<SkeletonHorseMob>> SKELETON_HORSE_MOB =
            ENTITIES.register("skeleton_horse", () -> EntityType.Builder
                    .of(SkeletonHorseMob::new, MobCategory.MONSTER)
                    .sized(1.4F, 1.6F)
                    .eyeHeight(1.52F)
                    .passengerAttachments(1.35F)
                    .clientTrackingRange(10)
                    .build("skeleton_horse"));

    public static final DeferredHolder<EntityType<?>, EntityType<ZombieHorseMob>> ZOMBIE_HORSE_MOB =
            ENTITIES.register("zombie_horse", () -> EntityType.Builder
                    .of(ZombieHorseMob::new, MobCategory.MONSTER)
                    .sized(1.4F, 1.6F)
                    .eyeHeight(1.52F)
                    .passengerAttachments(1.35F)
                    .clientTrackingRange(10)
                    .build("zombie_horse"));

    public static final DeferredHolder<EntityType<?>, EntityType<WildWolfEntity>> WILD_WOLF =
            ENTITIES.register("wild_wolf", () -> EntityType.Builder
                    .<WildWolfEntity>of((type, level) -> new WildWolfEntity(type, level), MobCategory.MONSTER)
                    .sized(0.78F, 1.105F)
                    .clientTrackingRange(10)
                    .build("wild_wolf"));

    public static final DeferredHolder<EntityType<?>, EntityType<HyenaEntity>> HYENA =
            ENTITIES.register("hyena", () -> EntityType.Builder
                    .<HyenaEntity>of((type, level) -> new HyenaEntity(type, level), MobCategory.MONSTER)
                    .sized(0.78F, 1.105F)
                    .clientTrackingRange(10)
                    .build("hyena"));

    public static final DeferredHolder<EntityType<?>, EntityType<BabyWildWolfEntity>> BABY_WILD_WOLF =
            ENTITIES.register("baby_wild_wolf", () -> EntityType.Builder
                    .<BabyWildWolfEntity>of((type, level) -> new BabyWildWolfEntity(type, level), MobCategory.CREATURE)
                    .sized(0.5F, 0.7F)
                    .clientTrackingRange(10)
                    .build("baby_wild_wolf"));

    public static final DeferredHolder<EntityType<?>, EntityType<BabyHyenaEntity>> BABY_HYENA =
            ENTITIES.register("baby_hyena", () -> EntityType.Builder
                    .<BabyHyenaEntity>of((type, level) -> new BabyHyenaEntity(type, level), MobCategory.CREATURE)
                    .sized(0.5F, 0.7F)
                    .clientTrackingRange(10)
                    .build("baby_hyena"));

    public static final DeferredHolder<EntityType<?>, EntityType<CarnivorousPlantEntity>> CARNIVOROUS_PLANT =
            ENTITIES.register("carnivorous_plant", () -> EntityType.Builder
                    .<CarnivorousPlantEntity>of((type, level) -> new CarnivorousPlantEntity(type, level), MobCategory.MONSTER)
                    .sized(0.9F, 1.6F)
                    .clientTrackingRange(8)
                    .build("carnivorous_plant"));


    public static final DeferredHolder<EntityType<?>, EntityType<PurpleGrubEntity>> PURPLE_GRUB =
            ENTITIES.register("purple_grub", () -> EntityType.Builder
                    .<PurpleGrubEntity>of((type, level) -> new PurpleGrubEntity(type, level), MobCategory.MONSTER)
                    .sized(0.9F, 1.2F)
                    .clientTrackingRange(8)
                    .build("purple_grub"));

    public static final DeferredHolder<EntityType<?>, EntityType<PurpleHeraldEntity>> PURPLE_HERALD =
            ENTITIES.register("purple_herald", () -> EntityType.Builder
                    .<PurpleHeraldEntity>of((type, level) -> new PurpleHeraldEntity(type, level), MobCategory.CREATURE)
                    .sized(1.92F, 2.9F)
                    .clientTrackingRange(10)
                    .build("purple_herald"));

    public static final DeferredHolder<EntityType<?>, EntityType<PurpleSeraphEntity>> PURPLE_SERAPH =
            ENTITIES.register("purple_seraph", () -> EntityType.Builder
                    .<PurpleSeraphEntity>of((type, level) -> new PurpleSeraphEntity(type, level), MobCategory.CREATURE)
                    .sized(1.6F, 1.3F)
                    .eyeHeight(0.75F)
                    .clientTrackingRange(10)
                    .build("purple_seraph"));

    public static final DeferredHolder<EntityType<?>, EntityType<CarnivorousPlantSproutEntity>> CARNIVOROUS_PLANT_SPROUT =
            ENTITIES.register("carnivorous_plant_sprout", () -> EntityType.Builder
                    .<CarnivorousPlantSproutEntity>of((type, level) -> new CarnivorousPlantSproutEntity(type, level), MobCategory.MISC)
                    .sized(0.8F, 0.4F)
                    .clientTrackingRange(8)
                    .build("carnivorous_plant_sprout"));

    public static final DeferredHolder<EntityType<?>, EntityType<FireSkullEntity>> FIRE_SKULL =
            ENTITIES.register("fire_skull", () -> EntityType.Builder
                    .<FireSkullEntity>of((type, level) -> new FireSkullEntity(type, level), MobCategory.MONSTER)
                    .sized(0.6F, 0.6F)
                    .fireImmune()
                    .clientTrackingRange(8)
                    .build("fire_skull"));

    public static final DeferredHolder<EntityType<?>, EntityType<AcidSkullEntity>> ACID_SKULL =
            ENTITIES.register("acid_skull", () -> EntityType.Builder
                    .<AcidSkullEntity>of((type, level) -> new AcidSkullEntity(type, level), MobCategory.MONSTER)
                    .sized(0.6F, 0.6F)
                    .clientTrackingRange(8)
                    .build("acid_skull"));

    public static final DeferredHolder<EntityType<?>, EntityType<FrozenBoxEntity>> FROZEN_BOX =
            ENTITIES.register("frozen_box", () -> EntityType.Builder
                    .<FrozenBoxEntity>of(FrozenBoxEntity::new, MobCategory.MISC)
                    .sized(1f, 1f)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("frozen_box"));
}