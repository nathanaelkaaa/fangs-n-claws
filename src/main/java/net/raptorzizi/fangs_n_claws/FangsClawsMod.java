package net.raptorzizi.fangs_n_claws;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.raptorzizi.fangs_n_claws.block.cheese.MilkCauldronBlock;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.raptorzizi.fangs_n_claws.network.OffhandAttackPayload;
import net.raptorzizi.fangs_n_claws.network.ShadowStepPayload;
import net.raptorzizi.fangs_n_claws.network.PurpleWormPartsPayload;
import net.raptorzizi.fangs_n_claws.registries.DataComponentsRegistry;
import net.raptorzizi.fangs_n_claws.network.TotemFrostPayload;
import net.raptorzizi.fangs_n_claws.network.OwlFlightPayload;
import net.raptorzizi.fangs_n_claws.network.OwlFlightSyncPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.neoforge.event.entity.living.EffectParticleModificationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.raptorzizi.fangs_n_claws.item.armor.ScorpionArmorItem;
import net.raptorzizi.fangs_n_claws.item.armor.FurArmorItem;
import net.raptorzizi.fangs_n_claws.entity.dart_goblin.DartGoblinEntity;
import net.raptorzizi.fangs_n_claws.entity.imp.ImpEntity;
import net.raptorzizi.fangs_n_claws.entity.werevillager.WerevillagerEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.raptorzizi.fangs_n_claws.config.ClientConfigs;
import net.raptorzizi.fangs_n_claws.config.CommonConfigs;
import net.raptorzizi.fangs_n_claws.config.ServerConfigs;
import net.raptorzizi.fangs_n_claws.effect.BleedingEffect;
import net.raptorzizi.fangs_n_claws.entity.evil_bat.EvilBatEntity;
import net.raptorzizi.fangs_n_claws.entity.ghost.GhostEntity;
import net.raptorzizi.fangs_n_claws.entity.goblin.GoblinEntity;
import net.raptorzizi.fangs_n_claws.entity.ent.BirchEntEntity;
import net.raptorzizi.fangs_n_claws.entity.ent.EntEntity;
import net.raptorzizi.fangs_n_claws.entity.golem.GolemEntity;
import net.raptorzizi.fangs_n_claws.entity.ice_golem.IceGolemEntity;
import net.raptorzizi.fangs_n_claws.entity.cave_ogre.CaveOgreEntity;
import net.raptorzizi.fangs_n_claws.entity.ogre.OgreEntity;
import net.raptorzizi.fangs_n_claws.entity.owlbear.OwlbearEntity;
import net.raptorzizi.fangs_n_claws.entity.owlbear.BabyOwlbearEntity;
import net.raptorzizi.fangs_n_claws.entity.shrike.ShrikeEntity;
import net.raptorzizi.fangs_n_claws.util.DimensionSpawnCap;
import net.raptorzizi.fangs_n_claws.entity.fire_ghost.FireGhostEntity;
import net.raptorzizi.fangs_n_claws.entity.horse_bat.HorseBatEntity;
import net.raptorzizi.fangs_n_claws.entity.nightmare_horse.NightmareHorseEntity;
import net.raptorzizi.fangs_n_claws.entity.carnivorous_plant.CarnivorousPlantEntity;
import net.raptorzizi.fangs_n_claws.entity.skull.FireSkullEntity;
import net.raptorzizi.fangs_n_claws.entity.skull.AcidSkullEntity;
import net.raptorzizi.fangs_n_claws.entity.hyena.HyenaEntity;
import net.raptorzizi.fangs_n_claws.entity.rat.RatEntity;
import net.raptorzizi.fangs_n_claws.entity.watcher.WatcherEntity;
import net.raptorzizi.fangs_n_claws.entity.end_beetle.EndBeetleEntity;
import net.raptorzizi.fangs_n_claws.entity.chimera.ChimeraEntity;
import net.raptorzizi.fangs_n_claws.entity.wild_wolf.BabyWildWolfEntity;
import net.raptorzizi.fangs_n_claws.entity.wild_wolf.WildWolfEntity;
import net.raptorzizi.fangs_n_claws.entity.scorpion.DesertScorpionEntity;
import net.raptorzizi.fangs_n_claws.entity.scorpion.FrostScorpionEntity;
import net.raptorzizi.fangs_n_claws.entity.scorpion.NetherScorpionEntity;
import net.raptorzizi.fangs_n_claws.entity.scorpion.ScorpionEntity;
import org.jetbrains.annotations.Nullable;
import net.raptorzizi.fangs_n_claws.entity.scorpion.BabyScorpionEntity;
import net.raptorzizi.fangs_n_claws.entity.silver_skeleton.SilverSkeletonEntity;
import net.raptorzizi.fangs_n_claws.entity.undead_horse.SkeletonHorseMob;
import net.raptorzizi.fangs_n_claws.entity.undead_horse.ZombieHorseMob;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.raptorzizi.fangs_n_claws.entity.werewolf.WerewolfEntity;
import net.raptorzizi.fangs_n_claws.registries.FeatureRegistry;
import net.raptorzizi.fangs_n_claws.registries.FluidRegistry;
import net.raptorzizi.fangs_n_claws.registries.IngredientRegistry;
import net.raptorzizi.fangs_n_claws.registries.MapDecorationRegistry;
import net.raptorzizi.fangs_n_claws.registries.StructurePoolElementRegistry;
import net.raptorzizi.fangs_n_claws.registries.StructureTypeRegistry;
import net.raptorzizi.fangs_n_claws.registries.StructureProcessorRegistry;
import net.raptorzizi.fangs_n_claws.registries.BiomeModifierRegistry;
import net.raptorzizi.fangs_n_claws.registries.BlockEntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.BlocksRegistry;
import net.raptorzizi.fangs_n_claws.registries.CreativeModeTabs;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.GameRuleRegistry;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import net.raptorzizi.fangs_n_claws.registries.MenuTypeRegistry;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;
import net.raptorzizi.fangs_n_claws.registries.ParticlesRegistry;
import net.raptorzizi.fangs_n_claws.registries.PotionsRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.List;
import net.raptorzizi.fangs_n_claws.entity.tomahawk.TomahawkDispenseBehavior;

