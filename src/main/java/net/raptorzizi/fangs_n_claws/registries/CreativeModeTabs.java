package net.raptorzizi.fangs_n_claws.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;


public class CreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FangsClawsMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MATERIALS_TAB = CREATIVE_MODE_TAB.register("spellbook_materials",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + FangsClawsMod.MOD_ID + ".creative_tab"))
                    .icon(() -> new ItemStack(ItemsRegistry.SILVER_SWORD.get()))
                    .displayItems((enabledFeatures, entries) -> {

                        //Spawn Egg
                        entries.accept(ItemsRegistry.OGRE_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.CAVE_OGRE_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.HELL_OGRE_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.GOBLIN_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.DART_GOBLIN_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.IMP_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.MINOTAUR_SPAWN_EGG.get());

                        entries.accept(ItemsRegistry.OWLBEAR_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.SHRIKE_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.WILD_WOLF_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.HYENA_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.RAT_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.CHIMERA_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.SOUL_CHIMERA_SPAWN_EGG.get());

                        entries.accept(ItemsRegistry.WEREWOLF_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.WEREVILLAGER_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.VAMPIRE_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.EVIL_BAT_SPAWN_EGG.get());

                        entries.accept(ItemsRegistry.SILVER_SKELETON_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.GHOST_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.FIRE_GHOST_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.FIRE_SKULL_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.ACID_SKULL_SPAWN_EGG.get());

                        entries.accept(ItemsRegistry.HORSE_BAT_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.NIGHTMARE_HORSE_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.SKELETON_HORSE_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.ZOMBIE_HORSE_SPAWN_EGG.get());

                        entries.accept(ItemsRegistry.SCORPION_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.DESERT_SCORPION_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.FROST_SCORPION_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.NETHER_SCORPION_SPAWN_EGG.get());

                        entries.accept(ItemsRegistry.GOLEM_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.ICE_GOLEM_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.ENT_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.BIRCH_ENT_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.CARNIVOROUS_PLANT_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.MIMIC_SPAWN_EGG.get());

                        entries.accept(ItemsRegistry.PURPLE_GRUB_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.PURPLE_HERALD_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.PURPLE_SERAPH_SPAWN_EGG.get());
                        // entries.accept(ItemsRegistry.PURPLE_WORM_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.WATCHER_SPAWN_EGG.get());
                        entries.accept(ItemsRegistry.END_BEETLE_SPAWN_EGG.get());

                        // Mob materials
                        entries.accept(ItemsRegistry.FUR.get());
                        entries.accept(ItemsRegistry.GIANT_FEATHER.get());
                        entries.accept(ItemsRegistry.SNOW_DUVET.get());
                        entries.accept(ItemsRegistry.LONG_FANG.get());
                        entries.accept(ItemsRegistry.HEAVY_CLAW.get());
                        entries.accept(ItemsRegistry.BLACK_HORN.get());
                        entries.accept(ItemsRegistry.CHITIN.get());
                        entries.accept(ItemsRegistry.SCORPION_STING.get());
                        entries.accept(ItemsRegistry.VILE_FAT.get());
                        entries.accept(ItemsRegistry.BLOOD_BOTTLE.get());
                        entries.accept(ItemsRegistry.SPECTRAL_ESSENCE.get());
                        entries.accept(ItemsRegistry.ENDER_TEAR.get());

                        // Food
                        entries.accept(ItemsRegistry.OWLBEAR_MEAT.get());
                        entries.accept(ItemsRegistry.COOKED_OWLBEAR_MEAT.get());
                        entries.accept(ItemsRegistry.RAW_RAT.get());
                        entries.accept(ItemsRegistry.COOKED_RAT.get());
                        entries.accept(ItemsRegistry.RAT_BURGER.get());
                        entries.accept(ItemsRegistry.END_BEETLE_MEAT.get());
                        entries.accept(ItemsRegistry.CHEESE.get());
                        entries.accept(ItemsRegistry.CHEESE_BLOCK.get());

                        // Crafting materials
                        entries.accept(ItemsRegistry.RAW_JADE.get());
                        entries.accept(ItemsRegistry.JADE.get());
                        entries.accept(ItemsRegistry.AMULET_BASE.get());
                        entries.accept(ItemsRegistry.CLAW_HOOK.get());
                        entries.accept(ItemsRegistry.SHRIKE_UPGRADE_SMITHING_TEMPLATE.get());

                        // Weapons
                        entries.accept(ItemsRegistry.SILVER_SWORD.get());
                        entries.accept(ItemsRegistry.FANG_DAGGER.get());
                        entries.accept(ItemsRegistry.CHIMERA_SHIELD.get());
                        entries.accept(ItemsRegistry.FIRE_PITCHFORK.get());
                        entries.accept(ItemsRegistry.HELLFIRE_PITCHFORK.get());
                        entries.accept(ItemsRegistry.BLOWGUN.get());
                        entries.accept(ItemsRegistry.POISONOUS_DART.get());
                        entries.accept(ItemsRegistry.VELOCITY_ARROW.get());

                        // Tools and special items
                        entries.accept(ItemsRegistry.GRAPPLING_CLAW.get());
                        entries.accept(ItemsRegistry.EVIL_EYE.get());
                        entries.accept(ItemsRegistry.TOTEM_OF_FROST.get());
                        entries.accept(ItemsRegistry.BLOOD_COVENANT.get());
                        entries.accept(ItemsRegistry.PURPLE_WORM_PIT_MAP.get());
                        entries.accept(ItemsRegistry.ACID_BUCKET.get());

                        // Mounts
                        entries.accept(ItemsRegistry.STURDY_SADDLE.get());
                        entries.accept(ItemsRegistry.HORSE_BLANKET.get());

                        // Armor
                        entries.accept(ItemsRegistry.FUR_HELMET.get());
                        entries.accept(ItemsRegistry.FUR_CHESTPLATE.get());
                        entries.accept(ItemsRegistry.FUR_LEGGINGS.get());
                        entries.accept(ItemsRegistry.FUR_BOOTS.get());
                        entries.accept(ItemsRegistry.OWL_HELMET.get());
                        entries.accept(ItemsRegistry.OWL_CHESTPLATE.get());
                        entries.accept(ItemsRegistry.OWL_LEGGINGS.get());
                        entries.accept(ItemsRegistry.OWL_BOOTS.get());
                        entries.accept(ItemsRegistry.SHRIKE_HELMET.get());
                        entries.accept(ItemsRegistry.SHRIKE_CHESTPLATE.get());
                        entries.accept(ItemsRegistry.SHRIKE_LEGGINGS.get());
                        entries.accept(ItemsRegistry.SHRIKE_BOOTS.get());
                        entries.accept(ItemsRegistry.SCORPION_HELMET.get());
                        entries.accept(ItemsRegistry.SCORPION_CHESTPLATE.get());
                        entries.accept(ItemsRegistry.SCORPION_LEGGINGS.get());
                        entries.accept(ItemsRegistry.SCORPION_BOOTS.get());

                        // Amulets
                        entries.accept(ItemsRegistry.FANG_AMULET.get());
                        entries.accept(ItemsRegistry.WING_AMULET.get());
                        entries.accept(ItemsRegistry.FIN_AMULET.get());
                        entries.accept(ItemsRegistry.CHITIN_AMULET.get());
                        entries.accept(ItemsRegistry.HOOF_AMULET.get());
                        entries.accept(ItemsRegistry.UNDEAD_AMULET.get());
                        entries.accept(ItemsRegistry.FANG_JADE_AMULET.get());
                        entries.accept(ItemsRegistry.WING_JADE_AMULET.get());
                        entries.accept(ItemsRegistry.FIN_JADE_AMULET.get());
                        entries.accept(ItemsRegistry.CHITIN_JADE_AMULET.get());
                        entries.accept(ItemsRegistry.HOOF_JADE_AMULET.get());
                        entries.accept(ItemsRegistry.UNDEAD_JADE_AMULET.get());

                        // Utility blocks
                        entries.accept(ItemsRegistry.BEAR_TRAP.get());
                        entries.accept(ItemsRegistry.GHOST_BLOCK.get());
                        entries.accept(ItemsRegistry.EYE_RECEPTACLE.get());
                        entries.accept(ItemsRegistry.VILE_LANTERN.get());
                        entries.accept(ItemsRegistry.COFFIN.get());
                        entries.accept(ItemsRegistry.PURPLE_WORM_EGG.get());
                        entries.accept(ItemsRegistry.PURPLE_WORM_SPAWNER.get());

                        // Natural blocks
                        entries.accept(ItemsRegistry.JADE_ORE.get());
                        entries.accept(ItemsRegistry.VERMICITE.get());
                        entries.accept(ItemsRegistry.POINTED_VERMICITE.get());
                        entries.accept(ItemsRegistry.CARNIVOROUS_PLANT_SPROUT.get());
                    })
                    .build());

    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
