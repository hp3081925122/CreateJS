package com.hp.createjs.mixin.client;

import com.hp.createjs.client.CreateJSClientHooks;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 工程师护目镜叠加层客户端挂钩：在判空退出前注入脚本注册的方块/方块实体护目镜信息。
 */
@Mixin(GoggleOverlayRenderer.class)
public abstract class GoggleOverlayRendererMixin {
    @Inject(
            method = "renderOverlay",
            at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z", ordinal = 2)
    )
    private static void createjs$appendScriptedGoggleTooltip(
            GuiGraphics guiGraphics,
            DeltaTracker deltaTracker,
            CallbackInfo ci,
            @Local List<Component> tooltip
    ) {
        CreateJSClientHooks.appendGoggleTooltip(tooltip);
    }
}
