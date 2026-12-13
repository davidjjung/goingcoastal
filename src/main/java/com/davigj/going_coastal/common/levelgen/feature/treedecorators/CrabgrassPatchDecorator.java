
package com.davigj.going_coastal.common.levelgen.feature.treedecorators;

import com.davigj.going_coastal.core.other.tags.GCBiomeTags;
import com.davigj.going_coastal.core.other.tags.GCBlockTags;
import com.davigj.going_coastal.core.registry.GCFeatures;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

public class CrabgrassPatchDecorator extends TreeDecorator {
    public static final MapCodec<CrabgrassPatchDecorator> CODEC = RecordCodecBuilder.mapCodec(codec ->
            codec.group(
                    BlockStateProvider.CODEC.fieldOf("normal_provider").forGetter(instance -> instance.normalProvider),
                    BlockStateProvider.CODEC.fieldOf("coastal_provider").forGetter(instance -> instance.coastalProvider)
            ).apply(codec, CrabgrassPatchDecorator::new));

    private final BlockStateProvider normalProvider;
    private final BlockStateProvider coastalProvider;

    public CrabgrassPatchDecorator(BlockStateProvider normalProvider, BlockStateProvider coastalProvider) {
        this.normalProvider = normalProvider;
        this.coastalProvider = coastalProvider;
    }

    public void place(TreeDecorator.Context context) {
        if (!(context.level() instanceof WorldGenLevel level)) return;

        RandomSource random = context.random();
        BlockPos pos = getLowestBlockPos(context.logs());

        BlockStateProvider provider = level.getBiome(pos).is(GCBiomeTags.HAS_COASTAL_CRABGRASS_DECOR)
                ? this.coastalProvider : this.normalProvider;

        for (int j = 0; j < 84; ++j) {
            BlockPos offsetPos = pos.offset(
                    random.nextInt(6) - random.nextInt(6),
                    random.nextInt(4) - random.nextInt(4),
                    random.nextInt(6) - random.nextInt(6));

            if (level.isStateAtPosition(offsetPos.below(), state ->
                    state.is(GCBlockTags.CRABGRASS_MAY_PLACE_ON))) {
                if (context.isAir(offsetPos)) {
                    context.setBlock(offsetPos, provider.getState(random, offsetPos));
                }
            }
        }
    }

    public static BlockPos getLowestBlockPos(ObjectArrayList<BlockPos> positions) {
        BlockPos lowest = positions.get(0);
        ObjectListIterator<BlockPos> iterator = positions.iterator();

        while (iterator.hasNext()) {
            BlockPos pos = iterator.next();
            if (pos.getY() < lowest.getY()) {
                lowest = pos;
            }
        }

        return lowest;
    }

    protected TreeDecoratorType<?> type() {
        return GCFeatures.CRABGRASS_PATCH.get();
    }
}
