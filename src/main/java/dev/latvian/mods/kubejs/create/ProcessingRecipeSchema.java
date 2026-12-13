package dev.latvian.mods.kubejs.create;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hp.createjs.kubejs.recipe.CreateFluidInputComponent;
import com.hp.createjs.kubejs.recipe.CreateProcessingOutputComponent;
import com.mojang.datafixers.util.Either;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import dev.latvian.mods.kubejs.fluid.InputFluid;
import dev.latvian.mods.kubejs.fluid.OutputFluid;
import dev.latvian.mods.kubejs.item.InputItem;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.FluidComponents;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentWithParent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.component.TimeComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.util.MapJS;
import net.minecraftforge.fluids.FluidStack;

/**
 * 原版 ProcessingRecipeSchema 兼容接口（1.20.1）：
 * 完整保留原版全部静态常量、RecipeSchema 及 ProcessingRecipeJS / ItemApplicationRecipeJS 方法签名，
 * 同时在流体判定与概率输出读取中复用 CreateJS 的防误判与简写解析逻辑。
 */
public interface ProcessingRecipeSchema {
    RecipeKey<Either<OutputFluid, OutputItem>[]> RESULTS = FluidComponents.OUTPUT_OR_ITEM_ARRAY.key("results");
    RecipeKey<Either<InputFluid, InputItem>[]> INGREDIENTS = FluidComponents.INPUT_OR_ITEM_ARRAY.key("ingredients");

    RecipeKey<Either<InputFluid, InputItem>[]> INGREDIENTS_UNWRAPPED = new RecipeComponentWithParent<Either<InputFluid, InputItem>[]>() {
        @Override
        public RecipeComponent<Either<InputFluid, InputItem>[]> parentComponent() {
            return FluidComponents.INPUT_OR_ITEM_ARRAY;
        }

        @Override
        public JsonElement write(RecipeJS recipe, Either<InputFluid, InputItem>[] value) {
            JsonArray json = new JsonArray();
            for (Either<InputFluid, InputItem> either : value) {
                either.ifLeft(fluid -> json.add(FluidComponents.INPUT.write(recipe, fluid)))
                        .ifRight(item -> {
                            for (InputItem single : item.unwrap()) {
                                json.add(ItemComponents.INPUT.write(recipe, single));
                            }
                        });
            }
            return json;
        }
    }.key("ingredients");

    RecipeKey<Long> PROCESSING_TIME = TimeComponent.TICKS.key("processingTime").optional(100L);
    RecipeKey<Long> PROCESSING_TIME_REQUIRED = TimeComponent.TICKS.key("processingTime").optional(100L).alwaysWrite();

    RecipeKey<String> HEAT_REQUIREMENT = new StringComponent("not a valid heat condition!", s -> {
        for (HeatCondition value : HeatCondition.values()) {
            if (value.name().equalsIgnoreCase(s)) {
                return true;
            }
        }
        return false;
    }).key("heatRequirement").defaultOptional().allowEmpty();

    RecipeKey<Boolean> KEEP_HELD_ITEM = BooleanComponent.BOOLEAN.key("keepHeldItem").optional(false);

    class ProcessingRecipeJS extends RecipeJS {
        @Override
        public InputFluid readInputFluid(Object from) {
            if (from instanceof CreateInputFluid fluid) {
                return fluid;
            }
            if (from instanceof FluidIngredient fluid) {
                return new CreateInputFluid(fluid);
            }
            if (from instanceof FluidStackJS fluid) {
                return new CreateInputFluid(dev.latvian.mods.kubejs.create.platform.FluidIngredientHelper.toFluidIngredient(fluid));
            }
            if (from instanceof FluidStack fluid) {
                return new CreateInputFluid(FluidIngredient.fromFluidStack(fluid));
            }
            if (CreateFluidInputComponent.INSTANCE.hasPriority(this, from)) {
                return new CreateInputFluid(CreateFluidInputComponent.INSTANCE.read(this, from));
            }
            JsonObject json = MapJS.json(from);
            if (json != null) {
                return new CreateInputFluid(FluidIngredient.deserialize(json));
            }
            return CreateInputFluid.EMPTY;
        }

        @Override
        public JsonElement writeInputFluid(InputFluid value) {
            if (value instanceof CreateInputFluid fluid) {
                return fluid.ingredient().serialize();
            }
            if (value instanceof FluidIngredient fluid) {
                return fluid.serialize();
            }
            if (value instanceof FluidStackJS fluid) {
                return dev.latvian.mods.kubejs.create.platform.FluidIngredientHelper.toFluidIngredient(fluid).serialize();
            }
            return FluidIngredient.EMPTY.serialize();
        }

        @Override
        public boolean inputItemHasPriority(Object from) {
            if (from instanceof InputItem) {
                return true;
            }
            return !inputFluidHasPriority(from);
        }

        @Override
        public boolean inputFluidHasPriority(Object from) {
            return CreateFluidInputComponent.INSTANCE.hasPriority(this, from);
        }

        @Override
        public OutputItem readOutputItem(Object from) {
            return CreateProcessingOutputComponent.INSTANCE.read(this, from);
        }

        public RecipeJS heated() {
            return setValue(HEAT_REQUIREMENT, HeatCondition.HEATED.serialize());
        }

        public RecipeJS superheated() {
            return setValue(HEAT_REQUIREMENT, HeatCondition.SUPERHEATED.serialize());
        }
    }

    class ItemApplicationRecipeJS extends ProcessingRecipeJS {
        public RecipeJS keepHeldItem() {
            return setValue(KEEP_HELD_ITEM, true);
        }
    }

    RecipeSchema PROCESSING_DEFAULT = new RecipeSchema(
            ProcessingRecipeJS.class, ProcessingRecipeJS::new,
            RESULTS, INGREDIENTS, PROCESSING_TIME, HEAT_REQUIREMENT
    );

    RecipeSchema PROCESSING_WITH_TIME = new RecipeSchema(
            ProcessingRecipeJS.class, ProcessingRecipeJS::new,
            RESULTS, INGREDIENTS, PROCESSING_TIME_REQUIRED, HEAT_REQUIREMENT
    );

    RecipeSchema PROCESSING_UNWRAPPED = new RecipeSchema(
            ProcessingRecipeJS.class, ProcessingRecipeJS::new,
            RESULTS, INGREDIENTS_UNWRAPPED, PROCESSING_TIME, HEAT_REQUIREMENT
    );

    RecipeSchema ITEM_APPLICATION = new RecipeSchema(
            ItemApplicationRecipeJS.class, ItemApplicationRecipeJS::new,
            RESULTS, INGREDIENTS, PROCESSING_TIME, HEAT_REQUIREMENT, KEEP_HELD_ITEM
    );
}
