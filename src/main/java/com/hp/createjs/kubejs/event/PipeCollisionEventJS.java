package com.hp.createjs.kubejs.event;

import com.simibubi.create.api.event.PipeCollisionEvent;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.level.BlockContainerJS;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

/**
 * 流体管道碰撞反应事件包装（零 Mixin 桥接 Create 原生 PipeCollisionEvent.Flow 与 PipeCollisionEvent.Spill）。
 */
public abstract class PipeCollisionEventJS extends EventJS {
    protected final PipeCollisionEvent nativeEvent;

    protected PipeCollisionEventJS(PipeCollisionEvent nativeEvent) {
        this.nativeEvent = nativeEvent;
    }

    public Level getLevel() {
        return nativeEvent.getLevel();
    }

    public BlockPos getPos() {
        return nativeEvent.getPos();
    }

    public BlockContainerJS getBlock() {
        return new BlockContainerJS(nativeEvent.getLevel(), nativeEvent.getPos());
    }

    @Nullable
    public BlockState getResultState() {
        return nativeEvent.getState();
    }

    public void setResultState(@Nullable BlockState state) {
        nativeEvent.setState(state);
    }

    public void setResultBlock(@Nullable ResourceLocation blockId) {
        if (blockId == null) {
            nativeEvent.setState(null);
            return;
        }
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        nativeEvent.setState(block.defaultBlockState());
    }

    public void clearResult() {
        nativeEvent.setState(null);
    }

    public static final class Flow extends PipeCollisionEventJS {
        private final PipeCollisionEvent.Flow flowEvent;

        public Flow(PipeCollisionEvent.Flow flowEvent) {
            super(flowEvent);
            this.flowEvent = flowEvent;
        }

        public Fluid getFirstFluid() {
            return flowEvent.getFirstFluid();
        }

        public Fluid getSecondFluid() {
            return flowEvent.getSecondFluid();
        }

        public String getFirstFluidId() {
            return BuiltInRegistries.FLUID.getKey(flowEvent.getFirstFluid()).toString();
        }

        public String getSecondFluidId() {
            return BuiltInRegistries.FLUID.getKey(flowEvent.getSecondFluid()).toString();
        }

        public boolean matches(ResourceLocation fluidA, ResourceLocation fluidB) {
            ResourceLocation a = BuiltInRegistries.FLUID.getKey(flowEvent.getFirstFluid());
            ResourceLocation b = BuiltInRegistries.FLUID.getKey(flowEvent.getSecondFluid());
            return (a.equals(fluidA) && b.equals(fluidB)) || (a.equals(fluidB) && b.equals(fluidA));
        }
    }

    public static final class Spill extends PipeCollisionEventJS {
        private final PipeCollisionEvent.Spill spillEvent;

        public Spill(PipeCollisionEvent.Spill spillEvent) {
            super(spillEvent);
            this.spillEvent = spillEvent;
        }

        public Fluid getWorldFluid() {
            return spillEvent.getWorldFluid();
        }

        public Fluid getPipeFluid() {
            return spillEvent.getPipeFluid();
        }

        public String getWorldFluidId() {
            return BuiltInRegistries.FLUID.getKey(spillEvent.getWorldFluid()).toString();
        }

        public String getPipeFluidId() {
            return BuiltInRegistries.FLUID.getKey(spillEvent.getPipeFluid()).toString();
        }

        public boolean matches(ResourceLocation worldFluidId, ResourceLocation pipeFluidId) {
            return BuiltInRegistries.FLUID.getKey(spillEvent.getWorldFluid()).equals(worldFluidId)
                    && BuiltInRegistries.FLUID.getKey(spillEvent.getPipeFluid()).equals(pipeFluidId);
        }
    }
}
