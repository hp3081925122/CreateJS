package com.hp.createjs.kubejs.event;

import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.fluid.EmptyFluidStackJS;
import dev.latvian.mods.kubejs.fluid.FluidStackJS;
import dev.latvian.mods.kubejs.level.BlockContainerJS;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 注液器完成单次物品或方块注液瞬间的离散事件（server_scripts: CreateEvents.spoutFill，可取消）。
 */
public class SpoutFillEventJS extends EventJS {
    private final SpoutBlockEntity spout;
    private final FluidStack fluid;
    private final ItemStack targetItem;
    private final BlockPos targetPos;
    private final boolean blockMode;

    public SpoutFillEventJS(SpoutBlockEntity spout, FluidStack fluid, ItemStack targetItem, BlockPos targetPos, boolean blockMode) {
        this.spout = spout;
        this.fluid = fluid;
        this.targetItem = targetItem;
        this.targetPos = targetPos;
        this.blockMode = blockMode;
    }

    public SpoutBlockEntity getSpout() {
        return spout;
    }

    @Nullable
    public Level getLevel() {
        return spout.getLevel();
    }

    public BlockPos getPos() {
        return spout.getBlockPos();
    }

    public BlockPos getTargetPos() {
        return targetPos;
    }

    @Nullable
    public BlockContainerJS getTargetBlock() {
        return spout.getLevel() == null ? null : new BlockContainerJS(spout.getLevel(), targetPos);
    }

    public FluidStackJS getFluid() {
        if (fluid == null || fluid.isEmpty()) {
            return EmptyFluidStackJS.INSTANCE;
        }
        return FluidStackJS.of(fluid.getFluid(), fluid.getAmount(), fluid.getTag());
    }

    public FluidStack getForgeFluid() {
        return fluid;
    }

    public ItemStack getTargetItem() {
        return targetItem;
    }

    public boolean isBlockFill() {
        return blockMode;
    }

    public boolean isItemFill() {
        return !blockMode;
    }
}
