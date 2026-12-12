package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

final class PurpleSeraphFlight {

    // Flight steering
    public static final double HOVER_HEIGHT = 3.0;
    private static final int GROUND_SCAN_DEPTH = 24;
    private static final double LANDING_MARGIN = 0.5;
    private static final double ALTITUDE_CORRECTION = 0.08;
    private static final double MAX_CLIMB = 0.15;
    private static final float MAX_YAW_STEP = 6.0F;
    private static final double ACCELERATION = 0.05;
    private static final double WOBBLE_AMPLITUDE = 2.0;
    private static final double WOBBLE_FREQUENCY = 0.2;
    private static final double WOBBLE_STRENGTH = 0.003;
    private static final double MAX_WOBBLE_DISTANCE = 100.0;

    // Wander
    private static final int GROUND_WANDER_CHANCE = 30;
    private static final int LONG_FLIGHT_TICKS = 200;
    private static final int LAND_AFTER_TICKS = 50;
    private static final int MIN_FLIGHT_BEFORE_LANDING = 10;
    private static final double ARRIVAL_DISTANCE_SQR = 2.0;

    // Combat
    private static final double COMBAT_SPEED = 0.6;
    private static final float ORBIT_MIN_RADIUS = 7.0F;
    private static final float ORBIT_RADIUS_SPREAD = 4.0F;
    private static final int ORBIT_REPICK_TICKS = 40;
    private static final double ORBIT_ARRIVAL_SQR = 4.0;

    // Owner follow
    private static final double OWNER_HOVER_HEIGHT = 1.5;
    private static final int TELEPORT_ATTEMPTS = 10;

    private PurpleSeraphFlight() { }

    // Movement

    static final class InsectMoveControl extends MoveControl {

        private final PurpleSeraphEntity seraph;

        InsectMoveControl(PurpleSeraphEntity seraph) {
            super(seraph);
            this.seraph = seraph;
        }

        void halt() {
            this.operation = Operation.WAIT;
        }

        @Override
        public void tick() {
            double hoverY = hoverY(seraph);
            if (this.operation != Operation.MOVE_TO) {
                holdAltitude(hoverY);
                return;
            }

            double targetY = this.wantedY < hoverY - LANDING_MARGIN ? this.wantedY : hoverY;
            Vec3 toWanted = new Vec3(this.wantedX - seraph.getX(), targetY - seraph.getY(), this.wantedZ - seraph.getZ());
            double distance = toWanted.length();
            if (distance < seraph.getBoundingBox().getSize()) {
                this.operation = Operation.WAIT;
                seraph.setDeltaMovement(seraph.getDeltaMovement().scale(0.5));
                return;
            }

            float sideAngle = Mth.DEG_TO_RAD * (seraph.yBodyRot + 90.0F);
            double sway = Math.sin(seraph.tickCount * WOBBLE_FREQUENCY) * WOBBLE_AMPLITUDE;
            Vec3 wobble = new Vec3(-sway * Mth.sin(sideAngle), 0.0, sway * Mth.cos(sideAngle))
                    .scale(WOBBLE_STRENGTH * Math.min(distance, MAX_WOBBLE_DISTANCE));
            Vec3 push = toWanted.scale(this.speedModifier * ACCELERATION / distance);
            seraph.setDeltaMovement(seraph.getDeltaMovement().add(wobble).add(push));

            LivingEntity target = seraph.getTarget();
            Vec3 facing = target != null && target.isAlive() ? target.position().subtract(seraph.position()) : toWanted;
            if (!seraph.isBeaming() && facing.horizontalDistanceSqr() > 1.0E-4) {
                float desiredYaw = -(float) (Mth.atan2(facing.x, facing.z) * Mth.RAD_TO_DEG);
                seraph.setYRot(Mth.approachDegrees(seraph.getYRot(), desiredYaw, MAX_YAW_STEP));
                seraph.yBodyRot = seraph.getYRot();
            }
        }

