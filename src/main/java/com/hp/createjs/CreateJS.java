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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * CreateJS 模组主入口：负责启动期冲突检查、静态注册表桥接与原生 Create 事件转发。
 */
@Mod(CreateJS.MOD_ID)
public final class CreateJS {
    public static final String MOD_ID = "createjs";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static IEventBus modEventBus;

    public CreateJS(IEventBus modEventBus, ModContainer modContainer) {
        CreateJS.modEventBus = modEventBus;

        // 校验 kubejs_create 兼容声明归属当前 CreateJS 模组文件，避免与外部旧包冲突时在构造期抛异常导致报错被其他模组 NPE 掩盖
        ModList.get().getModContainerById("kubejs_create").ifPresent(compatContainer -> {
            if (compatContainer.getModInfo().getOwningFile() != modContainer.getModInfo().getOwningFile()) {
                String message = "[CreateJS] Conflict detected: external legacy mod 'kubejs_create' is loaded alongside CreateJS. "
                        + "CreateJS already provides built-in 'kubejs_create' compatibility. Please remove the legacy kubejs_create JAR.";
                LOGGER.error(message);
                modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> {
                    throw new IllegalStateException(message);
                });
            } else {
                LOGGER.info("[CreateJS] Built-in kubejs_create compatibility bridge active (2101.3.1-build.18)");
            }
        });

        // 挂接 Create 静态内置注册表窗口（鼓风机加工、机械臂点、显示链接、过滤属性等）
        modEventBus.addListener(CreateJSRegistryBridge::onRegister);

        // 零 Mixin 转发 Create 原生流体管道碰撞与铁路网合并事件
        NeoForge.EVENT_BUS.addListener(PipeCollisionEvent.Flow.class, event -> {
            if (CreateEvents.PIPE_FLUID_FLOW.hasListeners()) {
                CreateEvents.PIPE_FLUID_FLOW.post(ScriptType.SERVER, new PipeCollisionEventJS.Flow(event));
            }
        });
        NeoForge.EVENT_BUS.addListener(PipeCollisionEvent.Spill.class, event -> {
            if (CreateEvents.PIPE_FLUID_SPILL.hasListeners()) {
                CreateEvents.PIPE_FLUID_SPILL.post(ScriptType.SERVER, new PipeCollisionEventJS.Spill(event));
            }
        });
        NeoForge.EVENT_BUS.addListener(TrackGraphMergeEvent.class, event -> {
            if (CreateEvents.TRACK_GRAPH_MERGE.hasListeners()) {
                CreateEvents.TRACK_GRAPH_MERGE.post(ScriptType.SERVER, new TrackGraphMergeEventJS(event));
            }
        });

        LOGGER.info("[CreateJS] Initialized for Minecraft 1.21.1 NeoForge + Create 6.0");
    }

    public static IEventBus getModEventBus() {
        return modEventBus;
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
