package dev.latvian.mods.kubejs.create.forge;

import dev.latvian.mods.kubejs.create.KubeJSCreate;
import net.minecraftforge.fml.common.Mod;

/**
 * CreateJS 提供的 1.20.1 Forge kubejs_create 兼容模组入口，用于满足依赖 kubejs_create 的第三方附属加载要求。
 */
@Mod("kubejs_create")
public class KubeJSCreateForge {
    public KubeJSCreateForge() {
        KubeJSCreate.init();
    }
}
