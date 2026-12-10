package com.hp.createjs.kubejs.event;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 动态结构组装与解体离散生命周期事件（CreateEvents.contraptionAssemble / contraptionDisassemble）。
 */
public final class ContraptionLifecycleEventJS {
    private ContraptionLifecycleEventJS() {
    }

    public static final class Assemble implements KubeEvent {
        private final Contraption contraption;
        private final Level level;
        private final BlockPos anchorPos;
        private @Nullable String cancelReason;

        public Assemble(Contraption contraption, Level level, BlockPos anchorPos) {
            this.contraption = contraption;
            this.level = level;
            this.anchorPos = anchorPos;
        }

        public Contraption getContraption() {
            return contraption;
        }

        public Level getLevel() {
            return level;
        }

        public BlockPos getAnchorPos() {
            return anchorPos;
        }

        public String getContraptionType() {
            ResourceLocation key = CreateBuiltInRegistries.CONTRAPTION_TYPE.getKey(contraption.getType());
            return key == null ? "unknown" : key.toString();
        }

        public int getBlockCount() {
            return contraption.getBlocks().size();
        }

        public boolean containsBlock(ResourceLocation blockId) {
            for (StructureTemplate.StructureBlockInfo info : contraption.getBlocks().values()) {
                if (BuiltInRegistries.BLOCK.getKey(info.state().getBlock()).equals(blockId)) {
                    return true;
                }
            }
            return false;
        }

        public Set<String> getUniqueBlockIds() {
            Set<String> set = new LinkedHashSet<>();
            for (StructureTemplate.StructureBlockInfo info : contraption.getBlocks().values()) {
                set.add(BuiltInRegistries.BLOCK.getKey(info.state().getBlock()).toString());
            }
            return set;
        }

        public void setCancelReason(@Nullable String reason) {
            this.cancelReason = reason;
        }

        @Nullable
        public String getCancelReason() {
            return cancelReason;
        }
    }

    public static final class Disassemble implements KubeEvent {
        private final AbstractContraptionEntity entity;
        private final Contraption contraption;

        public Disassemble(AbstractContraptionEntity entity, Contraption contraption) {
            this.entity = entity;
            this.contraption = contraption;
        }

        public AbstractContraptionEntity getEntity() {
            return entity;
        }

        public Contraption getContraption() {
            return contraption;
        }

        public Level getLevel() {
            return entity.level();
        }

        public BlockPos getPos() {
            return entity.blockPosition();
        }

        public String getContraptionType() {
            ResourceLocation key = CreateBuiltInRegistries.CONTRAPTION_TYPE.getKey(contraption.getType());
            return key == null ? "unknown" : key.toString();
        }

        public int getBlockCount() {
            return contraption.getBlocks().size();
        }
    }
}
