package com.hp.createjs.registry;

import com.hp.createjs.CreateJS;
import com.hp.createjs.kubejs.CreateEvents;
import com.hp.createjs.kubejs.event.ArmInteractionEventJS;
import com.hp.createjs.kubejs.event.DisplayLinkEventJS;
import com.hp.createjs.kubejs.event.FanProcessingEventJS;
import com.hp.createjs.kubejs.event.LogisticsRegistryEventJS;
import com.hp.createjs.util.SimpleRegistryHelper;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Create 静态内置注册表统一桥接器：
 * 在 startup_scripts 加载后收集脚本声明，并在 NeoForge RegisterEvent 窗口精确写入 CreateBuiltInRegistries。
 */
public final class CreateJSRegistryBridge {
    private static volatile boolean startupCollected = false;

    private static final Map<ResourceLocation, FanProcessingType> FAN_TYPES = new LinkedHashMap<>();
    private static final Map<ResourceLocation, ArmInteractionPointType> ARM_POINT_TYPES = new LinkedHashMap<>();
    private static final Map<ResourceLocation, DisplaySource> DISPLAY_SOURCES = new LinkedHashMap<>();
    private static final Map<ResourceLocation, DisplayTarget> DISPLAY_TARGETS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, ItemAttributeType> ITEM_ATTRIBUTE_TYPES = new LinkedHashMap<>();

    private static final List<Runnable> POST_INIT_BINDINGS = new ArrayList<>();

    private CreateJSRegistryBridge() {
    }

    public static synchronized void ensureStartupCollected() {
        if (startupCollected) {
            return;
        }
        startupCollected = true;

        if (CreateEvents.FAN_PROCESSING.hasListeners()) {
            try {
                CreateEvents.FAN_PROCESSING.post(ScriptType.STARTUP, new FanProcessingEventJS());
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.fanProcessing", ex);
            }
        }

        if (CreateEvents.ARM_INTERACTION.hasListeners()) {
            try {
                CreateEvents.ARM_INTERACTION.post(ScriptType.STARTUP, new ArmInteractionEventJS());
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.armInteraction", ex);
            }
        }

        if (CreateEvents.DISPLAY_LINK.hasListeners()) {
            try {
                CreateEvents.DISPLAY_LINK.post(ScriptType.STARTUP, new DisplayLinkEventJS());
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.displayLink", ex);
            }
        }

        if (CreateEvents.ITEM_ATTRIBUTE.hasListeners()) {
            try {
                CreateEvents.ITEM_ATTRIBUTE.post(ScriptType.STARTUP, new LogisticsRegistryEventJS.ItemAttributeEvent());
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.itemAttribute", ex);
            }
        }

        // 供阶段 3 扩展挂接其他静态注册收集回调
        for (Runnable hook : STARTUP_COLLECTORS) {
            try {
                hook.run();
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while running startup registry collector", ex);
            }
        }
    }

    private static final List<Runnable> STARTUP_COLLECTORS = new ArrayList<>();

    public static synchronized void addStartupCollector(Runnable collector) {
        STARTUP_COLLECTORS.add(collector);
    }

    public static synchronized void registerFanProcessingType(ResourceLocation id, FanProcessingType type) {
        FAN_TYPES.put(id, type);
    }

    public static synchronized void registerArmInteractionPointType(ResourceLocation id, ArmInteractionPointType type) {
        ARM_POINT_TYPES.put(id, type);
    }

    public static synchronized void registerDisplaySource(ResourceLocation id, DisplaySource source) {
        DISPLAY_SOURCES.put(id, source);
    }

    public static synchronized void registerDisplayTarget(ResourceLocation id, DisplayTarget target) {
        DISPLAY_TARGETS.put(id, target);
    }

    public static synchronized void registerItemAttributeType(ResourceLocation id, ItemAttributeType type) {
        ITEM_ATTRIBUTE_TYPES.put(id, type);
    }

    public static synchronized void deferBlockDisplaySource(ResourceLocation blockId, DisplaySource source) {
        POST_INIT_BINDINGS.add(() -> {
            Block block = BuiltInRegistries.BLOCK.get(blockId);
            DisplaySource.BY_BLOCK.add(block, source);
        });
    }

    public static synchronized void deferBlockEntityDisplaySource(ResourceLocation beId, DisplaySource source) {
        POST_INIT_BINDINGS.add(() -> {
            BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(beId);
            if (type != null) {
                DisplaySource.BY_BLOCK_ENTITY.add(type, source);
            }
        });
    }

    public static synchronized void deferBlockDisplayTarget(ResourceLocation blockId, DisplayTarget target) {
        POST_INIT_BINDINGS.add(() -> {
            Block block = BuiltInRegistries.BLOCK.get(blockId);
            SimpleRegistryHelper.registerOrReplace(DisplayTarget.BY_BLOCK, block, target);
        });
    }

    public static synchronized void deferBlockEntityDisplayTarget(ResourceLocation beId, DisplayTarget target) {
        POST_INIT_BINDINGS.add(() -> {
            BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(beId);
            if (type != null) {
                SimpleRegistryHelper.registerOrReplace(DisplayTarget.BY_BLOCK_ENTITY, type, target);
            }
        });
    }

    public static void onRegister(RegisterEvent event) {
        ensureStartupCollected();

        if (event.getRegistryKey().equals(CreateRegistries.FAN_PROCESSING_TYPE)) {
            event.register(CreateRegistries.FAN_PROCESSING_TYPE, helper -> FAN_TYPES.forEach(helper::register));
        } else if (event.getRegistryKey().equals(CreateRegistries.ARM_INTERACTION_POINT_TYPE)) {
            event.register(CreateRegistries.ARM_INTERACTION_POINT_TYPE, helper -> ARM_POINT_TYPES.forEach(helper::register));
        } else if (event.getRegistryKey().equals(CreateRegistries.DISPLAY_SOURCE)) {
            event.register(CreateRegistries.DISPLAY_SOURCE, helper -> DISPLAY_SOURCES.forEach(helper::register));
        } else if (event.getRegistryKey().equals(CreateRegistries.DISPLAY_TARGET)) {
            event.register(CreateRegistries.DISPLAY_TARGET, helper -> DISPLAY_TARGETS.forEach(helper::register));
        } else if (event.getRegistryKey().equals(CreateRegistries.ITEM_ATTRIBUTE_TYPE)) {
            event.register(CreateRegistries.ITEM_ATTRIBUTE_TYPE, helper -> ITEM_ATTRIBUTE_TYPES.forEach(helper::register));
        }
    }

    public static synchronized void applyPostInitBindings() {
        for (Runnable task : POST_INIT_BINDINGS) {
            try {
                task.run();
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Failed to apply deferred registry binding", ex);
            }
        }
    }
}
