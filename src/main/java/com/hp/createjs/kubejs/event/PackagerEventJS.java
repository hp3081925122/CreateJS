package com.hp.createjs.kubejs.event;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.level.BlockContainerJS;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 打包机发包与拆包离散运行时事件（CreateEvents.packagerSend / CreateEvents.packagerUnpack）。
 */
public final class PackagerEventJS {
    private PackagerEventJS() {
    }

    public static final class Send extends EventJS {
        private final PackagerBlockEntity packager;
        private final ItemStack packageStack;
        private final boolean fromRequestQueue;

        public Send(PackagerBlockEntity packager, ItemStack packageStack, boolean fromRequestQueue) {
            this.packager = packager;
            this.packageStack = packageStack;
            this.fromRequestQueue = fromRequestQueue;
        }

        public PackagerBlockEntity getPackager() {
            return packager;
        }

        @Nullable
        public Level getLevel() {
            return packager.getLevel();
        }

        public BlockPos getPos() {
            return packager.getBlockPos();
        }

        @Nullable
        public BlockContainerJS getBlock() {
            return packager.getLevel() == null ? null : new BlockContainerJS(packager.getLevel(), packager.getBlockPos());
        }

        public ItemStack getPackageStack() {
            return packageStack;
        }

        public boolean isFromRequestQueue() {
            return fromRequestQueue;
        }

        public String getAddress() {
            return PackageItem.isPackage(packageStack) ? PackageItem.getAddress(packageStack) : "";
        }

        public void setAddress(@Nullable String address) {
            if (!PackageItem.isPackage(packageStack)) {
                return;
            }
            if (address == null || address.isBlank()) {
                PackageItem.clearAddress(packageStack);
            } else {
                PackageItem.addAddress(packageStack, address);
            }
        }

        public List<ItemStack> getContents() {
            if (!PackageItem.isPackage(packageStack)) {
                return List.of();
            }
            return ItemHelper.getNonEmptyStacks(PackageItem.getContents(packageStack));
        }
    }

    public static final class Unpack extends EventJS {
        private final PackagerBlockEntity packager;
        private final ItemStack packageStack;

        public Unpack(PackagerBlockEntity packager, ItemStack packageStack) {
            this.packager = packager;
            this.packageStack = packageStack;
        }

        public PackagerBlockEntity getPackager() {
            return packager;
        }

        @Nullable
        public Level getLevel() {
            return packager.getLevel();
        }

        public BlockPos getPos() {
            return packager.getBlockPos();
        }

        @Nullable
        public BlockContainerJS getBlock() {
            return packager.getLevel() == null ? null : new BlockContainerJS(packager.getLevel(), packager.getBlockPos());
        }

        public ItemStack getPackageStack() {
            return packageStack;
        }

        public String getAddress() {
            return PackageItem.isPackage(packageStack) ? PackageItem.getAddress(packageStack) : "";
        }

        public List<ItemStack> getContents() {
            if (!PackageItem.isPackage(packageStack)) {
                return List.of();
            }
            return ItemHelper.getNonEmptyStacks(PackageItem.getContents(packageStack));
        }
    }
}
