package net.raptorzizi.fangs_n_claws.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.registries.DataComponentsRegistry;
import net.raptorzizi.fangs_n_claws.registries.EnchantmentsRegistry;
import org.jetbrains.annotations.Nullable;

public final class ShadowStep {

    public static final int COOLDOWN_TICKS = 160;
    private static final double BASE_RANGE = 4.0;
    private static final double RANGE_PER_LEVEL = 2.0;
    private static final double RANGE_TOLERANCE = 2.0;
    private static final double BEHIND_GAP = 0.6;
    private static final double[] HEIGHT_OFFSETS = {0.0, 0.5, 1.0, -0.5, -1.0};
    private static final double FLOOR_DEPTH = 1.5;

    private ShadowStep() { }

    public static int level(ItemStack stack, Level level) {
        return EnchantmentsRegistry.getLevel(stack, level, EnchantmentsRegistry.SHADOW_STEP);
    }

    public static double range(int enchantLevel) {
        return BASE_RANGE + RANGE_PER_LEVEL * enchantLevel;
    }

    public static ItemStack findReadyDagger(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (DaggerOffhandAttack.isDagger(stack) && level(stack, player.level()) > 0
                    && !BackstabCooldown.isActive(stack, player.level(), DataComponentsRegistry.SHADOW_STEP_COOLDOWN)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    // Server
    public static void performServer(ServerPlayer player, int targetId) {
        if (player.isSpectator() || player.isPassenger()) return;
        ItemStack dagger = findReadyDagger(player);
        if (dagger.isEmpty()) return;
        if (!(player.level().getEntity(targetId) instanceof LivingEntity target) || target == player || !target.isAlive()) return;
        double range = range(level(dagger, player.level())) + RANGE_TOLERANCE;
        if (player.distanceToSqr(target) > range * range || !player.hasLineOfSight(target)) return;

        Vec3 destination = findDestination(player, target);
        if (destination == null) return;

        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        Vec3 toTarget = target.position().subtract(destination);
        float yaw = (float) (Mth.atan2(toTarget.z, toTarget.x) * Mth.RAD_TO_DEG) - 90.0F;
        player.teleportTo(level, destination.x, destination.y, destination.z, yaw, player.getXRot());
        player.resetFallDistance();
        BackstabCooldown.start(dagger, level, COOLDOWN_TICKS, DataComponentsRegistry.SHADOW_STEP_COOLDOWN);

        // Effects
        spawnSmoke(level, origin);
        spawnSmoke(level, destination);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 0.6F);
        level.playSound(null, destination.x, destination.y, destination.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 0.8F);
    }

    @Nullable
    private static Vec3 findDestination(Player player, LivingEntity target) {
        Level level = player.level();
        float yaw = target.getYHeadRot() * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
        double distance = target.getBbWidth() / 2.0 + player.getBbWidth() / 2.0 + BEHIND_GAP;
        Vec3 base = target.position().subtract(forward.scale(distance));
        for (double offset : HEIGHT_OFFSETS) {
            Vec3 position = base.add(0.0, offset, 0.0);
            AABB box = player.getDimensions(Pose.STANDING).makeBoundingBox(position);
            if (!level.noCollision(player, box)) continue;
            if (level.noCollision(player, box.expandTowards(0.0, -FLOOR_DEPTH, 0.0))) continue;
            if (level.getBlockStates(box.expandTowards(0.0, -1.0, 0.0)).anyMatch(state -> state.getFluidState().is(FluidTags.LAVA))) continue;
            return position;
        }
        return null;
    }

    private static void spawnSmoke(ServerLevel level, Vec3 position) {
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, position.x, position.y + 0.8, position.z, 12, 0.3, 0.5, 0.3, 0.01);
    }
}
