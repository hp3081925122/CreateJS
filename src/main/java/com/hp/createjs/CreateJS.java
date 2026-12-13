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
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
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

        // 校验 kubejs_create 兼容声明归属当前 CreateJS 模组文件，避免在构造期抛异常导致真实冲突信息被其他模组 NPE 掩盖
        Object selfFile = ModLoadingContext.get().getActiveContainer().getModInfo().getOwningFile();
        ModList.get().getModContainerById("kubejs_create").ifPresent(compatContainer -> {
            if (compatContainer.getModInfo().getOwningFile() != selfFile) {
                String message = "[CreateJS] Conflict detected: external legacy mod 'kubejs_create' is loaded alongside CreateJS. "
                        + "CreateJS already provides built-in 'kubejs_create' compatibility. Please remove the legacy kubejs_create JAR.";
                LOGGER.error(message);
                bus.addListener((FMLCommonSetupEvent event) -> {
                    throw new IllegalStateException(message);
                });
            } else {
                LOGGER.info("[CreateJS] Built-in kubejs_create compatibility bridge active (2001.3.0-build.8)");
            }
        });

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
