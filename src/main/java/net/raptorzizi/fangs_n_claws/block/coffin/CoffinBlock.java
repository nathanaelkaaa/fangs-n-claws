package net.raptorzizi.fangs_n_claws.block.coffin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class CoffinBlock extends BedBlock {

    private static final float STRENGTH = 1.5F;
    private static final float RESISTANCE = 6.0F;

    // Shape
    private static final double HEIGHT = 9.0;
    private static final VoxelShape HALF = Block.box(0.0, 0.0, 0.0, 16.0, HEIGHT, 16.0);
    private static final Map<Direction, VoxelShape> SHAPES = buildShapes();
    private static final double OCCUPANT_SEARCH = 1.0;

    public CoffinBlock() {
        super(DyeColor.BLACK, BlockBehaviour.Properties.of()
                .mapColor(MapColor.DEEPSLATE)
                .sound(SoundType.POLISHED_DEEPSLATE)
                .strength(STRENGTH, RESISTANCE)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY));
    }

    private boolean isClosed(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos head = state.getValue(PART) == BedPart.HEAD ? pos : pos.relative(state.getValue(FACING));
        BlockState headState = level.getBlockState(head);
        return headState.is(this) && headState.getValue(OCCUPIED);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (this.isClosed(level, pos, state)) {
            entity.causeFallDamage(fallDistance, 1.0F, entity.damageSources().fall());
        } else {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        BlockPos pos = entity.getOnPos();
        BlockState state = level.getBlockState(pos);
        if (state.is(this) && this.isClosed(level, pos, state)) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0, 0.0, 1.0));
        } else {
            super.updateEntityAfterFallOn(level, entity);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(getConnectedDirection(state));
    }

    private static Map<Direction, VoxelShape> buildShapes() {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            VoxelShape other = HALF.move(direction.getStepX(), 0.0, direction.getStepZ());
            shapes.put(direction, Shapes.or(HALF, other));
        }
        return shapes;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockPos head = state.getValue(PART) == BedPart.HEAD ? pos : pos.relative(state.getValue(FACING));
        BlockState headState = level.getBlockState(head);
        if (!headState.is(this) || !headState.getValue(OCCUPIED)) return super.useWithoutItem(state, level, pos, player, hitResult);
        if (level.isClientSide) return InteractionResult.SUCCESS;

        List<LivingEntity> sleepers = level.getEntitiesOfClass(LivingEntity.class, new AABB(head).inflate(OCCUPANT_SEARCH),
                entity -> entity.getSleepingPos().filter(head::equals).isPresent());
        if (sleepers.isEmpty()) {
            level.setBlock(head, headState.setValue(OCCUPIED, false), Block.UPDATE_ALL);
        } else {
            for (LivingEntity sleeper : sleepers) {
                // A player also has to leave the sleep screen
                if (sleeper instanceof Player sleepingPlayer) sleepingPlayer.stopSleepInBed(true, true);
                else sleeper.stopSleeping();
                // The one who opened the coffin is the first prey
                if (sleeper instanceof Mob mob && mob instanceof Enemy && !player.isCreative() && !player.isSpectator()) {
                    mob.setTarget(player);
                }
            }
        }
        level.playSound(null, head, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.5F, 0.6F);
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoffinBlockEntity(pos, state);
    }
}