@Mod(FangsClawsMod.MOD_ID)
public class FangsClawsMod {
    public static final String MOD_ID = "fangs_n_claws";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static final float PUP_SPAWN_CHANCE = 0.10F;

    // Goblin jockey
    private static final int JOCKEY_CHANCE_NATURAL = 20;
    private static final int JOCKEY_CHANCE_STRUCTURE = 10;

    public FangsClawsMod(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        modEventBus.addListener((RegisterPayloadHandlersEvent e) -> {
            var registrar = e.registrar(MOD_ID);

            registrar.playToServer(
                OwlFlightPayload.TYPE,
                OwlFlightPayload.STREAM_CODEC,
                OwlFlightPayload::handleServer
            );

            registrar.playToServer(
                ShadowStepPayload.TYPE,
                ShadowStepPayload.STREAM_CODEC,
                ShadowStepPayload::handleServer
            );

            registrar.playToServer(
                OffhandAttackPayload.TYPE,
                OffhandAttackPayload.STREAM_CODEC,
                OffhandAttackPayload::handleServer
            );

            registrar.playToServer(
                PurpleWormPartsPayload.TYPE,
                PurpleWormPartsPayload.STREAM_CODEC,
                PurpleWormPartsPayload::handleServer
            );

            registrar.playToClient(
                OwlFlightSyncPayload.TYPE,
                OwlFlightSyncPayload.STREAM_CODEC,
                OwlFlightSyncPayload::handleClient
            );

            registrar.playToClient(
                TotemFrostPayload.TYPE,
                TotemFrostPayload.STREAM_CODEC,
                TotemFrostPayload::handleClient
            );
        });

        NeoForge.EVENT_BUS.register(this);

        ItemsRegistry.register(modEventBus);
        EntityRegistry.register(modEventBus);
        BiomeModifierRegistry.register(modEventBus);
        SoundsRegistry.register(modEventBus);
        ParticlesRegistry.register(modEventBus);
        MobEffectsRegistry.register(modEventBus);
        PotionsRegistry.register(modEventBus);
        BlocksRegistry.register(modEventBus);
        FluidRegistry.register(modEventBus);
        FeatureRegistry.register(modEventBus);
        IngredientRegistry.register(modEventBus);
        MapDecorationRegistry.register(modEventBus);
        StructureProcessorRegistry.register(modEventBus);
        StructurePoolElementRegistry.register(modEventBus);
        StructureTypeRegistry.register(modEventBus);
        BlockEntityRegistry.register(modEventBus);
        CreativeModeTabs.register(modEventBus);
        MenuTypeRegistry.register(modEventBus);
        DataComponentsRegistry.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfigs.SPEC, String.format("%s-server.toml", FangsClawsMod.MOD_ID));
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfigs.SPEC, String.format("%s-client.toml", FangsClawsMod.MOD_ID));
        modContainer.registerConfig(ModConfig.Type.COMMON, CommonConfigs.SPEC, String.format("%s-common.toml", FangsClawsMod.MOD_ID));

        GameRuleRegistry.init();
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenserBlock.registerBehavior(ItemsRegistry.POISONOUS_DART.get(),
                    new ProjectileDispenseBehavior(ItemsRegistry.POISONOUS_DART.get()));
            TomahawkDispenseBehavior tomahawkBehavior = new TomahawkDispenseBehavior();
            for (Item axe : List.of(Items.WOODEN_AXE, Items.STONE_AXE, Items.IRON_AXE, Items.GOLDEN_AXE,
                    Items.DIAMOND_AXE, Items.NETHERITE_AXE)) {
                DispenserBlock.registerBehavior(axe, tomahawkBehavior);
            }
            FluidRegistry.registerInteractions();
            MilkCauldronBlock.registerInteractions();
        });
    }

    @SubscribeEvent
    public void onRegisterBrewingRecipes(RegisterBrewingRecipesEvent event) {
        var builder = event.getBuilder();
        builder.addMix(Potions.AWKWARD, ItemsRegistry.SCORPION_STING.get(), PotionsRegistry.VENOM);
        builder.addMix(PotionsRegistry.VENOM, Items.REDSTONE, PotionsRegistry.LONG_VENOM);
        builder.addMix(Potions.AWKWARD, ItemsRegistry.EVIL_EYE.get(), PotionsRegistry.BLINDNESS);
        builder.addMix(PotionsRegistry.BLINDNESS, Items.REDSTONE, PotionsRegistry.LONG_BLINDNESS);
        builder.addMix(Potions.AWKWARD, ItemsRegistry.GIANT_FEATHER.get(), Potions.STRONG_SWIFTNESS);
        builder.addMix(Potions.AWKWARD, ItemsRegistry.VILE_FAT.get(), PotionsRegistry.NAUSEA);
        builder.addMix(PotionsRegistry.NAUSEA, Items.REDSTONE, PotionsRegistry.LONG_NAUSEA);
        builder.addMix(Potions.AWKWARD, ItemsRegistry.SPECTRAL_ESSENCE.get(), Potions.INVISIBILITY);
        builder.addMix(Potions.AWKWARD, ItemsRegistry.ENDER_TEAR.get(), PotionsRegistry.UNSEEN);
        builder.addMix(PotionsRegistry.UNSEEN, Items.REDSTONE, PotionsRegistry.LONG_UNSEEN);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }

    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk()) return;
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;

        boolean isOverworld = serverLevel.dimension().equals(Level.OVERWORLD);

        if (event.getEntity() instanceof SkeletonHorse vanilla) {
            if (!isOverworld) return;
            if (serverLevel.getGameRules().getBoolean(GameRuleRegistry.VANILLA_SKELETON_HORSE)
                    || CommonConfigs.VANILLA_SKELETON_HORSE.get()) return; // garde le vanilla (gamerule OU config)
            SkeletonHorseMob mob = EntityRegistry.SKELETON_HORSE_MOB.get().create(serverLevel);
            if (mob != null) {
                mob.moveTo(vanilla.getX(), vanilla.getY(), vanilla.getZ(), vanilla.getYRot(), vanilla.getXRot());
                mob.setTamed(vanilla.isTamed());
                mob.setTrap(vanilla.isTrap());
                serverLevel.addFreshEntity(mob);
                transferPassengers(vanilla, mob);
            }
            event.setCanceled(true);
        } else if (event.getEntity() instanceof ZombieHorse vanilla) {
            if (!isOverworld) return;
            if (serverLevel.getGameRules().getBoolean(GameRuleRegistry.VANILLA_ZOMBIE_HORSE)
                    || CommonConfigs.VANILLA_ZOMBIE_HORSE.get()) return; // garde le vanilla (gamerule OU config)
            ZombieHorseMob mob = EntityRegistry.ZOMBIE_HORSE_MOB.get().create(serverLevel);
            if (mob != null) {
                mob.moveTo(vanilla.getX(), vanilla.getY(), vanilla.getZ(), vanilla.getYRot(), vanilla.getXRot());
                mob.setTamed(vanilla.isTamed());
                serverLevel.addFreshEntity(mob);
                transferPassengers(vanilla, mob);
            }
            event.setCanceled(true);

        } else if (event.getEntity() instanceof SkeletonHorseMob mod
                && (serverLevel.getGameRules().getBoolean(GameRuleRegistry.VANILLA_SKELETON_HORSE)
                    || CommonConfigs.VANILLA_SKELETON_HORSE.get())) {
            SkeletonHorse vanilla = EntityType.SKELETON_HORSE.create(serverLevel);
            if (vanilla != null) {
                vanilla.moveTo(mod.getX(), mod.getY(), mod.getZ(), mod.getYRot(), mod.getXRot());
                vanilla.setTamed(mod.isTamed());
                vanilla.setTrap(mod.isTrap());
                serverLevel.addFreshEntity(vanilla);
                transferPassengers(mod, vanilla);
            }
            event.setCanceled(true);
        } else if (event.getEntity() instanceof ZombieHorseMob mod
                && (serverLevel.getGameRules().getBoolean(GameRuleRegistry.VANILLA_ZOMBIE_HORSE)
                    || CommonConfigs.VANILLA_ZOMBIE_HORSE.get())) {
            ZombieHorse vanilla = EntityType.ZOMBIE_HORSE.create(serverLevel);
            if (vanilla != null) {
                vanilla.moveTo(mod.getX(), mod.getY(), mod.getZ(), mod.getYRot(), mod.getXRot());
                vanilla.setTamed(mod.isTamed());
                serverLevel.addFreshEntity(vanilla);
                transferPassengers(mod, vanilla);
            }
            event.setCanceled(true);
        }
    }

    private static void transferPassengers(Entity from, Entity to) {
        for (Entity passenger : List.copyOf(from.getPassengers())) {
            passenger.stopRiding();
            passenger.startRiding(to, true);
        }
    }

    private static boolean wearsScorpion(LivingEntity entity, EquipmentSlot slot) {
        return entity.getItemBySlot(slot).getItem() instanceof ScorpionArmorItem;
    }

    private static int countFurArmor(LivingEntity entity) {
        int n = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (entity.getItemBySlot(slot).getItem() instanceof FurArmorItem) n++;
        }
        return n;
    }

    @SubscribeEvent
    public void onKnockBack(LivingKnockBackEvent event) {
        if (BleedingEffect.BLEEDING_DAMAGE_ACTIVE.contains(event.getEntity().getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEffectParticle(EffectParticleModificationEvent event) {
        if (event.getEffect().getEffect().is(FangsClawsMod.id("bleeding"))) {
            event.setVisible(false);
        }
        if (event.getEffect().getEffect().is(FangsClawsMod.id("stunned"))) {
            event.setVisible(false);
        }
    }

    @SubscribeEvent
    public void onEntityTickPost(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (entity.level().isClientSide()) return;

        if (entity.isInPowderSnow) {
            int furPieces = countFurArmor(entity);
            if (furPieces >= 4) {
                entity.setTicksFrozen(0);
            } else if (furPieces > 0 && entity.getRandom().nextInt(4) < furPieces) {
                entity.setTicksFrozen(Math.max(0, entity.getTicksFrozen() - 1));
            }
        }

        if (BleedingEffect.PENDING_REMOVAL.remove(entity.getUUID())) {
            entity.removeEffect(MobEffectsRegistry.BLEEDING);
        }

        if (entity instanceof PathfinderMob mob && mob.hasEffect(MobEffectsRegistry.VENOM)) {
            if (mob.getTarget() != null) mob.setTarget(null);
            if (mob.tickCount % 10 == 0) {
                double angle = mob.getRandom().nextDouble() * Math.PI * 2.0;
                double dist  = 4.0 + mob.getRandom().nextDouble() * 4.0;
                Vec3 randomTarget = mob.position().add(
                        Math.sin(angle) * dist,
                        0.0,
                        Math.cos(angle) * dist);
                mob.getNavigation().moveTo(randomTarget.x, randomTarget.y, randomTarget.z, 1.4);
            }
        }

        if (entity.tickCount % 20 == 0) {
            if (wearsScorpion(entity, EquipmentSlot.HEAD))  entity.removeEffect(MobEffects.CONFUSION);
            if (wearsScorpion(entity, EquipmentSlot.CHEST)) entity.removeEffect(MobEffects.POISON);
            if (wearsScorpion(entity, EquipmentSlot.LEGS))  entity.removeEffect(MobEffectsRegistry.VENOM);
            if (wearsScorpion(entity, EquipmentSlot.FEET))  entity.removeEffect(MobEffects.HUNGER);
        }

        if (entity instanceof Monster monster && monster.tickCount % 15 == 0) {
            Level level = monster.level();
            BlockPos mobPos = monster.blockPosition();
            int radius = 6;

            BlockPos nearestLantern = null;
            double nearestDistSq = Double.MAX_VALUE;

            for (BlockPos pos : BlockPos.betweenClosed(
                    mobPos.offset(-radius, -3, -radius),
                    mobPos.offset( radius,  3,  radius))) {
                if (level.getBlockState(pos).is(BlocksRegistry.VILE_LANTERN.get())) {
                    double d = pos.distSqr(mobPos);
                    if (d < nearestDistSq) {
                        nearestDistSq = d;
                        nearestLantern = pos.immutable();
                    }
                }
            }

            if (nearestLantern != null) {
                Vec3 away = monster.position()
                        .subtract(Vec3.atCenterOf(nearestLantern))
                        .normalize()
                        .scale(0.5);
                monster.setDeltaMovement(monster.getDeltaMovement().add(away));
                monster.hasImpulse = true;
                if (monster instanceof PathfinderMob pathMob) {
                    Vec3 fleeTarget = monster.position().add(away.scale(12));
                    pathMob.getNavigation().moveTo(
                            fleeTarget.x, fleeTarget.y, fleeTarget.z, 1.5);
                }
            }
        }
    }

    @SubscribeEvent
    public void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        var effect = event.getEffectInstance().getEffect();
        boolean immune =
                   (effect.is(MobEffects.CONFUSION)     && wearsScorpion(entity, EquipmentSlot.HEAD))
                || (effect.is(MobEffects.POISON)        && wearsScorpion(entity, EquipmentSlot.CHEST))
                || (effect.is(MobEffectsRegistry.VENOM) && wearsScorpion(entity, EquipmentSlot.LEGS))
                || (effect.is(MobEffects.HUNGER)        && wearsScorpion(entity, EquipmentSlot.FEET));
        if (immune) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Zombie && event.getNewAboutToBeSetTarget() instanceof WerevillagerEntity) {
            event.setCanceled(true);
        }
        if (event.getEntity() instanceof WildWolfEntity
                && event.getNewAboutToBeSetTarget() instanceof Player player
                && FurArmorItem.hasFurHelmet(player)) {
            event.setCanceled(true);
        }

        if (event.getNewAboutToBeSetTarget() != null
                && event.getEntity() instanceof PathfinderMob mob
                && mob.hasEffect(MobEffectsRegistry.VENOM)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        MobSpawnType type = event.getSpawnType();

        if (type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION) {
            if (DimensionSpawnCap.isOurMob(event.getEntity()) && DimensionSpawnCap.isOverCap(serverLevel)) {
                event.setSpawnCancelled(true);
                return;
            }

            var rules = serverLevel.getGameRules();
            boolean cancel = false;

            if (event.getEntity() instanceof GoblinEntity        && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_GOBLIN))         cancel = true;
            else if (event.getEntity() instanceof DartGoblinEntity && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_DART_GOBLIN)) cancel = true;
            else if (event.getEntity() instanceof CaveOgreEntity && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_CAVE_OGRE))     cancel = true;
            else if (event.getEntity() instanceof OgreEntity     && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_OGRE))           cancel = true;
            else if (event.getEntity() instanceof IceGolemEntity && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_ICE_GOLEM))      cancel = true;
            else if (event.getEntity() instanceof GolemEntity    && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_GOLEM))          cancel = true;
            else if (event.getEntity() instanceof BirchEntEntity && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_BIRCH_ENT))      cancel = true;
            else if (event.getEntity() instanceof EntEntity      && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_ENT))            cancel = true;
            else if (event.getEntity() instanceof ShrikeEntity   && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_SHRIKE))         cancel = true;
            else if (event.getEntity() instanceof OwlbearEntity  && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_OWLBEAR))        cancel = true;
            else if (event.getEntity() instanceof SilverSkeletonEntity && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_SILVER_SKELETON)) cancel = true;
            else if (event.getEntity() instanceof EvilBatEntity  && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_EVIL_BAT))       cancel = true;
            else if (event.getEntity() instanceof FireGhostEntity  && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_FIRE_GHOST))    cancel = true;
            else if (event.getEntity() instanceof GhostEntity      && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_GHOST))         cancel = true;
            else if (event.getEntity() instanceof WerewolfEntity   && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_WEREWOLF))      cancel = true;
            else if (event.getEntity() instanceof ImpEntity        && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_IMP))           cancel = true;
            else if (event.getEntity() instanceof DesertScorpionEntity && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_DESERT_SCORPION)) cancel = true;
            else if (event.getEntity() instanceof FrostScorpionEntity  && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_FROST_SCORPION))  cancel = true;
            else if (event.getEntity() instanceof NetherScorpionEntity && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_NETHER_SCORPION)) cancel = true;
            else if (event.getEntity() instanceof ScorpionEntity   && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_SCORPION))      cancel = true;
            else if (event.getEntity() instanceof NightmareHorseEntity && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_NIGHTMARE_HORSE)) cancel = true;
            else if (event.getEntity() instanceof HorseBatEntity   && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_HORSE_BAT))     cancel = true;
            else if (event.getEntity() instanceof CarnivorousPlantEntity && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_CARNIVOROUS_PLANT)) cancel = true;
            else if (event.getEntity() instanceof FireSkullEntity  && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_FIRE_SKULL))   cancel = true;
            else if (event.getEntity() instanceof AcidSkullEntity  && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_ACID_SKULL))   cancel = true;
            else if (event.getEntity() instanceof HyenaEntity      && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_HYENA))       cancel = true;
            else if (event.getEntity() instanceof RatEntity        && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_RAT))         cancel = true;
            else if (event.getEntity() instanceof WatcherEntity    && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_WATCHER))     cancel = true;
            else if (event.getEntity() instanceof EndBeetleEntity  && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_END_BEETLE))  cancel = true;
            else if (event.getEntity() instanceof ChimeraEntity    && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_CHIMERA))     cancel = true;
            else if (event.getEntity() instanceof WildWolfEntity   && !rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_WILD_WOLF))    cancel = true;
            else if (event.getEntity() instanceof SkeletonHorseMob && !rules.getBoolean(GameRuleRegistry.ALLOW_NATURAL_SPAWN_SKELETON_HORSE)) cancel = true;
            else if (event.getEntity() instanceof ZombieHorseMob   && !rules.getBoolean(GameRuleRegistry.ALLOW_NATURAL_SPAWN_ZOMBIE_HORSE))   cancel = true;

            if (cancel) event.setSpawnCancelled(true);

            if (event.getEntity() instanceof GoblinEntity
                    && !event.isSpawnCancelled()
                    && rules.getBoolean(GameRuleRegistry.ALLOW_SPAWN_DART_GOBLIN)
                    && serverLevel.random.nextInt(25) == 0) {

                DartGoblinEntity dartGoblin = EntityRegistry.DART_GOBLIN.get().create(serverLevel);
                if (dartGoblin != null) {
                    double offsetX = (serverLevel.random.nextDouble() - 0.5) * 6.0;
                    double offsetZ = (serverLevel.random.nextDouble() - 0.5) * 6.0;
                    dartGoblin.moveTo(
                            event.getEntity().getX() + offsetX,
                            event.getEntity().getY(),
                            event.getEntity().getZ() + offsetZ,
                            serverLevel.random.nextFloat() * 360f, 0f);
                    dartGoblin.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(dartGoblin.blockPosition()),
                            MobSpawnType.MOB_SUMMONED, null);
                    serverLevel.addFreshEntity(dartGoblin);
                }
            }

            if (event.getEntity() instanceof OwlbearEntity owlbearParent && !event.isSpawnCancelled()) {
                float roll = serverLevel.random.nextFloat();
                int babies = roll < 0.05f ? 2 : (roll < 0.35f ? 1 : 0);
                boolean parentIsShrike = owlbearParent instanceof ShrikeEntity;
                for (int i = 0; i < babies; i++) {
                    BabyOwlbearEntity baby = parentIsShrike
                            ? EntityRegistry.BABY_SHRIKE.get().create(serverLevel)
                            : EntityRegistry.BABY_OWLBEAR.get().create(serverLevel);
                    if (baby != null) {
                        double ox = (serverLevel.random.nextDouble() - 0.5) * 3.0;
                        double oz = (serverLevel.random.nextDouble() - 0.5) * 3.0;
                        baby.moveTo(owlbearParent.getX() + ox, owlbearParent.getY(), owlbearParent.getZ() + oz,
                                serverLevel.random.nextFloat() * 360f, 0f);
                        baby.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(baby.blockPosition()),
                                MobSpawnType.MOB_SUMMONED, null);
                        baby.setParent(owlbearParent);
                        serverLevel.addFreshEntity(baby);
                    }
                }
            }

            if (event.getEntity() instanceof WildWolfEntity wolf && !event.isSpawnCancelled()
                    && serverLevel.random.nextFloat() < PUP_SPAWN_CHANCE) {
                BabyWildWolfEntity pup = wolf.babyType().create(serverLevel);
                if (pup != null) {
                    pup.moveTo(wolf.getX(), wolf.getY(), wolf.getZ(), wolf.getYRot(), 0f);
                    pup.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pup.blockPosition()),
                            MobSpawnType.NATURAL, null);
                    serverLevel.addFreshEntity(pup);
                    event.setSpawnCancelled(true);
                }
            }

            if (event.getEntity() instanceof ScorpionEntity scorpionParent && !event.isSpawnCancelled()) {
                float roll = serverLevel.random.nextFloat();
                int babies = roll < 0.05f ? 2 : (roll < 0.35f ? 1 : 0);
                int variant = BabyScorpionEntity.variantOf(scorpionParent);
                for (int i = 0; i < babies; i++) {
                    BabyScorpionEntity baby = EntityRegistry.BABY_SCORPION.get().create(serverLevel);
                    if (baby != null) {
                        baby.setVariant(variant);
                        double ox = (serverLevel.random.nextDouble() - 0.5) * 2.5;
                        double oz = (serverLevel.random.nextDouble() - 0.5) * 2.5;
                        baby.moveTo(scorpionParent.getX() + ox, scorpionParent.getY(), scorpionParent.getZ() + oz,
                                serverLevel.random.nextFloat() * 360f, 0f);
                        baby.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(baby.blockPosition()),
                                MobSpawnType.MOB_SUMMONED, null);
                        baby.setParent(scorpionParent);
                        baby.setRideYaw(serverLevel.random.nextFloat() * 360f);
                        baby.startRiding(scorpionParent, false);
                    }
                }
            }
        }

        if (event.getEntity() instanceof GoblinEntity goblin
                && !event.isSpawnCancelled()
                && !goblin.isPassenger()
                && serverLevel.getGameRules().getBoolean(GameRuleRegistry.ALLOW_SPAWN_WILD_WOLF)
                && serverLevel.random.nextInt(jockeyChance(type)) == 0) {

            WildWolfEntity wolf = EntityRegistry.WILD_WOLF.get().create(serverLevel);
            if (wolf != null) {
                wolf.moveTo(goblin.getX(), goblin.getY(), goblin.getZ(), goblin.getYRot(), 0f);
                wolf.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(wolf.blockPosition()),
                        MobSpawnType.JOCKEY, null);
                serverLevel.addFreshEntity(wolf);
                goblin.startRiding(wolf, true);
            }
        }
    }

    private static int jockeyChance(MobSpawnType type) {
        return type == MobSpawnType.STRUCTURE ? JOCKEY_CHANCE_STRUCTURE : JOCKEY_CHANCE_NATURAL;
    }


    public static ResourceLocation id(@NotNull String path) {
        return ResourceLocation.fromNamespaceAndPath(FangsClawsMod.MOD_ID, path);
    }

}
