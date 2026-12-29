package dev.rolypolyvole.slimesmp.mixin.snowgolem;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SnowLayerBlock.class)
public abstract class SnowLayerBlockMixin extends Block {

    protected SnowLayerBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected void tick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (state.getValue(SnowLayerBlock.LAYERS) == 1) {
            level.removeBlock(pos, false);
        }
    }
}
