package com.hp.createjs.kubejs.event;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 烈焰人燃烧室燃料热重载数据映射事件（server_scripts: CreateEvents.blazeBurnerFuel）：
 * 自动生成 NeoForge DataMap JSON（create:data_maps/item/regular_blaze_burner_fuels 与 superheated_blaze_burner_fuels）。
 */
public class BlazeBurnerFuelEventJS implements KubeEvent {
    private boolean replaceRegular = false;
    private boolean replaceSuperheated = false;

    private final Map<String, Integer> regularFuels = new LinkedHashMap<>();
    private final Map<String, Integer> superheatedFuels = new LinkedHashMap<>();
    private final Set<String> removedRegular = new LinkedHashSet<>();
    private final Set<String> removedSuperheated = new LinkedHashSet<>();

    public void addRegular(String itemOrTag, int burnTimeTicks) {
        regularFuels.put(itemOrTag.trim(), Math.max(1, burnTimeTicks));
    }

    public void addSuperheated(String itemOrTag, int burnTimeTicks) {
        superheatedFuels.put(itemOrTag.trim(), Math.max(1, burnTimeTicks));
    }

    public void removeRegular(String itemOrTag) {
        removedRegular.add(itemOrTag.trim());
    }

    public void removeSuperheated(String itemOrTag) {
        removedSuperheated.add(itemOrTag.trim());
    }

    public void replaceAllRegular(boolean replace) {
        this.replaceRegular = replace;
    }

    public void replaceAllSuperheated(boolean replace) {
        this.replaceSuperheated = replace;
    }

    public void emitData(KubeDataGenerator generator) {
        if (replaceRegular || !regularFuels.isEmpty() || !removedRegular.isEmpty()) {
            generator.json(
                    ResourceLocation.fromNamespaceAndPath("create", "data_maps/item/regular_blaze_burner_fuels"),
                    buildDataMapJson(replaceRegular, regularFuels, removedRegular)
            );
        }
        if (replaceSuperheated || !superheatedFuels.isEmpty() || !removedSuperheated.isEmpty()) {
            generator.json(
                    ResourceLocation.fromNamespaceAndPath("create", "data_maps/item/superheated_blaze_burner_fuels"),
                    buildDataMapJson(replaceSuperheated, superheatedFuels, removedSuperheated)
            );
        }
    }

    private static JsonObject buildDataMapJson(boolean replace, Map<String, Integer> entries, Set<String> removals) {
        JsonObject root = new JsonObject();
        if (replace) {
            root.addProperty("replace", true);
        }
        JsonObject values = new JsonObject();
        for (Map.Entry<String, Integer> entry : entries.entrySet()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("burn_time", entry.getValue());
            values.add(entry.getKey(), obj);
        }
        root.add("values", values);

        if (!removals.isEmpty()) {
            JsonArray removeArray = new JsonArray();
            for (String item : removals) {
                removeArray.add(item);
            }
            root.add("remove", removeArray);
        }
        return root;
    }
}
