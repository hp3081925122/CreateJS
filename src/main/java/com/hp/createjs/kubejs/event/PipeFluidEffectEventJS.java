package com.hp.createjs.kubejs.event;

import com.simibubi.create.api.effect.OpenPipeEffectHandler;
import com.simibubi.create.api.registry.SimpleRegistry;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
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
 * 开口流体管道效果启动期注册事件（CreateEvents.pipeFluidEffect）：零 Mixin 支持单流体、FluidIngredient 与流体标签。
 */
public class PipeFluidEffectEventJS implements KubeEvent {
    @FunctionalInterface
    public interface PipeHandler {
        void apply(Level level, AABB area, FluidStack fluid);
    }

    public void add(FluidIngredient fluidIngredient, PipeHandler handler) {
        OpenPipeEffectHandler.REGISTRY.registerProvider(createProvider(fluidIngredient, handler));
    }

    public void addTag(String tagId, PipeHandler handler) {
        String normalized = tagId.startsWith("#") ? tagId.substring(1) : tagId;
        TagKey<Fluid> tagKey = TagKey.create(Registries.FLUID, ResourceLocation.parse(normalized));
        add(FluidIngredient.tag(tagKey), handler);
    }

    private static SimpleRegistry.Provider<Fluid, OpenPipeEffectHandler> createProvider(FluidIngredient ingredient, PipeHandler handler) {
        return new SimpleRegistry.Provider<>() {
            private Set<Fluid> cachedFluids;

            private final OpenPipeEffectHandler delegate = (level, area, fluid) -> {
                if (ingredient.test(fluid)) {
                    handler.apply(level, area, fluid);
                }
            };

            @Override
            @Nullable
            public OpenPipeEffectHandler get(Fluid fluidIn) {
                if (resolveFluids().contains(fluidIn)) {
                    return delegate;
                }
                return null;
            }

            private Set<Fluid> resolveFluids() {
                if (cachedFluids == null) {
                    Set<Fluid> set = new HashSet<>();
                    for (FluidStack stack : ingredient.getStacks()) {
                        set.add(stack.getFluid());
                    }
                    cachedFluids = set;
                }
                return cachedFluids;
            }

            @Override
            public void onRegister(Runnable invalidate) {
                NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> {
                    if (event.shouldUpdateStaticData()) {
                        cachedFluids = null;
                        invalidate.run();
                    }
                });
            }
        };
    }
}
