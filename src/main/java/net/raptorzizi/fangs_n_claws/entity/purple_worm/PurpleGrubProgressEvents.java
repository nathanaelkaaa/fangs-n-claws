package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;

import java.util.Objects;
import java.util.UUID;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID)
public final class PurpleGrubProgressEvents {

    private static final double CREDIT_RADIUS = 32.0;

    private PurpleGrubProgressEvents() {}

    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0.0F) return;
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof PurpleGrubEntity grub) || !grub.isTamed()) return;
        grub.recordHit(event.getEntity(), isRanged(source, grub));
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        DamageSource source = event.getSource();

        for (PurpleGrubEntity grub : victim.level().getEntitiesOfClass(PurpleGrubEntity.class,
                victim.getBoundingBox().inflate(CREDIT_RADIUS), g -> g.isTamed() && g.isAlive() && g != victim)) {
            if (isAlly(grub, victim)) continue;
            boolean killedByGrub = source.getEntity() == grub;
            grub.creditKill(victim, killedByGrub, killedByGrub && isRanged(source, grub));
        }
    }

    private static boolean isRanged(DamageSource source, PurpleGrubEntity grub) {
        return source.getDirectEntity() != grub;
    }

    private static boolean isAlly(PurpleGrubEntity grub, LivingEntity victim) {
        UUID owner = grub.getOwnerUUID();
        if (owner == null) return false;
        if (owner.equals(victim.getUUID())) return true;
        return victim instanceof OwnableEntity ownable && Objects.equals(owner, ownable.getOwnerUUID());
    }
}
