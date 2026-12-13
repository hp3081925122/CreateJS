package dev.latvian.mods.kubejs.create;

import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.latvian.mods.kubejs.fluid.FluidLike;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import dev.latvian.mods.kubejs.fluid.InputFluid;
import dev.latvian.mods.kubejs.util.Tags;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

/**
 * 原版 CreateInputFluid 兼容 Record：完整复现 1.20.1 KubeJS Create 的流体输入封装与拷贝语义。
 */
public record CreateInputFluid(FluidIngredient ingredient) implements InputFluid {
    public static final CreateInputFluid EMPTY = new CreateInputFluid(FluidIngredient.EMPTY);

    @Override
    public boolean kjs$isEmpty() {
        return ingredient.equals(FluidIngredient.EMPTY) || ingredient.getMatchingFluidStacks().isEmpty();
    }

    @Override
    public long kjs$getAmount() {
        return ingredient.getRequiredAmount();
    }

    @Override
    public FluidLike kjs$copy(long amount) {
        if (ingredient instanceof FluidIngredient.FluidStackIngredient stackIngredient) {
            FluidStack stack = stackIngredient.getMatchingFluidStacks().get(0);
            return FluidStackJS.of(stack.getFluid(), amount, stack.getTag() == null ? null : stack.getTag().copy());
        }
        if (ingredient instanceof FluidIngredient.FluidTagIngredient tagIngredient && tagIngredient.getRequiredAmount() != amount) {
            var tag = Tags.fluid(new ResourceLocation(tagIngredient.serialize().get("fluidTag").getAsString()));
            return new CreateInputFluid(FluidIngredient.fromTag(tag, (int) amount));
        }
        return this;
    }
}
