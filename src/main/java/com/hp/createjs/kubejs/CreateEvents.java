package com.hp.createjs.kubejs;

import com.hp.createjs.kubejs.event.ArmInteractionEventJS;
import com.hp.createjs.kubejs.event.BasinRecipeEventJS;
import com.hp.createjs.kubejs.event.BlazeBurnerFuelEventJS;
import com.hp.createjs.kubejs.event.BoilerHeaterHandlerEventJS;
import com.hp.createjs.kubejs.event.ContraptionBehaviourEventJS;
import com.hp.createjs.kubejs.event.ContraptionLifecycleEventJS;
import com.hp.createjs.kubejs.event.CreateTooltipEventJS;
import com.hp.createjs.kubejs.event.DeployerActivateEventJS;
import com.hp.createjs.kubejs.event.DisplayLinkEventJS;
import com.hp.createjs.kubejs.event.FanProcessingEventJS;
import com.hp.createjs.kubejs.event.FanProcessingRulesEventJS;
import com.hp.createjs.kubejs.event.FrogportTransferEventJS;
import com.hp.createjs.kubejs.event.GoggleTooltipEventJS;
import com.hp.createjs.kubejs.event.LogisticsRegistryEventJS;
import com.hp.createjs.kubejs.event.PackagerEventJS;
import com.hp.createjs.kubejs.event.PipeCollisionEventJS;
import com.hp.createjs.kubejs.event.PipeFluidEffectEventJS;
import com.hp.createjs.kubejs.event.PortalTrackEventJS;
import com.hp.createjs.kubejs.event.PotatoAmmoEventJS;
import com.hp.createjs.kubejs.event.SchematicEventJS;
import com.hp.createjs.kubejs.event.SpoutFillEventJS;
import com.hp.createjs.kubejs.event.SpoutHandlerEventJS;
import com.hp.createjs.kubejs.event.StressEventJS;
import com.hp.createjs.kubejs.event.TrackGraphMergeEventJS;
import com.hp.createjs.kubejs.event.TrainEventJS;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.script.ScriptTypePredicate;

/**
 * CreateJS 统一事件组：保持与原版 CreateEvents 及 1.21.1 版本 100% 一致的事件命名与阶段分配。
 */
public interface CreateEvents {
    EventGroup GROUP = EventGroup.of("CreateEvents");

    // 阶段 1：原版兼容启动期事件
    EventHandler BOILER_HEATER = GROUP.startup("boilerHeatHandler", () -> BoilerHeaterHandlerEventJS.class);
    EventHandler SPECIAL_FLUID = GROUP.startup("pipeFluidEffect", () -> PipeFluidEffectEventJS.class);
    EventHandler SPECIAL_SPOUT = GROUP.startup("spoutHandler", () -> SpoutHandlerEventJS.class);

    // 阶段 2：Create 6.0 官方注册表、热重载数据与原生事件
    EventHandler FAN_PROCESSING = GROUP.startup("fanProcessing", () -> FanProcessingEventJS.class);
    EventHandler FAN_PROCESSING_RULES = GROUP.server("fanProcessingRules", () -> FanProcessingRulesEventJS.class);
    EventHandler STRESS = GROUP.add("stress", ScriptTypePredicate.STARTUP_OR_SERVER, () -> StressEventJS.class);
    EventHandler BLAZE_BURNER_FUEL = GROUP.server("blazeBurnerFuel", () -> BlazeBurnerFuelEventJS.class);
    EventHandler POTATO_AMMO = GROUP.server("potatoAmmo", () -> PotatoAmmoEventJS.class);
    EventHandler ARM_INTERACTION = GROUP.startup("armInteraction", () -> ArmInteractionEventJS.class);
    EventHandler CONTRAPTION_BEHAVIOUR = GROUP.startup("contraptionBehaviour", () -> ContraptionBehaviourEventJS.class);
    EventHandler PIPE_FLUID_FLOW = GROUP.server("pipeFluidFlow", () -> PipeCollisionEventJS.Flow.class);
    EventHandler PIPE_FLUID_SPILL = GROUP.server("pipeFluidSpill", () -> PipeCollisionEventJS.Spill.class);
    EventHandler DISPLAY_LINK = GROUP.startup("displayLink", () -> DisplayLinkEventJS.class);
    EventHandler SCHEMATIC = GROUP.startup("schematic", () -> SchematicEventJS.class);
    EventHandler PORTAL_TRACK = GROUP.startup("portalTrack", () -> PortalTrackEventJS.class);

    // 阶段 3：高级物流、列车与机器离散运行时事件
    EventHandler UNPACKING_HANDLER = GROUP.startup("unpackingHandler", () -> LogisticsRegistryEventJS.UnpackingEvent.class);
    EventHandler INVENTORY_IDENTIFIER = GROUP.startup("inventoryIdentifier", () -> LogisticsRegistryEventJS.InventoryIdEvent.class);
    EventHandler ITEM_ATTRIBUTE = GROUP.startup("itemAttribute", () -> LogisticsRegistryEventJS.ItemAttributeEvent.class);

    EventHandler PACKAGER_SEND = GROUP.server("packagerSend", () -> PackagerEventJS.Send.class).hasResult();
    EventHandler PACKAGER_UNPACK = GROUP.server("packagerUnpack", () -> PackagerEventJS.Unpack.class).hasResult();
    EventHandler FROGPORT_TRANSFER = GROUP.server("frogportTransfer", () -> FrogportTransferEventJS.class);

    EventHandler TRACK_GRAPH_MERGE = GROUP.server("trackGraphMerge", () -> TrackGraphMergeEventJS.class);
    EventHandler TRAIN_ARRIVE = GROUP.server("trainArrive", () -> TrainEventJS.Arrive.class);
    EventHandler TRAIN_DEPART = GROUP.server("trainDepart", () -> TrainEventJS.Depart.class);
    EventHandler TRAIN_DERAIL = GROUP.server("trainDerail", () -> TrainEventJS.Derail.class);

    EventHandler BASIN_RECIPE_COMPLETE = GROUP.server("basinRecipeComplete", () -> BasinRecipeEventJS.class).hasResult();
    EventHandler DEPLOYER_ACTIVATE = GROUP.server("deployerActivate", () -> DeployerActivateEventJS.class).hasResult();
    EventHandler SPOUT_FILL = GROUP.server("spoutFill", () -> SpoutFillEventJS.class).hasResult();
    EventHandler CONTRAPTION_ASSEMBLE = GROUP.server("contraptionAssemble", () -> ContraptionLifecycleEventJS.Assemble.class).hasResult();
    EventHandler CONTRAPTION_DISASSEMBLE = GROUP.server("contraptionDisassemble", () -> ContraptionLifecycleEventJS.Disassemble.class);

    // 阶段 4：客户端调色板 Tooltip 与护目镜悬停面板
    EventHandler TOOLTIP = GROUP.client("tooltip", () -> CreateTooltipEventJS.class);
    EventHandler GOGGLE_TOOLTIP = GROUP.client("goggleTooltip", () -> GoggleTooltipEventJS.class);
}
