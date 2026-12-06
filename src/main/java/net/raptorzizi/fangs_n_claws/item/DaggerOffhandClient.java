package net.raptorzizi.fangs_n_claws.item;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.raptorzizi.fangs_n_claws.network.ShadowStepPayload;
import net.raptorzizi.fangs_n_claws.registries.DataComponentsRegistry;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.network.OffhandAttackPayload;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID, value = Dist.CLIENT)
public final class DaggerOffhandClient {

    private static final int SHADOW_STEP_BAR_COLOR = 0xFF8A3FD1;

    private static final int BUFFER_TICKS = 5;
    private static final int NO_BUFFER = Integer.MIN_VALUE;

    private static int lastAttackTick = Integer.MIN_VALUE;
    private static int bufferedAttackTick = NO_BUFFER;
    private static int bufferedUseTick = NO_BUFFER;

    private DaggerOffhandClient() { }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack()) {
            gateMainhandAttack(event);
            return;
        }
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.isSpectator() || player.isUsingItem()) return;
        if (player.isShiftKeyDown() && tryShadowStep(mc, player)) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (ModList.get().isLoaded("bettercombat")) return;

        ItemStack offhand = player.getOffhandItem();
        ItemStack mainhand = player.getMainHandItem();
        if (!DaggerOffhandAttack.isDagger(offhand)) return;
        if (!mainhand.isEmpty() && (!(mainhand.getItem() instanceof TieredItem) || mainhand.getUseAnimation() != UseAnim.NONE)) return;
        HitResult hit = mc.hitResult;
        if (hit != null && hit.getType() == HitResult.Type.BLOCK) return;

        event.setCanceled(true);
        event.setSwingHand(false);

        // Charge
        if (!isOffhandCharged(player, offhand)) {
            bufferedUseTick = player.tickCount;
            return;
        }
        bufferedUseTick = NO_BUFFER;
        lastAttackTick = player.tickCount;

        player.swing(InteractionHand.OFF_HAND);
        int targetId = hit instanceof EntityHitResult entityHit ? entityHit.getEntity().getId() : -1;
        PacketDistributor.sendToServer(new OffhandAttackPayload(targetId));
    }

    private static boolean tryShadowStep(Minecraft mc, LocalPlayer player) {
        if (player.isPassenger()) return false;
        ItemStack dagger = ShadowStep.findReadyDagger(player);
        if (dagger.isEmpty()) return false;
        double range = ShadowStep.range(ShadowStep.level(dagger, player.level()));
        Vec3 eye = player.getEyePosition();
        Vec3 reach = player.getViewVector(1.0F).scale(range);
        Vec3 end = eye.add(reach);
        BlockHitResult blockHit = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) end = blockHit.getLocation();
        AABB area = player.getBoundingBox().expandTowards(reach).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, eye, end, area,
                entity -> entity instanceof LivingEntity && entity.isAlive() && entity.isPickable() && !entity.isSpectator(),
                eye.distanceToSqr(end));
        if (entityHit == null) return false;
        player.swing(dagger == player.getMainHandItem() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        PacketDistributor.sendToServer(new ShadowStepPayload(entityHit.getEntity().getId()));
        return true;
    }

    private static void gateMainhandAttack(InputEvent.InteractionKeyMappingTriggered event) {
        if (ModList.get().isLoaded("bettercombat")) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !DaggerOffhandAttack.isDagger(player.getMainHandItem())) return;
        if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) return;
        if (player.getAttackStrengthScale(0.0F) < 1.0F) {
            event.setCanceled(true);
            event.setSwingHand(false);
            bufferedAttackTick = player.tickCount;
        } else {
            bufferedAttackTick = NO_BUFFER;
        }
    }

    private static boolean isOffhandCharged(LocalPlayer player, ItemStack offhand) {
        int since = player.tickCount - lastAttackTick;
        return since < 0 || since >= DaggerOffhandAttack.attackDelay(player, offhand);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null) {
            bufferedAttackTick = NO_BUFFER;
            bufferedUseTick = NO_BUFFER;
            return;
        }
        if (isExpired(player, bufferedAttackTick) || !DaggerOffhandAttack.isDagger(player.getMainHandItem())) {
            bufferedAttackTick = NO_BUFFER;
        } else if (player.getAttackStrengthScale(0.0F) >= 1.0F) {
            bufferedAttackTick = NO_BUFFER;
            KeyMapping.click(mc.options.keyAttack.getKey());
        }
        if (isExpired(player, bufferedUseTick) || !DaggerOffhandAttack.isDagger(player.getOffhandItem())) {
            bufferedUseTick = NO_BUFFER;
        } else if (isOffhandCharged(player, player.getOffhandItem())) {
            bufferedUseTick = NO_BUFFER;
            KeyMapping.click(mc.options.keyUse.getKey());
        }
    }

    private static boolean isExpired(LocalPlayer player, int bufferedTick) {
        return bufferedTick == NO_BUFFER || player.tickCount - bufferedTick > BUFFER_TICKS || player.tickCount < bufferedTick;
    }

    // Cooldown overlay
    public static void registerDecorations(RegisterItemDecorationsEvent event) {
        event.register(ItemsRegistry.FANG_DAGGER.get(), DaggerOffhandClient::renderCooldown);
    }

    private static boolean renderShadowStepBar(GuiGraphics graphics, ItemStack stack, int x, int y, Minecraft mc, float partialTick) {
        float percent = BackstabCooldown.getPercent(stack, mc.level, partialTick, DataComponentsRegistry.SHADOW_STEP_COOLDOWN);
        if (percent <= 0.0F) return false;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        graphics.fill(RenderType.guiOverlay(), x + 2, y, x + 15, y + 2, 0xFF000000);
        graphics.fill(RenderType.guiOverlay(), x + 2, y, x + 2 + Math.round(13.0F * percent), y + 1, SHADOW_STEP_BAR_COLOR);
        graphics.pose().popPose();
        return true;
    }

    private static boolean renderCooldown(GuiGraphics graphics, Font font,
                                          ItemStack stack, int x, int y) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(true);
        boolean drawn = renderShadowStepBar(graphics, stack, x, y, mc, partialTick);
        float percent = BackstabCooldown.getPercent(stack, mc.level, partialTick);
        if (percent <= 0.0F) return drawn;
        int top = y + Mth.floor(16.0F * (1.0F - percent));
        int bottom = top + Mth.ceil(16.0F * percent);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        graphics.fill(RenderType.guiOverlay(), x, top, x + 16, bottom, Integer.MAX_VALUE);
        graphics.pose().popPose();
        return true;
    }
}
