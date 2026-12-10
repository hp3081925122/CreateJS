package com.hp.createjs.kubejs.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.latvian.mods.kubejs.item.InputItem;
import dev.latvian.mods.kubejs.recipe.InputReplacement;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.ReplacementMatch;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.OrRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * Create 混合原料数组组件（1.20.1）：
 * 左侧为严格流体输入（绝不抢占裸物品标签），右侧为物品输入，并自动将 "4x minecraft:blaze_powder" 展开为 4 个独立原料槽位以匹配 Create 6.0.8 的 List<Ingredient> 语义。
 */
public final class CreateIngredientArrayComponent implements RecipeComponent<Either<FluidIngredient, InputItem>[]> {
    public static final CreateIngredientArrayComponent INSTANCE = new CreateIngredientArrayComponent();
    private static final OrRecipeComponent<FluidIngredient, InputItem> SINGLE =
            CreateFluidInputComponent.INSTANCE.or(ItemComponents.INPUT);

    @SuppressWarnings("unchecked")
    private static final Either<FluidIngredient, InputItem>[] EMPTY = new Either[0];

    private CreateIngredientArrayComponent() {
    }

    @Override
    public ComponentRole role() {
        return ComponentRole.INPUT;
    }

    @Override
    public String componentType() {
        return "create:ingredient_array";
    }

    @Override
    public Class<?> componentClass() {
        return EMPTY.getClass();
    }

    @Override
    public JsonElement write(RecipeJS recipe, Either<FluidIngredient, InputItem>[] value) {
        JsonArray array = new JsonArray();
        if (value == null) {
            return array;
        }
        for (Either<FluidIngredient, InputItem> entry : value) {
            if (entry == null) {
                continue;
            }
            if (entry.left().isPresent()) {
                array.add(CreateFluidInputComponent.INSTANCE.write(recipe, entry.left().get()));
            } else if (entry.right().isPresent()) {
                InputItem item = entry.right().get();
                // Create 加工配方按单格 Ingredient 解析，将带数量前缀的输入自动展开为多个原料项
                for (InputItem single : item.unwrap()) {
                    array.add(ItemComponents.INPUT.write(recipe, single));
                }
            }
        }
        return array;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Either<FluidIngredient, InputItem>[] read(RecipeJS recipe, Object from) {
        List<Either<FluidIngredient, InputItem>> list = new ArrayList<>();
        if (from instanceof Iterable<?> iterable) {
            for (Object element : iterable) {
                addExpanded(recipe, list, SINGLE.read(recipe, element));
            }
        } else if (from instanceof Object[] arr) {
            for (Object element : arr) {
                addExpanded(recipe, list, SINGLE.read(recipe, element));
            }
        } else if (from != null) {
            addExpanded(recipe, list, SINGLE.read(recipe, from));
        }
        return list.toArray(EMPTY);
    }

    private static void addExpanded(RecipeJS recipe, List<Either<FluidIngredient, InputItem>> out, Either<FluidIngredient, InputItem> entry) {
        if (entry == null) {
            return;
        }
        if (entry.right().isPresent()) {
            InputItem input = entry.right().get();
            if (input.count > 1) {
                for (InputItem single : input.unwrap()) {
                    out.add(Either.right(single));
                }
                return;
            }
        }
        out.add(entry);
    }

    @Override
    public boolean isInput(RecipeJS recipe, Either<FluidIngredient, InputItem>[] value, ReplacementMatch match) {
        if (value == null) {
            return false;
        }
        for (Either<FluidIngredient, InputItem> entry : value) {
            if (SINGLE.isInput(recipe, entry, match)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Either<FluidIngredient, InputItem>[] replaceInput(
            RecipeJS recipe,
            Either<FluidIngredient, InputItem>[] original,
            ReplacementMatch match,
            InputReplacement with
    ) {
        if (original == null) {
            return EMPTY;
        }
        Either<FluidIngredient, InputItem>[] copy = original.clone();
        boolean changed = false;
        for (int i = 0; i < copy.length; i++) {
            Either<FluidIngredient, InputItem> replaced = SINGLE.replaceInput(recipe, copy[i], match, with);
            if (replaced != copy[i]) {
                copy[i] = replaced;
                changed = true;
            }
        }
        return changed ? copy : original;
    }

    @Override
    public String toString() {
        return "create:ingredient_array";
    }
}
