package net.raptorzizi.fangs_n_claws.entity.tomahawk;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

public class TomahawkDispenseBehavior extends DefaultDispenseItemBehavior {

    private static final float POWER       = 1.1f;
    private static final float UNCERTAINTY = 6.0f;

    private boolean thrown;

    @Override
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        ServerLevel level = source.level();
        this.thrown = TomahawkThrow.isTomahawk(stack, level);
        if (!this.thrown) return super.execute(source, stack);

        Direction dir = source.state().getValue(DispenserBlock.FACING);
        Position pos = DispenserBlock.getDispensePosition(source);

        TomahawkProjectile tomahawk = new TomahawkProjectile(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
        tomahawk.setDamage(TomahawkThrow.throwDamage(stack));
        tomahawk.pickup = AbstractArrow.Pickup.ALLOWED;
        tomahawk.shoot(dir.getStepX(), dir.getStepY() + 0.1F, dir.getStepZ(), POWER, UNCERTAINTY);
        level.addFreshEntity(tomahawk);

        stack.shrink(1);
        return stack;
    }

    @Override
    protected void playSound(BlockSource source) {
        if (this.thrown) source.level().levelEvent(1002, source.pos(), 0);
        else super.playSound(source);
    }
}
