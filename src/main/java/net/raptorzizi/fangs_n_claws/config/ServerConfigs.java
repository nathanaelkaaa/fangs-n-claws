package net.raptorzizi.fangs_n_claws.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ServerConfigs {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue GOBLIN_WEIGHT;
    public static final ModConfigSpec.IntValue OGRE_WEIGHT;
    public static final ModConfigSpec.IntValue CAVE_OGRE_WEIGHT;
    public static final ModConfigSpec.IntValue GOLEM_WEIGHT;
    public static final ModConfigSpec.IntValue OWLBEAR_WEIGHT;
    public static final ModConfigSpec.IntValue SHRIKE_WEIGHT;
    public static final ModConfigSpec.IntValue SILVER_SKELETON_WEIGHT;
    public static final ModConfigSpec.IntValue EVIL_BAT_WEIGHT;
    public static final ModConfigSpec.IntValue GHOST_WEIGHT;
    public static final ModConfigSpec.IntValue GHOST_NETHER_WEIGHT;
    public static final ModConfigSpec.IntValue WEREWOLF_WEIGHT;
    public static final ModConfigSpec.IntValue DART_GOBLIN_WEIGHT;
    public static final ModConfigSpec.IntValue IMP_WEIGHT;
    public static final ModConfigSpec.IntValue HELL_OGRE_WEIGHT;
    public static final ModConfigSpec.IntValue SCORPION_WEIGHT;
    public static final ModConfigSpec.IntValue ICE_GOLEM_WEIGHT;
    public static final ModConfigSpec.IntValue FIRE_GHOST_WEIGHT;
    public static final ModConfigSpec.IntValue FIRE_GHOST_NETHER_WEIGHT;
    public static final ModConfigSpec.IntValue DESERT_SCORPION_WEIGHT;
    public static final ModConfigSpec.IntValue FROST_SCORPION_WEIGHT;
    public static final ModConfigSpec.IntValue NETHER_SCORPION_WEIGHT;
    public static final ModConfigSpec.IntValue HORSE_BAT_WEIGHT;
    public static final ModConfigSpec.IntValue NIGHTMARE_HORSE_WEIGHT;
    public static final ModConfigSpec.IntValue WILD_WOLF_WEIGHT;
    public static final ModConfigSpec.IntValue HYENA_WEIGHT;
    public static final ModConfigSpec.IntValue RAT_WEIGHT;
    public static final ModConfigSpec.IntValue CARNIVOROUS_PLANT_WEIGHT;
    public static final ModConfigSpec.IntValue WATCHER_WEIGHT;
    public static final ModConfigSpec.IntValue END_BEETLE_WEIGHT;
    public static final ModConfigSpec.IntValue CHIMERA_WEIGHT;
    public static final ModConfigSpec.IntValue SOUL_CHIMERA_WEIGHT;
    public static final ModConfigSpec.IntValue FIRE_SKULL_WEIGHT;
    public static final ModConfigSpec.IntValue FIRE_SKULL_NETHER_WEIGHT;
    public static final ModConfigSpec.IntValue ACID_SKULL_WEIGHT;
    public static final ModConfigSpec.IntValue ENT_WEIGHT;
    public static final ModConfigSpec.IntValue BIRCH_ENT_WEIGHT;
    public static final ModConfigSpec.IntValue SKELETON_HORSE_WEIGHT;
    public static final ModConfigSpec.IntValue ZOMBIE_HORSE_WEIGHT;

    static {
        BUILDER.comment("Fangs 'n Claws — Server Configuration").push("spawn_weights");
        BUILDER.comment("Spawn weight for each mob. Set to 0 to disable natural spawning.");

        GOBLIN_WEIGHT          = BUILDER.comment("Goblin (overworld, any biome) — default: 20")
                                        .translation("fangs_n_claws.configuration.spawn_weights.goblin")
                                        .defineInRange("goblin",          20, 0, 500);
        OGRE_WEIGHT            = BUILDER.comment("Ogre (overworld, any biome) — default: 15")
                                        .translation("fangs_n_claws.configuration.spawn_weights.ogre")
                                        .defineInRange("ogre",            15, 0, 500);
        CAVE_OGRE_WEIGHT       = BUILDER.comment("Cave Ogre (caves only) — default: 15")
                                        .translation("fangs_n_claws.configuration.spawn_weights.cave_ogre")
                                        .defineInRange("cave_ogre",       15, 0, 500);
        GOLEM_WEIGHT           = BUILDER.comment("Big Golem (plains only) — default: 5")
                                        .translation("fangs_n_claws.configuration.spawn_weights.golem")
                                        .defineInRange("golem",            5, 0, 500);
        OWLBEAR_WEIGHT         = BUILDER.comment("Owlbear (forest + taiga) — default: 8")
                                        .translation("fangs_n_claws.configuration.spawn_weights.owlbear")
                                        .defineInRange("owlbear",          8, 0, 500);
        SHRIKE_WEIGHT          = BUILDER.comment("Shrike (snowy forest + snowy taiga) — default: 5")
                                        .translation("fangs_n_claws.configuration.spawn_weights.shrike")
                                        .defineInRange("shrike",           5, 0, 500);
        SILVER_SKELETON_WEIGHT = BUILDER.comment("Silver Skeleton (overworld) — default: 20ckGobl")
                                        .translation("fangs_n_claws.configuration.spawn_weights.silver_skeleton")
                                        .defineInRange("silver_skeleton", 20, 0, 500);
        EVIL_BAT_WEIGHT        = BUILDER.comment("Evil Bat (overworld) — default: 20")
                                        .translation("fangs_n_claws.configuration.spawn_weights.evil_bat")
                                        .defineInRange("evil_bat",        20, 0, 500);
        GHOST_WEIGHT           = BUILDER.comment("Ghost (overworld) — default: 25")
                                        .translation("fangs_n_claws.configuration.spawn_weights.ghost")
                                        .defineInRange("ghost",           25, 0, 500);
        GHOST_NETHER_WEIGHT    = BUILDER.comment("Ghost (Soul Sand Valley) — default: 15")
                                        .translation("fangs_n_claws.configuration.spawn_weights.ghost_nether")
                                        .defineInRange("ghost_nether",    15, 0, 500);
        WEREWOLF_WEIGHT        = BUILDER.comment("Werewolf (overworld) — default: 25")
                                        .translation("fangs_n_claws.configuration.spawn_weights.werewolf")
                                        .defineInRange("werewolf",        25, 0, 500);
        DART_GOBLIN_WEIGHT     = BUILDER.comment("Dart Goblin (overworld, any biome) — default: 5")
                                        .translation("fangs_n_claws.configuration.spawn_weights.dart_goblin")
                                        .defineInRange("dart_goblin",     5, 0, 500);
        IMP_WEIGHT             = BUILDER.comment("Imp (Crimson Forest + Nether Wastes) — default: 10")
                                        .translation("fangs_n_claws.configuration.spawn_weights.imp")
                                        .defineInRange("imp",             10, 0, 500);
        HELL_OGRE_WEIGHT       = BUILDER.comment("Hell Ogre (nether, all biomes) — default: 10")
                                        .translation("fangs_n_claws.configuration.spawn_weights.hell_ogre")
                                        .defineInRange("hell_ogre",        6, 0, 500);
        SCORPION_WEIGHT        = BUILDER.comment("Scorpion (overworld, any biome) — default: 25")
                                        .translation("fangs_n_claws.configuration.spawn_weights.scorpion")
                                        .defineInRange("scorpion",        25, 0, 500);
        ICE_GOLEM_WEIGHT       = BUILDER.comment("Ice Golem (snowy biomes) — default: 5")
                                        .translation("fangs_n_claws.configuration.spawn_weights.ice_golem")
                                        .defineInRange("ice_golem",        5, 0, 500);
        FIRE_GHOST_WEIGHT      = BUILDER.comment("Fire Ghost (overworld, rare) — default: 10")
                                        .translation("fangs_n_claws.configuration.spawn_weights.fire_ghost")
                                        .defineInRange("fire_ghost",        10, 0, 500);
        FIRE_GHOST_NETHER_WEIGHT = BUILDER.comment("Fire Ghost (Crimson Forest + Nether Wastes) — default: 12")
                                        .translation("fangs_n_claws.configuration.spawn_weights.fire_ghost_nether")
                                        .defineInRange("fire_ghost_nether", 12, 0, 500);
        DESERT_SCORPION_WEIGHT   = BUILDER.comment("Desert Scorpion (desert, daytime) — default: 20")
                                        .translation("fangs_n_claws.configuration.spawn_weights.desert_scorpion")
                                        .defineInRange("desert_scorpion",   20, 0, 500);
        FROST_SCORPION_WEIGHT    = BUILDER.comment("Frost Scorpion (snowy biomes) — default: 15")
                                        .translation("fangs_n_claws.configuration.spawn_weights.frost_scorpion")
                                        .defineInRange("frost_scorpion",    15, 0, 500);
        NETHER_SCORPION_WEIGHT   = BUILDER.comment("Nether Scorpion (Crimson Forest + Nether Wastes) — default: 15")
                                        .translation("fangs_n_claws.configuration.spawn_weights.nether_scorpion")
                                        .defineInRange("nether_scorpion",   15, 0, 500);
        HORSE_BAT_WEIGHT         = BUILDER.comment("Horse Bat (overworld) — default: 3")
                                        .translation("fangs_n_claws.configuration.spawn_weights.horse_bat")
                                        .defineInRange("horse_bat",          3, 0, 500);
        NIGHTMARE_HORSE_WEIGHT   = BUILDER.comment("Nightmare Horse (Nether) — default: 8")
                                        .translation("fangs_n_claws.configuration.spawn_weights.nightmare_horse")
                                        .defineInRange("nightmare_horse",     8, 0, 500);
        SKELETON_HORSE_WEIGHT    = BUILDER.comment("Skeleton Horse (overworld, night) — default: 3")
                                        .translation("fangs_n_claws.configuration.spawn_weights.skeleton_horse")
                                        .defineInRange("skeleton_horse",     3, 0, 500);
        ZOMBIE_HORSE_WEIGHT      = BUILDER.comment("Zombie Horse (overworld, night) — default: 3")
                                        .translation("fangs_n_claws.configuration.spawn_weights.zombie_horse")
                                        .defineInRange("zombie_horse",       3, 0, 500);
        WILD_WOLF_WEIGHT         = BUILDER.comment("Wild Wolf (overworld) — default: 8 (vanilla wolf weight)")
                                        .translation("fangs_n_claws.configuration.spawn_weights.wild_wolf")
                                        .defineInRange("wild_wolf",          8, 0, 500);
        HYENA_WEIGHT             = BUILDER.comment("Hyena (desert, savanna, badlands, surface only) — default: 20")
                                        .translation("fangs_n_claws.configuration.spawn_weights.hyena")
                                        .defineInRange("hyena",             20, 0, 500);
        RAT_WEIGHT               = BUILDER.comment("Rat (overworld, dark places without skylight) — default: 10")
                                        .translation("fangs_n_claws.configuration.spawn_weights.rat")
                                        .defineInRange("rat",               10, 0, 500);
        WATCHER_WEIGHT           = BUILDER.comment("Watcher (End outer islands, very rare: 1 in 10 spawn attempts pass, never two within 96 blocks) — default: 2")
                                        .translation("fangs_n_claws.configuration.spawn_weights.watcher")
                                        .defineInRange("watcher",           2, 0, 500);
        END_BEETLE_WEIGHT        = BUILDER.comment("End Beetle (End vermicite caves) — default: 10")
                                        .translation("fangs_n_claws.configuration.spawn_weights.end_beetle")
                                        .defineInRange("end_beetle",        10, 0, 500);
        CHIMERA_WEIGHT           = BUILDER.comment("Chimera (warped forest, rare: 1 in 5 spawn attempts pass, never two within 96 blocks) — default: 2")
                                        .translation("fangs_n_claws.configuration.spawn_weights.chimera")
                                        .defineInRange("chimera", 2, 0, 500);
        SOUL_CHIMERA_WEIGHT      = BUILDER.comment("Soul Chimera (soul sand valley, rare: 1 in 5 spawn attempts pass, never two within 96 blocks) — default: 5")
                                        .translation("fangs_n_claws.configuration.spawn_weights.soul_chimera")
                                        .defineInRange("soul_chimera", 5, 0, 500);
        CARNIVOROUS_PLANT_WEIGHT = BUILDER.comment("Carnivorous Plant (jungle) — default: 20")
                                        .translation("fangs_n_claws.configuration.spawn_weights.carnivorous_plant")
                                        .defineInRange("carnivorous_plant", 20, 0, 500);
        FIRE_SKULL_WEIGHT        = BUILDER.comment("Fire Skull (overworld, above lava) — default: 12")
                                        .translation("fangs_n_claws.configuration.spawn_weights.fire_skull")
                                        .defineInRange("fire_skull",        12, 0, 500);
        FIRE_SKULL_NETHER_WEIGHT = BUILDER.comment("Fire Skull (nether, above lava) — default: 4, lower on purpose since lava is everywhere there")
                                        .translation("fangs_n_claws.configuration.spawn_weights.fire_skull_nether")
                                        .defineInRange("fire_skull_nether",  4, 0, 500);
        ACID_SKULL_WEIGHT        = BUILDER.comment("Acid Skull (swamps) — default: 15")
                                        .translation("fangs_n_claws.configuration.spawn_weights.acid_skull")
                                        .defineInRange("acid_skull",         8, 0, 500);
        ENT_WEIGHT               = BUILDER.comment("Ent (forests, creature category) - default: 8")
                                        .translation("fangs_n_claws.configuration.spawn_weights.ent")
                                        .defineInRange("ent",                8, 0, 500);
        BIRCH_ENT_WEIGHT         = BUILDER.comment("Birch Ent (birch and mixed forests, creature category) - default: 8")
                                        .translation("fangs_n_claws.configuration.spawn_weights.birch_ent")
                                        .defineInRange("birch_ent",          8, 0, 500);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}