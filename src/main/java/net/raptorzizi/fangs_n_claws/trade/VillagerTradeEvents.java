package net.raptorzizi.fangs_n_claws.trade;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID)
public final class VillagerTradeEvents {

    // Cartographer
    private static final int EXPERT_LEVEL = 4;
    private static final int EMERALD_COST = 42;
    private static final int MAX_USES = 12;
    private static final int VILLAGER_XP = 10;
    private static final float PRICE_MULTIPLIER = 0.2F;

    private static final int LISTING_COPIES = 9;

    private VillagerTradeEvents() { }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.CARTOGRAPHER) return;

        List<VillagerTrades.ItemListing> listings =
                event.getTrades().computeIfAbsent(EXPERT_LEVEL, level -> new ArrayList<>());

        for (int copy = 0; copy < LISTING_COPIES; copy++) {
            listings.add((trader, random) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, EMERALD_COST),
                    Optional.of(new ItemCost(Items.COMPASS)),
                    new ItemStack(ItemsRegistry.PURPLE_WORM_PIT_MAP.get()),
                    MAX_USES, VILLAGER_XP, PRICE_MULTIPLIER));
        }
    }
}
