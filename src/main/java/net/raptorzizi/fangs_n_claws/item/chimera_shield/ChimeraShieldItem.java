package net.raptorzizi.fangs_n_claws.item.chimera_shield;

import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.raptorzizi.fangs_n_claws.item.AbilityCooldown;
import net.raptorzizi.fangs_n_claws.registries.DataComponentsRegistry;
import net.raptorzizi.fangs_n_claws.registries.SoundsRegistry;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

public class ChimeraShieldItem extends ShieldItem implements GeoItem {

    private static final int DURABILITY = 600;
    private static final int ATTACK_DURABILITY_COST = 2;
    private static final int COOLDOWN_TICKS = 160;

    private static final int HIT_TICK = 11;
    private static final int EXPIRE_TICK = 30;

    private static final String CONTROLLER = "attack_controller";

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ChimeraShieldItem() {
        super(new Properties().durability(DURABILITY).rarity(Rarity.RARE));
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ChimeraShieldState state = ChimeraShieldState.of(stack);
        boolean ready = !state.isAttacking()
                && !AbilityCooldown.isActive(stack, level, DataComponentsRegistry.CHIMERA_SHIELD_COOLDOWN);
        if (!player.isSecondaryUseActive() || !ready) return super.use(level, player, hand);
        if (level instanceof ServerLevel server) startAttack(server, player, stack, state);
        return InteractionResultHolder.consume(stack);
    }

    // Attack

    private void startAttack(ServerLevel level, Player player, ItemStack stack, ChimeraShieldState state) {
        ChimeraShieldAttack attack = state.nextAttack();
        if (!attack.canStart(player)) attack = attack.following();
        state.attacking(attack, level.getGameTime()).saveTo(stack);
        AbilityCooldown.start(stack, level, COOLDOWN_TICKS, DataComponentsRegistry.CHIMERA_SHIELD_COOLDOWN);
        triggerAnim(player, GeoItem.getOrAssignId(stack, level), CONTROLLER, attack.animation());
        if (attack == ChimeraShieldAttack.HORN) ChimeraShieldAttack.playSound(player, SoundsRegistry.CHIMERA_HORN.get());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player)) return;
        GeoItem.getOrAssignId(stack, server);
        AbilityCooldown.clearExpired(stack, level);

        ChimeraShieldState state = ChimeraShieldState.of(stack);
        if (!state.isAttacking()) return;
        long elapsed = level.getGameTime() - state.activeStart();
        boolean offhand = player.getOffhandItem() == stack;
        boolean held = offhand || player.getMainHandItem() == stack;
        if (!held || !player.isAlive() || elapsed < 0 || elapsed > EXPIRE_TICK) {
            state.finished().saveTo(stack);
            return;
        }
        if (elapsed < HIT_TICK) return;

        state.finished().saveTo(stack);
        if (!state.activeAttack().perform(server, player, offhand)) {
            AbilityCooldown.cancel(stack, DataComponentsRegistry.CHIMERA_SHIELD_COOLDOWN);
            return;
        }
        stack.hurtAndBreak(ATTACK_DURABILITY_COST, player, offhand ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("item.fangs_n_claws.chimera_shield.tooltip1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.fangs_n_claws.chimera_shield.tooltip2",
                ChimeraShieldState.of(stack).nextAttack().displayName()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(Items.IRON_INGOT);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(oldStack.getItem());
    }

    // Rendering

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private ChimeraShieldItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) this.renderer = new ChimeraShieldItemRenderer();
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        AnimationController<ChimeraShieldItem> attacks =
                new AnimationController<>(this, CONTROLLER, 0, state -> PlayState.STOP);
        for (ChimeraShieldAttack attack : ChimeraShieldAttack.values()) {
            attacks.triggerableAnim(attack.animation(),
                    RawAnimation.begin().then(attack.animation(), Animation.LoopType.PLAY_ONCE));
        }
        registrar.add(attacks);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return this.cache; }
}
