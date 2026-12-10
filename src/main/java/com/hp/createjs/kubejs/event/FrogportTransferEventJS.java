package com.hp.createjs.kubejs.event;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.level.LevelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 青蛙港包裹抓取与投递离散事件（server_scripts: CreateEvents.frogportTransfer）。
 */
public class FrogportTransferEventJS implements KubeEvent {
    private final FrogportBlockEntity frogport;
    private final ItemStack packageStack;
    private final boolean deposit;

    public FrogportTransferEventJS(FrogportBlockEntity frogport, ItemStack packageStack, boolean deposit) {
        this.frogport = frogport;
        this.packageStack = packageStack;
        this.deposit = deposit;
    }

    public FrogportBlockEntity getFrogport() {
        return frogport;
    }

    @Nullable
    public Level getLevel() {
        return frogport.getLevel();
    }

    public BlockPos getPos() {
        return frogport.getBlockPos();
    }

    @Nullable
    public LevelBlock getBlock() {
        return frogport.getLevel() == null ? null : frogport.getLevel().kjs$getBlock(frogport.getBlockPos());
    }

    public ItemStack getPackageStack() {
        return packageStack;
    }

    public boolean isDeposit() {
        return deposit;
    }

    public boolean isPickup() {
        return !deposit;
    }

    public String getPortAddressFilter() {
        return frogport.addressFilter == null ? "" : frogport.addressFilter;
    }

    public String getPackageAddress() {
        return PackageItem.isPackage(packageStack) ? PackageItem.getAddress(packageStack) : "";
    }

    public List<ItemStack> getContents() {
        if (!PackageItem.isPackage(packageStack)) {
            return List.of();
        }
        return ItemHelper.getNonEmptyStacks(PackageItem.getContents(packageStack));
    }
}