        private void holdAltitude(double hoverY) {
            if (!seraph.isFlying()) return;
            Vec3 motion = seraph.getDeltaMovement();
            double climb = Mth.clamp((hoverY - seraph.getY()) * ALTITUDE_CORRECTION, -MAX_CLIMB, MAX_CLIMB);
            seraph.setDeltaMovement(motion.x, motion.y * 0.5 + climb, motion.z);
        }
    }

    static double hoverY(PurpleSeraphEntity seraph) {
        Level level = seraph.level();
        BlockPos.MutableBlockPos pos = seraph.blockPosition().mutable();
        int floor = Math.max(level.getMinBuildHeight(), pos.getY() - GROUND_SCAN_DEPTH);
        while (pos.getY() > floor && !level.getBlockState(pos).isSolid() && level.getFluidState(pos).isEmpty()) {
            pos.move(0, -1, 0);
        }
        if (pos.getY() <= floor) return seraph.getY();

        double top = level.getFluidState(pos).isEmpty()
                ? pos.getY() + level.getBlockState(pos).getCollisionShape(level, pos).max(Direction.Axis.Y)
                : pos.getY() + 1.0;
        return top + HOVER_HEIGHT;
    }

    static final class DirectNavigation extends GroundPathNavigation {

        private final PurpleSeraphEntity seraph;
        private final double entityHeightOffset;

        DirectNavigation(PurpleSeraphEntity seraph, Level level, double entityHeightOffset) {
            super(seraph, level);
            this.seraph = seraph;
            this.entityHeightOffset = entityHeightOffset;
        }

        @Override
        public void tick() {
            this.tick++;
        }

        @Override
        public boolean moveTo(double x, double y, double z, double speed) {
            seraph.getMoveControl().setWantedPosition(x, y, z, speed);
            return true;
        }

        @Override
        public boolean moveTo(Entity entity, double speed) {
            seraph.getMoveControl().setWantedPosition(entity.getX(), entity.getY() + this.entityHeightOffset,
                    entity.getZ(), speed);
            return true;
        }

        @Override
        public void stop() {
            super.stop();
            if (seraph.getMoveControl() instanceof InsectMoveControl control) control.halt();
        }
    }

    // Positions

    @Nullable
    static Vec3 airPointInView(PurpleSeraphEntity seraph) {
        float radius = 6.0F + seraph.getRandom().nextInt(12);
        float angle = Mth.DEG_TO_RAD * seraph.yBodyRot + (seraph.getRandom().nextFloat() - 0.5F) * 2.0F;
        double x = seraph.getX() - radius * Mth.sin(angle);
        double z = seraph.getZ() + radius * Mth.cos(angle);

        BlockPos ground = groundBelow(seraph.level(), BlockPos.containing(x, seraph.getY(), z));
        Vec3 target = Vec3.atBottomCenterOf(ground.above()).add(0.0, HOVER_HEIGHT, 0.0);
        return isReachable(seraph, target) ? target : null;
    }

    @Nullable
    static Vec3 landingPoint(PurpleSeraphEntity seraph) {
        BlockPos ground = groundBelow(seraph.level(), seraph.blockPosition());
        if (ground.getY() <= seraph.level().getMinBuildHeight()) return null;
        Vec3 target = Vec3.atBottomCenterOf(ground.above());
        return isReachable(seraph, target) ? target : null;
    }

    private static BlockPos groundBelow(Level level, BlockPos start) {
        BlockPos.MutableBlockPos pos = start.mutable();
        while (pos.getY() > level.getMinBuildHeight()
                && !level.getBlockState(pos).isSolid() && level.getFluidState(pos).isEmpty()) {
            pos.move(0, -1, 0);
        }
        return pos.immutable();
    }

