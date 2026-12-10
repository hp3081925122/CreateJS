package com.hp.createjs.mixin.client;

import com.hp.createjs.kubejs.CreateJSPlugin;
import dev.latvian.mods.kubejs.client.KubeJSClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * KubeJS 6 客户端脚本热重载挂钩：确保 /kubejs reload client_scripts 后立即刷新 CreateJS 调色板 Tooltip 与护目镜面板。
 */
@Mixin(value = KubeJSClient.class, remap = false)
public abstract class KubeJSClientMixin {
    @Inject(method = "reloadClientScripts", at = @At("TAIL"))
    private static void createjs$onReloadClientScripts(CallbackInfo ci) {
        CreateJSPlugin.onClientScriptsReloaded();
    }
}
