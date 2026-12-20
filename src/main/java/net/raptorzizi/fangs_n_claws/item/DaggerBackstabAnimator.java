package net.raptorzizi.fangs_n_claws.item;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.raptorzizi.fangs_n_claws.registries.DataComponentsRegistry;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID, value = Dist.CLIENT)
public final class DaggerBackstabAnimator {

    private static final float STEP = 1.0F / 4.0F;

    private static final double SCAN_RADIUS = 4.0;

    private static final Map<Key, float[]> PROGRESS = new HashMap<>();

    private record Key(int entityId, InteractionHand hand) { }

    private DaggerBackstabAnimator() { }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            PROGRESS.clear();
            return;
        }
        if (mc.isPaused()) return;
        Set<Key> seen = new HashSet<>();
        for (Player player : mc.level.players()) {
            tickStack(player, InteractionHand.MAIN_HAND, seen);
            tickStack(player, InteractionHand.OFF_HAND, seen);
        }
        PROGRESS.keySet().retainAll(seen);
    }

    private static void tickStack(Player player, InteractionHand hand, Set<Key> seen) {
        ItemStack stack = player.getItemInHand(hand);
        if (!DaggerOffhandAttack.isDagger(stack)) return;
        Key key = new Key(player.getId(), hand);
        seen.add(key);
        float[] progress = PROGRESS.computeIfAbsent(key, k -> new float[2]);
        progress[0] = progress[1];
        progress[1] = isBackstabReady(player, stack)
                ? Math.min(1.0F, progress[1] + STEP)
                : Math.max(0.0F, progress[1] - STEP);
    }

    public static float getProgress(LivingEntity entity, ItemStack stack, float partialTick) {
        float[] progress = PROGRESS.get(new Key(entity.getId(), handOf(entity, stack)));
        if (progress == null) return 0.0F;
        float t = Mth.lerp(partialTick, progress[0], progress[1]);
        return t * t * (3.0F - 2.0F * t);
    }

    private static InteractionHand handOf(LivingEntity entity, ItemStack stack) {
        if (entity.getOffhandItem() == stack) return InteractionHand.OFF_HAND;
        if (entity.getMainHandItem() == stack) return InteractionHand.MAIN_HAND;
        return ItemStack.matches(entity.getOffhandItem(), stack) && !ItemStack.matches(entity.getMainHandItem(), stack)
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    private static boolean isBackstabReady(Player player, ItemStack stack) {
        if (AbilityCooldown.isActive(stack, player.level(), DataComponentsRegistry.BACKSTAB_COOLDOWN)) return false;
        AABB box = player.getBoundingBox().inflate(SCAN_RADIUS);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive())) {
            if (FangDaggerItem.isBackstab(player, target)) return true;
        }
        return false;
    }
}
