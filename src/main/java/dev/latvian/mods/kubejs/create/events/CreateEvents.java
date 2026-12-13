package dev.latvian.mods.kubejs.create.events;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

/**
 * 原版 CreateEvents 兼容接口（1.20.1）：所有事件常量直接指向 CreateJS 统一事件组。
 */
public interface CreateEvents {
    EventGroup GROUP = com.hp.createjs.kubejs.CreateEvents.GROUP;
    EventHandler SPECIAL_FLUID = com.hp.createjs.kubejs.CreateEvents.SPECIAL_FLUID;
    EventHandler SPECIAL_SPOUT = com.hp.createjs.kubejs.CreateEvents.SPECIAL_SPOUT;
    EventHandler BOILER_HEATER = com.hp.createjs.kubejs.CreateEvents.BOILER_HEATER;
}
