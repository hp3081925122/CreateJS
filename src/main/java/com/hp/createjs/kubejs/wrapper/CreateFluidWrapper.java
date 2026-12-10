package com.hp.createjs.kubejs.wrapper;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Create 配方流体成分便捷包装器：为脚本提供显式的流体与流体标签成分构造方法。
 */
public final class CreateFluidWrapper {
    private CreateFluidWrapper() {
    }

    public static SizedFluidIngredient of(FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            throw new IllegalArgumentException("FluidStack cannot be empty for CreateFluid.of");
        }
        return SizedFluidIngredient.of(stack);
    }

    public static SizedFluidIngredient of(ResourceLocation fluidId, int amount) {
        Fluid fluid = BuiltInRegistries.FLUID.get(fluidId);
        if (fluid == Fluids.EMPTY) {
            throw new IllegalArgumentException("Unknown fluid id: " + fluidId);
        }
        return SizedFluidIngredient.of(fluid, Math.max(1, amount));
    }

    public static SizedFluidIngredient tag(String tagId, int amount) {
        String normalized = tagId.startsWith("#") ? tagId.substring(1) : tagId;
        ResourceLocation location = ResourceLocation.parse(normalized);
        TagKey<Fluid> tagKey = TagKey.create(Registries.FLUID, location);
        return SizedFluidIngredient.of(tagKey, Math.max(1, amount));
    }

    public static FluidIngredient tagIngredient(String tagId) {
        String normalized = tagId.startsWith("#") ? tagId.substring(1) : tagId;
        ResourceLocation location = ResourceLocation.parse(normalized);
        return FluidIngredient.tag(TagKey.create(Registries.FLUID, location));
    }
}
