package net.raptorzizi.fangs_n_claws.block.cheese;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class CheeseBlock extends Block {

    public static final int MAX_BITES = 7;
    public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, MAX_BITES);

    private static final int[][] EIGHTHS = {
            {0, 8, 0}, {8, 8, 0}, {0, 8, 8}, {8, 8, 8},
            {0, 0, 0}, {8, 0, 0}, {0, 0, 8}, {8, 0, 8}
    };
    private static final double EIGHTH = 8.0;

    private static final VoxelShape[] SHAPES = new VoxelShape[MAX_BITES + 1];

    static {
        for (int bites = 0; bites <= MAX_BITES; bites++) {
            VoxelShape shape = Shapes.empty();
            for (int i = bites; i < EIGHTHS.length; i++) {
                int[] corner = EIGHTHS[i];
                shape = Shapes.or(shape, Block.box(corner[0], corner[1], corner[2],
                        corner[0] + EIGHTH, corner[1] + EIGHTH, corner[2] + EIGHTH));
            }
            SHAPES[bites] = shape.optimize();
        }
    }

    public CheeseBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_YELLOW)
                .strength(0.5F)
                .sound(SoundType.CORAL_BLOCK));
        this.registerDefaultState(this.stateDefinition.any().setValue(BITES, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BITES);
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos,
                                           @NotNull CollisionContext context) {
        return SHAPES[state.getValue(BITES)];
    }

    public static boolean bite(Level level, BlockPos pos, BlockState state) {
        int bites = state.getValue(BITES);
        if (level instanceof ServerLevel server) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.05);
        }
        level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.BLOCKS, 0.8F,
                0.9F + level.random.nextFloat() * 0.3F);

        if (bites >= MAX_BITES) {
            level.removeBlock(pos, false);
            return true;
        }
        level.setBlock(pos, state.setValue(BITES, bites + 1), Block.UPDATE_ALL);
        return false;
    }
}
