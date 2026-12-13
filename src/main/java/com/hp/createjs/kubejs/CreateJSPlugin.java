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
import com.hp.createjs.kubejs.recipe.CreateFluidInputComponent;
import com.hp.createjs.kubejs.recipe.CreateRecipeSchemas;
import com.hp.createjs.kubejs.wrapper.CreateFluidWrapper;
import com.hp.createjs.kubejs.wrapper.CreateItemWrapper;
import com.hp.createjs.kubejs.wrapper.CreateLogisticsWrapper;
import com.hp.createjs.kubejs.wrapper.CreateRailwaysWrapper;
import com.hp.createjs.registry.CreateJSRegistryBridge;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.generator.DataJsonGenerator;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.rhino.util.wrap.TypeWrappers;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * CreateJS 的 KubeJS 6 核心插件入口（1.20.1 Forge）：
 * 串联 17 种配方 Schema、类型包装、Builder、事件组、数据包生成与全套热重载管线。
 */
public class CreateJSPlugin extends KubeJSPlugin {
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
    public void init() {
        if (!active) {
            return;
        }
        RegistryInfo.ITEM.addType("create:sequenced_assembly", SequencedAssemblyItemBuilder.class, SequencedAssemblyItemBuilder::new);
        RegistryInfo.ITEM.addType("create:sandpaper", SandpaperItemBuilder.class, SandpaperItemBuilder::new);
        RegistryInfo.ITEM.addType("create:package", PackageItemBuilder.class, PackageItemBuilder::new);
    }

    @Override
    public void registerEvents() {
        if (!active) {
            return;
        }
        CreateEvents.GROUP.register();
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        if (!active) {
            return;
        }
        event.add("CreateItem", CreateItemWrapper.class);
        event.add("CreateProcessingOutput", CreateItemWrapper.class);
        event.add("CreateFluid", CreateFluidWrapper.class);
        event.add("CreateLogistics", CreateLogisticsWrapper.class);
        event.add("CreateRailways", CreateRailwaysWrapper.class);
    }

    @Override
    public void registerTypeWrappers(ScriptType type, TypeWrappers typeWrappers) {
        if (!active) {
            return;
        }
        typeWrappers.register(ProcessingOutput.class, CreateItemWrapper::wrapProcessingOutput);
        typeWrappers.register(FluidIngredient.class, (cx, from) -> {
            if (from == null) {
                return FluidIngredient.EMPTY;
            }
            return CreateFluidInputComponent.INSTANCE.read(null, from);
        });
    }

    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        if (!active) {
            return;
        }
        CreateRecipeSchemas.register(event);
    }

    @Override
    public void initStartup() {
        if (!active) {
            return;
        }
        CreateJSRegistryBridge.ensureStartupCollected();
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

    @Override
    public void onServerReload() {
        if (!active) {
            return;
        }
        reloadServerDynamicRules();
    }

    @Override
    public void generateDataJsons(DataJsonGenerator generator) {
        if (!active) {
            return;
        }
        // 同步确保服务端动态规则刷新，并生成土豆炮弹药数据包注册表 JSON
        reloadServerDynamicRules();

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

    public static void onClientScriptsReloaded() {
        if (afterInitCompleted && FMLEnvironment.dist.isClient()) {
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

        BlazeBurnerFuelEventJS.clearRules();
        if (CreateEvents.BLAZE_BURNER_FUEL.hasListeners()) {
            try {
                BlazeBurnerFuelEventJS fuelEvent = new BlazeBurnerFuelEventJS();
                CreateEvents.BLAZE_BURNER_FUEL.post(ScriptType.SERVER, fuelEvent);
                fuelEvent.commitRules();
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.blazeBurnerFuel", ex);
            }
        }
    }
}
