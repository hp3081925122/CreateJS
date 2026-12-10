package com.hp.createjs.kubejs.event;

import com.hp.createjs.registry.CreateJSRegistryBridge;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 动力臂交互点类型注册事件（startup_scripts: CreateEvents.armInteraction）：
 * 允许将任意原版或第三方模组方块接入动力臂的抓取与投递网络。
 */
public class ArmInteractionEventJS implements KubeEvent {
    @FunctionalInterface
    public interface PointPredicate {
        boolean test(Level level, BlockPos pos, BlockState state);
    }

    public ArmPointBuilder create(ResourceLocation id) {
        ArmPointBuilder builder = new ArmPointBuilder();
        CreateJSRegistryBridge.registerArmInteractionPointType(id, builder.buildView());
        return builder;
    }

    public static final class ArmPointBuilder {
        private int priority = 0;
        private final List<ResourceLocation> targetBlocks = new ArrayList<>();
        private @Nullable PointPredicate predicate;
        private String modeRule = "both";
        private Vec3 interactionOffset = new Vec3(0.0, 0.5, 0.0);

        public ArmPointBuilder priority(int priority) {
            this.priority = priority;
            return this;
        }

        public ArmPointBuilder block(ResourceLocation blockId) {
            this.targetBlocks.add(blockId);
            return this;
        }

        public ArmPointBuilder predicate(PointPredicate predicate) {
            this.predicate = predicate;
            return this;
        }

        public ArmPointBuilder mode(String mode) {
            this.modeRule = mode == null ? "both" : mode.toLowerCase(Locale.ROOT).trim();
            return this;
        }

        public ArmPointBuilder interactionOffset(double x, double y, double z) {
            this.interactionOffset = new Vec3(x, y, z);
            return this;
        }

        private ArmInteractionPointType buildView() {
            return new ScriptedArmInteractionPointType(this);
        }

        private boolean matches(Level level, BlockPos pos, BlockState state) {
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            if (targetBlocks.contains(key)) {
                return true;
            }
            return predicate != null && predicate.test(level, pos, state);
        }
    }

    private static final class ScriptedArmInteractionPointType extends ArmInteractionPointType {
        private final ArmPointBuilder config;

        private ScriptedArmInteractionPointType(ArmPointBuilder config) {
            this.config = config;
        }

        @Override
        public int getPriority() {
            return config.priority;
        }

        @Override
        public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
            return config.matches(level, pos, state);
        }

        @Override
        @Nullable
        public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
            return new ScriptedArmInteractionPoint(this, level, pos, state, config);
        }
    }

    private static final class ScriptedArmInteractionPoint extends ArmInteractionPoint {
        private final ArmPointBuilder config;

        private ScriptedArmInteractionPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state, ArmPointBuilder config) {
            super(type, level, pos, state);
            this.config = config;
            if ("take_only".equals(config.modeRule) || "extract_only".equals(config.modeRule)) {
                this.mode = Mode.TAKE;
            } else {
                this.mode = Mode.DEPOSIT;
            }
        }

        @Override
        public void cycleMode() {
            if ("deposit_only".equals(config.modeRule) || "insert_only".equals(config.modeRule)) {
                this.mode = Mode.DEPOSIT;
                return;
            }
            if ("take_only".equals(config.modeRule) || "extract_only".equals(config.modeRule)) {
                this.mode = Mode.TAKE;
                return;
            }
            super.cycleMode();
        }

        @Override
        protected Vec3 getInteractionPositionVector() {
            return Vec3.atLowerCornerOf(pos).add(0.5, 0.0, 0.5).add(config.interactionOffset);
        }
    }
}
