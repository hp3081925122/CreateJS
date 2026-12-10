package com.hp.createjs.kubejs.wrapper;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.ItemWrapper;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.StringUtilsWrapper;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Create 配方概率输出包装器：兼容原版 CreateItem.of 写法，并支持 "2x minecraft:iron_nugget @ 50%" 简写语法。
 */
public final class CreateItemWrapper {
    // 匹配形如 "2x minecraft:iron_nugget @ 50%" 或 "minecraft:diamond @ 0.25" 的概率简写
    private static final Pattern CHANCE_STRING_PATTERN = Pattern.compile("^(.+?)\\s+@\\s*(\\d+(?:\\.\\d+)?)\\s*(%?)\\s*$");

    private CreateItemWrapper() {
    }

    public static ProcessingOutput of(ItemStack stack) {
        return stack == null || stack.isEmpty() ? ProcessingOutput.EMPTY : new ProcessingOutput(stack, 1F);
    }

    public static ProcessingOutput of(ItemStack stack, double chance) {
        if (stack == null || stack.isEmpty()) {
            return ProcessingOutput.EMPTY;
        }
        return new ProcessingOutput(stack, clampChance(chance));
    }

    public static ProcessingOutput chance(ItemStack stack, double chance) {
        return of(stack, chance);
    }

    private static float clampChance(double value) {
        return (float) Mth.clamp(value, 0.0, 1.0);
    }

    private static ProcessingOutput fromMapLike(Context cx, Object raw, Function<String, Object> getter, boolean hasOutputKey) {
        Object chanceRaw = getter.apply("chance");
        double parsedChance = parseChanceValue(chanceRaw);
        float chance = clampChance(parsedChance);
        if (hasOutputKey) {
            ItemStack stack = ItemWrapper.wrap(cx, getter.apply("output"));
            return stack.isEmpty() ? ProcessingOutput.EMPTY : new ProcessingOutput(stack, chance);
        }
        ItemStack stack = ItemWrapper.wrap(cx, raw);
        return stack.isEmpty() ? ProcessingOutput.EMPTY : new ProcessingOutput(stack, chance);
    }

    private static double parseChanceValue(@Nullable Object value) {
        if (value instanceof JsonElement element && element.isJsonPrimitive()) {
            if (element.getAsJsonPrimitive().isNumber()) {
                return element.getAsDouble();
            }
            if (element.getAsJsonPrimitive().isString()) {
                return parseChanceText(element.getAsString());
            }
        }
        if (value instanceof CharSequence cs) {
            return parseChanceText(cs.toString());
        }
        return StringUtilsWrapper.parseDouble(value, 1.0);
    }

    private static double parseChanceText(String text) {
        String trimmed = text.trim();
        if (trimmed.endsWith("%")) {
            String num = trimmed.substring(0, trimmed.length() - 1).trim();
            return StringUtilsWrapper.parseDouble(num, 100.0) / 100.0;
        }
        return StringUtilsWrapper.parseDouble(trimmed, 1.0);
    }

    @HideFromJS
    public static ProcessingOutput wrapProcessingOutput(Context cx, @Nullable Object from) {
        if (from == null) {
            return ProcessingOutput.EMPTY;
        }
        if (from instanceof ProcessingOutput output) {
            return output;
        }
        if (from instanceof ItemStack stack) {
            return stack.isEmpty() ? ProcessingOutput.EMPTY : new ProcessingOutput(stack, 1F);
        }
        if (from instanceof ItemLike itemLike) {
            return itemLike.asItem() == Items.AIR ? ProcessingOutput.EMPTY : new ProcessingOutput(itemLike.asItem(), 1, 1F);
        }
        if (from instanceof CharSequence cs) {
            String raw = cs.toString().trim();
            if (raw.isEmpty()) {
                return ProcessingOutput.EMPTY;
            }
            Matcher matcher = CHANCE_STRING_PATTERN.matcher(raw);
            if (matcher.matches()) {
                String itemPart = matcher.group(1).trim();
                double number = Double.parseDouble(matcher.group(2));
                boolean percent = "%".equals(matcher.group(3));
                double chance = percent ? (number / 100.0) : number;
                ItemStack stack = ItemWrapper.wrap(cx, itemPart);
                return stack.isEmpty() ? ProcessingOutput.EMPTY : new ProcessingOutput(stack, clampChance(chance));
            }
            ItemStack stack = ItemWrapper.wrap(cx, raw);
            return stack.isEmpty() ? ProcessingOutput.EMPTY : new ProcessingOutput(stack, 1F);
        }
        if (from instanceof JsonObject json && json.has("chance")) {
            return fromMapLike(cx, json, json::get, json.has("output"));
        }
        if (from instanceof Map<?, ?> map && map.containsKey("chance")) {
            return fromMapLike(cx, map, map::get, map.containsKey("output"));
        }
        ItemStack stack = ItemWrapper.wrap(cx, from);
        return stack.isEmpty() ? ProcessingOutput.EMPTY : new ProcessingOutput(stack, 1F);
    }
}
