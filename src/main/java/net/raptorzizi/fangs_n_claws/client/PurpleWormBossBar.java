package net.raptorzizi.fangs_n_claws.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID, value = Dist.CLIENT)
public final class PurpleWormBossBar {

    private static final ResourceLocation FRAME =
            FangsClawsMod.id("textures/gui/bossbar/purple_worm/purple_worm_bossbar.png");
    private static final ResourceLocation BAR =
            FangsClawsMod.id("textures/gui/bossbar/purple_worm/purple_worm_bar.png");

    private static final int TEXTURE_WIDTH = 288;
    private static final int TEXTURE_HEIGHT = 76;
    private static final int FRAME_HEIGHT = 53;

    private static final int BAR_U = 53;
    private static final int BAR_V = 34;
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;

    private static final int NAME_OFFSET = 9;
    private static final int SPACING = 3;

    private PurpleWormBossBar() { }

    @SubscribeEvent
    public static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (!isPurpleWorm(event.getBossEvent().getName())) return;
        event.setCanceled(true);
        event.setIncrement(FRAME_HEIGHT + SPACING);

        GuiGraphics graphics = event.getGuiGraphics();
        int x = event.getX() - BAR_U;
        int y = event.getY() - NAME_OFFSET;

        RenderSystem.enableBlend();
        graphics.blit(FRAME, x, y, 0, 0, TEXTURE_WIDTH, FRAME_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        int filled = Mth.lerpDiscrete(event.getBossEvent().getProgress(), 0, BAR_WIDTH);
        if (filled > 0) {
            graphics.blit(BAR, x + BAR_U, y + BAR_V, BAR_U, BAR_V, filled, BAR_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }
        RenderSystem.disableBlend();
    }

    private static boolean isPurpleWorm(Component name) {
        HoverEvent hover = name.getStyle().getHoverEvent();
        if (hover == null) return false;
        HoverEvent.EntityTooltipInfo info = hover.getValue(HoverEvent.Action.SHOW_ENTITY);
        return info != null && info.type == EntityRegistry.PURPLE_WORM.get();
    }
}