    private static boolean isReachable(PurpleSeraphEntity seraph, Vec3 target) {
        if (seraph.distanceToSqr(target) <= 1.0) return false;
        Vec3 eyes = seraph.getEyePosition();
        return seraph.level().clip(new ClipContext(eyes, target, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, seraph)).getType() == HitResult.Type.MISS;
    }

    private static boolean isOverWater(PurpleSeraphEntity seraph) {
        BlockPos ground = groundBelow(seraph.level(), seraph.blockPosition());
        return !seraph.level().getFluidState(ground).isEmpty();
    }

    // Goals

    static final class WanderGoal extends Goal {

        private final PurpleSeraphEntity seraph;
        private boolean flightTarget;
        private Vec3 destination = Vec3.ZERO;

        WanderGoal(PurpleSeraphEntity seraph) {
            this.seraph = seraph;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (seraph.isOrderedToSit() || seraph.isBeaming() || seraph.isPassenger()) return false;
            if (seraph.getTarget() != null && seraph.getTarget().isAlive()) return false;
            if (!seraph.isFlying() && seraph.getRandom().nextInt(GROUND_WANDER_CHANCE) != 0) return false;

            this.flightTarget = seraph.onGround()
                    ? seraph.getRandom().nextBoolean()
                    : seraph.getRandom().nextInt(5) > 0 && seraph.getTimeFlying() < LONG_FLIGHT_TICKS;
            if (isOverWater(seraph)) this.flightTarget = true;

            Vec3 point = pickDestination();
            if (point == null) return false;
            this.destination = point;
            return true;
        }

        @Nullable
        private Vec3 pickDestination() {
            if (!this.flightTarget) return LandRandomPos.getPos(seraph, 10, 7);
            return seraph.getTimeFlying() >= LAND_AFTER_TICKS && !isOverWater(seraph)
                    ? landingPoint(seraph)
                    : airPointInView(seraph);
        }

        @Override
        public boolean canContinueToUse() {
            if (seraph.isOrderedToSit() || seraph.isBeaming()) return false;
            return this.flightTarget
                    ? seraph.isFlying() && seraph.distanceToSqr(this.destination) > ARRIVAL_DISTANCE_SQR
                    : !seraph.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (this.flightTarget) seraph.setFlying(true);
            steer();
        }

        @Override
        public void tick() {
            steer();
            if (seraph.isFlying() && seraph.onGround()
                    && (!this.flightTarget || seraph.getTimeFlying() > MIN_FLIGHT_BEFORE_LANDING)) {
                seraph.setFlying(false);
            }
        }

        private void steer() {
            if (this.flightTarget) {
                seraph.getMoveControl().setWantedPosition(destination.x, destination.y, destination.z, 1.0);
            } else {
                seraph.getNavigation().moveTo(destination.x, destination.y, destination.z, 1.0);
            }
        }

        @Override
        public void stop() {
            seraph.getNavigation().stop();
        }
    }

    static final class CombatGoal extends Goal {

        private final PurpleSeraphEntity seraph;
        private final int spitInterval;
        private final float spitRange;
        @Nullable
        private Vec3 orbitPoint;
        private int repickTicks;
        private int spitCooldown;

        CombatGoal(PurpleSeraphEntity seraph, int spitInterval, float spitRange) {
            this.seraph = seraph;
            this.spitInterval = spitInterval;
            this.spitRange = spitRange;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = seraph.getTarget();
            return target != null && target.isAlive() && !seraph.isOrderedToSit() && !seraph.isBeaming();
        }

        @Override
        public void start() {
            this.orbitPoint = null;
            this.spitCooldown = this.spitInterval / 2;
            seraph.setFlying(true);
        }

