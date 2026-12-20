package net.raptorzizi.fangs_n_claws.item.chimera_shield;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID, value = Dist.CLIENT)
public final class ChimeraShieldClient {

    private static final int ICON_SIZE = 16;
    private static final int ICON_BOTTOM = 37;

    private ChimeraShieldClient() { }

    public static void registerProperties() {
        ItemProperties.register(ItemsRegistry.CHIMERA_SHIELD.get(), ResourceLocation.withDefaultNamespace("blocking"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    @SubscribeEvent
    public static void onRenderExperienceLevel(RenderGuiLayerEvent.Post event) {
        if (!VanillaGuiLayers.EXPERIENCE_LEVEL.equals(event.getName())) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.isSpectator() || mc.options.hideGui) return;
        ItemStack shield = heldShield(player);
        if (shield.isEmpty()) return;

        GuiGraphics graphics = event.getGuiGraphics();
        RenderSystem.enableBlend();
        graphics.blitSprite(ChimeraShieldState.of(shield).nextAttack().icon(),
                (graphics.guiWidth() - ICON_SIZE) / 2, graphics.guiHeight() - ICON_BOTTOM - ICON_SIZE, ICON_SIZE, ICON_SIZE);
        RenderSystem.disableBlend();
    }

    private static ItemStack heldShield(LocalPlayer player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(ItemsRegistry.CHIMERA_SHIELD.get())) return stack;
        }
        return ItemStack.EMPTY;
    }
}
