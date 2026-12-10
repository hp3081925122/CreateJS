package com.hp.createjs.kubejs.event;

import com.hp.createjs.util.SimpleRegistryHelper;
import com.simibubi.create.api.boiler.BoilerHeater;
import dev.latvian.mods.kubejs.block.state.BlockStatePredicate;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.level.BlockContainerJS;
import net.minecraft.world.level.block.Block;

/**
 * 锅炉热源启动期注册事件（CreateEvents.boilerHeatHandler）：兼容原版 add/addAdvanced 并提供热力常量与被动热源快捷方法。
 */
public class BoilerHeaterHandlerEventJS extends EventJS {
    public static final int PASSIVE_HEAT = BoilerHeater.PASSIVE_HEAT;
    public static final int NO_HEAT = BoilerHeater.NO_HEAT;

    @FunctionalInterface
    public interface BoilerHeaterCallback {
        float updateHeat(BlockContainerJS block);
    }

    public void add(Block block, BoilerHeaterCallback onUpdate) {
        SimpleRegistryHelper.registerOrReplace(BoilerHeater.REGISTRY, block, (level, pos, state) -> onUpdate.updateHeat(new BlockContainerJS(level, pos)));
    }

    public void addAdvanced(BlockStatePredicate predicate, BoilerHeaterCallback onUpdate) {
        BoilerHeater internal = (level, pos, state) -> predicate.test(state)
                ? onUpdate.updateHeat(new BlockContainerJS(level, pos))
                : BoilerHeater.NO_HEAT;
        BoilerHeater.REGISTRY.registerProvider(blockIn -> predicate.testBlock(blockIn) ? internal : null);
    }

    public void addPassive(Block block) {
        SimpleRegistryHelper.registerOrReplace(BoilerHeater.REGISTRY, block, (level, pos, state) -> BoilerHeater.PASSIVE_HEAT);
    }

    public void addConstant(Block block, float heat) {
        SimpleRegistryHelper.registerOrReplace(BoilerHeater.REGISTRY, block, (level, pos, state) -> heat);
    }
}
