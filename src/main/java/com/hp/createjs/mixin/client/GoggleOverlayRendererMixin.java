package com.hp.createjs.mixin.client;

import com.hp.createjs.client.CreateJSClientHooks;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * 工程师护目镜叠加层客户端挂钩（1.20.1 Forge）：
 * 在判空退出前注入脚本注册的方块/方块实体护目镜信息，零额外 MixinExtras 依赖。
 */
@Mixin(value = GoggleOverlayRenderer.class, remap = false)
public abstract class GoggleOverlayRendererMixin {
    @Redirect(
            method = "renderOverlay",
            at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z", ordinal = 2)
    )
    private static boolean createjs$appendScriptedGoggleTooltip(List<Component> tooltip) {
        CreateJSClientHooks.appendGoggleTooltip(tooltip);
        return tooltip.isEmpty();
    }
}
