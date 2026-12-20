package net.raptorzizi.fangs_n_claws.item.chimera_shield;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.entity.chimera_shield.ChimeraShieldSnakeEntity;
import net.raptorzizi.fangs_n_claws.entity.projectile.ChimeraFireballProjectile;
import net.raptorzizi.fangs_n_claws.registries.ParticlesRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;

import java.util.ArrayList;
import java.util.List;

public enum ChimeraShieldAttack {
    HORN("attack_horn", "goat_horns"),
    FIREBALL("attack_fireball", "fireball"),
    SNAKE_BITE("attack_snake_bite", "snake_bite");

    // Horn
    private static final double HORN_RANGE = 3.0;
    private static final double HORN_MIN_DOT = 0.5;
    private static final float HORN_DAMAGE = 8.0F;
    private static final double HORN_LIFT = 0.9;
    private static final double HORN_PUSH = 1.1;

    // Fireball
    private static final float FIREBALL_DAMAGE = 8.0F;
    private static final float FIREBALL_SPEED = 1.5F;
    private static final double FIREBALL_FORWARD = 0.8;
    private static final double FIREBALL_DROP = 0.3;

    // Snake bite
    private static final double SNAKE_RADIUS = 12.0;

    private final String animation;
    private final ResourceLocation icon;

    ChimeraShieldAttack(String animation, String icon) {
        this.animation = animation;
        this.icon = FangsClawsMod.id("hud/chimera_shield/" + icon);
    }

    public String animation() { return this.animation; }

    public ResourceLocation icon() { return this.icon; }

    public Component displayName() {
        return Component.translatable("item.fangs_n_claws.chimera_shield." + this.animation);
    }

    public static ChimeraShieldAttack byIndex(int index) {
        return values()[Math.floorMod(index, values().length)];
    }

    public ChimeraShieldAttack following() { return byIndex(this.ordinal() + 1); }

    public boolean canStart(Player player) {
        return this != SNAKE_BITE || !findSnakePath(player).isEmpty();
    }

    public boolean perform(ServerLevel level, Player player, boolean offhand) {
        return switch (this) {
            case HORN -> ram(level, player);
            case FIREBALL -> shootFireball(level, player);
            case SNAKE_BITE -> releaseSnake(level, player, offhand);
        };
    }

    public static void playSound(Player player, SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS,
                1.0F, 0.95F + player.getRandom().nextFloat() * 0.1F);
    }

    // Horn

    private static boolean ram(ServerLevel level, Player player) {
        Vec3 forward = Vec3.directionFromRotation(0.0F, player.getYRot());
        level.sendParticles(ParticlesRegistry.HORN_SWEEP.get(), player.getX() + forward.x, player.getY(0.5), player.getZ() + forward.z,
                1, 0.0, 0.0, 0.0, 0.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(HORN_RANGE))) {
            if (target == player || !target.isAlive() || isFriend(player, target)) continue;
            if (target.getBoundingBox().distanceToSqr(player.getEyePosition()) > HORN_RANGE * HORN_RANGE) continue;
            Vec3 offset = target.position().subtract(player.position()).multiply(1.0, 0.0, 1.0);
            if (offset.lengthSqr() > 0.25 && offset.normalize().dot(forward) < HORN_MIN_DOT) continue;
            if (!player.hasLineOfSight(target)) continue;
            if (!target.hurt(level.damageSources().playerAttack(player), HORN_DAMAGE)) continue;

            double strength = 1.0 - Mth.clamp(target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0, 1.0);
            target.setDeltaMovement(forward.x * HORN_PUSH * strength, HORN_LIFT * strength, forward.z * HORN_PUSH * strength);
            target.setOnGround(false);
            target.hasImpulse = true;
            target.hurtMarked = true;
        }
        return true;
    }

    // Fireball

    private static boolean shootFireball(ServerLevel level, Player player) {
        Vec3 look = player.getLookAngle();
        Vec3 mouth = player.getEyePosition().add(look.scale(FIREBALL_FORWARD)).subtract(0.0, FIREBALL_DROP, 0.0);
        ChimeraFireballProjectile ball = new ChimeraFireballProjectile(level, player, false, FIREBALL_DAMAGE);
        ball.setPos(mouth.x, mouth.y - ball.getBbHeight() / 2.0, mouth.z);
        ball.shoot(look.x, look.y, look.z, FIREBALL_SPEED, 0.0F);
        level.addFreshEntity(ball);
        playSound(player, SoundsRegistry.CHIMERA_FIRE_BALL.get());
        return true;
    }

    // Snake bite

    private static boolean releaseSnake(ServerLevel level, Player player, boolean offhand) {
        List<LivingEntity> path = findSnakePath(player);
        if (path.isEmpty()) return false;
        level.addFreshEntity(new ChimeraShieldSnakeEntity(level, player, offhand, path));
        playSound(player, SoundsRegistry.CHIMERA_SNAKE_BITE.get());
        return true;
    }

    private static List<LivingEntity> findSnakePath(Player player) {
        List<LivingEntity> remaining = player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(SNAKE_RADIUS),
                target -> canBite(player, target) && player.distanceToSqr(target) <= SNAKE_RADIUS * SNAKE_RADIUS
                        && player.hasLineOfSight(target));
        List<LivingEntity> path = new ArrayList<>();
        Vec3 head = player.getBoundingBox().getCenter();
        double length = 0.0;
        while (!remaining.isEmpty()) {
            LivingEntity closest = null;
            double closestDistance = ChimeraShieldSnakeEntity.MAX_LENGTH - length;
            for (LivingEntity target : remaining) {
                double distance = target.getBoundingBox().getCenter().distanceTo(head);
                if (distance > closestDistance) continue;
                closest = target;
                closestDistance = distance;
            }
            if (closest == null) break;
            path.add(closest);
            remaining.remove(closest);
            head = closest.getBoundingBox().getCenter();
            length += closestDistance;
        }
        return path;
    }

    // Targets

    private static boolean isFriend(Player player, LivingEntity target) {
        return player.isAlliedTo(target) || target == player.getVehicle()
                || target instanceof OwnableEntity pet && player.getUUID().equals(pet.getOwnerUUID());
    }

    private static boolean canBite(Player player, LivingEntity target) {
        if (target == player || !target.isAlive() || isFriend(player, target)) return false;
        if (target instanceof Player other) return !other.isSpectator() && !other.isCreative() && player.canHarmPlayer(other);
        return target instanceof Mob;
    }
}
