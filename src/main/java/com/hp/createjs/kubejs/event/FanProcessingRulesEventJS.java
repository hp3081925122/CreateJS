package com.hp.createjs.kubejs.event;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

/**
 * 鼓风机热重载物品加工规则事件（server_scripts: CreateEvents.fanProcessingRules）：
 * 允许通过 /reload 调整自定义鼓风机加工类型的输入与产出，无需重启游戏。
 */
public class FanProcessingRulesEventJS implements KubeEvent {
    public void add(ResourceLocation fanTypeId, Ingredient input, List<ItemStack> outputs) {
        FanProcessingEventJS.addReloadableRule(fanTypeId, input, outputs);
    }

    public void addSingle(ResourceLocation fanTypeId, Ingredient input, ItemStack output) {
        FanProcessingEventJS.addReloadableRule(fanTypeId, input, List.of(output));
    }
}
