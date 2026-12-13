package net.raptorzizi.fangs_n_claws.block.cheese;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.raptorzizi.fangs_n_claws.registries.BlocksRegistry;
import org.jetbrains.annotations.NotNull;

public class MilkCauldronBlock extends AbstractCauldronBlock {

    public static final MapCodec<MilkCauldronBlock> CODEC = simpleCodec(p -> new MilkCauldronBlock());

    public static final int CURDLE_TICKS = 24000;

    public static final CauldronInteraction.InteractionMap INTERACTIONS = CauldronInteraction.newInteractionMap("milk");

    public MilkCauldronBlock() {
        super(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON), INTERACTIONS);
    }

    public static void registerInteractions() {
        CauldronInteraction.EMPTY.map().put(Items.MILK_BUCKET, (state, level, pos, player, hand, stack) ->
                CauldronInteraction.emptyBucket(level, pos, player, hand, stack,
                        BlocksRegistry.MILK_CAULDRON.get().defaultBlockState(), SoundEvents.BUCKET_EMPTY));
        INTERACTIONS.map().put(Items.BUCKET, (state, level, pos, player, hand, stack) ->
                CauldronInteraction.fillBucket(state, level, pos, player, hand, stack,
                        new ItemStack(Items.MILK_BUCKET), s -> true, SoundEvents.BUCKET_FILL));
    }

    @Override
    protected @NotNull MapCodec<? extends AbstractCauldronBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean isFull(@NotNull BlockState state) {
        return true;
    }

    @Override
    protected double getContentHeight(@NotNull BlockState state) {
        return 0.9375;
    }

    @Override
    public void onPlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                        @NotNull BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this)) level.scheduleTick(pos, this, CURDLE_TICKS);
    }

    @Override
    protected void tick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos,
                        @NotNull RandomSource random) {
        level.setBlockAndUpdate(pos, BlocksRegistry.CHEESE_CAULDRON.get().defaultBlockState());
        level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.8F, 0.8F);
    }
}
