package net.raptorzizi.fangs_n_claws.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.mixin.LivingEntityAccessor;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = FangsClawsMod.MOD_ID)
public final class DaggerOffhandAttack {

    private static final double REACH_BUFFER = 3.0;
    private static final int FULLY_CHARGED = 1000;
    private static final int LATENCY_TICKS = 2;

    private static final Map<UUID, Integer> LAST_ATTACK_TICK = new HashMap<>();

    private DaggerOffhandAttack() { }

    public static boolean isDagger(ItemStack stack) {
        return stack.is(ItemsRegistry.FANG_DAGGER.get());
    }

    public static int attackDelay(Player player, ItemStack dagger) {
        double[] speed = {player.getAttributeBaseValue(Attributes.ATTACK_SPEED)};
        dagger.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.equals(Attributes.ATTACK_SPEED)
                    && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                speed[0] += modifier.amount();
            }
        });
        return speed[0] <= 0.0 ? 20 : (int) Math.ceil(20.0 / speed[0]);
    }

    // Server
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !isDagger(player.getMainHandItem())) return;
        if (isDagger(player.getOffhandItem())) clearHurtCooldown(event.getTarget());
        LivingEntityAccessor accessor = (LivingEntityAccessor) player;
        if (accessor.fnc$getAttackStrengthTicker() >= player.getCurrentItemAttackStrengthDelay() - LATENCY_TICKS) {
            accessor.fnc$setAttackStrengthTicker(FULLY_CHARGED);
        }
    }

    public static void performServer(ServerPlayer player, int targetId) {
        ItemStack offhand = player.getOffhandItem();
        if (player.isSpectator() || !isDagger(offhand)) return;

        Integer last = LAST_ATTACK_TICK.put(player.getUUID(), player.tickCount);
        int ticker = last == null || player.tickCount < last ? FULLY_CHARGED : player.tickCount - last;
        if (targetId < 0) return;

        Entity target = player.serverLevel().getEntityOrPart(targetId);
        if (target == null || target == player || !target.isAlive() || !target.isAttackable()
                || !player.canInteractWithEntity(target, REACH_BUFFER)) return;

        Inventory inventory = player.getInventory();
        ItemStack mainhand = player.getMainHandItem();
        LivingEntityAccessor accessor = (LivingEntityAccessor) player;
        int mainTicker = accessor.fnc$getAttackStrengthTicker();

        // Swap
        swapModifiers(player, mainhand, offhand);
        inventory.items.set(inventory.selected, offhand);
        inventory.offhand.set(0, mainhand);
        accessor.fnc$setAttackStrengthTicker(ticker);

        clearHurtCooldown(target);
        player.attack(target);

        // Restore
        ItemStack offhandAfter = inventory.items.get(inventory.selected);
        inventory.items.set(inventory.selected, mainhand);
        inventory.offhand.set(0, offhandAfter);
        swapModifiers(player, offhandAfter, mainhand);
        accessor.fnc$setAttackStrengthTicker(mainTicker);
    }

    private static void clearHurtCooldown(Entity target) {
        Entity hurt = target instanceof PartEntity<?> part ? part.getParent() : target;
        if (hurt instanceof LivingEntity living) living.invulnerableTime = 0;
    }

    private static void swapModifiers(Player player, ItemStack removed, ItemStack added) {
        removed.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) instance.removeModifier(modifier.id());
        });
        added.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(modifier.id());
                instance.addTransientModifier(modifier);
            }
        });
    }
}
