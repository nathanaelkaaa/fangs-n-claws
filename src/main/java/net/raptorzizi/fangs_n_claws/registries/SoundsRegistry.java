package net.raptorzizi.fangs_n_claws.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;

import java.util.function.Supplier;

public class SoundsRegistry {

    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, FangsClawsMod.MOD_ID);

    public static final Supplier<SoundEvent> CHARGE_STEP =
            register("generic.charge_step");
    public static final Supplier<SoundEvent> HEAVY_IMPACT =
            register("generic.heavy_impact");
    public static final Supplier<SoundEvent> ROCK_IMPACT =
            register("generic.rock_impact");
    public static final Supplier<SoundEvent> BACKSTAB_IMPACT =
            register("generic.backstab_impact");

    public static final Supplier<SoundEvent> HELL_OGRE_FIRE_BREATH =
            register("hell_ogre.fire_breath");

    public static final Supplier<SoundEvent> OGRE_ROAR =
            register("ogre.roar");

    public static final Supplier<SoundEvent> OGRE_AMBIENT =
            register("ogre.ambient");
    public static final Supplier<SoundEvent> OGRE_HURT =
            register("ogre.hurt");
    public static final Supplier<SoundEvent> OGRE_DEATH =
            register("ogre.death");

    public static final Supplier<SoundEvent> OWLBEAR_HOWL =
            register("owlbear.howl");
    public static final Supplier<SoundEvent> OWLBEAR_HURT =
            register("owlbear.hurt");
    public static final Supplier<SoundEvent> OWLBEAR_DEATH =
            register("owlbear.death");
    public static final Supplier<SoundEvent> OWLBEAR_FLAP =
            register("owlbear.flap");
    public static final Supplier<SoundEvent> OWLBEAR_SLASH =
            register("owlbear.slash");

    public static final Supplier<SoundEvent> BABY_OWLBEAR_HURT =
            register("baby.owlbear.hurt");
    public static final Supplier<SoundEvent> BABY_OWLBEAR_DEATH =
            register("baby.owlbear.death");

    public static final Supplier<SoundEvent> BLOWGUN_SHOOT =
            register("blowgun.shoot");
    public static final Supplier<SoundEvent> DART_HIT =
            register("dart.hit");

    public static final Supplier<SoundEvent> SCORPION_DEATH =
            register("scorpion.death");
    public static final Supplier<SoundEvent> SCORPION_HURT =
            register("scorpion.hurt");
    public static final Supplier<SoundEvent> SCORPION_STINGER =
            register("scorpion.stinger");
    public static final Supplier<SoundEvent> SCORPION_CLAW1 =
            register("scorpion.claw1");
    public static final Supplier<SoundEvent> SCORPION_CLAW2 =
            register("scorpion.claw2");

    public static final Supplier<SoundEvent> GOBLIN_AMBIENT =
            register("goblin.ambient");
    public static final Supplier<SoundEvent> GOBLIN_HURT =
            register("goblin.hurt");
    public static final Supplier<SoundEvent> GOBLIN_DEATH =
            register("goblin.death");
    public static final Supplier<SoundEvent> GOBLIN_CELEBRATE =
            register("goblin.celebrate");

    public static final Supplier<SoundEvent> GOLEM_AMBIENT =
            register("golem.ambient");
    public static final Supplier<SoundEvent> GOLEM_HURT =
            register("golem.hurt");
    public static final Supplier<SoundEvent> GOLEM_DEATH =
            register("golem.death");

    public static final Supplier<SoundEvent> WEREWOLF_AMBIENT =
            register("werewolf.ambient");
    public static final Supplier<SoundEvent> WEREWOLF_HOWL =
            register("werewolf.howl");
    public static final Supplier<SoundEvent> WEREWOLF_BITE =
            register("werewolf.bite");
    public static final Supplier<SoundEvent> WEREWOLF_HURT =
            register("werewolf.hurt");
    public static final Supplier<SoundEvent> WEREWOLF_DEATH =
            register("werewolf.death");

    public static final Supplier<SoundEvent> HYENA_AMBIENT =
            register("hyena.ambient");
    public static final Supplier<SoundEvent> HYENA_HURT =
            register("hyena.hurt");
    public static final Supplier<SoundEvent> HYENA_DEATH =
            register("hyena.death");

    public static final Supplier<SoundEvent> WILD_WOLF_GROWL =
            register("wild_wolf.growl");
    public static final Supplier<SoundEvent> WILD_WOLF_HOWL =
            register("wild_wolf.howl");
    public static final Supplier<SoundEvent> WILD_WOLF_HURT =
            register("wild_wolf.hurt");
    public static final Supplier<SoundEvent> WILD_WOLF_DEATH =
            register("wild_wolf.death");

    public static final Supplier<SoundEvent> CARNIVOROUS_PLANT_OPEN =
            register("carnivorous_plant.open");
    public static final Supplier<SoundEvent> CARNIVOROUS_PLANT_CLOSE =
            register("carnivorous_plant.close");
    public static final Supplier<SoundEvent> CARNIVOROUS_PLANT_BITE =
            register("carnivorous_plant.bite");

    public static final Supplier<SoundEvent> MIMIC_OPEN =
            register("mimic.open");
    public static final Supplier<SoundEvent> MIMIC_DEATH =
            register("mimic.death");

    public static final Supplier<SoundEvent> PURPLE_WORM_AMBIENT =
            register("purple_worm.ambient");
    public static final Supplier<SoundEvent> ENT_AMBIENT =
            register("ent.ambient");
    public static final Supplier<SoundEvent> ENT_HURT =
            register("ent.hurt");
    public static final Supplier<SoundEvent> ENT_DEATH =
            register("ent.death");
    public static final Supplier<SoundEvent> ENT_WAKE_UP =
            register("ent.wake_up");
    public static final Supplier<SoundEvent> ENT_ATTACK_DIG =
            register("ent.attack_dig");
    public static final Supplier<SoundEvent> PURPLE_GRUB_AMBIENT =
            register("purple_grub.ambient");
    public static final Supplier<SoundEvent> PURPLE_GRUB_HURT =
            register("purple_grub.hurt");
    public static final Supplier<SoundEvent> PURPLE_GRUB_DEATH =
            register("purple_grub.death");
    public static final Supplier<SoundEvent> PURPLE_GRUB_SPLIT =
            register("purple_grub.split");
    public static final Supplier<SoundEvent> CHIMERA_AMBIENT =
            register("chimera.ambient");
    public static final Supplier<SoundEvent> CHIMERA_HURT =
            register("chimera.hurt");
    public static final Supplier<SoundEvent> CHIMERA_DEATH =
            register("chimera.death");
    public static final Supplier<SoundEvent> CHIMERA_SLEEP =
            register("chimera.sleep");
    public static final Supplier<SoundEvent> CHIMERA_HORN =
            register("chimera.horn");
    public static final Supplier<SoundEvent> CHIMERA_SNAKE_BITE =
            register("chimera.snake_bite");
    public static final Supplier<SoundEvent> CHIMERA_FIRE_BALL =
            register("chimera.fire_ball");
    public static final Supplier<SoundEvent> CHIMERA_SOUL_FIRE_BALL =
            register("chimera.soul_fire_ball");

    public static final Supplier<SoundEvent> END_BEETLE_AMBIENT =
            register("end_beetle.ambient");
    public static final Supplier<SoundEvent> END_BEETLE_HURT =
            register("end_beetle.hurt");
    public static final Supplier<SoundEvent> END_BEETLE_DEATH =
            register("end_beetle.death");
    public static final Supplier<SoundEvent> END_BEETLE_STEP =
            register("end_beetle.step");

    public static final Supplier<SoundEvent> MINOTAUR_AMBIENT =
            register("minotaur.ambient");
    public static final Supplier<SoundEvent> MINOTAUR_HURT =
            register("minotaur.hurt");
    public static final Supplier<SoundEvent> MINOTAUR_DEATH =
            register("minotaur.death");
    public static final Supplier<SoundEvent> MINOTAUR_WALL_IMPACT =
            register("minotaur.wall_impact");
    public static final Supplier<SoundEvent> RAT_AMBIENT =
            register("rat.ambient");
    public static final Supplier<SoundEvent> RAT_HURT =
            register("rat.hurt");
    public static final Supplier<SoundEvent> RAT_DEATH =
            register("rat.death");

    public static final Supplier<SoundEvent> WATCHER_AMBIENT =
            register("watcher.ambient");
    public static final Supplier<SoundEvent> WATCHER_HURT =
            register("watcher.hurt");
    public static final Supplier<SoundEvent> WATCHER_DEATH =
            register("watcher.death");
    public static final Supplier<SoundEvent> WATCHER_STARE =
            register("watcher.stare");
    public static final Supplier<SoundEvent> WATCHER_LINK =
            register("watcher.link");

    public static final Supplier<SoundEvent> PURPLE_GRUB_BITE =
            register("purple_grub.bite");
    public static final Supplier<SoundEvent> PURPLE_SERAPH_FLY =
            register("purple_seraph.fly");
    public static final Supplier<SoundEvent> PURPLE_SERAPH_ACID_BEAM =
            register("purple_seraph.acid_beam");

    public static final Supplier<SoundEvent> PURPLE_WORM_HURT =
            register("purple_worm.hurt");
    public static final Supplier<SoundEvent> PURPLE_WORM_DEATH =
            register("purple_worm.death");
    public static final Supplier<SoundEvent> PURPLE_WORM_CLAW =
            register("purple_worm.claw");
    public static final Supplier<SoundEvent> PURPLE_WORM_BITE =
            register("purple_worm.bite");
    public static final Supplier<SoundEvent> PURPLE_WORM_SPLIT =
            register("purple_worm.split");
    public static final Supplier<SoundEvent> PURPLE_WORM_SPLIT_VOLLEY =
            register("purple_worm.split_volley");
    public static final Supplier<SoundEvent> PURPLE_WORM_BREATH =
            register("purple_worm.breath");
    public static final Supplier<SoundEvent> PURPLE_WORM_ACID_SPLASH =
            register("purple_worm.acid_splash");
    public static final Supplier<SoundEvent> PURPLE_WORM_ACID_PUDDLE =
            register("purple_worm.acid_puddle");
    public static final Supplier<SoundEvent> PURPLE_WORM_EMERGE =
            register("purple_worm.emerge");
    public static final Supplier<SoundEvent> PURPLE_WORM_HIDE =
            register("purple_worm.hide");
    public static final Supplier<SoundEvent> PURPLE_WORM_ARM_EMERGE =
            register("purple_worm.arm_emerge");
    public static final Supplier<SoundEvent> PURPLE_WORM_ARM_DIG =
            register("purple_worm.arm_dig");

    public static final Supplier<SoundEvent> GRAPPLING_CLAW_FIRE =
            register("grappling_claw.fire");
    public static final Supplier<SoundEvent> GRAPPLING_CLAW_RETRIEVE =
            register("grappling_claw.retrieve");

    private static Supplier<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(FangsClawsMod.id(name)));
    }

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
