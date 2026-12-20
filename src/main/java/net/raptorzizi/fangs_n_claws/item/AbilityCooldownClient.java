package net.raptorzizi.fangs_n_claws.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public final class AbilityCooldownClient {

    // Bar
    private static final int BAR_COLOR = 0xFF8A3FD1;
    private static final int BAR_BACKGROUND = 0xFF000000;
    private static final int BAR_LEFT = 2;
    private static final int BAR_WIDTH = 13;

    // Overlay
    private static final int OVERLAY_COLOR = 0x7FFFFFFF;
    private static final int ICON_SIZE = 16;

    private static final float Z_OFFSET = 200.0F;

    private AbilityCooldownClient() { }

    public static void register(RegisterItemDecorationsEvent event, Item item,
                                @Nullable Supplier<DataComponentType<AbilityCooldown>> bar,
                                @Nullable Supplier<DataComponentType<AbilityCooldown>> overlay) {
        event.register(item, (graphics, font, stack, x, y) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return false;
            float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(true);
            boolean drawn = false;
            if (overlay != null) drawn = renderOverlay(graphics, x, y, percent(stack, mc, partialTick, overlay));
            if (bar != null) drawn |= renderBar(graphics, x, y, percent(stack, mc, partialTick, bar));
            return drawn;
        });
    }

    private static float percent(ItemStack stack, Minecraft mc, float partialTick,
                                 Supplier<DataComponentType<AbilityCooldown>> type) {
        return AbilityCooldown.getPercent(stack, mc.level, partialTick, type);
    }

    private static boolean renderBar(GuiGraphics graphics, int x, int y, float percent) {
        if (percent <= 0.0F) return false;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, Z_OFFSET);
        graphics.fill(RenderType.guiOverlay(), x + BAR_LEFT, y, x + BAR_LEFT + BAR_WIDTH, y + 2, BAR_BACKGROUND);
        graphics.fill(RenderType.guiOverlay(), x + BAR_LEFT, y, x + BAR_LEFT + Math.round(BAR_WIDTH * percent), y + 1, BAR_COLOR);
        graphics.pose().popPose();
        return true;
    }

    private static boolean renderOverlay(GuiGraphics graphics, int x, int y, float percent) {
        if (percent <= 0.0F) return false;
        int top = y + Mth.floor(ICON_SIZE * (1.0F - percent));
        int bottom = top + Mth.ceil(ICON_SIZE * percent);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, Z_OFFSET);
        graphics.fill(RenderType.guiOverlay(), x, top, x + ICON_SIZE, bottom, OVERLAY_COLOR);
        graphics.pose().popPose();
        return true;
    }
}