        @Override
        public void stop() {
            this.orbitPoint = null;
            seraph.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = seraph.getTarget();
            if (target == null) return;
            seraph.getLookControl().setLookAt(target, 30.0F, 30.0F);

            if (this.orbitPoint == null || --this.repickTicks <= 0
                    || seraph.distanceToSqr(this.orbitPoint) < ORBIT_ARRIVAL_SQR) {
                this.orbitPoint = pickOrbitPoint(target);
                this.repickTicks = ORBIT_REPICK_TICKS;
            }
            Vec3 destination = this.orbitPoint != null ? this.orbitPoint : target.position();
            seraph.getMoveControl().setWantedPosition(destination.x, destination.y, destination.z, COMBAT_SPEED);

            if (--this.spitCooldown <= 0 && seraph.distanceToSqr(target) <= spitRange * spitRange
                    && seraph.getSensing().hasLineOfSight(target)) {
                seraph.performRangedAttack(target, 1.0F);
                this.spitCooldown = this.spitInterval;
            }
        }

        @Nullable
        private Vec3 pickOrbitPoint(LivingEntity target) {
            float radius = ORBIT_MIN_RADIUS + seraph.getRandom().nextFloat() * ORBIT_RADIUS_SPREAD;
            float angle = seraph.getRandom().nextFloat() * Mth.TWO_PI;
            Vec3 point = new Vec3(target.getX() + radius * Mth.cos(angle), target.getY() + HOVER_HEIGHT,
                    target.getZ() + radius * Mth.sin(angle));
            return isReachable(seraph, point) ? point : null;
        }
    }

    static final class FollowOwnerGoal extends Goal {

        private final PurpleSeraphEntity seraph;
        private final float startDistance;
        private final float stopDistance;
        private final float teleportDistance;
        @Nullable
        private LivingEntity owner;

        FollowOwnerGoal(PurpleSeraphEntity seraph, float startDistance, float stopDistance, float teleportDistance) {
            this.seraph = seraph;
            this.startDistance = startDistance;
            this.stopDistance = stopDistance;
            this.teleportDistance = teleportDistance;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!seraph.isTamed() || seraph.isOrderedToSit()) return false;
            LivingEntity candidate = seraph.getOwner();
            if (candidate == null || candidate.isSpectator()) return false;
            if (seraph.distanceToSqr(candidate) < startDistance * startDistance) return false;
            this.owner = candidate;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.owner != null && this.owner.isAlive() && seraph.isTamed() && !seraph.isOrderedToSit()
                    && seraph.distanceToSqr(this.owner) > stopDistance * stopDistance;
        }

        @Override
        public void start() {
            seraph.setFlying(true);
        }

        @Override
        public void tick() {
            if (this.owner == null) return;
            seraph.getLookControl().setLookAt(this.owner, 10.0F, seraph.getMaxHeadXRot());

            if (seraph.distanceToSqr(this.owner) >= teleportDistance * teleportDistance) {
                teleportNearOwner(this.owner);
                return;
            }
            seraph.setFlying(true);
            seraph.getMoveControl().setWantedPosition(this.owner.getX(),
                    this.owner.getY() + this.owner.getBbHeight() + OWNER_HOVER_HEIGHT, this.owner.getZ(), 1.2);
        }

        private void teleportNearOwner(LivingEntity owner) {
            for (int attempt = 0; attempt < TELEPORT_ATTEMPTS; attempt++) {
                double x = owner.getX() + seraph.getRandom().nextIntBetweenInclusive(-3, 3);
                double y = owner.getY() + 1 + seraph.getRandom().nextInt(2);
                double z = owner.getZ() + seraph.getRandom().nextIntBetweenInclusive(-3, 3);
                if (seraph.level().noCollision(seraph, seraph.getBoundingBox().move(
                        x - seraph.getX(), y - seraph.getY(), z - seraph.getZ()))) {
                    seraph.moveTo(x, y, z, seraph.getYRot(), seraph.getXRot());
                    seraph.getNavigation().stop();
                    return;
                }
            }
        }

        @Override
        public void stop() {
            this.owner = null;
            seraph.getNavigation().stop();
        }
    }
}
