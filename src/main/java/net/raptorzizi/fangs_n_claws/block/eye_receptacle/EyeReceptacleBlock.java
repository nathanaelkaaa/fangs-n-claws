package net.raptorzizi.fangs_n_claws.block.eye_receptacle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.raptorzizi.fangs_n_claws.registries.BlockEntityRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EyeReceptacleBlock extends BaseEntityBlock {

    public static final MapCodec<EyeReceptacleBlock> CODEC = simpleCodec(EyeReceptacleBlock::new);

    public static final EnumProperty<EyeReceptacleEye> EYE = EnumProperty.create("eye", EyeReceptacleEye.class);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    // Shapes
    private static final VoxelShape SOCLE_SHAPE = Block.box(0, 0, 0, 16, 7, 16);
    private static final VoxelShape EYE_SHAPE = Block.box(3.5, 7, 3.5, 12.5, 16, 12.5);
    private static final VoxelShape FULL_SHAPE = Shapes.or(SOCLE_SHAPE, EYE_SHAPE);

    private static final int SIGNAL_STRENGTH = 15;

    public EyeReceptacleBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(EYE, EyeReceptacleEye.NONE)
                .setValue(POWERED, false));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EYE, POWERED);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter level,
                                           @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return state.getValue(EYE) == EyeReceptacleEye.NONE ? SOCLE_SHAPE : FULL_SHAPE;
    }

    // Interaction

    @Override
    protected @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state,
                                                       @NotNull Level level, @NotNull BlockPos pos,
                                                       @NotNull Player player, @NotNull InteractionHand hand,
                                                       @NotNull BlockHitResult hit) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        EyeReceptacleEye eye = EyeReceptacleEye.fromItem(stack);
        if (eye == EyeReceptacleEye.NONE) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;

        EyeReceptacleEye current = state.getValue(EYE);
        if (current == eye) return ItemInteractionResult.CONSUME;

        if (!level.isClientSide()) {
            if (current != EyeReceptacleEye.NONE) giveBack(player, current);
            stack.consume(1, player);
            level.setBlock(pos, state.setValue(EYE, eye).setValue(POWERED, false), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level,
                                                        @NotNull BlockPos pos, @NotNull Player player,
                                                        @NotNull BlockHitResult hit) {
        EyeReceptacleEye current = state.getValue(EYE);
        if (current == EyeReceptacleEye.NONE) return InteractionResult.PASS;

        if (!level.isClientSide()) {
            giveBack(player, current);
            level.setBlock(pos, state.setValue(EYE, EyeReceptacleEye.NONE).setValue(POWERED, false), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static void giveBack(Player player, EyeReceptacleEye eye) {
        ItemStack stack = eye.toStack();
        if (!player.addItem(stack)) player.drop(stack, false);
    }

    // Redstone

    @Override
    protected boolean isSignalSource(BlockState state) {
        return state.getValue(EYE).emitsSignal();
    }

    @Override
    protected int getSignal(BlockState state, @NotNull BlockGetter level,
                            @NotNull BlockPos pos, @NotNull Direction direction) {
        return state.getValue(EYE).emitsSignal() && state.getValue(POWERED) ? SIGNAL_STRENGTH : 0;
    }

    // Block entity

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new EyeReceptacleBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level,
                                                                  @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        return createTickerHelper(type, BlockEntityRegistry.EYE_RECEPTACLE.get(),
                level.isClientSide() ? EyeReceptacleBlockEntity::clientTick : EyeReceptacleBlockEntity::serverTick);
    }
}
