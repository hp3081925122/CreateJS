package dev.latvian.mods.kubejs.create.events;

import com.hp.createjs.kubejs.event.BoilerHeaterHandlerEventJS;
import dev.latvian.mods.kubejs.block.state.BlockStatePredicate;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.level.LevelBlock;
import net.minecraft.world.level.block.Block;

/**
 * 原版 BoilerHeaterHandlerEvent 兼容转发类。
 */
public class BoilerHeaterHandlerEvent implements KubeEvent {
    private final BoilerHeaterHandlerEventJS delegate = new BoilerHeaterHandlerEventJS();

    @FunctionalInterface
    public interface BoilerHeaterCallback {
        float updateHeat(LevelBlock block);
    }

    public BoilerHeaterHandlerEvent() {
    }

    public void add(Block block, BoilerHeaterCallback onUpdate) {
        delegate.add(block, onUpdate::updateHeat);
    }

    public void addAdvanced(BlockStatePredicate block, BoilerHeaterCallback onUpdate) {
        delegate.addAdvanced(block, onUpdate::updateHeat);
    }
}
