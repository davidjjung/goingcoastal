
package com.davigj.going_coastal.common.levelgen.feature.treedecorators;

import com.davigj.going_coastal.core.other.tags.GCBiomeTags;
import com.davigj.going_coastal.core.registry.GCBlocks;
import com.davigj.going_coastal.core.registry.GCFeatures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import org.jetbrains.annotations.NotNull;

public class CrabgrassDecorator extends TreeDecorator {
    public static final MapCodec<CrabgrassDecorator> CODEC = RecordCodecBuilder.mapCodec(codec ->
            codec.group(
                    Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(instance -> instance.probability),
                    BlockStateProvider.CODEC.fieldOf("normal_provider").forGetter(instance -> instance.normalProvider),
                    BlockStateProvider.CODEC.fieldOf("coastal_provider").forGetter(instance -> instance.coastalProvider),
                    Codec.BOOL.fieldOf("use_nearby_crabgrass").forGetter(instance -> instance.commensalism)
            ).apply(codec, CrabgrassDecorator::new));

    private final float probability;
    private final BlockStateProvider normalProvider;
    private final BlockStateProvider coastalProvider;
    private final boolean commensalism;

    public CrabgrassDecorator(float probability, BlockStateProvider normalProvider, BlockStateProvider coastalProvider, boolean useNearbyCrabgrass) {
        this.probability = probability;
        this.normalProvider = normalProvider;
        this.coastalProvider = coastalProvider;
        this.commensalism = useNearbyCrabgrass;
    }

    public void place(TreeDecorator.Context context) {
        RandomSource random = context.random();

        if (!(context.level() instanceof WorldGenLevel level)) return;

        BlockPos origin = getLowestLogPos(context.logs()).above();
        BlockStateProvider provider;

        if (this.commensalism) {
            int normalNearby = 0;
            int coastalNearby = 0;

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState state = level.getBlockState(origin.relative(direction));

                if (state.is(GCBlocks.COASTAL_CRABGRASS)) {
                    ++coastalNearby;
                } else if (state.is(GCBlocks.CRABGRASS)) {
                    ++normalNearby;
                }
            }

            if (normalNearby + coastalNearby == 0) return;

            provider = random.nextInt(normalNearby + coastalNearby) < coastalNearby ? this.coastalProvider : this.normalProvider;
        } else {
            provider = level.getBiome(origin).is(GCBiomeTags.HAS_COASTAL_CRABGRASS_DECOR) ? this.coastalProvider : this.normalProvider;
        }

        for (BlockPos pos : context.leaves()) {
            if (random.nextFloat() < this.probability && context.isAir(pos.above())) {
                context.setBlock(pos.above(), provider.getState(random, pos.above()));
            }
        }
    }

    private static BlockPos getLowestLogPos(Iterable<BlockPos> logs) {
        BlockPos lowest = null;
        for (BlockPos pos : logs) {
            if (lowest == null || pos.getY() < lowest.getY()) {
                lowest = pos;
            }
        }
        return lowest;
    }

    protected @NotNull TreeDecoratorType<?> type() {
        return GCFeatures.CRABGRASS.get();
    }
}
