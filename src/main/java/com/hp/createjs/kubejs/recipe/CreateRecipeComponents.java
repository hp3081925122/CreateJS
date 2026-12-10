package com.hp.createjs.kubejs.recipe;

import com.simibubi.create.Create;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import dev.latvian.mods.kubejs.recipe.component.EnumComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Create 配方组件类型集中定义。
 */
public interface CreateRecipeComponents {
    RecipeComponentType<HeatCondition> HEAT_CONDITION = EnumComponent.of(
            Create.asResource("heat_condition"),
            HeatCondition.class,
            HeatCondition.CODEC
    );

    RecipeComponentType<SizedFluidIngredient> SIZED_FLUID_INGREDIENT = CreateSizedFluidIngredientComponent.TYPE;
}
