package net.raptorzizi.fangs_n_claws.entity.rat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class RatRaidChestGoal extends Goal {

    private static final int SEARCH_RADIUS = 10;
    private static final int SEARCH_HEIGHT = 3;
    private static final int COOLDOWN_MIN = 1200;
    private static final int COOLDOWN_SPREAD = 2400;
    private static final double REACH = 1.8;
    private static final int OPEN_TICKS = 15;
    private static final int GIVE_UP_TICKS = 300;
    private static final int REPATH_INTERVAL = 20;
    private static final double SPEED = 0.9;
    private static final int NO_SLOT = -1;

    private final RatEntity rat;
    private int cooldown;
    @Nullable
    private BlockPos container;
    private int ticks;
    private int openTicks;
    private boolean opened;

    public RatRaidChestGoal(RatEntity rat) {
        this.rat = rat;
        this.cooldown = rat.getRandom().nextInt(COOLDOWN_MIN + COOLDOWN_SPREAD);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public static boolean isFood(ItemStack stack) {
        return RatEntity.isCheese(stack) || stack.has(DataComponents.FOOD);
    }

    private static int findFoodSlot(Container inventory) {
        int food = NO_SLOT;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;
            if (RatEntity.isCheese(stack)) return slot;
            if (food == NO_SLOT && stack.has(DataComponents.FOOD)) food = slot;
        }
        return food;
    }

    @Nullable
    private static RandomizableContainerBlockEntity raidable(BlockEntity blockEntity) {
        if (!(blockEntity instanceof ChestBlockEntity) && !(blockEntity instanceof BarrelBlockEntity)) return null;
        RandomizableContainerBlockEntity container = (RandomizableContainerBlockEntity) blockEntity;
        return container.getLootTable() == null ? container : null;
    }

    @Nullable
    private BlockPos findContainer() {
        Level level = this.rat.level();
        BlockPos origin = this.rat.blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;

        for (int cx = SectionPos.blockToSectionCoord(origin.getX() - SEARCH_RADIUS);
             cx <= SectionPos.blockToSectionCoord(origin.getX() + SEARCH_RADIUS); cx++) {
            for (int cz = SectionPos.blockToSectionCoord(origin.getZ() - SEARCH_RADIUS);
                 cz <= SectionPos.blockToSectionCoord(origin.getZ() + SEARCH_RADIUS); cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    BlockPos pos = blockEntity.getBlockPos();
                    if (Math.abs(pos.getX() - origin.getX()) > SEARCH_RADIUS
                            || Math.abs(pos.getZ() - origin.getZ()) > SEARCH_RADIUS
                            || Math.abs(pos.getY() - origin.getY()) > SEARCH_HEIGHT) continue;
                    RandomizableContainerBlockEntity inventory = raidable(blockEntity);
                    if (inventory == null || findFoodSlot(inventory) == NO_SLOT) continue;
                    double distance = pos.distSqr(origin);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos.immutable();
                    }
                }
            }
        }
        return best;
    }

    @Override
    public boolean canUse() {
        if (--this.cooldown > 0) return false;
        this.cooldown = COOLDOWN_MIN + this.rat.getRandom().nextInt(COOLDOWN_SPREAD);
        if (this.rat.isTame() || this.rat.isBaby() || this.rat.isOnHead() || this.rat.getTarget() != null
                || !this.rat.getMainHandItem().isEmpty()) return false;
        this.container = findContainer();
        return this.container != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.container != null && this.ticks < GIVE_UP_TICKS && this.rat.getTarget() == null
                && this.rat.getMainHandItem().isEmpty();
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.openTicks = 0;
        this.opened = false;
        moveToContainer();
    }

    @Override
    public void stop() {
        if (this.opened && this.container != null) setLid(this.rat.level(), this.container, false);
        this.container = null;
        this.opened = false;
        this.rat.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private void moveToContainer() {
        if (this.container == null) return;
        this.rat.getNavigation().moveTo(this.container.getX() + 0.5, this.container.getY(),
                this.container.getZ() + 0.5, SPEED);
    }

    @Override
    public void tick() {
        if (this.container == null) return;
        this.ticks++;
        Vec3 center = Vec3.atCenterOf(this.container);
        this.rat.getLookControl().setLookAt(center.x, center.y, center.z);

        if (this.opened) {
            if (++this.openTicks >= OPEN_TICKS) {
                steal();
                setLid(this.rat.level(), this.container, false);
                this.opened = false;
                this.container = null;
            }
            return;
        }

        if (this.rat.position().distanceToSqr(center) <= REACH * REACH + 0.25) {
            this.rat.getNavigation().stop();
            setLid(this.rat.level(), this.container, true);
            this.opened = true;
        } else if (this.ticks % REPATH_INTERVAL == 0) {
            moveToContainer();
        }
    }

    private void steal() {
        if (this.container == null) return;
        RandomizableContainerBlockEntity inventory = raidable(this.rat.level().getBlockEntity(this.container));
        if (inventory == null) return;
        int slot = findFoodSlot(inventory);
        if (slot == NO_SLOT) return;

        ItemStack stolen = inventory.removeItem(slot, 1);
        inventory.setChanged();
        this.rat.setItemSlot(EquipmentSlot.MAINHAND, stolen);
        this.rat.playSound(SoundEvents.ITEM_PICKUP, 0.5F, 1.4F);
    }

    static void setLid(Level level, BlockPos pos, boolean open) {
        BlockState state = level.getBlockState(pos);
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity) {
            if (ChestBlockEntity.getOpenCount(level, pos) > 0) return;
            level.blockEvent(pos, state.getBlock(), 1, open ? 1 : 0);
            level.playSound(null, pos, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE,
                    SoundSource.BLOCKS, 0.4F, 1.2F);
        } else if (state.hasProperty(BarrelBlock.OPEN)) {
            if (open && state.getValue(BarrelBlock.OPEN)) return;
            level.setBlock(pos, state.setValue(BarrelBlock.OPEN, open), 3);
            level.playSound(null, pos, open ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE,
                    SoundSource.BLOCKS, 0.4F, 1.2F);
        }
    }
}
