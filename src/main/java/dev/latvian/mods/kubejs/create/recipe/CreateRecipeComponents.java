package dev.latvian.mods.kubejs.create.recipe;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * 原版 CreateRecipeComponents 兼容接口：直接指向 CreateJS 已注册的配方组件实例。
 */
public interface CreateRecipeComponents {
    RecipeComponentType<HeatCondition> HEAT_CONDITION =
            com.hp.createjs.kubejs.recipe.CreateRecipeComponents.HEAT_CONDITION;

    RecipeComponentType<SizedFluidIngredient> SIZED_FLUID_INGREDIENT =
            com.hp.createjs.kubejs.recipe.CreateRecipeComponents.SIZED_FLUID_INGREDIENT;
}
