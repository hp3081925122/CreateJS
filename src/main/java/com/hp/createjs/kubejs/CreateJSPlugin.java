package com.hp.createjs.kubejs;

import com.hp.createjs.CreateJS;
import com.hp.createjs.client.CreateJSClientHooks;
import com.hp.createjs.kubejs.builder.PackageItemBuilder;
import com.hp.createjs.kubejs.builder.SandpaperItemBuilder;
import com.hp.createjs.kubejs.builder.SequencedAssemblyItemBuilder;
import com.hp.createjs.kubejs.event.BlazeBurnerFuelEventJS;
import com.hp.createjs.kubejs.event.BoilerHeaterHandlerEventJS;
import com.hp.createjs.kubejs.event.ContraptionBehaviourEventJS;
import com.hp.createjs.kubejs.event.FanProcessingEventJS;
import com.hp.createjs.kubejs.event.FanProcessingRulesEventJS;
import com.hp.createjs.kubejs.event.LogisticsRegistryEventJS;
import com.hp.createjs.kubejs.event.PipeFluidEffectEventJS;
import com.hp.createjs.kubejs.event.PortalTrackEventJS;
import com.hp.createjs.kubejs.event.PotatoAmmoEventJS;
import com.hp.createjs.kubejs.event.SchematicEventJS;
import com.hp.createjs.kubejs.event.SpoutHandlerEventJS;
import com.hp.createjs.kubejs.event.StressEventJS;
import com.hp.createjs.kubejs.recipe.CreateRecipeComponents;
import com.hp.createjs.kubejs.recipe.ProcessingOutputRecipeComponent;
import com.hp.createjs.kubejs.wrapper.CreateFluidWrapper;
import com.hp.createjs.kubejs.wrapper.CreateItemWrapper;
import com.hp.createjs.kubejs.wrapper.CreateLogisticsWrapper;
import com.hp.createjs.kubejs.wrapper.CreateRailwaysWrapper;
import com.hp.createjs.registry.CreateJSRegistryBridge;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.Create;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.plugin.builtin.event.ServerEvents;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.DataComponentTypeInfoRegistry;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.kubejs.script.TypeWrapperRegistry;
import dev.latvian.mods.kubejs.script.data.GeneratedDataStage;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.fml.loading.FMLEnvironment;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * CreateJS 的 KubeJS 7 核心插件入口：串联配方组件、类型包装、Builder、事件组与热重载管线。
 */
public class CreateJSPlugin implements KubeJSPlugin {
    // 双 [[mods]] 声明会让 KubeJS 按 mod 列表重复扫描同一 JAR 的 kubejs.plugins.txt，仅允许首个主实例激活注册逻辑
    private static final AtomicBoolean PRIMARY_CLAIMED = new AtomicBoolean(false);
    private static volatile boolean afterInitCompleted = false;

    private final boolean active;

    public CreateJSPlugin() {
        this.active = PRIMARY_CLAIMED.compareAndSet(false, true);
    }

    public CreateJSPlugin(boolean forceActive) {
        this.active = forceActive;
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        if (!active) {
            return;
        }
        registry.register(CreateEvents.GROUP);
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        if (!active) {
            return;
        }
        registry.of(Registries.ITEM, callback -> {
            callback.add(Create.asResource("sequenced_assembly"), SequencedAssemblyItemBuilder.class, SequencedAssemblyItemBuilder::new);
            callback.add(Create.asResource("sandpaper"), SandpaperItemBuilder.class, SandpaperItemBuilder::new);
            callback.add(Create.asResource("package"), PackageItemBuilder.class, PackageItemBuilder::new);
        });
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        if (!active) {
            return;
        }
        bindings.add("CreateItem", CreateItemWrapper.class);
        bindings.add("CreateProcessingOutput", CreateItemWrapper.class);
        bindings.add("CreateFluid", CreateFluidWrapper.class);
        bindings.add("CreateLogistics", CreateLogisticsWrapper.class);
        bindings.add("CreateRailways", CreateRailwaysWrapper.class);
    }

    @Override
    public void registerTypeWrappers(TypeWrapperRegistry registry) {
        if (!active) {
            return;
        }
        registry.register(ProcessingOutput.class, CreateItemWrapper::wrapProcessingOutput);
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        if (!active) {
            return;
        }
        registry.register(ProcessingOutputRecipeComponent.TYPE);
        registry.register(CreateRecipeComponents.SIZED_FLUID_INGREDIENT);
        registry.register(CreateRecipeComponents.HEAT_CONDITION);
    }

    @Override
    public void registerDataComponentTypeDescriptions(DataComponentTypeInfoRegistry registry) {
        if (!active) {
            return;
        }
        // 自动注册 Create 6.0 全部公开数据组件类型，便于 KubeJS 与 ProbeJS 识别组件结构
        try {
            for (Field field : AllDataComponents.class.getDeclaredFields()) {
                if (field.getType() == DataComponentType.class
                        && Modifier.isPublic(field.getModifiers())
                        && Modifier.isStatic(field.getModifiers())
                        && field.getGenericType() instanceof ParameterizedType parameterized) {
                    DataComponentType<?> key = (DataComponentType<?>) field.get(null);
                    if (key != null && parameterized.getActualTypeArguments().length > 0) {
                        TypeInfo typeInfo = TypeInfo.of(parameterized.getActualTypeArguments()[0]);
                        registry.register(key, typeInfo);
                    }
                }
            }
        } catch (Exception ex) {
            CreateJS.LOGGER.error("[CreateJS] Failed to register Create DataComponentType descriptions", ex);
        }
    }

