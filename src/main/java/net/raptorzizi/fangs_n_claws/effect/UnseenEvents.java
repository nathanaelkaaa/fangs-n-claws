package net.raptorzizi.fangs_n_claws.effect;

import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.EnderManAngerEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID)
public final class UnseenEvents {

    private UnseenEvents() { }

    @SubscribeEvent
    public static void onEnderManAnger(EnderManAngerEvent event) {
        if (event.getPlayer().hasEffect(MobEffectsRegistry.UNSEEN)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Mob mob && event.getNewAboutToBeSetTarget() != null
                && UnseenEffect.ignores(mob, event.getNewAboutToBeSetTarget(), MobEffectsRegistry.UNSEEN)) {
            event.setCanceled(true);
        }
    }
}
