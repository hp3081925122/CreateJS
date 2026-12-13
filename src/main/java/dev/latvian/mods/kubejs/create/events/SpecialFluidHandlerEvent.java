package dev.latvian.mods.kubejs.create.events;

import com.hp.createjs.kubejs.event.PipeFluidEffectEventJS;
import com.simibubi.create.api.effect.OpenPipeEffectHandler;
import com.simibubi.create.api.registry.SimpleRegistry;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * 原版 SpecialFluidHandlerEvent 兼容转发类。
 */
public class SpecialFluidHandlerEvent implements KubeEvent {
    private final PipeFluidEffectEventJS delegate = new PipeFluidEffectEventJS();

    @FunctionalInterface
    public interface PipeHandler {
        void apply(Level level, AABB area, FluidStack fluid);
    }

    public SpecialFluidHandlerEvent() {
    }

    public void add(FluidIngredient fluidIngredient, PipeHandler handler) {
        delegate.add(fluidIngredient, handler::apply);
    }

    static SimpleRegistry.Provider<Fluid, OpenPipeEffectHandler> createEffectHandler(FluidIngredient fluidIngredient, PipeHandler handler) {
        return new SimpleRegistry.Provider<>() {
            private Set<Fluid> validFluids;

            private final OpenPipeEffectHandler internalHandler = (level, area, fluid) -> {
                if (fluidIngredient.test(fluid)) {
                    handler.apply(level, area, fluid);
                }
            };

            @Override
            @Nullable
            public OpenPipeEffectHandler get(Fluid fluid) {
                return getValidFluids().contains(fluid) ? internalHandler : null;
            }

            private Set<Fluid> getValidFluids() {
                if (validFluids == null) {
                    Set<Fluid> set = new HashSet<>();
                    for (FluidStack stack : fluidIngredient.getStacks()) {
                        set.add(stack.getFluid());
                    }
                    validFluids = set;
                }
                return validFluids;
            }

            @Override
            public void onRegister(Runnable invalidate) {
                NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> {
                    if (event.shouldUpdateStaticData()) {
                        validFluids = null;
                        invalidate.run();
                    }
                });
            }
        };
    }
}
