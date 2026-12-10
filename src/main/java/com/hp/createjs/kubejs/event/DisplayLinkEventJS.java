package com.hp.createjs.kubejs.event;

import com.hp.createjs.CreateJS;
import com.hp.createjs.registry.CreateJSRegistryBridge;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * 显示链接源与目标启动期注册事件（startup_scripts: CreateEvents.displayLink）：
 * 允许第三方方块与方块实体向 Create 翻牌显示屏提供数据或接收文本显示。
 */
public class DisplayLinkEventJS implements KubeEvent {
    @FunctionalInterface
    public interface DisplayTargetAcceptCallback {
        void accept(int line, List<MutableComponent> lines, DisplayLinkContext context);
    }

    public SourceBuilder createSource(ResourceLocation id) {
        SourceBuilder builder = new SourceBuilder(id);
        DisplaySource source = builder.build();
        CreateJSRegistryBridge.registerDisplaySource(id, source);
        builder.attach(source);
        return builder;
    }

    public TargetBuilder createTarget(ResourceLocation id) {
        TargetBuilder builder = new TargetBuilder(id);
        DisplayTarget target = builder.build();
        CreateJSRegistryBridge.registerDisplayTarget(id, target);
        builder.attach(target);
        return builder;
    }

    private static List<MutableComponent> normalizeLines(Object result) {
        if (result == null) {
            return DisplaySource.EMPTY;
        }
        List<MutableComponent> out = new ArrayList<>();
        if (result instanceof Iterable<?> iterable) {
            for (Object item : iterable) {
                out.add(toMutableComponent(item));
            }
        } else {
            out.add(toMutableComponent(result));
        }
        return out.isEmpty() ? DisplaySource.EMPTY : out;
    }

    private static MutableComponent toMutableComponent(Object obj) {
        if (obj instanceof MutableComponent mutable) {
            return mutable;
        }
        if (obj instanceof Component component) {
            return component.copy();
        }
        return Component.literal(String.valueOf(obj));
    }

    public static final class SourceBuilder {
        private final ResourceLocation id;
        private DisplaySource built;
        private BiFunction<DisplayLinkContext, DisplayTargetStats, Object> provider;

        private SourceBuilder(ResourceLocation id) {
            this.id = id;
        }

        private void attach(DisplaySource built) {
            this.built = built;
        }

        public SourceBuilder forBlock(ResourceLocation blockId) {
            CreateJSRegistryBridge.deferBlockDisplaySource(blockId, built);
            return this;
        }

        public SourceBuilder forBlockEntity(ResourceLocation blockEntityTypeId) {
            CreateJSRegistryBridge.deferBlockEntityDisplaySource(blockEntityTypeId, built);
            return this;
        }

        public SourceBuilder provideLines(BiFunction<DisplayLinkContext, DisplayTargetStats, Object> provider) {
            this.provider = provider;
            return this;
        }

        private DisplaySource build() {
            return new DisplaySource() {
                @Override
                public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
                    if (provider == null) {
                        return EMPTY;
                    }
                    try {
                        return normalizeLines(provider.apply(context, stats));
                    } catch (Exception ex) {
                        CreateJS.LOGGER.error("[CreateJS] Error in DisplaySource {} provideLines callback", id, ex);
                        return EMPTY;
                    }
                }
            };
        }
    }

    public static final class TargetBuilder {
        private final ResourceLocation id;
        private DisplayTarget built;
        private int maxRows = 4;
        private int maxColumns = 32;
        private DisplayTargetAcceptCallback acceptCallback;

        private TargetBuilder(ResourceLocation id) {
            this.id = id;
        }

        private void attach(DisplayTarget built) {
            this.built = built;
        }

        public TargetBuilder forBlock(ResourceLocation blockId) {
            CreateJSRegistryBridge.deferBlockDisplayTarget(blockId, built);
            return this;
        }

        public TargetBuilder forBlockEntity(ResourceLocation blockEntityTypeId) {
            CreateJSRegistryBridge.deferBlockEntityDisplayTarget(blockEntityTypeId, built);
            return this;
        }

        public TargetBuilder dimensions(int maxRows, int maxColumns) {
            this.maxRows = Math.max(1, maxRows);
            this.maxColumns = Math.max(1, maxColumns);
            return this;
        }

        public TargetBuilder acceptLines(DisplayTargetAcceptCallback callback) {
            this.acceptCallback = callback;
            return this;
        }

        private DisplayTarget build() {
            return new DisplayTarget() {
                @Override
                public void acceptText(int line, List<MutableComponent> text, DisplayLinkContext context) {
                    if (acceptCallback != null) {
                        try {
                            acceptCallback.accept(line, text, context);
                        } catch (Exception ex) {
                            CreateJS.LOGGER.error("[CreateJS] Error in DisplayTarget {} acceptLines callback", id, ex);
                        }
                    }
                }

                @Override
                public DisplayTargetStats provideStats(DisplayLinkContext context) {
                    return new DisplayTargetStats(maxRows, maxColumns, this);
                }
            };
        }
    }
}
