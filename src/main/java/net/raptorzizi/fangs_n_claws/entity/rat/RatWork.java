package net.raptorzizi.fangs_n_claws.entity.rat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiPredicate;
import java.util.function.Predicate;

public final class RatWork {

    private static final int WORKSTATION_SEARCH_RADIUS = 10;
    private static final int SEARCH_HEIGHT = 3;
    private static final double OWNER_DELIVER_RANGE = 6.0;

    public enum Job {
        FARMER(SoundEvents.VILLAGER_WORK_FARMER, "farmer"),
        COOK(SoundEvents.VILLAGER_WORK_BUTCHER, "cooker");

        private final SoundEvent sound;
        private final String textureName;

        Job(SoundEvent sound, String textureName) {
            this.sound = sound;
            this.textureName = textureName;
        }

        public String textureName() {
            return this.textureName;
        }
    }

    private RatWork() {
    }

    @Nullable
    public static Job jobOf(BlockState state) {
        if (state.getBlock() instanceof ComposterBlock) return Job.FARMER;
        if (state.getBlock() instanceof SmokerBlock) return Job.COOK;
        return null;
    }

    @Nullable
    public static BlockPos workstation(RatEntity rat, Job job) {
        Level level = rat.level();
        BlockPos workstation = rat.getWorkstation();
        if (workstation != null && jobOf(level.getBlockState(workstation)) == null) {
            rat.setWorkstation(null);
            workstation = null;
        }
        if (workstation == null) {
            workstation = findNearest(rat, rat.blockPosition(), WORKSTATION_SEARCH_RADIUS,
                    (lvl, pos) -> jobOf(lvl.getBlockState(pos)) != null);
            if (workstation == null) return null;
            rat.setWorkstation(workstation);
            Job taken = jobOf(level.getBlockState(workstation));
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.HAPPY_VILLAGER, rat.getX(), rat.getY() + 0.5, rat.getZ(),
                        6, 0.3, 0.3, 0.3, 0.0);
            }
            if (taken != null) rat.playSound(taken.sound, 0.6F, 1.6F);
        }
        return jobOf(level.getBlockState(workstation)) == job ? workstation : null;
    }

    @Nullable
    public static BlockPos findNearest(RatEntity rat, BlockPos center, int radius, BiPredicate<Level, BlockPos> match) {
        Level level = rat.level();
        BlockPos origin = rat.blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -SEARCH_HEIGHT, -radius),
                center.offset(radius, SEARCH_HEIGHT, radius))) {
            if (!match.test(level, pos)) continue;
            double distance = pos.distSqr(origin);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos.immutable();
            }
        }
        return best;
    }

    public static boolean isChest(@Nullable BlockEntity blockEntity) {
        return blockEntity instanceof ChestBlockEntity || blockEntity instanceof BarrelBlockEntity;
    }

    public static boolean isChest(Level level, BlockPos pos) {
        return isChest(level.getBlockEntity(pos));
    }

    @Nullable
    public static Container containerAt(Level level, BlockPos pos) {
        return isChest(level, pos) ? HopperBlockEntity.getContainerAt(level, pos) : null;
    }

    public static boolean isNear(RatEntity rat, Vec3 point, double reach) {
        double dx = rat.getX() - point.x;
        double dz = rat.getZ() - point.z;
        return dx * dx + dz * dz <= reach * reach && Math.abs(rat.getY() - point.y) < 1.5;
    }

    @Nullable
    public static Player nearbyOwner(RatEntity rat) {
        return rat.getOwner() instanceof Player player && player.isAlive() && !player.isSpectator()
                && player.distanceTo(rat) <= OWNER_DELIVER_RANGE ? player : null;
    }

    public static boolean carries(RatEntity rat, Predicate<ItemStack> filter) {
        SimpleContainer bag = rat.getHarvest();
        for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            ItemStack stack = bag.getItem(slot);
            if (!stack.isEmpty() && filter.test(stack)) return true;
        }
        return false;
    }

    public static boolean bagFull(RatEntity rat) {
        SimpleContainer bag = rat.getHarvest();
        for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            ItemStack stack = bag.getItem(slot);
            if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) return false;
        }
        return true;
    }

    public static boolean deposit(RatEntity rat, BlockPos pos, Predicate<ItemStack> filter) {
        Container chest = containerAt(rat.level(), pos);
        if (chest == null) return false;
        SimpleContainer bag = rat.getHarvest();
        boolean full = false;
        for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            ItemStack stack = bag.getItem(slot);
            if (stack.isEmpty() || !filter.test(stack)) continue;
            ItemStack rest = HopperBlockEntity.addItem(null, chest, stack, null);
            bag.setItem(slot, rest);
            if (!rest.isEmpty()) full = true;
        }
        chest.setChanged();
        rat.updateCarried();
        return full;
    }

    public static void deliver(RatEntity rat, Player player, Predicate<ItemStack> filter) {
        Vec3 aim = player.position().add(0.0, 1.0, 0.0);
        SimpleContainer bag = rat.getHarvest();
        for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            ItemStack stack = bag.getItem(slot);
            if (stack.isEmpty() || !filter.test(stack)) continue;
            BehaviorUtils.throwItem(rat, stack, aim);
            bag.setItem(slot, ItemStack.EMPTY);
        }
        rat.updateCarried();
        rat.playSound(SoundEvents.ITEM_PICKUP, 0.5F, 1.2F);
    }
}
