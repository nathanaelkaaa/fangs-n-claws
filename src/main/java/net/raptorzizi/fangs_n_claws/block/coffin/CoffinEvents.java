package net.raptorzizi.fangs_n_claws.block.coffin;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;

import java.util.Optional;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID)
public final class CoffinEvents {

    // Sleep rules
    private static final long DAY_LENGTH = 24000L;
    private static final long NIGHT_START = 13000L;
    private static final double MONSTER_REACH_XZ = 8.0;
    private static final double MONSTER_REACH_Y = 5.0;

    private CoffinEvents() { }

    private static boolean isCoffin(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof CoffinBlock;
    }

    public static boolean isInCoffin(LivingEntity entity) {
        Optional<BlockPos> pos = entity.getSleepingPos();
        return pos.isPresent() && isCoffin(entity.level(), pos.get());
    }

    @SubscribeEvent
    public static void onCanSleep(CanPlayerSleepEvent event) {
        if (!(event.getState().getBlock() instanceof CoffinBlock)) return;
        Player.BedSleepingProblem vanilla = event.getVanillaProblem();
        if (vanilla != null && vanilla != Player.BedSleepingProblem.NOT_POSSIBLE_NOW
                && vanilla != Player.BedSleepingProblem.NOT_SAFE) return;

        ServerPlayer player = event.getEntity();
        if (!event.getLevel().isDay()) {
            player.displayClientMessage(Component.translatable("block.fangs_n_claws.coffin.no_sleep"), true);
            event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
        } else if (!player.isCreative() && monstersNearby(player, event.getPos())) {
            event.setProblem(Player.BedSleepingProblem.NOT_SAFE);
        } else {
            event.setProblem(null);
        }
    }

    private static boolean monstersNearby(ServerPlayer player, BlockPos pos) {
        Vec3 center = Vec3.atBottomCenterOf(pos);
        AABB area = new AABB(center.x - MONSTER_REACH_XZ, center.y - MONSTER_REACH_Y, center.z - MONSTER_REACH_XZ,
                center.x + MONSTER_REACH_XZ, center.y + MONSTER_REACH_Y, center.z + MONSTER_REACH_XZ);
        return !player.level().getEntitiesOfClass(Monster.class, area, monster -> monster.isPreventingPlayerRest(player)).isEmpty();
    }

    @SubscribeEvent
    public static void onContinueSleeping(CanContinueSleepingEvent event) {
        LivingEntity entity = event.getEntity();
        if (isInCoffin(entity)) event.setContinueSleeping(entity.level().isDay());
    }

    @SubscribeEvent
    public static void onSleepFinished(SleepFinishedTimeEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        boolean coffinSleepers = level.players().stream().anyMatch(p -> p.isSleeping() && isInCoffin(p));
        if (!coffinSleepers) return;
        long time = level.getDayTime();
        long nightfall = time - time % DAY_LENGTH + NIGHT_START;
        if (nightfall <= time) nightfall += DAY_LENGTH;
        event.setTimeAddition(nightfall);
    }
}
