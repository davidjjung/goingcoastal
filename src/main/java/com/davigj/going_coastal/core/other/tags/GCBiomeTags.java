package com.davigj.going_coastal.core.other.tags;

import com.teamabnormals.blueprint.core.util.TagUtil;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

import static com.davigj.going_coastal.core.GoingCoastal.MOD_ID;

public class GCBiomeTags {
    public static final TagKey<Biome> HAS_COASTAL_CRABGRASS_DECOR = biomeTag("has_coastal_crabgrass_decor");

    public GCBiomeTags() {
    }

    private static TagKey<Biome> biomeTag(String name) {
        return TagUtil.biomeTag(MOD_ID, name);
    }
}
