package com.hp.createjs.kubejs.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.latvian.mods.kubejs.create.CreateInputFluid;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import dev.latvian.mods.kubejs.fluid.InputFluid;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.util.UtilsJS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 修复版 Create 流体输入配方组件（1.20.1）：
 * 严格区分物品标签与流体输入，防止 OrRecipeComponent 将 "#forge:plates/iron" 等物品标签误判为流体标签。
 */
public final class CreateFluidInputComponent implements RecipeComponent<FluidIngredient> {
    public static final CreateFluidInputComponent INSTANCE = new CreateFluidInputComponent();
    private static final Pattern AMOUNT_PREFIX_PATTERN = Pattern.compile("^(\\d+)\\s*x\\s+(.+)$");

    private CreateFluidInputComponent() {
    }

    @Override
    public ComponentRole role() {
        return ComponentRole.INPUT;
    }

    @Override
    public String componentType() {
        return "create:fluid_ingredient";
    }

    @Override
    public Class<?> componentClass() {
        return FluidIngredient.class;
    }

    @Override
    public boolean hasPriority(RecipeJS recipe, Object from) {
        if (from instanceof FluidIngredient || from instanceof FluidStack || from instanceof FluidStackJS || from instanceof InputFluid || from instanceof Fluid) {
            return true;
        }
        if (from instanceof JsonObject json) {
            return isExplicitFluidJson(json);
        }
        if (from instanceof Map<?, ?> map) {
            return isExplicitFluidMap(map);
        }
        if (from instanceof CharSequence cs) {
            return isExplicitFluidString(cs.toString().trim());
        }
        return false;
    }

    @Override
    public JsonElement write(RecipeJS recipe, FluidIngredient value) {
        return value == null ? new JsonObject() : value.serialize();
    }

    @Override
    public FluidIngredient read(RecipeJS recipe, Object from) {
        if (from instanceof CreateInputFluid inputFluid) {
            return inputFluid.ingredient();
        }
        if (from instanceof FluidIngredient ingredient) {
            return ingredient;
        }
        if (from instanceof FluidStack stack) {
            if (stack.isEmpty()) {
                throw new IllegalArgumentException("Empty FluidStack cannot be used as Create fluid ingredient");
            }
            return FluidIngredient.fromFluidStack(stack);
        }
        if (from instanceof FluidStackJS stackJS) {
            if (stackJS.kjs$isEmpty()) {
                throw new IllegalArgumentException("Empty FluidStackJS cannot be used as Create fluid ingredient");
            }
            return FluidIngredient.fromFluidStack(new FluidStack(stackJS.getFluid(), (int) Math.max(1L, stackJS.getAmount()), stackJS.getNbt()));
        }
        if (from instanceof Fluid fluid) {
            if (fluid == Fluids.EMPTY) {
                throw new IllegalArgumentException("Empty Fluid cannot be used as Create fluid ingredient");
            }
            return FluidIngredient.fromFluid(fluid, 1000);
        }
        if (from instanceof JsonObject json) {
            if (!isExplicitFluidJson(json)) {
                throw new IllegalArgumentException("JSON object is not an explicit fluid ingredient");
            }
            return parseFluidJson(json);
        }
        if (from instanceof Map<?, ?> map) {
            if (!isExplicitFluidMap(map)) {
                throw new IllegalArgumentException("Map is not an explicit fluid ingredient");
            }
            return parseFluidMap(map);
        }
        if (from instanceof CharSequence cs) {
            String raw = cs.toString().trim();
            if (!isExplicitFluidString(raw)) {
                // 明确拒绝普通物品 ID 或裸物品标签，让 OrRecipeComponent 安全回落至物品分支
                throw new IllegalArgumentException("String '" + raw + "' is not an explicit fluid ingredient");
            }
            return parseExplicitFluidString(raw);
        }
        if (from instanceof InputFluid inputFluid) {
            FluidStackJS fs = FluidStackJS.of(inputFluid);
            return FluidIngredient.fromFluidStack(new FluidStack(fs.getFluid(), (int) Math.max(1L, fs.getAmount()), fs.getNbt()));
        }
        throw new IllegalArgumentException("Unsupported object for Create fluid ingredient: " + from);
    }

    private static boolean isExplicitFluidJson(JsonObject json) {
        if (json.has("item") || json.has("tag")) {
            return false;
        }
        return json.has("fluid") || json.has("fluidTag") || json.has("fluid_tag");
    }

