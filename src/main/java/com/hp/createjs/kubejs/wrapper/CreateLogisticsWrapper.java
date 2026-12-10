package com.hp.createjs.kubejs.wrapper;

import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.LogisticsNetwork;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.item.ItemHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Create 6.0 高级物流全局脚本绑定（CreateLogistics，1.20.1 Forge）：
 * 封装包裹读写、地址匹配、物流网络库存查询与脚本下单发包。
 */
public final class CreateLogisticsWrapper {
    private CreateLogisticsWrapper() {
    }

    public static boolean isPackage(@Nullable ItemStack stack) {
        return stack != null && !stack.isEmpty() && PackageItem.isPackage(stack);
    }

    public static ItemStack createPackage(List<ItemStack> items) {
        return createPackage(items, null, null);
    }

    public static ItemStack createPackage(List<ItemStack> items, @Nullable String address) {
        return createPackage(items, address, null);
    }

    public static ItemStack createPackage(List<ItemStack> items, @Nullable String address, @Nullable ResourceLocation packageItemId) {
        ItemStackHandler handler = new ItemStackHandler(PackageItem.SLOTS);
        if (items != null) {
            for (ItemStack stack : items) {
                if (stack != null && !stack.isEmpty()) {
                    ItemHandlerHelper.insertItemStacked(handler, stack.copy(), false);
                }
            }
        }
        ItemStack box;
        if (packageItemId != null) {
            Item item = BuiltInRegistries.ITEM.get(packageItemId);
            if (!(item instanceof PackageItem)) {
                throw new IllegalArgumentException("Item " + packageItemId + " is not a Create PackageItem");
            }
            box = new ItemStack(item);
            CompoundTag tag = new CompoundTag();
            tag.put("Items", handler.serializeNBT());
            box.setTag(tag);
        } else {
            box = PackageItem.containing(handler);
        }
        if (address != null && !address.isBlank()) {
            PackageItem.addAddress(box, address);
        }
        return box;
    }

    public static List<ItemStack> getPackageContents(@Nullable ItemStack box) {
        if (!isPackage(box)) {
            return List.of();
        }
        ItemStackHandler handler = PackageItem.getContents(box);
        return ItemHelper.getNonEmptyStacks(handler);
    }

    public static String getPackageAddress(@Nullable ItemStack box) {
        if (!isPackage(box)) {
            return "";
        }
        return PackageItem.getAddress(box);
    }

    public static ItemStack setPackageAddress(ItemStack box, @Nullable String address) {
        if (!isPackage(box)) {
            return box;
        }
        if (address == null || address.isBlank()) {
            PackageItem.clearAddress(box);
        } else {
            PackageItem.addAddress(box, address);
        }
        return box;
    }

    public static ItemStack clearPackageAddress(ItemStack box) {
        if (isPackage(box)) {
            PackageItem.clearAddress(box);
        }
        return box;
    }

    public static boolean matchAddress(String boxAddress, String pattern) {
        return PackageItem.matchAddress(boxAddress == null ? "" : boxAddress, pattern == null ? "" : pattern);
    }

    public static boolean matchPackageAddress(@Nullable ItemStack box, String pattern) {
        if (!isPackage(box)) {
            return false;
        }
        return PackageItem.matchAddress(box, pattern == null ? "" : pattern);
    }

    @Nullable
    public static LogisticsNetwork getNetwork(String networkUuid) {
        UUID id = parseUuid(networkUuid);
        return id == null ? null : Create.LOGISTICS.logisticsNetworks.get(id);
    }

    public static List<String> getAllNetworkIds() {
        List<String> ids = new ArrayList<>();
        for (UUID uuid : Create.LOGISTICS.logisticsNetworks.keySet()) {
            ids.add(uuid.toString());
        }
        return ids;
    }

    public static int getNetworkStock(String networkUuid, ItemStack stack) {
        UUID id = parseUuid(networkUuid);
        if (id == null || stack == null || stack.isEmpty()) {
            return 0;
        }
        return LogisticsManager.getStockOf(id, stack, null);
    }

    public static List<Map<String, Object>> getNetworkSummary(String networkUuid, boolean accurate) {
        UUID id = parseUuid(networkUuid);
        if (id == null) {
            return List.of();
        }
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(id, accurate);
        List<Map<String, Object>> result = new ArrayList<>();
        for (BigItemStack big : summary.getStacksByCount()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("item", big.stack.copy());
            entry.put("count", big.count);
            result.add(entry);
        }
        return result;
    }

    public static List<Map<String, Object>> getNetworkSummary(String networkUuid) {
        return getNetworkSummary(networkUuid, false);
    }

    public static boolean broadcastRequest(String networkUuid, List<ItemStack> items, String address) {
        UUID id = parseUuid(networkUuid);
        if (id == null || items == null || items.isEmpty()) {
            return false;
        }
        List<BigItemStack> orderList = new ArrayList<>();
        for (ItemStack stack : items) {
            if (stack != null && !stack.isEmpty()) {
                orderList.add(new BigItemStack(stack.copyWithCount(1), stack.getCount()));
            }
        }
        if (orderList.isEmpty()) {
            return false;
        }
        PackageOrderWithCrafts order = PackageOrderWithCrafts.simple(orderList);
        return LogisticsManager.broadcastPackageRequest(
                id,
                LogisticallyLinkedBehaviour.RequestType.PLAYER,
                order,
                null,
                address == null ? "" : address
        );
    }

    @Nullable
    private static UUID parseUuid(@Nullable String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
