package com.hp.createjs.kubejs.event;

import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.level.LevelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 注液器完成单次物品或方块注液瞬间的离散事件（server_scripts: CreateEvents.spoutFill，可取消）。
 */
public class SpoutFillEventJS implements KubeEvent {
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
    public LevelBlock getTargetBlock() {
        return spout.getLevel() == null ? null : spout.getLevel().kjs$getBlock(targetPos);
    }

    public FluidStack getFluid() {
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
