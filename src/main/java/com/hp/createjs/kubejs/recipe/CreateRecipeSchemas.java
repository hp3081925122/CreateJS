package com.hp.createjs.kubejs.recipe;

import com.mojang.datafixers.util.Either;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.latvian.mods.kubejs.fluid.OutputFluid;
import dev.latvian.mods.kubejs.item.InputItem;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.NestedRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.component.TimeComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import dev.latvian.mods.kubejs.recipe.schema.minecraft.ShapedRecipeSchema;
import net.minecraft.world.item.ItemStack;

/**
 * Create 6.0 全套 17 种配方 KubeJS 6 Schema 注册表（1.20.1）：
 * 完整对齐 1.21.1 CreateJS 全部脚本调用签名与链式方法。
 */
public final class CreateRecipeSchemas {
    private static final RecipeKey<Either<OutputFluid, OutputItem>[]> RESULTS =
            CreateFluidOutputComponent.INSTANCE.or(CreateProcessingOutputComponent.INSTANCE).asArray().key("results");

    private static final RecipeKey<Either<FluidIngredient, InputItem>[]> INGREDIENTS =
            CreateIngredientArrayComponent.INSTANCE.key("ingredients");

    private static final RecipeKey<Long> PROCESSING_TIME =
            TimeComponent.TICKS.key("processingTime").optional(100L);

    private static final RecipeKey<Long> PROCESSING_TIME_REQUIRED =
            TimeComponent.TICKS.key("processingTime").optional(100L).alwaysWrite();

    private static final RecipeKey<String> HEAT_REQUIREMENT =
            StringComponent.ANY.key("heatRequirement").optional("none").exclude();

    private static final RecipeKey<Boolean> KEEP_HELD_ITEM =
            BooleanComponent.BOOLEAN.key("keepHeldItem").optional(false).exclude();

    private static final RecipeKey<Boolean> ACCEPT_MIRRORED =
            BooleanComponent.BOOLEAN.key("acceptMirrored").optional(true).alwaysWrite();

    private static final RecipeKey<OutputItem[]> SEQ_RESULTS =
            CreateProcessingOutputComponent.INSTANCE.asArray().key("results");

    private static final RecipeKey<InputItem> SEQ_INGREDIENT =
            ItemComponents.INPUT.key("ingredient");

    private static final RecipeKey<RecipeJS[]> SEQ_SEQUENCE =
            NestedRecipeComponent.RECIPE_ARRAY.key("sequence");

    private static final RecipeKey<OutputItem> SEQ_TRANSITIONAL_ITEM =
            CreateProcessingOutputComponent.INSTANCE.key("transitionalItem")
                    .optional(type -> OutputItem.of(new ItemStack(AllItems.INCOMPLETE_PRECISION_MECHANISM.get()), Double.NaN));

    private static final RecipeKey<Integer> SEQ_LOOPS =
            NumberComponent.intRange(0, Integer.MAX_VALUE).key("loops").optional(5);

    /**
     * 加工类配方扩展 JS 对象：提供与 1.21.1 及原版 KubeJS Create 一致的链式便捷方法。
     */
    public static class ProcessingRecipeJS extends RecipeJS {
        public ProcessingRecipeJS heated() {
            setValue(HEAT_REQUIREMENT, "heated");
            return this;
        }

        public ProcessingRecipeJS superheated() {
            setValue(HEAT_REQUIREMENT, "superheated");
            return this;
        }

        public ProcessingRecipeJS processingTime(long ticks) {
            if (getAllValueMap().containsKey("processingTime")) {
                set("processingTime", ticks);
            }
            return this;
        }

        public ProcessingRecipeJS keepHeldItem() {
            setValue(KEEP_HELD_ITEM, true);
            return this;
        }

        public ProcessingRecipeJS keepHeldItem(boolean keep) {
            setValue(KEEP_HELD_ITEM, keep);
            return this;
        }
    }

    /**
     * 动力合成配方扩展 JS 对象。
     */
    public static class MechanicalCraftingRecipeJS extends RecipeJS {
        public MechanicalCraftingRecipeJS acceptMirrored(boolean accept) {
            setValue(ACCEPT_MIRRORED, accept);
            return this;
        }
    }

    /**
     * 序列组装配方扩展 JS 对象。
     */
    public static class SequencedAssemblyRecipeJS extends RecipeJS {
        public SequencedAssemblyRecipeJS transitionalItem(Object item) {
            setValue(SEQ_TRANSITIONAL_ITEM, CreateProcessingOutputComponent.INSTANCE.read(this, item));
            return this;
        }

        public SequencedAssemblyRecipeJS loops(int loops) {
            setValue(SEQ_LOOPS, Math.max(0, loops));
            return this;
        }
    }

    private static final RecipeSchema PROCESSING = new RecipeSchema(
            ProcessingRecipeJS.class,
            ProcessingRecipeJS::new,
            RESULTS,
            INGREDIENTS,
            PROCESSING_TIME,
            HEAT_REQUIREMENT
    );

    private static final RecipeSchema PROCESSING_WITH_TIME = new RecipeSchema(
            ProcessingRecipeJS.class,
            ProcessingRecipeJS::new,
            RESULTS,
            INGREDIENTS,
            PROCESSING_TIME_REQUIRED,
            HEAT_REQUIREMENT
    );

    private static final RecipeSchema ITEM_APPLICATION = new RecipeSchema(
            ProcessingRecipeJS.class,
            ProcessingRecipeJS::new,
            RESULTS,
            INGREDIENTS,
            PROCESSING_TIME,
            HEAT_REQUIREMENT,
            KEEP_HELD_ITEM
    );

    private static final RecipeSchema MECHANICAL_CRAFTING = new RecipeSchema(
            MechanicalCraftingRecipeJS.class,
            MechanicalCraftingRecipeJS::new,
            ShapedRecipeSchema.RESULT,
            ShapedRecipeSchema.PATTERN,
            ShapedRecipeSchema.KEY,
            ACCEPT_MIRRORED
    );

    private static final RecipeSchema SEQUENCED_ASSEMBLY = new RecipeSchema(
            SequencedAssemblyRecipeJS.class,
            SequencedAssemblyRecipeJS::new,
            SEQ_RESULTS,
            SEQ_INGREDIENT,
            SEQ_SEQUENCE,
            SEQ_TRANSITIONAL_ITEM,
            SEQ_LOOPS
    );

    private CreateRecipeSchemas() {
    }

    public static void register(RegisterRecipeSchemasEvent event) {
        RecipeNamespace create = event.namespace("create");
        // 17 种 Create 6.0 全套配方 Schema
        create.register("basin", PROCESSING);
        create.register("compacting", PROCESSING);
        create.register("conversion", PROCESSING);
        create.register("crushing", PROCESSING_WITH_TIME);
        create.register("cutting", PROCESSING_WITH_TIME);
        create.register("deploying", ITEM_APPLICATION);
        create.register("emptying", PROCESSING);
        create.register("filling", PROCESSING);
        create.register("haunting", PROCESSING);
        create.register("item_application", ITEM_APPLICATION);
        create.register("mechanical_crafting", MECHANICAL_CRAFTING);
        create.register("milling", PROCESSING_WITH_TIME);
        create.register("mixing", PROCESSING);
        create.register("pressing", PROCESSING);
        create.register("sandpaper_polishing", PROCESSING);
        create.register("sequenced_assembly", SEQUENCED_ASSEMBLY);
        create.register("splashing", PROCESSING);
    }
}
