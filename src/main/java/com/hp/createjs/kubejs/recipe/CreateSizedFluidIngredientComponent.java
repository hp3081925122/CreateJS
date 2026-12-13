package com.hp.createjs.kubejs.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.codec.CreateCodecs;
import dev.latvian.mods.kubejs.fluid.FluidWrapper;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 修复版 Create 流体输入配方组件：
 * 严格区分物品标签与流体输入，防止 EitherRecipeComponent 将 "#c:plates/iron" 等物品标签误判为流体标签。
 */
public final class CreateSizedFluidIngredientComponent implements RecipeComponent<SizedFluidIngredient> {
    private static final Pattern AMOUNT_PREFIX_PATTERN = Pattern.compile("^(\\d+)\\s*x\\s+(.+)$");

    // 兼容 Create: Diesel Generators 等附属使用的 {"type":"fluid_tag","fluid_tag":"c:ethanol","amount":100} 旧流体标签 JSON 格式
    private static final Codec<SizedFluidIngredient> LEGACY_FLUID_TAG_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("fluid_tag").forGetter(s -> ResourceLocation.withDefaultNamespace("empty")),
            Codec.INT.optionalFieldOf("amount", 1000).forGetter(SizedFluidIngredient::amount)
    ).apply(instance, (tagId, amount) -> SizedFluidIngredient.of(TagKey.create(Registries.FLUID, tagId), Math.max(1, amount))));

    private static final Codec<SizedFluidIngredient> COMPAT_CODEC = Codec.withAlternative(
            CreateCodecs.FLAT_SIZED_FLUID_INGREDIENT_WITH_TYPE,
            Codec.withAlternative(CreateCodecs.SIZED_FLUID_INGREDIENT, LEGACY_FLUID_TAG_CODEC)
    );

    public static final RecipeComponentType<SizedFluidIngredient> TYPE = RecipeComponentType.unit(
            Create.asResource("sized_fluid_ingredient"),
            CreateSizedFluidIngredientComponent::new
    );

    private final SizedFluidIngredientComponent delegate;

    public CreateSizedFluidIngredientComponent(RecipeComponentType<?> type) {
        this.delegate = new SizedFluidIngredientComponent(type, COMPAT_CODEC, false);
    }

    @Override
    public RecipeComponentType<?> type() {
        return delegate.type();
    }

    @Override
    public Codec<SizedFluidIngredient> codec() {
        return delegate.codec();
    }

    @Override
    public TypeInfo typeInfo() {
        return delegate.typeInfo();
    }

    @Override
    public boolean allowEmpty() {
        return false;
    }

    @Override
    public boolean hasPriority(RecipeMatchContext cx, Object from) {
        if (delegate.hasPriority(cx, from)) {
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
    public SizedFluidIngredient wrap(RecipeScriptContext cx, Object from) {
        if (from instanceof SizedFluidIngredient sized) {
            return sized;
        }
        if (from instanceof FluidStack stack) {
            if (stack.isEmpty()) {
                throw new IllegalArgumentException("Empty FluidStack cannot be wrapped as Create fluid ingredient");
            }
            return SizedFluidIngredient.of(stack);
        }
        if (from instanceof FluidIngredient ingredient) {
            if (ingredient.isEmpty()) {
                throw new IllegalArgumentException("Empty FluidIngredient cannot be wrapped as Create fluid ingredient");
            }
            return new SizedFluidIngredient(ingredient, 1000);
        }
        if (from instanceof Fluid fluid) {
            if (fluid == Fluids.EMPTY) {
                throw new IllegalArgumentException("Empty Fluid cannot be wrapped as Create fluid ingredient");
            }
            return SizedFluidIngredient.of(fluid, 1000);
        }
        if (from instanceof JsonObject json) {
            if (!isExplicitFluidJson(json)) {
                throw new IllegalArgumentException("JSON object is not an explicit fluid ingredient");
            }
            SizedFluidIngredient legacy = tryParseLegacyJson(json);
            if (legacy != null) {
                return legacy;
            }
            return delegate.wrap(cx, json);
        }
        if (from instanceof Map<?, ?> map) {
            if (!isExplicitFluidMap(map)) {
                throw new IllegalArgumentException("Map is not an explicit fluid ingredient");
            }
            SizedFluidIngredient legacy = tryParseLegacyMap(map);
            if (legacy != null) {
                return legacy;
            }
            return delegate.wrap(cx, map);
        }
        if (from instanceof CharSequence cs) {
            String raw = cs.toString().trim();
            if (!isExplicitFluidString(raw)) {
                // 明确拒绝普通物品 ID 或物品标签，让 EitherRecipeComponent 安全回落到右侧物品 Ingredient 分支
                throw new IllegalArgumentException("String '" + raw + "' is not an explicit fluid ingredient");
            }
            return parseExplicitFluidString(cx, raw);
        }
        throw new IllegalArgumentException("Unsupported object for Create fluid ingredient: " + from);
    }

    @Override
    public boolean matches(RecipeMatchContext cx, SizedFluidIngredient value, ReplacementMatchInfo match) {
        return delegate.matches(cx, value, match);
    }

    @Override
    public SizedFluidIngredient replace(RecipeScriptContext cx, SizedFluidIngredient original, ReplacementMatchInfo match, Object with) {
        return delegate.replace(cx, original, match, with);
    }

    @Override
    public boolean isEmpty(SizedFluidIngredient value) {
        return delegate.isEmpty(value);
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, SizedFluidIngredient value) {
        delegate.buildUniqueId(builder, value);
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

    private static boolean isExplicitFluidJson(JsonObject json) {
        if (json.has("item")) {
            return false;
        }
        if (json.has("fluid") || json.has("fluidTag") || json.has("fluid_tag")) {
            return true;
        }
        if (json.has("type") && json.get("type").isJsonPrimitive()) {
            return isFluidIngredientTypeName(json.get("type").getAsString());
        }
        return false;
    }

    private static boolean isExplicitFluidMap(Map<?, ?> map) {
        if (map.containsKey("item")) {
            return false;
        }
        if (map.containsKey("fluid") || map.containsKey("fluidTag") || map.containsKey("fluid_tag")) {
            return true;
        }
        Object type = map.get("type");
        return type != null && isFluidIngredientTypeName(String.valueOf(type));
    }

    private static boolean isFluidIngredientTypeName(String typeName) {
        return typeName.equals("neoforge:single")
                || typeName.equals("neoforge:tag")
                || typeName.equals("neoforge:compound")
                || typeName.equals("neoforge:components")
                || typeName.equals("neoforge:difference")
                || typeName.equals("neoforge:intersection")
                || typeName.equals("fluid_tag")
                || typeName.equals("fluid_stack");
    }

    private static boolean isExplicitFluidString(String raw) {
        if (raw.isEmpty()) {
            return false;
        }
        // 支持显式前缀 "fluid:minecraft:water" 或 "fluid:#c:water" 或 "250x fluid:#c:water"
        String body = raw;
        Matcher matcher = AMOUNT_PREFIX_PATTERN.matcher(raw);
        if (matcher.matches()) {
            body = matcher.group(2).trim();
        }
        if (body.startsWith("fluid:")) {
            return true;
        }
        // 裸标签字符串（如 "#c:plates/iron"）绝不由流体分支抢占
        if (body.startsWith("#")) {
            return false;
        }
        // 仅当该 ID 真实存在于流体注册表且不与物品注册表重名时才视作流体字面量
        ResourceLocation id = ResourceLocation.tryParse(body);
        if (id == null) {
            return false;
        }
        return BuiltInRegistries.FLUID.containsKey(id) && !BuiltInRegistries.ITEM.containsKey(id);
    }

    private static SizedFluidIngredient parseExplicitFluidString(RecipeScriptContext cx, String raw) {
        int amount = 1000;
        String body = raw;
        Matcher matcher = AMOUNT_PREFIX_PATTERN.matcher(raw);
        if (matcher.matches()) {
            amount = Math.max(1, Integer.parseInt(matcher.group(1)));
            body = matcher.group(2).trim();
        }
        if (body.startsWith("fluid:")) {
            String stripped = body.substring("fluid:".length()).trim();
            if (stripped.startsWith("#")) {
                ResourceLocation tagId = ResourceLocation.parse(stripped.substring(1));
                return SizedFluidIngredient.of(TagKey.create(Registries.FLUID, tagId), amount);
            }
            ResourceLocation fluidId = ResourceLocation.parse(stripped);
            Fluid fluid = BuiltInRegistries.FLUID.get(fluidId);
            if (fluid == Fluids.EMPTY) {
                throw new IllegalArgumentException("Unknown fluid id: " + fluidId);
            }
            return SizedFluidIngredient.of(fluid, amount);
        }
        return FluidWrapper.wrapSizedIngredient(cx.cx(), raw);
    }

    private static SizedFluidIngredient tryParseLegacyJson(JsonObject json) {
        int amount = json.has("amount") && json.get("amount").isJsonPrimitive()
                ? Math.max(1, json.get("amount").getAsInt())
                : 1000;
        if (json.has("fluidTag") || json.has("fluid_tag")) {
            JsonElement tagEl = json.has("fluidTag") ? json.get("fluidTag") : json.get("fluid_tag");
            String tagStr = tagEl.getAsString();
            if (tagStr.startsWith("#")) {
                tagStr = tagStr.substring(1);
            }
            return SizedFluidIngredient.of(TagKey.create(Registries.FLUID, ResourceLocation.parse(tagStr)), amount);
        }
        if (json.has("fluid") && !json.has("type") && !json.has("components")) {
            ResourceLocation fluidId = ResourceLocation.parse(json.get("fluid").getAsString());
            Fluid fluid = BuiltInRegistries.FLUID.get(fluidId);
            if (fluid == Fluids.EMPTY) {
                throw new IllegalArgumentException("Unknown fluid id in JSON: " + fluidId);
            }
            return SizedFluidIngredient.of(fluid, amount);
        }
        return null;
    }

    private static SizedFluidIngredient tryParseLegacyMap(Map<?, ?> map) {
        int amount = 1000;
        Object amountObj = map.get("amount");
        if (amountObj instanceof Number number) {
            amount = Math.max(1, number.intValue());
        } else if (amountObj != null) {
            amount = Math.max(1, Integer.parseInt(String.valueOf(amountObj)));
        }
        Object tagObj = map.containsKey("fluidTag") ? map.get("fluidTag") : map.get("fluid_tag");
        if (tagObj != null) {
            String tagStr = String.valueOf(tagObj).trim();
            if (tagStr.startsWith("#")) {
                tagStr = tagStr.substring(1);
            }
            return SizedFluidIngredient.of(TagKey.create(Registries.FLUID, ResourceLocation.parse(tagStr)), amount);
        }
        Object fluidObj = map.get("fluid");
        if (fluidObj != null && !map.containsKey("type") && !map.containsKey("components")) {
            ResourceLocation fluidId = ResourceLocation.parse(String.valueOf(fluidObj).trim());
            Fluid fluid = BuiltInRegistries.FLUID.get(fluidId);
            if (fluid == Fluids.EMPTY) {
                throw new IllegalArgumentException("Unknown fluid id in map: " + fluidId);
            }
            return SizedFluidIngredient.of(fluid, amount);
        }
        return null;
    }
}
