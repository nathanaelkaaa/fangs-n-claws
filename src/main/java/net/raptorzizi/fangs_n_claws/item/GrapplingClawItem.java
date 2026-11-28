package net.raptorzizi.fangs_n_claws.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.raptorzizi.fangs_n_claws.entity.grappling_claw.GrapplingClawEntity;
import net.raptorzizi.fangs_n_claws.registries.EnchantmentsRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;

import java.util.List;

public class GrapplingClawItem extends Item {

    // Shot
    private static final float SHOT_SPEED = 1.5F;
    private static final float SHOT_SPEED_PER_REACH_LEVEL = 0.25F;
    private static final int COOLDOWN_TICKS = 3;
    private static final int DURABILITY = 256;

    private static final int ENCHANTABILITY = 14;

    public GrapplingClawItem() {
        super(new Properties().stacksTo(1).durability(DURABILITY).rarity(Rarity.RARE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            GrapplingClawEntity hook = GrapplingClawEntity.findFor(player);
            if (hook != null && hook.isHookedToItem()) {
                hook.retrieveItem(player);
                playSound(level, player, SoundsRegistry.GRAPPLING_CLAW_RETRIEVE.get());
            } else if (hook != null && hook.isHookedToEntity() && !hook.isPulling() && !hook.isFlinging()) {
                if (player.isShiftKeyDown()) {
                    hook.yankHooked(player);
                    playSound(level, player, SoundsRegistry.GRAPPLING_CLAW_RETRIEVE.get());
                } else {
                    hook.startPulling(player);
                    playSound(level, player, SoundsRegistry.GRAPPLING_CLAW_FIRE.get());
                }
            } else if (hook != null) {
                hook.discard();
                playSound(level, player, SoundsRegistry.GRAPPLING_CLAW_RETRIEVE.get());
                player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
            } else {
                GrapplingClawEntity shot = new GrapplingClawEntity(player, level, stack);
                float speed = SHOT_SPEED + EnchantmentsRegistry.getLevel(stack, level, EnchantmentsRegistry.REACH) * SHOT_SPEED_PER_REACH_LEVEL;
                shot.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, speed, 0.0F);
                level.addFreshEntity(shot);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                player.awardStat(Stats.ITEM_USED.get(this));
                playSound(level, player, SoundsRegistry.GRAPPLING_CLAW_FIRE.get());
                player.gameEvent(GameEvent.ITEM_INTERACT_START);
            }
        }
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void playSound(Level level, Player player, SoundEvent sound) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.NEUTRAL,
                0.25F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("item.fangs_n_claws.grappling_claw.tooltip1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.fangs_n_claws.grappling_claw.tooltip2").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return ENCHANTABILITY;
    }
}
