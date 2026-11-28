package net.raptorzizi.fangs_n_claws.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.raptorzizi.fangs_n_claws.network.TotemFrostPayload;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;
import org.joml.Vector3f;

public class BloodCovenantItem extends Item {

    // Ritual
    public static final int CHARGE_TICKS = 40;
    private static final int MAX_USE_TICKS = 72000;
    private static final float SELF_DAMAGE = 4.0F;
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.55F, 0.05F, 0.1F), 1.2F);

    public BloodCovenantItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    public static float getChargeProgress(int usedTicks) {
        return Math.min(usedTicks / (float) CHARGE_TICKS, 1.0F);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.hasEffect(MobEffectsRegistry.ETERNAL_VAMPIRISM)) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return;
        if (getUseDuration(stack, entity) - timeLeft < CHARGE_TICKS) return;
        if (player.hasEffect(MobEffectsRegistry.ETERNAL_VAMPIRISM)) return;

        if (level instanceof ServerLevel server) {
            player.hurt(level.damageSources().magic(), SELF_DAMAGE);
            player.removeEffect(MobEffectsRegistry.VAMPIRISM);
            player.addEffect(new MobEffectInstance(MobEffectsRegistry.ETERNAL_VAMPIRISM, MobEffectInstance.INFINITE_DURATION));
            server.sendParticles(BLOOD, player.getX(), player.getY(0.6), player.getZ(), 30, 0.3, 0.4, 0.3, 0.0);
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 1.0F, 0.8F);
            level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.4F, 1.6F);
            if (player instanceof ServerPlayer serverPlayer) {
                PacketDistributor.sendToPlayer(serverPlayer, new TotemFrostPayload(stack.copyWithCount(1)));
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return MAX_USE_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
}
