package com.hp.createjs.util;

import com.hp.createjs.CreateJS;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.impl.registry.SimpleRegistryImpl;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Create SimpleRegistry 安全覆写与热重载还原工具：
 * 解决 SimpleRegistryImpl.register 禁止覆盖已有键，以及直接注册项优先级高于 Provider 导致脚本无法覆写原版行为的问题。
 */
public final class SimpleRegistryHelper {
    private static final Object ABSENT_MARKER = new Object();
    private static final Field REGISTRATIONS_FIELD = resolveRegistrationsField();

    private SimpleRegistryHelper() {
    }

    @Nullable
    private static Field resolveRegistrationsField() {
        try {
            Field field = SimpleRegistryImpl.class.getDeclaredField("registrations");
            field.setAccessible(true);
            return field;
        } catch (Exception ex) {
            CreateJS.LOGGER.error("[CreateJS] Failed to access SimpleRegistryImpl.registrations field", ex);
            return null;
        }
    }

    /**
     * 向 SimpleRegistry 注册或安全覆写指定键的值，并在存在旧值时记录调试日志。
     */
    @SuppressWarnings("unchecked")
    public static <K, V> void registerOrReplace(SimpleRegistry<K, V> registry, K key, V value) {
        if (REGISTRATIONS_FIELD != null && registry instanceof SimpleRegistryImpl<?, ?> impl) {
            synchronized (impl) {
                try {
                    Map<K, V> map = (Map<K, V>) REGISTRATIONS_FIELD.get(impl);
                    V previous = map.put(key, value);
                    if (previous != null) {
                        CreateJS.LOGGER.debug("[CreateJS] Replaced existing SimpleRegistry entry for {}: {} -> {}", key, previous, value);
                    }
                    registry.invalidate();
                    return;
                } catch (Exception ex) {
                    CreateJS.LOGGER.error("[CreateJS] Failed to replace SimpleRegistry entry for {}", key, ex);
                }
            }
        }
        registry.register(key, value);
    }

    /**
     * 支持热重载还原的 SimpleRegistry 覆写会话：
     * 首次覆写某键前保存原始值（或不存在标记），重置时可精确还原至 Create 默认注册状态。
     */
    public static final class ReloadableOverlay<K, V> {
        private final SimpleRegistry<K, V> registry;
        private final Map<K, Object> originalSnapshots = new IdentityHashMap<>();

        public ReloadableOverlay(SimpleRegistry<K, V> registry) {
            this.registry = registry;
        }

        @SuppressWarnings("unchecked")
        public synchronized void set(K key, V value) {
            if (REGISTRATIONS_FIELD != null && registry instanceof SimpleRegistryImpl<?, ?> impl) {
                synchronized (impl) {
                    try {
                        Map<K, V> map = (Map<K, V>) REGISTRATIONS_FIELD.get(impl);
                        if (!originalSnapshots.containsKey(key)) {
                            originalSnapshots.put(key, map.containsKey(key) ? map.get(key) : ABSENT_MARKER);
                        }
                        map.put(key, value);
                        registry.invalidate();
                        return;
                    } catch (Exception ex) {
                        CreateJS.LOGGER.error("[CreateJS] Failed to apply reloadable overlay for {}", key, ex);
                    }
                }
            }
            registerOrReplace(registry, key, value);
        }

        @SuppressWarnings("unchecked")
        public synchronized void restoreKey(K key) {
            if (!originalSnapshots.containsKey(key)) {
                return;
            }
            if (REGISTRATIONS_FIELD != null && registry instanceof SimpleRegistryImpl<?, ?> impl) {
                synchronized (impl) {
                    try {
                        Map<K, V> map = (Map<K, V>) REGISTRATIONS_FIELD.get(impl);
                        Object snapshot = originalSnapshots.remove(key);
                        if (snapshot == ABSENT_MARKER) {
                            map.remove(key);
                        } else {
                            map.put(key, (V) snapshot);
                        }
                        registry.invalidate();
                    } catch (Exception ex) {
                        CreateJS.LOGGER.error("[CreateJS] Failed to restore SimpleRegistry key {}", key, ex);
                    }
                }
            }
        }

        @SuppressWarnings("unchecked")
        public synchronized void restoreAll() {
            if (originalSnapshots.isEmpty()) {
                return;
            }
            if (REGISTRATIONS_FIELD != null && registry instanceof SimpleRegistryImpl<?, ?> impl) {
                synchronized (impl) {
                    try {
                        Map<K, V> map = (Map<K, V>) REGISTRATIONS_FIELD.get(impl);
                        for (Map.Entry<K, Object> entry : originalSnapshots.entrySet()) {
                            if (entry.getValue() == ABSENT_MARKER) {
                                map.remove(entry.getKey());
                            } else {
                                map.put(entry.getKey(), (V) entry.getValue());
                            }
                        }
                        originalSnapshots.clear();
                        registry.invalidate();
                    } catch (Exception ex) {
                        CreateJS.LOGGER.error("[CreateJS] Failed to restore SimpleRegistry overlay", ex);
                    }
                }
            }
        }
    }
}
