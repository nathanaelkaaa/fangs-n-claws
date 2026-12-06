package net.raptorzizi.fangs_n_claws.entity.tomahawk;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.EnchantmentsRegistry;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID)
public final class TomahawkThrow {

    private static final int COOLDOWN_TICKS = 100;
    private static final float THROW_VELOCITY = 1.6F;
    private static final float DAMAGE_FACTOR = 0.75F;
    private static final double BASE_ATTACK_DAMAGE = 1.0;

    private TomahawkThrow() { }

    public static boolean isTomahawk(ItemStack stack, Level level) {
        return stack.is(ItemTags.AXES) && EnchantmentsRegistry.getLevel(stack, level, EnchantmentsRegistry.TOMAHAWK) > 0;
    }

    public static float throwDamage(ItemStack stack) {
        double[] damage = {BASE_ATTACK_DAMAGE};
        stack.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.equals(Attributes.ATTACK_DAMAGE) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                damage[0] += modifier.amount();
            }
        });
        return (float) damage[0] * DAMAGE_FACTOR;
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        Level level = event.getLevel();
        ItemStack stack = event.getItemStack();
        if (!isTomahawk(stack, level)) return;

        event.setCanceled(true);
        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }

        if (!level.isClientSide) {
            TomahawkProjectile tomahawk = new TomahawkProjectile(level, player, stack.copyWithCount(1));
            tomahawk.setDamage(throwDamage(stack));
            tomahawk.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, THROW_VELOCITY, 1.0F);
            level.addFreshEntity(tomahawk);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }

        player.getCooldowns().addCooldown(stack.getItem(), COOLDOWN_TICKS);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
