package com.hp.createjs.kubejs.event;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Create 调色板风格物品提示客户端事件（client_scripts: CreateEvents.tooltip，支持客户端脚本热重载）。
 */
public class CreateTooltipEventJS implements KubeEvent {
    @FunctionalInterface
    public interface TooltipModifyCallback {
        void modify(ItemStack stack, List<Component> lines, TooltipFlag flag);
    }

    public interface TooltipRegistrar {
        void describe(ResourceLocation itemId, String paletteName);

        void useKey(ResourceLocation itemId, String translationKey, String paletteName);

        void referKey(ResourceLocation itemId, ResourceLocation targetItemId, String paletteName);

        void modify(ResourceLocation itemId, TooltipModifyCallback callback);
    }

    private final TooltipRegistrar registrar;

    public CreateTooltipEventJS(TooltipRegistrar registrar) {
        this.registrar = registrar;
    }

    public void describe(ResourceLocation itemId) {
        registrar.describe(itemId, "standard");
    }

    public void describe(ResourceLocation itemId, String palette) {
        registrar.describe(itemId, palette);
    }

    public void useKey(ResourceLocation itemId, String translationKey) {
        registrar.useKey(itemId, translationKey, "standard");
    }

    public void useKey(ResourceLocation itemId, String translationKey, String palette) {
        registrar.useKey(itemId, translationKey, palette);
    }

    public void referKey(ResourceLocation itemId, ResourceLocation targetItemId) {
        registrar.referKey(itemId, targetItemId, "standard");
    }

    public void referKey(ResourceLocation itemId, ResourceLocation targetItemId, String palette) {
        registrar.referKey(itemId, targetItemId, palette);
    }

    public void modify(ResourceLocation itemId, TooltipModifyCallback callback) {
        registrar.modify(itemId, callback);
    }
}
