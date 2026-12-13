package dev.latvian.mods.kubejs.create;

import com.hp.createjs.kubejs.recipe.CreateProcessingOutputComponent;
import com.simibubi.create.AllItems;
import dev.latvian.mods.kubejs.item.InputItem;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.NestedRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

/**
 * 原版 SequencedAssemblyRecipeSchema 兼容接口（1.20.1）。
 */
public interface SequencedAssemblyRecipeSchema {
    RecipeKey<OutputItem[]> RESULTS = CreateProcessingOutputComponent.INSTANCE.asArray().key("results");
    RecipeKey<InputItem> INGREDIENT = ItemComponents.INPUT.key("ingredient");
    RecipeKey<RecipeJS[]> SEQUENCE = NestedRecipeComponent.RECIPE_ARRAY.key("sequence");
    RecipeKey<OutputItem> TRANSITIONAL_ITEM = CreateProcessingOutputComponent.INSTANCE.key("transitionalItem")
            .optional(type -> OutputItem.of(new ItemStack(AllItems.INCOMPLETE_PRECISION_MECHANISM.get()), Double.NaN));
    RecipeKey<Integer> LOOPS = NumberComponent.intRange(0, Integer.MAX_VALUE).key("loops").optional(5);

    class SequencedAssemblyRecipeJS extends RecipeJS {
        @Override
        public void afterLoaded() {
            super.afterLoaded();
        }

        @Override
        public Recipe<?> createRecipe() {
            return super.createRecipe();
        }
    }

    RecipeSchema SCHEMA = new RecipeSchema(
            SequencedAssemblyRecipeJS.class,
            SequencedAssemblyRecipeJS::new,
            RESULTS,
            INGREDIENT,
            SEQUENCE,
            TRANSITIONAL_ITEM,
            LOOPS
    );
}