    @Override
    public void afterScriptsLoaded(ScriptManager manager) {
        if (!active) {
            return;
        }
        if (manager.scriptType == ScriptType.STARTUP) {
            CreateJSRegistryBridge.ensureStartupCollected();
        } else if (manager.scriptType == ScriptType.SERVER) {
            // 每次服务端脚本热重载刷新动态应力与鼓风机加工规则
            reloadServerDynamicRules();

            // 挂载至最高优先级虚拟数据包生成阶段，支持 /reload 热重载 DataMap 与土豆炮弹药数据包
            ServerEvents.GENERATE_DATA.listenJava(ScriptType.SERVER, GeneratedDataStage.LAST, event -> {
                if (event instanceof KubeDataGenerator generator) {
                    emitServerGeneratedData(generator);
                }
                return null;
            });
        } else if (manager.scriptType == ScriptType.CLIENT && FMLEnvironment.dist.isClient()) {
            // 仅在全部注册表就绪后立即响应客户端脚本热重载；首次启动统一在 afterInit 执行
            if (afterInitCompleted) {
                CreateJSClientHooks.reloadClientScripts();
            }
        }
    }

    @Override
    public void afterInit() {
        if (!active) {
            return;
        }
        afterInitCompleted = true;
        // 安装热重载应力代理并应用启动期配置
        StressEventJS.installProviders();
        if (CreateEvents.STRESS.hasListeners()) {
            CreateEvents.STRESS.post(ScriptType.STARTUP, new StressEventJS(false));
            StressEventJS.invalidateAll();
        }

        // 应用延迟的 DisplaySource / DisplayTarget 方块绑定
        CreateJSRegistryBridge.applyPostInitBindings();

        // 阶段 1 原版兼容启动期事件
        CreateEvents.BOILER_HEATER.post(ScriptType.STARTUP, new BoilerHeaterHandlerEventJS());
        CreateEvents.SPECIAL_FLUID.post(ScriptType.STARTUP, new PipeFluidEffectEventJS());
        CreateEvents.SPECIAL_SPOUT.post(ScriptType.STARTUP, new SpoutHandlerEventJS());

        // 阶段 2 行为注册启动期事件
        if (CreateEvents.CONTRAPTION_BEHAVIOUR.hasListeners()) {
            CreateEvents.CONTRAPTION_BEHAVIOUR.post(ScriptType.STARTUP, new ContraptionBehaviourEventJS());
        }
        if (CreateEvents.SCHEMATIC.hasListeners()) {
            CreateEvents.SCHEMATIC.post(ScriptType.STARTUP, new SchematicEventJS());
        }
        if (CreateEvents.PORTAL_TRACK.hasListeners()) {
            CreateEvents.PORTAL_TRACK.post(ScriptType.STARTUP, new PortalTrackEventJS());
        }

        // 阶段 3 物流官方扩展点启动期注册
        if (CreateEvents.UNPACKING_HANDLER.hasListeners()) {
            CreateEvents.UNPACKING_HANDLER.post(ScriptType.STARTUP, new LogisticsRegistryEventJS.UnpackingEvent());
        }
        if (CreateEvents.INVENTORY_IDENTIFIER.hasListeners()) {
            CreateEvents.INVENTORY_IDENTIFIER.post(ScriptType.STARTUP, new LogisticsRegistryEventJS.InventoryIdEvent());
        }

        // 阶段 4 客户端脚本首次生效（此时自定义物品与方块已全部注册进 BuiltInRegistries）
        if (FMLEnvironment.dist.isClient()) {
            CreateJSClientHooks.reloadClientScripts();
        }
    }

    private static void reloadServerDynamicRules() {
        StressEventJS.clearServerOverrides();
        if (CreateEvents.STRESS.hasListeners()) {
            try {
                CreateEvents.STRESS.post(ScriptType.SERVER, new StressEventJS(true));
                StressEventJS.invalidateAll();
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.stress (server)", ex);
            }
        }

        FanProcessingEventJS.clearReloadableRules();
        if (CreateEvents.FAN_PROCESSING_RULES.hasListeners()) {
            try {
                CreateEvents.FAN_PROCESSING_RULES.post(ScriptType.SERVER, new FanProcessingRulesEventJS());
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.fanProcessingRules", ex);
            }
        }
    }

    private static void emitServerGeneratedData(KubeDataGenerator generator) {
        if (CreateEvents.BLAZE_BURNER_FUEL.hasListeners()) {
            try {
                BlazeBurnerFuelEventJS fuelEvent = new BlazeBurnerFuelEventJS();
                CreateEvents.BLAZE_BURNER_FUEL.post(ScriptType.SERVER, fuelEvent);
                fuelEvent.emitData(generator);
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.blazeBurnerFuel", ex);
            }
        }

        if (CreateEvents.POTATO_AMMO.hasListeners()) {
            try {
                PotatoAmmoEventJS ammoEvent = new PotatoAmmoEventJS();
                CreateEvents.POTATO_AMMO.post(ScriptType.SERVER, ammoEvent);
                ammoEvent.emitData(generator);
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.potatoAmmo", ex);
            }
        }
    }
}
