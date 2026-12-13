package net.raptorzizi.fangs_n_claws.entity.rat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class RatFarmGoal extends Goal {

        private static final int FARM_RADIUS = 10;
    private static final int CHEST_RADIUS = 12;
    private static final int SEARCH_HEIGHT = 3;
    private static final int SCAN_INTERVAL = 20;
    private static final int NEXT_CROP_DELAY = 5;
    private static final int FULL_CHEST_COOLDOWN = 200;
    private static final int CROPS_PER_TRIP = 8;
    private static final double OWNER_DELIVER_RANGE = 6.0;
    private static final double CROP_REACH = 1.5;
    private static final double CHEST_REACH = 1.8;
    private static final double OWNER_REACH = 2.0;
    private static final int OPEN_TICKS = 10;
    private static final int GIVE_UP_TICKS = 300;
    private static final int REPATH_INTERVAL = 20;
    private static final double SPEED = 1.0;

    private enum Task { HARVEST, DEPOSIT, DELIVER }

    private final RatEntity rat;
    private int cooldown;
    @Nullable
    private Task task;
    @Nullable
    private BlockPos target;
    @Nullable
    private Player owner;
    private int ticks;
    private int openTicks;
    private boolean opened;
    private int cropsThisTrip;

    public RatFarmGoal(RatEntity rat) {
        this.rat = rat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    // Blocks

    private static boolean isRipe(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
        if (state.getBlock() instanceof NetherWartBlock) return state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE;
        return false;
    }

    private static BlockState replanted(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) return crop.getStateForAge(0);
        return state.setValue(NetherWartBlock.AGE, 0);
    }

    private static boolean isChest(BlockEntity blockEntity) {
        return blockEntity instanceof ChestBlockEntity || blockEntity instanceof BarrelBlockEntity;
    }

    private enum Search { CROP, CHEST }

    private boolean matches(Level level, BlockPos pos, Search search) {
        return switch (search) {
            case CROP -> isRipe(level.getBlockState(pos));
            case CHEST -> isChest(level.getBlockEntity(pos));
        };
    }

    @Nullable
    private BlockPos findNearest(BlockPos center, int radius, Search search) {
        Level level = this.rat.level();
        BlockPos origin = this.rat.blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -SEARCH_HEIGHT, -radius),
                center.offset(radius, SEARCH_HEIGHT, radius))) {
            if (!matches(level, pos, search)) continue;
            double distance = pos.distSqr(origin);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos.immutable();
            }
        }
        return best;
    }

    private boolean carriesHarvest() {
        return !this.rat.getHarvest().isEmpty();
    }

    private boolean bagFull() {
        SimpleContainer harvest = this.rat.getHarvest();
        for (int slot = 0; slot < harvest.getContainerSize(); slot++) {
            ItemStack stack = harvest.getItem(slot);
            if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) return false;
        }
        return true;
    }

    @Nullable
    private Player nearbyOwner() {
        return this.rat.getOwner() instanceof Player player && player.isAlive() && !player.isSpectator()
                && player.distanceTo(this.rat) <= OWNER_DELIVER_RANGE ? player : null;
    }

    // Goal

    @Override
    public boolean canUse() {
        if (--this.cooldown > 0) return false;
        this.cooldown = SCAN_INTERVAL;
        if (!this.rat.isTame() || this.rat.isBaby() || this.rat.isOrderedToSit() || this.rat.isOnHead()
                || this.rat.getTarget() != null || !this.rat.getMainHandItem().isEmpty()) return false;

        BlockPos workstation = RatWork.workstation(this.rat, RatWork.Job.FARMER);
        if (workstation == null) return false;
        BlockPos chest = findNearest(workstation, CHEST_RADIUS, Search.CHEST);

        if (chest == null && carriesHarvest()) {
            Player player = nearbyOwner();
            if (player != null) {
                this.task = Task.DELIVER;
                this.owner = player;
                this.target = player.blockPosition();
                return true;
            }
        }

        boolean tripDone = chest != null && this.cropsThisTrip >= CROPS_PER_TRIP;
        BlockPos crop = !tripDone && !bagFull() ? findNearest(workstation, FARM_RADIUS, Search.CROP) : null;
        if (crop != null) {
            this.task = Task.HARVEST;
            this.target = crop;
            return true;
        }
        if (chest != null && carriesHarvest()) {
            this.task = Task.DEPOSIT;
            this.target = chest;
            return true;
        }
        this.cropsThisTrip = 0;
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.task == Task.DELIVER && (this.owner == null || !this.owner.isAlive())) return false;
        return this.target != null && this.ticks < GIVE_UP_TICKS && this.rat.getTarget() == null
                && !this.rat.isOrderedToSit() && !this.rat.isOnHead();
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.openTicks = 0;
        this.opened = false;
        moveToTarget();
    }

    @Override
    public void stop() {
        if (this.opened && this.target != null) RatRaidChestGoal.setLid(this.rat.level(), this.target, false);
        this.opened = false;
        this.target = null;
        this.owner = null;
        this.task = null;
        this.rat.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private void moveToTarget() {
        if (this.task == Task.DELIVER && this.owner != null) {
            this.rat.getNavigation().moveTo(this.owner, SPEED);
        } else if (this.target != null) {
            this.rat.getNavigation().moveTo(this.target.getX() + 0.5, this.target.getY(), this.target.getZ() + 0.5, SPEED);
        }
    }

    private boolean isNear(Vec3 point, double reach) {
        double dx = this.rat.getX() - point.x;
        double dz = this.rat.getZ() - point.z;
        return dx * dx + dz * dz <= reach * reach && Math.abs(this.rat.getY() - point.y) < 1.5;
    }

    @Override
    public void tick() {
        if (this.target == null || this.task == null) return;
        this.ticks++;
        switch (this.task) {
            case HARVEST -> tickHarvest();
            case DEPOSIT -> tickDeposit();
            case DELIVER -> tickDeliver();
        }
    }

    private void tickHarvest() {
        Vec3 center = Vec3.atCenterOf(this.target);
        this.rat.getLookControl().setLookAt(center.x, center.y, center.z);
        if (!isRipe(this.rat.level().getBlockState(this.target))) {
            this.target = null;
        } else if (isNear(Vec3.atBottomCenterOf(this.target), CROP_REACH)) {
            harvest(this.target);
            this.cropsThisTrip++;
            this.cooldown = NEXT_CROP_DELAY;
            this.target = null;
        } else if (this.ticks % REPATH_INTERVAL == 0) {
            moveToTarget();
        }
    }

    private void tickDeposit() {
        Vec3 center = Vec3.atCenterOf(this.target);
        this.rat.getLookControl().setLookAt(center.x, center.y, center.z);
        if (this.opened) {
            if (++this.openTicks >= OPEN_TICKS) {
                deposit(this.target);
                RatRaidChestGoal.setLid(this.rat.level(), this.target, false);
                this.opened = false;
                this.target = null;
            }
        } else if (isNear(Vec3.atBottomCenterOf(this.target), CHEST_REACH)) {
            this.rat.getNavigation().stop();
            RatRaidChestGoal.setLid(this.rat.level(), this.target, true);
            this.opened = true;
        } else if (this.ticks % REPATH_INTERVAL == 0) {
            moveToTarget();
        }
    }

    private void tickDeliver() {
        if (this.owner == null) return;
        this.rat.getLookControl().setLookAt(this.owner, 30.0F, 30.0F);
        if (isNear(this.owner.position(), OWNER_REACH)) {
            this.rat.getNavigation().stop();
            deliver(this.owner);
            this.target = null;
        } else if (this.ticks % REPATH_INTERVAL == 0) {
            moveToTarget();
        }
    }

    // Actions

    private void harvest(BlockPos pos) {
        if (!(this.rat.level() instanceof ServerLevel level)) return;
        BlockState state = level.getBlockState(pos);
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, this.rat, ItemStack.EMPTY);

        boolean replant = false;
        for (ItemStack drop : drops) {
            if (drop.is(state.getBlock().asItem())) {
                drop.shrink(1);
                replant = true;
                break;
            }
        }
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
        level.setBlock(pos, replant ? replanted(state) : state.getFluidState().createLegacyBlock(), Block.UPDATE_ALL);

        for (ItemStack drop : drops) {
            if (drop.isEmpty()) continue;
            ItemStack rest = this.rat.storeHarvest(drop);
            if (!rest.isEmpty()) this.rat.spawnAtLocation(rest);
        }
        this.rat.playSound(SoundEvents.ITEM_PICKUP, 0.4F, 1.4F);
    }

    private void deposit(BlockPos pos) {
        Container chest = HopperBlockEntity.getContainerAt(this.rat.level(), pos);
        if (chest == null) return;
        SimpleContainer harvest = this.rat.getHarvest();
        boolean full = false;
        for (int slot = 0; slot < harvest.getContainerSize(); slot++) {
            ItemStack stack = harvest.getItem(slot);
            if (stack.isEmpty()) continue;
            ItemStack rest = HopperBlockEntity.addItem(null, chest, stack, null);
            harvest.setItem(slot, rest);
            if (!rest.isEmpty()) full = true;
        }
        chest.setChanged();
        this.rat.updateCarried();
        this.cropsThisTrip = 0;
        if (full) this.cooldown = FULL_CHEST_COOLDOWN;
    }

    private void deliver(Player player) {
        Vec3 aim = player.position().add(0.0, 1.0, 0.0);
        for (ItemStack stack : this.rat.getHarvest().removeAllItems()) {
            BehaviorUtils.throwItem(this.rat, stack, aim);
        }
        this.rat.updateCarried();
        this.cropsThisTrip = 0;
        this.rat.playSound(SoundEvents.ITEM_PICKUP, 0.5F, 1.2F);
    }
}
