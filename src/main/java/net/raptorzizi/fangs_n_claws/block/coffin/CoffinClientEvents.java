package net.raptorzizi.fangs_n_claws.block.coffin;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID, value = Dist.CLIENT)
public final class CoffinClientEvents {

    private CoffinClientEvents() { }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (event.getEntity().isSleeping() && CoffinEvents.isInCoffin(event.getEntity())) event.setCanceled(true);
    }
}
