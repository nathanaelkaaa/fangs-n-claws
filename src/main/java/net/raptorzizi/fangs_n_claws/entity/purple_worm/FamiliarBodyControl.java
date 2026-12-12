package net.raptorzizi.fangs_n_claws.entity.purple_worm;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;

public class FamiliarBodyControl extends BodyRotationControl {

    private static final double MOVING_EPSILON_SQR = 2.5E-7;
    private static final float COMBAT_TURN_SPEED = 10.0F;

    private final Mob mob;

    public FamiliarBodyControl(Mob mob) {
        super(mob);
        this.mob = mob;
    }

    @Override
    public void clientTick() {
        double dx = mob.getX() - mob.xo;
        double dz = mob.getZ() - mob.zo;
        boolean moving = dx * dx + dz * dz > MOVING_EPSILON_SQR;

        if (moving) {
            mob.yBodyRot = mob.getYRot();
        } else if (mob.getTarget() != null) {
            mob.yBodyRot = Mth.approachDegrees(mob.yBodyRot, mob.yHeadRot, COMBAT_TURN_SPEED);
        }
        mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, mob.yBodyRot, mob.getMaxHeadYRot());
    }
}
