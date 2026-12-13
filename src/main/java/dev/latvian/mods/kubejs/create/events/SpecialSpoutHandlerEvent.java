package dev.latvian.mods.kubejs.create.events;

import com.hp.createjs.kubejs.event.SpoutHandlerEventJS;
import dev.latvian.mods.kubejs.block.state.BlockStatePredicate;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import dev.latvian.mods.kubejs.level.BlockContainerJS;
import net.minecraft.resources.ResourceLocation;

/**
 * 原版 SpecialSpoutHandlerEvent 兼容转发类（1.20.1）。
 */
public class SpecialSpoutHandlerEvent extends EventJS {
    private final SpoutHandlerEventJS delegate = new SpoutHandlerEventJS();

    @FunctionalInterface
    public interface SpoutHandler {
        long fillBlock(BlockContainerJS block, FluidStackJS fluid, boolean simulate);
    }

    public SpecialSpoutHandlerEvent() {
    }

    public void add(ResourceLocation id, BlockStatePredicate predicate, SpoutHandler handler) {
        delegate.add(id, predicate, handler::fillBlock);
    }
}
