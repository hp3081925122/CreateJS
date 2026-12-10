package com.hp.createjs.kubejs.event;

import com.hp.createjs.util.SimpleRegistryHelper;
import com.simibubi.create.api.stress.BlockStressValues;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.DoubleSupplier;

/**
 * 方块应力配置事件（CreateEvents.stress）：
 * 通过 SimpleRegistryHelper.ReloadableOverlay 直接安全覆写 BlockStressValues，
 * 既能修改 Create 预注册机械的默认应力，也支持 /reload 热重载与还原。
 */
public class StressEventJS implements KubeEvent {
    private static final SimpleRegistryHelper.ReloadableOverlay<Block, DoubleSupplier> IMPACT_OVERLAY =
            new SimpleRegistryHelper.ReloadableOverlay<>(BlockStressValues.IMPACTS);
    private static final SimpleRegistryHelper.ReloadableOverlay<Block, DoubleSupplier> CAPACITY_OVERLAY =
            new SimpleRegistryHelper.ReloadableOverlay<>(BlockStressValues.CAPACITIES);
    private static final SimpleRegistryHelper.ReloadableOverlay<Block, BlockStressValues.GeneratedRpm> RPM_OVERLAY =
            new SimpleRegistryHelper.ReloadableOverlay<>(BlockStressValues.RPM);

    private static final Map<Block, Double> STARTUP_IMPACTS = new ConcurrentHashMap<>();
    private static final Map<Block, Double> STARTUP_CAPACITIES = new ConcurrentHashMap<>();
    private static final Map<Block, BlockStressValues.GeneratedRpm> STARTUP_RPMS = new ConcurrentHashMap<>();

    private static final Map<Block, Double> SERVER_IMPACTS = new ConcurrentHashMap<>();
    private static final Map<Block, Double> SERVER_CAPACITIES = new ConcurrentHashMap<>();
    private static final Map<Block, BlockStressValues.GeneratedRpm> SERVER_RPMS = new ConcurrentHashMap<>();

    private final boolean serverStage;

    public StressEventJS(boolean serverStage) {
        this.serverStage = serverStage;
    }

    public static void installProviders() {
        // 保留初始化入口，当前通过 ReloadableOverlay 直接覆写 registrations 保证高于原版默认注册的优先级
    }

    public static void clearServerOverrides() {
        SERVER_IMPACTS.clear();
        SERVER_CAPACITIES.clear();
        SERVER_RPMS.clear();
        reapplyAll();
    }

    public static void invalidateAll() {
        reapplyAll();
    }

    private static synchronized void reapplyAll() {
        IMPACT_OVERLAY.restoreAll();
        CAPACITY_OVERLAY.restoreAll();
        RPM_OVERLAY.restoreAll();

        STARTUP_IMPACTS.forEach((block, val) -> IMPACT_OVERLAY.set(block, () -> val));
        STARTUP_CAPACITIES.forEach((block, val) -> CAPACITY_OVERLAY.set(block, () -> val));
        STARTUP_RPMS.forEach(RPM_OVERLAY::set);

        SERVER_IMPACTS.forEach((block, val) -> IMPACT_OVERLAY.set(block, () -> val));
        SERVER_CAPACITIES.forEach((block, val) -> CAPACITY_OVERLAY.set(block, () -> val));
        SERVER_RPMS.forEach(RPM_OVERLAY::set);
    }

    public void setImpact(ResourceLocation blockId, double impact) {
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        (serverStage ? SERVER_IMPACTS : STARTUP_IMPACTS).put(block, Math.max(0.0, impact));
    }

    public void setCapacity(ResourceLocation blockId, double capacity) {
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        (serverStage ? SERVER_CAPACITIES : STARTUP_CAPACITIES).put(block, Math.max(0.0, capacity));
    }

    public void setGeneratorRpm(ResourceLocation blockId, int rpm, boolean mayGenerateLess) {
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        (serverStage ? SERVER_RPMS : STARTUP_RPMS).put(block, new BlockStressValues.GeneratedRpm(rpm, mayGenerateLess));
    }

    public void setGeneratorRpm(ResourceLocation blockId, int rpm) {
        setGeneratorRpm(blockId, rpm, false);
    }

    public void removeImpact(ResourceLocation blockId) {
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        (serverStage ? SERVER_IMPACTS : STARTUP_IMPACTS).remove(block);
    }

    public void removeCapacity(ResourceLocation blockId) {
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        (serverStage ? SERVER_CAPACITIES : STARTUP_CAPACITIES).remove(block);
    }
}
