package com.hp.createjs.kubejs.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import dev.latvian.mods.kubejs.fluid.OutputFluid;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.ReplacementMatch;
import dev.latvian.mods.kubejs.recipe.OutputReplacement;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.FluidComponents;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.util.Map;

/**
 * Create 流体输出配方组件（1.20.1）：按 Create 6.0.8 的 {"fluid", "amount", "nbt"} 格式稳定读写流体产物。
 */
public final class CreateFluidOutputComponent implements RecipeComponent<OutputFluid> {
    public static final CreateFluidOutputComponent INSTANCE = new CreateFluidOutputComponent();

    private CreateFluidOutputComponent() {
    }

    @Override
    public ComponentRole role() {
        return ComponentRole.OUTPUT;
    }

    @Override
    public String componentType() {
        return "create:fluid_output";
    }

    @Override
    public Class<?> componentClass() {
        return OutputFluid.class;
    }

    @Override
    public boolean hasPriority(RecipeJS recipe, Object from) {
        if (from instanceof FluidStackJS || from instanceof FluidStack || from instanceof OutputFluid || from instanceof Fluid) {
            return true;
        }
        if (from instanceof JsonObject json) {
            return json.has("fluid") && !json.has("item");
        }
        if (from instanceof Map<?, ?> map) {
            return map.containsKey("fluid") && !map.containsKey("item");
        }
        return false;
    }

    @Override
    public JsonElement write(RecipeJS recipe, OutputFluid value) {
        FluidStackJS fs = FluidStackJS.of(value);
        JsonObject obj = new JsonObject();
        obj.addProperty("fluid", BuiltInRegistries.FLUID.getKey(fs.getFluid()).toString());
        obj.addProperty("amount", fs.getAmount());
        if (fs.getNbt() != null && !fs.getNbt().isEmpty()) {
            obj.addProperty("nbt", fs.getNbt().toString());
        }
        return obj;
    }

    @Override
    public OutputFluid read(RecipeJS recipe, Object from) {
        if (from instanceof FluidStack forgeStack) {
            return FluidStackJS.of(forgeStack.getFluid(), forgeStack.getAmount(), forgeStack.getTag());
        }
        return FluidComponents.OUTPUT.read(recipe, from);
    }

    @Override
    public boolean isOutput(RecipeJS recipe, OutputFluid value, ReplacementMatch match) {
        return FluidComponents.OUTPUT.isOutput(recipe, value, match);
    }

    @Override
    public OutputFluid replaceOutput(RecipeJS recipe, OutputFluid original, ReplacementMatch match, OutputReplacement with) {
        return FluidComponents.OUTPUT.replaceOutput(recipe, original, match, with);
    }

    @Override
    public String toString() {
        return "create:fluid_output";
    }
}
