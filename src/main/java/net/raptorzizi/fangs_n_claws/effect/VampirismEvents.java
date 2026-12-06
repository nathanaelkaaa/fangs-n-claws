package net.raptorzizi.fangs_n_claws.effect;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.entity.werevillager.WerevillagerEntity;
import net.raptorzizi.fangs_n_claws.entity.werewolf.WerewolfEntity;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID)
public final class VampirismEvents {

    // Vampirism
    private static final float LIFESTEAL_FACTOR = 0.5F;
    // Food points per health point drained (half)
    private static final float LIFESTEAL_FOOD_FACTOR = 0.5F;
    public static final float SILVER_DAMAGE_FACTOR = 1.5F;

    public static final TagKey<EntityType<?>> VAMPIRE_BANE_PROJECTILES =
            TagKey.create(Registries.ENTITY_TYPE, FangsClawsMod.id("vampire_bane"));

    private static boolean bloodHealing;

    private VampirismEvents() { }

    public static boolean isSilverHit(DamageSource source) {
        Entity direct = source.getDirectEntity();
        return direct instanceof LivingEntity attacker && attacker.getMainHandItem().is(WerewolfEntity.WEREWOLF_BANE);
    }

    public static boolean isBaneProjectileHit(DamageSource source) {
        Entity direct = source.getDirectEntity();
        return direct != null && direct.getType().is(VAMPIRE_BANE_PROJECTILES);
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof WerevillagerEntity && (event.getEffectInstance().is(MobEffectsRegistry.VAMPIRISM)
                || event.getEffectInstance().is(MobEffectsRegistry.ETERNAL_VAMPIRISM))) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (VampirismEffect.isVampire(event.getEntity()) && isSilverHit(event.getSource())) {
            event.setAmount(event.getAmount() * SILVER_DAMAGE_FACTOR);
        }
    }

    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (attacker == event.getEntity() || !VampirismEffect.isVampire(attacker)) return;
        if (event.getNewDamage() <= 0.0F) return;
        float drained = event.getNewDamage() * LIFESTEAL_FACTOR;
        healWithBlood(attacker, drained);
        if (attacker instanceof Player player) feedWithBlood(player, drained * LIFESTEAL_FOOD_FACTOR);
    }

    public static void feedWithBlood(Player player, float foodPoints) {
        int whole = (int) foodPoints;
        if (player.getRandom().nextFloat() < foodPoints - whole) whole++;
        if (whole > 0) player.getFoodData().eat(whole, 0.0F);
    }

    public static void healWithBlood(LivingEntity entity, float amount) {
        bloodHealing = true;
        try {
            entity.heal(amount);
        } finally {
            bloodHealing = false;
        }
    }

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (!bloodHealing && VampirismEffect.isVampire(event.getEntity())) event.setCanceled(true);
    }
}
