package com.hp.createjs.kubejs.event;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * 工程师护目镜悬停信息面板客户端事件（client_scripts: CreateEvents.goggleTooltip，支持热重载）：
 * 允许为任意方块或方块实体附加原生样式的护目镜悬停提示。
 */
public class GoggleTooltipEventJS implements KubeEvent {
    public interface GoggleRegistrar {
        void registerBlock(ResourceLocation blockId, boolean requireGoggles, Consumer<GoggleContext> callback);

        void registerBlockEntity(ResourceLocation blockEntityTypeId, boolean requireGoggles, Consumer<GoggleContext> callback);
    }

    private final GoggleRegistrar registrar;

    public GoggleTooltipEventJS(GoggleRegistrar registrar) {
        this.registrar = registrar;
    }

    public void forBlock(ResourceLocation blockId, Consumer<GoggleContext> callback) {
        registrar.registerBlock(blockId, true, callback);
    }

    public void forBlockAlways(ResourceLocation blockId, Consumer<GoggleContext> callback) {
        registrar.registerBlock(blockId, false, callback);
    }

    public void forBlockEntity(ResourceLocation blockEntityTypeId, Consumer<GoggleContext> callback) {
        registrar.registerBlockEntity(blockEntityTypeId, true, callback);
    }

    public void forBlockEntityAlways(ResourceLocation blockEntityTypeId, Consumer<GoggleContext> callback) {
        registrar.registerBlockEntity(blockEntityTypeId, false, callback);
    }

    /**
     * 护目镜渲染上下文：提供简洁的标题、条目与键值行构建方法。
     */
    public static final class GoggleContext {
        private final Level level;
        private final BlockPos pos;
        private final BlockState state;
        private final @Nullable BlockEntity blockEntity;
        private final boolean wearingGoggles;
        private final boolean sneaking;
        private final List<Component> tooltip;

        public GoggleContext(
                Level level,
                BlockPos pos,
                BlockState state,
                @Nullable BlockEntity blockEntity,
                boolean wearingGoggles,
                boolean sneaking,
                List<Component> tooltip
        ) {
            this.level = level;
            this.pos = pos;
            this.state = state;
            this.blockEntity = blockEntity;
            this.wearingGoggles = wearingGoggles;
            this.sneaking = sneaking;
            this.tooltip = tooltip;
        }

        public Level getLevel() {
            return level;
        }

        public BlockPos getPos() {
            return pos;
        }

        public BlockState getState() {
            return state;
        }

        @Nullable
        public BlockEntity getBlockEntity() {
            return blockEntity;
        }

        public CompoundTag getBlockEntityData() {
            if (blockEntity == null) {
                return new CompoundTag();
            }
            return blockEntity.saveWithoutMetadata(level.registryAccess());
        }

        public boolean isWearingGoggles() {
            return wearingGoggles;
        }

        public boolean isSneaking() {
            return sneaking;
        }

        public List<Component> getLines() {
            return tooltip;
        }

        public void blankLine() {
            tooltip.add(CommonComponents.EMPTY);
        }

        public void header(Component title) {
            tooltip.add(Component.literal("    ").append(title.copy().withStyle(ChatFormatting.WHITE)));
        }

        public void headerKey(String translationKey) {
            header(Component.translatable(translationKey));
        }

        public void line(Component text) {
            tooltip.add(Component.literal("    ").append(text));
        }

        public void lineKey(String translationKey, Object... args) {
            line(Component.translatable(translationKey, args).withStyle(ChatFormatting.GRAY));
        }

        public void stat(String labelKey, Object value) {
            tooltip.add(Component.literal("     ")
                    .append(Component.translatable(labelKey).withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" "))
                    .append(Component.literal(String.valueOf(value)).withStyle(ChatFormatting.AQUA)));
        }
    }
}
