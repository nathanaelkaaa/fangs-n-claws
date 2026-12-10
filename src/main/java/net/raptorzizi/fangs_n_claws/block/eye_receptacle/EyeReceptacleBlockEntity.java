package net.raptorzizi.fangs_n_claws.block.eye_receptacle;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.raptorzizi.fangs_n_claws.registries.BlockEntityRegistry;
import org.jetbrains.annotations.Nullable;

public class EyeReceptacleBlockEntity extends BlockEntity {

    // Ranges
    public static final double TRACK_RANGE = 26.0;
    public static final double BLIND_RANGE = 10.0;

    // Eye geometry (blocks)
    public static final double EYE_CENTER_Y = 11.5 / 16.0;
    private static final double EYE_MIN = 3.5 / 16.0;
    private static final double EYE_MAX = 12.5 / 16.0;
    private static final double EYE_BOTTOM = 7.0 / 16.0;

    // Timing
    private static final int SCAN_INTERVAL = 2;
    private static final int BLIND_INTERVAL = 20;
    private static final int BLIND_DURATION = 60;

    // Client rotation (degrees per tick)
    private static final float MAX_TURN_PER_TICK = 18.0F;

    private float yaw;
    private float pitch;
    private float prevYaw;
    private float prevPitch;

    public EyeReceptacleBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.EYE_RECEPTACLE.get(), pos, state);
    }

    public float getYaw(float partialTick) {
        return Mth.rotLerp(partialTick, prevYaw, yaw);
    }

    public float getPitch(float partialTick) {
        return Mth.lerp(partialTick, prevPitch, pitch);
    }

    // Tick

    public static void serverTick(Level level, BlockPos pos, BlockState state, EyeReceptacleBlockEntity entity) {
        if (level.getGameTime() % SCAN_INTERVAL != 0) return;

        EyeReceptacleEye eye = state.getValue(EyeReceptacleBlock.EYE);
        Vec3 center = eyeCenter(pos);
        boolean powered = switch (eye) {
            case ENDER_PEARL -> isAnyPlayerLookingAt(level, pos);
            case ENDER_EYE -> findTarget(level, pos, center) != null;
            default -> false;
        };

        if (eye == EyeReceptacleEye.EVIL_EYE && level.getGameTime() % BLIND_INTERVAL == 0
                && level.hasNeighborSignal(pos)) {
            blindTarget(level, pos, center);
        }

        if (state.getValue(EyeReceptacleBlock.POWERED) != powered) {
            level.setBlock(pos, state.setValue(EyeReceptacleBlock.POWERED, powered), Block.UPDATE_ALL);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, EyeReceptacleBlockEntity entity) {
        entity.prevYaw = entity.yaw;
        entity.prevPitch = entity.pitch;
        if (state.getValue(EyeReceptacleBlock.EYE) == EyeReceptacleEye.NONE) return;

        Vec3 center = eyeCenter(pos);
        Player target = findTarget(level, pos, center);
        if (target == null) return;

        Vec3 delta = target.getEyePosition().subtract(center);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float targetYaw = (float) Math.toDegrees(Mth.atan2(delta.x, delta.z));
        float targetPitch = (float) Math.toDegrees(Mth.atan2(-delta.y, horizontal));

        entity.yaw += Mth.clamp(Mth.wrapDegrees(targetYaw - entity.yaw), -MAX_TURN_PER_TICK, MAX_TURN_PER_TICK);
        entity.pitch += Mth.clamp(targetPitch - entity.pitch, -MAX_TURN_PER_TICK, MAX_TURN_PER_TICK);
    }

    // Behaviours

    private static void blindTarget(Level level, BlockPos pos, Vec3 center) {
        Player target = findTarget(level, pos, center);
        if (target == null || target.getEyePosition().distanceToSqr(center) > BLIND_RANGE * BLIND_RANGE) return;

        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_DURATION));
        level.playSound(null, pos, SoundEvents.ENDER_EYE_DEATH, SoundSource.BLOCKS, 0.5F, 0.6F);
    }

    private static boolean isAnyPlayerLookingAt(Level level, BlockPos pos) {
        AABB eyeBox = eyeBox(pos);
        for (Player player : level.players()) {
            if (player.isSpectator() || player.distanceToSqr(eyeCenter(pos)) > TRACK_RANGE * TRACK_RANGE) continue;

            Vec3 start = player.getEyePosition();
            Vec3 end = start.add(player.getViewVector(1.0F).scale(TRACK_RANGE));
            if (eyeBox.clip(start, end).isEmpty()) continue;

            BlockHitResult hit = level.clip(new ClipContext(start, end,
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)
                    && eyeBox.inflate(1.0E-3).contains(hit.getLocation())) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public static Player findTarget(Level level, BlockPos pos, Vec3 center) {
        Player best = null;
        double bestDistance = TRACK_RANGE * TRACK_RANGE;
        for (Player player : level.players()) {
            if (player.isSpectator() || player.isInvisible()) continue;

            Vec3 target = player.getEyePosition();
            double distance = target.distanceToSqr(center);
            if (distance > bestDistance || !canSee(level, pos, center, target)) continue;

            best = player;
            bestDistance = distance;
        }
        return best;
    }

    private static boolean canSee(Level level, BlockPos pos, Vec3 center, Vec3 target) {
        Vec3 exit = new AABB(pos).clip(target, center).orElse(null);
        if (exit == null) return true;

        Vec3 start = exit.add(target.subtract(center).normalize().scale(1.0E-3));
        HitResult hit = level.clip(new ClipContext(start, target,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS;
    }

    public static Vec3 eyeCenter(BlockPos pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY() + EYE_CENTER_Y, pos.getZ() + 0.5);
    }

    private static AABB eyeBox(BlockPos pos) {
        return new AABB(pos.getX() + EYE_MIN, pos.getY() + EYE_BOTTOM, pos.getZ() + EYE_MIN,
                pos.getX() + EYE_MAX, pos.getY() + 1.0, pos.getZ() + EYE_MAX);
    }
}
