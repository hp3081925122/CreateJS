package dev.latvian.mods.kubejs.create.events;

import com.hp.createjs.kubejs.event.PipeFluidEffectEventJS;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 原版 SpecialFluidHandlerEvent 兼容转发类（1.20.1）。
 */
public class SpecialFluidHandlerEvent extends EventJS {
    private final PipeFluidEffectEventJS delegate = new PipeFluidEffectEventJS();

    @FunctionalInterface
    public interface PipeHandler {
        void apply(Level level, AABB area, FluidStackJS fluid);
    }

    public SpecialFluidHandlerEvent() {
    }

    public void add(FluidIngredient fluidIngredient, PipeHandler handler) {
        delegate.add(fluidIngredient, handler::apply);
    }
}
