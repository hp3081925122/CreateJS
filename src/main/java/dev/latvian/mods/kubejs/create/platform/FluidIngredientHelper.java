package dev.latvian.mods.kubejs.create.platform;

import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import com.simibubi.create.api.effect.OpenPipeEffectHandler;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import dev.architectury.hooks.fluid.forge.FluidStackHooksForge;
import dev.latvian.mods.kubejs.block.state.BlockStatePredicate;
import dev.latvian.mods.kubejs.create.events.SpecialFluidHandlerEvent;
import dev.latvian.mods.kubejs.create.events.SpecialSpoutHandlerEvent;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import dev.latvian.mods.kubejs.level.BlockContainerJS;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * 原版 FluidIngredientHelper 兼容工具类：供第三方附属进行 FluidStackJS 转换以及管道/注液器处理器构建。
 */
public class FluidIngredientHelper {
    public FluidIngredientHelper() {
    }

    public static FluidIngredient toFluidIngredient(FluidStackJS fluidStack) {
        return FluidIngredient.fromFluidStack(FluidStackHooksForge.toForge(fluidStack.getFluidStack()));
    }

    public static SimpleRegistry.Provider<Fluid, OpenPipeEffectHandler> createEffectHandler(
            FluidIngredient fluidIngredient,
            SpecialFluidHandlerEvent.PipeHandler handler
    ) {
        return new SimpleRegistry.Provider<>() {
            private Set<Fluid> validFluids;

            private final OpenPipeEffectHandler internalHandler = (level, area, fluid) -> {
                if (fluidIngredient.test(fluid)) {
                    handler.apply(level, area, FluidStackJS.of(FluidStackHooksForge.fromForge(fluid)));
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
                    for (FluidStack stack : fluidIngredient.getMatchingFluidStacks()) {
                        set.add(stack.getFluid());
                    }
                    validFluids = set;
                }
                return validFluids;
            }

            @Override
            public void onRegister(Runnable invalidate) {
                MinecraftForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> {
                    if (event.shouldUpdateStaticData()) {
                        validFluids = null;
                        invalidate.run();
                    }
                });
            }
        };
    }

    public static SimpleRegistry.Provider<Block, BlockSpoutingBehaviour> createSpoutingHandler(
            BlockStatePredicate predicate,
            SpecialSpoutHandlerEvent.SpoutHandler handler
    ) {
        BlockSpoutingBehaviour behaviour = (world, pos, spout, availableFluid, simulate) -> {
            if (!predicate.test(world.getBlockState(pos))) {
                return 0;
            }
            return (int) handler.fillBlock(
                    new BlockContainerJS(world, pos),
                    FluidStackJS.of(FluidStackHooksForge.fromForge(availableFluid)),
                    simulate
            );
        };
        return block -> predicate.testBlock(block) ? behaviour : null;
    }
}