    private static boolean isExplicitFluidMap(Map<?, ?> map) {
        if (map.containsKey("item") || map.containsKey("tag")) {
            return false;
        }
        return map.containsKey("fluid") || map.containsKey("fluidTag") || map.containsKey("fluid_tag");
    }

    private static boolean isExplicitFluidString(String raw) {
        if (raw.isEmpty()) {
            return false;
        }
        String body = raw;
        Matcher matcher = AMOUNT_PREFIX_PATTERN.matcher(raw);
        if (matcher.matches()) {
            body = matcher.group(2).trim();
        }
        if (body.startsWith("fluid:")) {
            return true;
        }
        // 裸标签字符串（如 "#forge:plates/iron" 或 "#c:plates/iron"）绝不由流体分支抢占
        if (body.startsWith("#")) {
            return false;
        }
        ResourceLocation id = ResourceLocation.tryParse(body);
        if (id == null) {
            return false;
        }
        return BuiltInRegistries.FLUID.containsKey(id) && !BuiltInRegistries.ITEM.containsKey(id);
    }

    private static FluidIngredient parseExplicitFluidString(String raw) {
        int amount = 1000;
        String body = raw;
        Matcher matcher = AMOUNT_PREFIX_PATTERN.matcher(raw);
        if (matcher.matches()) {
            amount = Math.max(1, Integer.parseInt(matcher.group(1)));
            body = matcher.group(2).trim();
        }
        if (body.startsWith("fluid:")) {
            body = body.substring("fluid:".length()).trim();
        }
        if (body.startsWith("#")) {
            ResourceLocation tagId = new ResourceLocation(body.substring(1));
            return FluidIngredient.fromTag(TagKey.create(Registries.FLUID, tagId), amount);
        }
        ResourceLocation fluidId = new ResourceLocation(body);
        Fluid fluid = BuiltInRegistries.FLUID.get(fluidId);
        if (fluid == Fluids.EMPTY) {
            throw new IllegalArgumentException("Unknown fluid id: " + fluidId);
        }
        return FluidIngredient.fromFluid(fluid, amount);
    }

    private static FluidIngredient parseFluidJson(JsonObject json) {
        if (json.has("fluid_tag") && !json.has("fluidTag")) {
            JsonObject normalized = json.deepCopy();
            String rawTag = normalized.get("fluid_tag").getAsString();
            normalized.addProperty("fluidTag", rawTag.startsWith("#") ? rawTag.substring(1) : rawTag);
            if (!normalized.has("amount")) {
                normalized.addProperty("amount", 1000);
            }
            return FluidIngredient.deserialize(normalized);
        }
        if (json.has("fluidTag")) {
            String rawTag = json.get("fluidTag").getAsString();
            int amount = json.has("amount") ? Math.max(1, json.get("amount").getAsInt()) : 1000;
            String clean = rawTag.startsWith("#") ? rawTag.substring(1) : rawTag;
            return FluidIngredient.fromTag(TagKey.create(Registries.FLUID, new ResourceLocation(clean)), amount);
        }
        if (!json.has("amount")) {
            JsonObject copy = json.deepCopy();
            copy.addProperty("amount", 1000);
            return FluidIngredient.deserialize(copy);
        }
        return FluidIngredient.deserialize(json);
    }

    private static FluidIngredient parseFluidMap(Map<?, ?> map) {
        int amount = map.containsKey("amount") ? Math.max(1, UtilsJS.parseInt(map.get("amount"), 1000)) : 1000;
        Object tagObj = map.containsKey("fluidTag") ? map.get("fluidTag") : map.get("fluid_tag");
        if (tagObj != null) {
            String tagStr = String.valueOf(tagObj).trim();
            if (tagStr.startsWith("#")) {
                tagStr = tagStr.substring(1);
            }
            return FluidIngredient.fromTag(TagKey.create(Registries.FLUID, new ResourceLocation(tagStr)), amount);
        }
        Object fluidObj = map.get("fluid");
        if (fluidObj != null) {
            ResourceLocation fluidId = new ResourceLocation(String.valueOf(fluidObj).trim());
            Fluid fluid = BuiltInRegistries.FLUID.get(fluidId);
            if (fluid == Fluids.EMPTY) {
                throw new IllegalArgumentException("Unknown fluid id in map: " + fluidId);
            }
            return FluidIngredient.fromFluid(fluid, amount);
        }
        throw new IllegalArgumentException("Invalid fluid map: " + map);
    }

    @Override
    public String toString() {
        return "create:fluid_ingredient";
    }
}
