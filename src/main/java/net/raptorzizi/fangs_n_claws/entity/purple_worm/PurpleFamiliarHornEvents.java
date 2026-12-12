package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.entity.tame.TamedRules;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID)
public final class PurpleFamiliarHornEvents {

    private static final double COMMAND_RANGE = 32.0;
    private static final double AIM_RANGE = 32.0;
    private static final int LAST_HIT_MEMORY_TICKS = 200;

    private PurpleFamiliarHornEvents() { }

    @SubscribeEvent
    public static void onUseItemStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.getItem().is(Items.GOAT_HORN)) return;

        LivingEntity target = findTarget(player);
        if (target == null) return;

        AABB area = player.getBoundingBox().inflate(COMMAND_RANGE);
        for (PurpleFamiliarEntity familiar : player.level().getEntitiesOfClass(PurpleFamiliarEntity.class, area,
                familiar -> familiar.canHearHorn(player))) {
            if (familiar != target) familiar.onHornCommand(target);
        }
    }

    @Nullable
    private static LivingEntity findTarget(ServerPlayer player) {
        LivingEntity aimed = findAimedEntity(player);
        if (aimed != null) return aimed;

        LivingEntity lastHit = player.getLastHurtMob();
        if (lastHit != null && lastHit.isAlive()
                && player.tickCount - player.getLastHurtMobTimestamp() <= LAST_HIT_MEMORY_TICKS
                && isValidTarget(player, lastHit)) {
            return lastHit;
        }
        return null;
    }

    @Nullable
    private static LivingEntity findAimedEntity(ServerPlayer player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1.0F).scale(AIM_RANGE));

        HitResult blockHit = player.level().clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) end = blockHit.getLocation();

        AABB searchBox = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, start, end, searchBox,
                entity -> entity instanceof LivingEntity living && isValidTarget(player, living),
                start.distanceToSqr(end));
        return entityHit != null ? (LivingEntity) entityHit.getEntity() : null;
    }

    private static boolean isValidTarget(ServerPlayer player, Entity entity) {
        return entity.isAlive() && !entity.isSpectator() && entity.isPickable()
                && !TamedRules.isFriendlyFire(player, entity)
                && !player.getUUID().equals(TamedRules.ownerOf(entity));
    }
}
