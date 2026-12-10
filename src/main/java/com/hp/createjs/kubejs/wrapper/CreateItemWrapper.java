package com.hp.createjs.kubejs.wrapper;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.util.UtilsJS;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Create 配方概率输出包装器（1.20.1）：兼容原版 CreateItem.of 写法，并支持 "2x minecraft:iron_nugget @ 50%" 简写语法。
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
        return new ProcessingOutput(stack, sanitizeChance(chance));
    }

    public static ProcessingOutput chance(ItemStack stack, double chance) {
        return of(stack, chance);
    }

    private static float sanitizeChance(double value) {
        if (Double.isNaN(value) || value < 0.0) {
            return 0.0F;
        }
        return (float) value;
    }

    @HideFromJS
    public static double parseChanceValue(@Nullable Object value) {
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
        return UtilsJS.parseDouble(value, 1.0);
    }

    @HideFromJS
    public static double parseChanceText(String text) {
        String trimmed = text.trim();
        if (trimmed.endsWith("%")) {
            String num = trimmed.substring(0, trimmed.length() - 1).trim();
            return UtilsJS.parseDouble(num, 100.0) / 100.0;
        }
        return UtilsJS.parseDouble(trimmed, 1.0);
    }

    @HideFromJS
    public static OutputItem toOutputItem(@Nullable Object from) {
        if (from == null) {
            return OutputItem.EMPTY;
        }
        if (from instanceof OutputItem outputItem) {
            return outputItem;
        }
        if (from instanceof ProcessingOutput processing) {
            ItemStack stack = processing.getStack();
            if (stack.isEmpty()) {
                return OutputItem.EMPTY;
            }
            float ch = processing.getChance();
            return ch == 1.0F ? OutputItem.of(stack, Double.NaN) : OutputItem.of(stack, ch);
        }
        if (from instanceof ItemStack stack) {
            return stack.isEmpty() ? OutputItem.EMPTY : OutputItem.of(stack, Double.NaN);
        }
        if (from instanceof ItemLike itemLike) {
            return itemLike.asItem() == Items.AIR ? OutputItem.EMPTY : OutputItem.of(new ItemStack(itemLike.asItem()), Double.NaN);
        }
        if (from instanceof CharSequence cs) {
            String raw = cs.toString().trim();
            if (raw.isEmpty()) {
                return OutputItem.EMPTY;
            }
            Matcher matcher = CHANCE_STRING_PATTERN.matcher(raw);
            if (matcher.matches()) {
                String itemPart = matcher.group(1).trim();
                double number = Double.parseDouble(matcher.group(2));
                boolean percent = "%".equals(matcher.group(3));
                double chance = percent ? (number / 100.0) : number;
                OutputItem base = OutputItem.of(itemPart);
                return base.isEmpty() ? OutputItem.EMPTY : base.withChance(sanitizeChance(chance));
            }
            return OutputItem.of(raw);
        }
        if (from instanceof JsonObject json) {
            return fromJsonObject(json);
        }
        if (from instanceof Map<?, ?> map) {
            return fromMap(map);
        }
        return OutputItem.of(from);
    }

    private static OutputItem fromJsonObject(JsonObject json) {
        boolean hasChance = json.has("chance");
        double chance = hasChance ? parseChanceValue(json.get("chance")) : Double.NaN;
        OutputItem base;
        if (json.has("output")) {
            base = toOutputItem(json.get("output"));
        } else if (json.has("id") && !json.has("item")) {
            JsonObject copy = json.deepCopy();
            copy.add("item", copy.get("id"));
            base = OutputItem.of(copy);
        } else {
            base = OutputItem.of(json);
        }
        if (base.isEmpty()) {
            return OutputItem.EMPTY;
        }
        return hasChance ? base.withChance(sanitizeChance(chance)) : base;
    }

    private static OutputItem fromMap(Map<?, ?> map) {
        boolean hasChance = map.containsKey("chance");
        double chance = hasChance ? parseChanceValue(map.get("chance")) : Double.NaN;
        OutputItem base;
        if (map.containsKey("output")) {
            base = toOutputItem(map.get("output"));
        } else if (map.containsKey("id") && !map.containsKey("item")) {
            JsonObject obj = new JsonObject();
            obj.addProperty("item", String.valueOf(map.get("id")));
            if (map.containsKey("count")) {
                obj.addProperty("count", UtilsJS.parseInt(map.get("count"), 1));
            }
            base = OutputItem.of(obj);
        } else {
            base = OutputItem.of(map);
        }
        if (base.isEmpty()) {
            return OutputItem.EMPTY;
        }
        return hasChance ? base.withChance(sanitizeChance(chance)) : base;
    }

    @HideFromJS
    public static ProcessingOutput wrapProcessingOutput(Context cx, @Nullable Object from) {
        if (from == null) {
            return ProcessingOutput.EMPTY;
        }
        if (from instanceof ProcessingOutput output) {
            return output;
        }
        OutputItem out = toOutputItem(from);
        if (out.isEmpty()) {
            return ProcessingOutput.EMPTY;
        }
        float ch = out.hasChance() ? sanitizeChance(out.getChance()) : 1.0F;
        return new ProcessingOutput(out.item, ch);
    }

    @HideFromJS
    public static boolean isChanceString(String raw) {
        return CHANCE_STRING_PATTERN.matcher(raw.trim()).matches();
    }
}
