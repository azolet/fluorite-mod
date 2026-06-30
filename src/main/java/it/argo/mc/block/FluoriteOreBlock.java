package it.argo.mc.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

public class FluoriteOreBlock extends Block {
    public static final BooleanProperty LIT = BooleanProperty.of("lit");

    public FluoriteOreBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState().with(LIT, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public boolean hasRandomTicks(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        boolean isDay = world.isDay();
        boolean isLit = state.get(LIT);

        if (isDay && isLit) {
            world.setBlockState(pos, state.with(LIT, false), 3);
        } else if (!isDay && !isLit) {
            world.setBlockState(pos, state.with(LIT, true), 3);
        }
    }
}
