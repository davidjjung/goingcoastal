package com.davigj.going_coastal.core.registry;

import com.davigj.going_coastal.common.item.JamBottleItem;
import com.davigj.going_coastal.core.GoingCoastal;
import com.teamabnormals.blueprint.core.util.item.CreativeModeTabContentsPopulator;
import com.teamabnormals.blueprint.core.util.registry.ItemSubRegistryHelper;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.davigj.going_coastal.core.other.compat.ModConstants.BNC;

public class GCItems {
    public static final ItemSubRegistryHelper ITEMS = GoingCoastal.REGISTRY_HELPER.getItemSubHelper();
    public static final DeferredItem<Item> CRABAPPLES = ITEMS.createItem("crabapples", () -> {return new Item((new Item.Properties()).food(GCFoods.CRABAPPLES));});
    public static final DeferredItem<Item> CRABAPPLE_JAM = ITEMS.createItem("crabapple_jam", () -> {return new JamBottleItem((new Item.Properties()).food(GCFoods.CRABAPPLE_JAM));});

    public static void setupTabEditors() {
        CreativeModeTabContentsPopulator.mod(GoingCoastal.MOD_ID).tab(CreativeModeTabs.FOOD_AND_DRINKS)
                .addItemsBefore(Ingredient.of(Items.CHORUS_FRUIT), CRABAPPLES);
        if (BNC) {
            CreativeModeTabContentsPopulator.mod(GoingCoastal.MOD_ID).tab(CreativeModeTabs.FOOD_AND_DRINKS)
                    .addItemsAfter(Ingredient.of(Items.HONEY_BOTTLE), CRABAPPLE_JAM);
        }
    }

    public static final class GCFoods {
        public static final FoodProperties CRABAPPLES = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F).build();
        public static final FoodProperties CRABAPPLE_JAM = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.4F).alwaysEdible().build();
    }
}
