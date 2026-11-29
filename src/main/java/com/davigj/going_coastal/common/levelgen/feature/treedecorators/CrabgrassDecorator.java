
package com.davigj.going_coastal.common.levelgen.feature.treedecorators;

import com.davigj.going_coastal.core.other.tags.GCBiomeTags;
import com.davigj.going_coastal.core.registry.GCFeatures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import org.jetbrains.annotations.NotNull;

public class CrabgrassDecorator extends TreeDecorator {
    public static final MapCodec<CrabgrassDecorator> CODEC = RecordCodecBuilder.mapCodec(codec ->
            codec.group(
                    Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(instance -> instance.probability),
                    BlockStateProvider.CODEC.fieldOf("normal_provider").forGetter(instance -> instance.normalProvider),
                    BlockStateProvider.CODEC.fieldOf("coastal_provider").forGetter(instance -> instance.coastalProvider)
            ).apply(codec, CrabgrassDecorator::new));

    private final float probability;
    private final BlockStateProvider normalProvider;
    private final BlockStateProvider coastalProvider;

    public CrabgrassDecorator(float probability, BlockStateProvider normalProvider, BlockStateProvider coastalProvider) {
        this.probability = probability;
        this.normalProvider = normalProvider;
        this.coastalProvider = coastalProvider;
    }

    public void place(TreeDecorator.Context context) {
        RandomSource random = context.random();
        WorldGenLevel level = (WorldGenLevel) context.level();

        BlockPos origin = context.logs().get(0);
        BlockPos biomePos = origin;

        boolean coastal = isCoastal(level, biomePos);

        BlockStateProvider provider = coastal ? this.coastalProvider : this.normalProvider;

        for (BlockPos pos : context.leaves()) {
            if (random.nextFloat() < this.probability) {
                if (context.isAir(pos.above())) {
                    context.setBlock(pos.above(), provider.getState(random, pos.above()));
                }
            }
        }
    }

    private static boolean isCoastal(WorldGenLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        return biome.is(GCBiomeTags.HAS_COASTAL_CRABGRASS_DECOR);
    }

    protected @NotNull TreeDecoratorType<?> type() {
        return GCFeatures.CRABGRASS.get();
    }
}
