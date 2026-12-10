package com.hp.createjs.kubejs.wrapper;

import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

/**
 * Create 配方流体成分便捷包装器（1.20.1）：为脚本提供显式的流体与流体标签成分构造方法。
 */
public final class CreateFluidWrapper {
    private CreateFluidWrapper() {
    }

    public static FluidIngredient of(FluidStackJS stack) {
        if (stack == null || stack.kjs$isEmpty()) {
            throw new IllegalArgumentException("FluidStackJS cannot be empty for CreateFluid.of");
        }
        FluidStack forgeStack = new FluidStack(stack.getFluid(), (int) Math.max(1L, stack.getAmount()), stack.getNbt());
        return FluidIngredient.fromFluidStack(forgeStack);
    }

    public static FluidIngredient of(FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            throw new IllegalArgumentException("FluidStack cannot be empty for CreateFluid.of");
        }
        return FluidIngredient.fromFluidStack(stack);
    }

    public static FluidIngredient of(ResourceLocation fluidId, int amount) {
        Fluid fluid = BuiltInRegistries.FLUID.get(fluidId);
        if (fluid == Fluids.EMPTY) {
            throw new IllegalArgumentException("Unknown fluid id: " + fluidId);
        }
        return FluidIngredient.fromFluid(fluid, Math.max(1, amount));
    }

    public static FluidIngredient tag(String tagId, int amount) {
        String normalized = tagId.startsWith("#") ? tagId.substring(1) : tagId;
        ResourceLocation location = new ResourceLocation(normalized);
        TagKey<Fluid> tagKey = TagKey.create(Registries.FLUID, location);
        return FluidIngredient.fromTag(tagKey, Math.max(1, amount));
    }

    public static FluidIngredient tagIngredient(String tagId) {
        return tag(tagId, 1000);
    }
}
