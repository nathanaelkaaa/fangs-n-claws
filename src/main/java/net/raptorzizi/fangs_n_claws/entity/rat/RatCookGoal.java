package net.raptorzizi.fangs_n_claws.entity.rat;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

public class RatCookGoal extends Goal {

    private static final int GROUND_RADIUS = 10;
    private static final int CHEST_RADIUS = 12;
    private static final int SCAN_INTERVAL = 20;
    private static final int FULL_CHEST_COOLDOWN = 200;
    private static final double SMOKER_REACH = 1.8;
    private static final double CHEST_REACH = 1.8;
    private static final double ITEM_REACH = 1.2;
    private static final double OWNER_REACH = 2.0;
    private static final int OPEN_TICKS = 10;
    private static final int GIVE_UP_TICKS = 300;
    private static final int REPATH_INTERVAL = 20;
    private static final double SPEED = 1.0;

    // Smoker slots
    private static final int SLOT_INPUT = 0;
    private static final int SLOT_FUEL = 1;
    private static final int SLOT_RESULT = 2;
    private static final int FUEL_REFILL_BELOW = 16;

    private enum Task { PICKUP, FETCH_RAW, FETCH_FUEL, LOAD, COLLECT, DEPOSIT, DELIVER }

    private final RatEntity rat;
    private int cooldown;
    @Nullable
    private Task task;
    @Nullable
    private BlockPos target;
    @Nullable
    private ItemEntity groundItem;
    @Nullable
    private Player owner;

    @Nullable
    private BlockPos sourceChest;
    private int ticks;
    private int openTicks;
    private boolean opened;

    public RatCookGoal(RatEntity rat) {
        this.rat = rat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    // Items

    private boolean isRaw(ItemStack stack) {
        Level level = this.rat.level();
        return !stack.isEmpty() && level.getRecipeManager()
                .getRecipeFor(RecipeType.SMOKING, new SingleRecipeInput(stack), level).isPresent();
    }

    private static boolean isFuel(ItemStack stack) {
        return stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
    }

    private boolean isCooked(ItemStack stack) {
        return !stack.isEmpty() && !isRaw(stack) && !isFuel(stack);
    }

    @Nullable
    private SmokerBlockEntity smoker(BlockPos pos) {
        return this.rat.level().getBlockEntity(pos) instanceof SmokerBlockEntity smoker ? smoker : null;
    }

    private static boolean slotAccepts(Container container, int slot, ItemStack stack) {
        ItemStack current = container.getItem(slot);
        return current.isEmpty() || (ItemStack.isSameItemSameComponents(current, stack)
                && current.getCount() < current.getMaxStackSize());
    }

    @Nullable
    private BlockPos chestWith(BlockPos center, Predicate<ItemStack> filter) {
        return RatWork.findNearest(this.rat, center, CHEST_RADIUS, (level, pos) -> {
            Container chest = RatWork.containerAt(level, pos);
            if (chest == null) return false;
            for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                if (filter.test(chest.getItem(slot))) return true;
            }
            return false;
        });
    }

