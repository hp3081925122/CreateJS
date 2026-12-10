package com.hp.createjs.kubejs.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hp.createjs.kubejs.wrapper.CreateItemWrapper;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.ItemMatch;
import dev.latvian.mods.kubejs.recipe.OutputReplacement;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.ReplacementMatch;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/**
 * Create 概率输出配方组件（1.20.1）：
 * 支持 CreateItem.of、"2x item @ 50%" 简写与序列组装权重输出，且在 replaceOutput 时完整保留原概率与 NBT。
 */
public final class CreateProcessingOutputComponent implements RecipeComponent<OutputItem> {
    public static final CreateProcessingOutputComponent INSTANCE = new CreateProcessingOutputComponent();

    private CreateProcessingOutputComponent() {
    }

    @Override
    public ComponentRole role() {
        return ComponentRole.OUTPUT;
    }

    @Override
    public String componentType() {
        return "create:processing_output";
    }

    @Override
    public Class<?> componentClass() {
        return OutputItem.class;
    }

    @Override
    public boolean hasPriority(RecipeJS recipe, Object from) {
        return from instanceof ProcessingOutput
                || from instanceof OutputItem
                || from instanceof ItemStack
                || (from instanceof CharSequence cs && CreateItemWrapper.isChanceString(cs.toString()))
                || ItemComponents.OUTPUT.hasPriority(recipe, from);
    }

    @Override
    public JsonElement write(RecipeJS recipe, OutputItem value) {
        if (value == null || value.isEmpty()) {
            return new JsonObject();
        }
        JsonObject json = new JsonObject();
        json.addProperty("item", BuiltInRegistries.ITEM.getKey(value.item.getItem()).toString());
        if (value.item.getCount() != 1) {
            json.addProperty("count", value.item.getCount());
        }
        if (value.item.hasTag() && value.item.getTag() != null) {
            json.addProperty("nbt", value.item.getTag().toString());
        }
        if (value.hasChance() && value.getChance() != 1.0) {
            json.addProperty("chance", value.getChance());
        }
        return json;
    }

    @Override
    public OutputItem read(RecipeJS recipe, Object from) {
        return CreateItemWrapper.toOutputItem(from);
    }

    @Override
    public boolean isOutput(RecipeJS recipe, OutputItem value, ReplacementMatch match) {
        return value != null && !value.isEmpty() && match instanceof ItemMatch itemMatch && itemMatch.contains(value.item);
    }

    @Override
    public OutputItem replaceOutput(RecipeJS recipe, OutputItem original, ReplacementMatch match, OutputReplacement with) {
        if (!isOutput(recipe, original, match)) {
            return original;
        }
        Object rawReplaced = with.replaceOutput(recipe, match, with);
        OutputItem replacement = CreateItemWrapper.toOutputItem(rawReplaced);
        if (replacement.isEmpty()) {
            return original;
        }
        // 新产物未显式指定概率时，完整保留原产物的概率/权重
        if (!replacement.hasChance() && original.hasChance()) {
            return replacement.withChance(original.getChance());
        }
        return replacement;
    }

    @Override
    public String toString() {
        return "create:processing_output";
    }
}
