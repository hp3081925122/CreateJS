package com.hp.createjs;

import com.hp.createjs.kubejs.CreateEvents;
import com.hp.createjs.kubejs.event.PipeCollisionEventJS;
import com.hp.createjs.kubejs.event.TrackGraphMergeEventJS;
import com.hp.createjs.registry.CreateJSRegistryBridge;
import com.mojang.logging.LogUtils;
import com.simibubi.create.api.event.PipeCollisionEvent;
import com.simibubi.create.api.event.TrackGraphMergeEvent;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * CreateJS 模组主入口（1.20.1 Forge）：负责启动期冲突检查、静态注册表桥接与原生 Create 事件转发。
 */
@Mod(CreateJS.MOD_ID)
public final class CreateJS {
    public static final String MOD_ID = "createjs";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static IEventBus modEventBus;

    public CreateJS() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        CreateJS.modEventBus = bus;

        // 防止与停更的旧版 KubeJS Create 共存造成同名配方 Schema 与事件冲突
        if (ModList.get().isLoaded("kubejs_create")) {
            String message = "[CreateJS] Conflict detected: legacy mod 'kubejs_create' (KubeJS Create) is loaded. "
                    + "CreateJS fully replaces kubejs_create with compatible script syntax. "
                    + "Please remove kubejs_create from your mods folder. / "
                    + "检测到已同时安装旧版 KubeJS Create (kubejs_create)，CreateJS 已完整替代其功能并兼容原脚本语法，请移除旧版 kubejs_create 后重试。";
            LOGGER.error(message);
            throw new IllegalStateException(message);
        }

        // 挂接 Create 静态内置注册表窗口（鼓风机加工、机械臂点、显示链接、过滤属性等）
        bus.addListener(CreateJSRegistryBridge::onRegister);

        // 零 Mixin 转发 Create 原生流体管道碰撞与铁路网合并事件
        MinecraftForge.EVENT_BUS.addListener((PipeCollisionEvent.Flow event) -> {
            if (CreateEvents.PIPE_FLUID_FLOW.hasListeners()) {
                CreateEvents.PIPE_FLUID_FLOW.post(ScriptType.SERVER, new PipeCollisionEventJS.Flow(event));
            }
        });
        MinecraftForge.EVENT_BUS.addListener((PipeCollisionEvent.Spill event) -> {
            if (CreateEvents.PIPE_FLUID_SPILL.hasListeners()) {
                CreateEvents.PIPE_FLUID_SPILL.post(ScriptType.SERVER, new PipeCollisionEventJS.Spill(event));
            }
        });
        MinecraftForge.EVENT_BUS.addListener((TrackGraphMergeEvent event) -> {
            if (CreateEvents.TRACK_GRAPH_MERGE.hasListeners()) {
                CreateEvents.TRACK_GRAPH_MERGE.post(ScriptType.SERVER, new TrackGraphMergeEventJS(event));
            }
        });

        LOGGER.info("[CreateJS] Initialized for Minecraft 1.20.1 Forge + Create 6.0");
    }

    public static IEventBus getModEventBus() {
        return modEventBus;
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