    @Nullable
    private ItemEntity rawOnGround(BlockPos center) {
        List<ItemEntity> items = this.rat.level().getEntitiesOfClass(ItemEntity.class,
                new AABB(center).inflate(GROUND_RADIUS), item -> item.isAlive() && isRaw(item.getItem()));
        ItemEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (ItemEntity item : items) {
            double distance = item.distanceToSqr(this.rat);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = item;
            }
        }
        return best;
    }

    // Goal

    @Override
    public boolean canUse() {
        if (--this.cooldown > 0) return false;
        this.cooldown = SCAN_INTERVAL;
        if (!this.rat.isTame() || this.rat.isBaby() || this.rat.isOrderedToSit() || this.rat.isOnHead()
                || this.rat.getTarget() != null || !this.rat.getMainHandItem().isEmpty()) return false;

        BlockPos workstation = RatWork.workstation(this.rat, RatWork.Job.COOK);
        SmokerBlockEntity smoker = workstation != null ? smoker(workstation) : null;
        if (smoker == null) return false;
        return pickTask(workstation, smoker);
    }

    private boolean pickTask(BlockPos workstation, SmokerBlockEntity smoker) {
        boolean bagFull = RatWork.bagFull(this.rat);

        if (!smoker.getItem(SLOT_RESULT).isEmpty() && !bagFull) return begin(Task.COLLECT, workstation);

        if (RatWork.carries(this.rat, this::isCooked)) {
            BlockPos chest = this.sourceChest != null && RatWork.isChest(this.rat.level(), this.sourceChest)
                    ? this.sourceChest : RatWork.findNearest(this.rat, workstation, CHEST_RADIUS, RatWork::isChest);
            if (chest != null) return begin(Task.DEPOSIT, chest);
            Player player = RatWork.nearbyOwner(this.rat);
            if (player != null) {
                this.owner = player;
                return begin(Task.DELIVER, player.blockPosition());
            }
        }

        if (!bagFull) {
            ItemEntity item = rawOnGround(workstation);
            if (item != null) {
                this.groundItem = item;
                return begin(Task.PICKUP, item.blockPosition());
            }
        }

        boolean loadRaw = RatWork.carries(this.rat, stack -> isRaw(stack) && slotAccepts(smoker, SLOT_INPUT, stack));
        boolean loadFuel = RatWork.carries(this.rat, stack -> isFuel(stack) && slotAccepts(smoker, SLOT_FUEL, stack));
        if (loadRaw || loadFuel) return begin(Task.LOAD, workstation);

        ItemStack fuel = smoker.getItem(SLOT_FUEL);
        boolean lowOnFuel = fuel.isEmpty() || (isFuel(fuel) && fuel.getCount() < FUEL_REFILL_BELOW);
        if (lowOnFuel && !RatWork.carries(this.rat, RatCookGoal::isFuel) && !bagFull) {
            BlockPos chest = chestWith(workstation, RatCookGoal::isFuel);
            if (chest != null) return begin(Task.FETCH_FUEL, chest);
        }

        if (smoker.getItem(SLOT_INPUT).isEmpty() && !RatWork.carries(this.rat, this::isRaw) && !bagFull) {
            BlockPos chest = chestWith(workstation, this::isRaw);
            if (chest != null) return begin(Task.FETCH_RAW, chest);
        }
        return false;
    }

    private boolean begin(Task task, BlockPos target) {
        this.task = task;
        this.target = target;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.task == Task.DELIVER && (this.owner == null || !this.owner.isAlive())) return false;
        if (this.task == Task.PICKUP && (this.groundItem == null || !this.groundItem.isAlive())) return false;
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
        this.groundItem = null;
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
        } else if (this.task == Task.PICKUP && this.groundItem != null) {
            this.rat.getNavigation().moveTo(this.groundItem, SPEED);
        } else if (this.target != null) {
            this.rat.getNavigation().moveTo(this.target.getX() + 0.5, this.target.getY(), this.target.getZ() + 0.5, SPEED);
        }
    }

    @Override
    public void tick() {
        if (this.target == null || this.task == null) return;
        this.ticks++;
        switch (this.task) {
            case PICKUP -> tickPickup();
            case DELIVER -> tickDeliver();
            case LOAD, COLLECT -> tickSmoker();
            case FETCH_RAW, FETCH_FUEL, DEPOSIT -> tickChest();
        }
    }

    private void repath() {
        if (this.ticks % REPATH_INTERVAL == 0) moveToTarget();
    }

    private void tickPickup() {
        if (this.groundItem == null) return;
        this.rat.getLookControl().setLookAt(this.groundItem);
        if (!RatWork.isNear(this.rat, this.groundItem.position(), ITEM_REACH)) {
            repath();
            return;
        }
        ItemStack rest = this.rat.storeHarvest(this.groundItem.getItem().copy());
        if (rest.isEmpty()) this.groundItem.discard();
        else this.groundItem.setItem(rest);
        this.rat.playSound(SoundEvents.ITEM_PICKUP, 0.4F, 1.4F);
        this.sourceChest = null;
        this.target = null;
    }

    private void tickDeliver() {
        if (this.owner == null) return;
        this.rat.getLookControl().setLookAt(this.owner, 30.0F, 30.0F);
        if (!RatWork.isNear(this.rat, this.owner.position(), OWNER_REACH)) {
            repath();
            return;
        }
        this.rat.getNavigation().stop();
        RatWork.deliver(this.rat, this.owner, this::isCooked);
        this.target = null;
    }

    private void tickSmoker() {
        Vec3 center = Vec3.atCenterOf(this.target);
        this.rat.getLookControl().setLookAt(center.x, center.y, center.z);
        if (!RatWork.isNear(this.rat, Vec3.atBottomCenterOf(this.target), SMOKER_REACH)) {
            repath();
            return;
        }
        this.rat.getNavigation().stop();
        SmokerBlockEntity smoker = smoker(this.target);
        if (smoker != null) {
            if (this.task == Task.LOAD) load(smoker);
            else collect(smoker);
            smoker.setChanged();
        }
        this.target = null;
    }

    private void tickChest() {
        Vec3 center = Vec3.atCenterOf(this.target);
        this.rat.getLookControl().setLookAt(center.x, center.y, center.z);
        if (this.opened) {
            if (++this.openTicks < OPEN_TICKS) return;
            switch (this.task) {
                case FETCH_RAW -> {
                    if (take(this.target, this::isRaw)) this.sourceChest = this.target;
                }
                case FETCH_FUEL -> take(this.target, RatCookGoal::isFuel);
                case DEPOSIT -> {
                    if (RatWork.deposit(this.rat, this.target, this::isCooked)) this.cooldown = FULL_CHEST_COOLDOWN;
                    if (!RatWork.carries(this.rat, this::isCooked)) this.sourceChest = null;
                }
                default -> {
                }
            }
            RatRaidChestGoal.setLid(this.rat.level(), this.target, false);
            this.opened = false;
            this.target = null;
        } else if (RatWork.isNear(this.rat, Vec3.atBottomCenterOf(this.target), CHEST_REACH)) {
            this.rat.getNavigation().stop();
            RatRaidChestGoal.setLid(this.rat.level(), this.target, true);
            this.opened = true;
        } else {
            repath();
        }
    }

    // Actions

    private boolean take(BlockPos pos, Predicate<ItemStack> filter) {
        Container chest = RatWork.containerAt(this.rat.level(), pos);
        if (chest == null) return false;
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            ItemStack stack = chest.getItem(slot);
            if (!filter.test(stack)) continue;
            ItemStack rest = this.rat.storeHarvest(stack.copy());
            chest.setItem(slot, rest);
            chest.setChanged();
            return rest.getCount() < stack.getCount() || rest.isEmpty();
        }
        return false;
    }

    private void load(SmokerBlockEntity smoker) {
        SimpleContainer bag = this.rat.getHarvest();
        for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            ItemStack stack = bag.getItem(slot);
            if (isRaw(stack)) bag.setItem(slot, insert(smoker, SLOT_INPUT, stack));
            else if (isFuel(stack)) bag.setItem(slot, insert(smoker, SLOT_FUEL, stack));
        }
        this.rat.updateCarried();
        this.rat.playSound(SoundEvents.ITEM_PICKUP, 0.4F, 0.8F);
    }

    private static ItemStack insert(Container container, int slot, ItemStack stack) {
        ItemStack current = container.getItem(slot);
        if (current.isEmpty()) {
            container.setItem(slot, stack);
            return ItemStack.EMPTY;
        }
        if (!ItemStack.isSameItemSameComponents(current, stack)) return stack;
        int moved = Math.min(stack.getCount(), current.getMaxStackSize() - current.getCount());
        current.grow(moved);
        stack.shrink(moved);
        return stack.isEmpty() ? ItemStack.EMPTY : stack;
    }

    private void collect(SmokerBlockEntity smoker) {
        ItemStack cooked = smoker.getItem(SLOT_RESULT);
        if (cooked.isEmpty()) return;
        smoker.setItem(SLOT_RESULT, this.rat.storeHarvest(cooked.copy()));
        this.rat.playSound(SoundEvents.ITEM_PICKUP, 0.4F, 1.4F);
    }
}
