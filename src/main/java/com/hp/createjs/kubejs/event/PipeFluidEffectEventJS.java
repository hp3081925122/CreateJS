package com.hp.createjs.kubejs.event;

import com.hp.createjs.kubejs.recipe.CreateFluidInputComponent;
import com.simibubi.create.api.effect.OpenPipeEffectHandler;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.fluid.EmptyFluidStackJS;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * 开口流体管道效果启动期注册事件（CreateEvents.pipeFluidEffect）：零 Mixin 支持单流体、FluidIngredient 与流体标签。
 */
public class PipeFluidEffectEventJS extends EventJS {
    @FunctionalInterface
    public interface PipeHandler {
        void apply(Level level, AABB area, FluidStackJS fluid);
    }

    public void add(Object fluidLike, PipeHandler handler) {
        FluidIngredient ingredient = resolveIngredient(fluidLike);
        OpenPipeEffectHandler.REGISTRY.registerProvider(createProvider(ingredient, handler));
    }

    public void addTag(String tagId, PipeHandler handler) {
        String normalized = tagId.startsWith("#") ? tagId.substring(1) : tagId;
        TagKey<Fluid> tagKey = TagKey.create(Registries.FLUID, new ResourceLocation(normalized));
        OpenPipeEffectHandler.REGISTRY.registerProvider(createProvider(FluidIngredient.fromTag(tagKey, 1), handler));
    }

    private static FluidIngredient resolveIngredient(Object fluidLike) {
        if (fluidLike instanceof FluidIngredient ingredient) {
            return ingredient;
        }
        if (fluidLike instanceof CharSequence cs) {
            String raw = cs.toString().trim();
            if (raw.startsWith("#")) {
                return FluidIngredient.fromTag(TagKey.create(Registries.FLUID, new ResourceLocation(raw.substring(1))), 1);
            }
            if (!raw.startsWith("fluid:")) {
                return CreateFluidInputComponent.INSTANCE.read(null, "1x fluid:" + raw);
            }
        }
        return CreateFluidInputComponent.INSTANCE.read(null, fluidLike);
    }

    private static SimpleRegistry.Provider<Fluid, OpenPipeEffectHandler> createProvider(FluidIngredient ingredient, PipeHandler handler) {
        return new SimpleRegistry.Provider<>() {
            private Set<Fluid> cachedFluids;

            private final OpenPipeEffectHandler delegate = (level, area, fluid) -> {
                if (ingredient.test(fluid)) {
                    FluidStackJS wrapped = (fluid == null || fluid.isEmpty())
                            ? EmptyFluidStackJS.INSTANCE
                            : FluidStackJS.of(fluid.getFluid(), fluid.getAmount(), fluid.getTag());
                    handler.apply(level, area, wrapped);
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
                    for (FluidStack stack : ingredient.getMatchingFluidStacks()) {
                        set.add(stack.getFluid());
                    }
                    cachedFluids = set;
                }
                return cachedFluids;
            }

            @Override
            public void onRegister(Runnable invalidate) {
                MinecraftForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> {
                    if (event.shouldUpdateStaticData()) {
                        cachedFluids = null;
                        invalidate.run();
                    }
                });
            }
        };
    }
}
