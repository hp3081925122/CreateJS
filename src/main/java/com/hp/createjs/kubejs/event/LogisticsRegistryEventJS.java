package com.hp.createjs.kubejs.event;

import com.hp.createjs.CreateJS;
import com.hp.createjs.registry.CreateJSRegistryBridge;
import com.hp.createjs.util.SimpleRegistryHelper;
import com.simibubi.create.api.packager.InventoryIdentifier;
import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.content.logistics.item.filter.attribute.SingletonItemAttribute;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiPredicate;

/**
 * Create 6.0 高级物流官方扩展点启动期注册事件集合：
 * 涵盖 UnpackingHandler、InventoryIdentifier 与属性过滤器 ItemAttributeType。
 */
public final class LogisticsRegistryEventJS {
    private LogisticsRegistryEventJS() {
    }

    /**
     * 自定义拆包处理器注册事件（startup_scripts: CreateEvents.unpackingHandler）。
     */
    public static final class UnpackingEvent implements KubeEvent {
        @FunctionalInterface
        public interface UnpackCallback {
            boolean unpack(Level level, BlockPos pos, BlockState state, Direction side, List<ItemStack> items, @Nullable PackageOrderWithCrafts orderContext, boolean simulate);
        }

        public void register(ResourceLocation blockId, UnpackCallback callback) {
            Block block = BuiltInRegistries.BLOCK.get(blockId);
            SimpleRegistryHelper.registerOrReplace(UnpackingHandler.REGISTRY, block, (level, pos, state, side, items, orderContext, simulate) -> {
                try {
                    return callback.unpack(level, pos, state, side, items, orderContext, simulate);
                } catch (Exception ex) {
                    CreateJS.LOGGER.error("[CreateJS] Error in unpackingHandler callback for {}", blockId, ex);
                    return false;
                }
            });
        }
    }

    /**
     * 多方块容器统一识别注册事件（startup_scripts: CreateEvents.inventoryIdentifier）。
     */
    public static final class InventoryIdEvent implements KubeEvent {
        @FunctionalInterface
        public interface IdentifierFinder {
            @Nullable
            InventoryIdentifier find(Level level, BlockState state, BlockFace face);
        }

        public void register(ResourceLocation blockId, IdentifierFinder finder) {
            Block block = BuiltInRegistries.BLOCK.get(blockId);
            SimpleRegistryHelper.registerOrReplace(InventoryIdentifier.REGISTRY, block, (level, state, face) -> {
                try {
                    return finder.find(level, state, face);
                } catch (Exception ex) {
                    CreateJS.LOGGER.error("[CreateJS] Error in inventoryIdentifier callback for {}", blockId, ex);
                    return null;
                }
            });
        }

        public void registerSingle(ResourceLocation blockId) {
            Block block = BuiltInRegistries.BLOCK.get(blockId);
            SimpleRegistryHelper.registerOrReplace(InventoryIdentifier.REGISTRY, block, (level, state, face) -> new InventoryIdentifier.Single(face.getPos()));
        }
    }

    /**
     * 属性过滤器自定义属性注册事件（startup_scripts: CreateEvents.itemAttribute）。
     */
    public static final class ItemAttributeEvent implements KubeEvent {
        public void register(ResourceLocation id, String translationKey, BiPredicate<ItemStack, Level> predicate) {
            SingletonItemAttribute.Type type = new SingletonItemAttribute.Type(
                    t -> new SingletonItemAttribute(t, (stack, level) -> {
                        try {
                            return predicate.test(stack, level);
                        } catch (Exception ex) {
                            CreateJS.LOGGER.error("[CreateJS] Error in itemAttribute {} predicate", id, ex);
                            return false;
                        }
                    }, translationKey)
            );
            CreateJSRegistryBridge.registerItemAttributeType(id, type);
        }

        public void register(ResourceLocation id, BiPredicate<ItemStack, Level> predicate) {
            register(id, id.getNamespace() + "." + id.getPath(), predicate);
        }
    }
}
