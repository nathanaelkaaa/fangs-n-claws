package net.raptorzizi.fangs_n_claws.effect;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.raptorzizi.fangs_n_claws.entity.watcher.WatcherEntity;
import org.jetbrains.annotations.NotNull;

public class UnseenEffect extends MobEffect {

    private static final double CALM_RANGE = 64.0;
    private static final int CALM_INTERVAL = 20;

    public UnseenEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x366D67);
    }

    public static boolean ignores(Mob mob, LivingEntity target, Holder<MobEffect> unseen) {
        return isEnderCreature(mob) && target instanceof Player player && player.hasEffect(unseen)
                && mob.getLastHurtByMob() != player;
    }

    public static boolean isEnderCreature(LivingEntity entity) {
        return entity instanceof EnderMan || entity instanceof WatcherEntity;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % CALM_INTERVAL == 0;
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        if (!(entity instanceof Player player) || !(entity.level() instanceof ServerLevel level)) return true;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(CALM_RANGE),
                m -> isEnderCreature(m) && m.getTarget() == player && m.getLastHurtByMob() != player)) {
            if (mob instanceof EnderMan enderman) enderman.stopBeingAngry();
            else mob.setTarget(null);
        }
        return true;
    }
}
