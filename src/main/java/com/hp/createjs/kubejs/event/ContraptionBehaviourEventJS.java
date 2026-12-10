package com.hp.createjs.kubejs.event;

import com.hp.createjs.CreateJS;
import com.hp.createjs.util.SimpleRegistryHelper;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.contraption.dispenser.MountedDispenseBehavior;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import dev.latvian.mods.kubejs.block.state.BlockStatePredicate;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * 动态结构移动检查与挂载行为启动期注册事件（startup_scripts: CreateEvents.contraptionBehaviour）：
 * 仅开放离散生命周期与交互回调，避免每 tick JS 轮询拖垮服务端性能。
 */
public class ContraptionBehaviourEventJS implements KubeEvent {
    @FunctionalInterface
    public interface BlockStateWorldCheck {
        boolean test(BlockState state, Level level, BlockPos pos);
    }

    @FunctionalInterface
    public interface AttachedDirectionCheck {
        boolean test(BlockState state, Level level, BlockPos pos, Direction direction);
    }

    @FunctionalInterface
    public interface MovingPlayerInteractCallback {
        boolean interact(Player player, InteractionHand hand, AbstractContraptionEntity contraption, BlockPos localPos);
    }

    @FunctionalInterface
    public interface MovingEntityCollideCallback {
        void collide(Entity entity, AbstractContraptionEntity contraption, BlockPos localPos);
    }

    @FunctionalInterface
    public interface MountedDispenseCallback {
        ItemStack dispense(ItemStack stack, MovementContext context, BlockPos pos);
    }

    public void movementCheck(Consumer<MovementCheckBuilder> consumer) {
        consumer.accept(new MovementCheckBuilder());
    }

    public void movement(ResourceLocation blockId, Consumer<MovementBuilder> consumer) {
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        MovementBuilder builder = new MovementBuilder();
        consumer.accept(builder);
        SimpleRegistryHelper.registerOrReplace(MovementBehaviour.REGISTRY, block, builder.build());
    }

    public void movingInteraction(ResourceLocation blockId, MovingPlayerInteractCallback onInteract) {
        movingInteraction(blockId, onInteract, null);
    }

    public void movingInteraction(
            ResourceLocation blockId,
            @Nullable MovingPlayerInteractCallback onInteract,
            @Nullable MovingEntityCollideCallback onCollide
    ) {
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        SimpleRegistryHelper.registerOrReplace(MovingInteractionBehaviour.REGISTRY, block, new MovingInteractionBehaviour() {
            @Override
            public boolean handlePlayerInteraction(Player player, InteractionHand activeHand, BlockPos localPos, AbstractContraptionEntity contraptionEntity) {
                if (onInteract == null) {
                    return false;
                }
                try {
                    return onInteract.interact(player, activeHand, contraptionEntity, localPos);
                } catch (Exception ex) {
                    CreateJS.LOGGER.error("[CreateJS] Error in movingInteraction callback for {}", blockId, ex);
                    return false;
                }
            }

            @Override
            public void handleEntityCollision(Entity entity, BlockPos localPos, AbstractContraptionEntity contraptionEntity) {
                if (onCollide != null) {
                    try {
                        onCollide.collide(entity, contraptionEntity, localPos);
                    } catch (Exception ex) {
                        CreateJS.LOGGER.error("[CreateJS] Error in movingInteraction collide callback for {}", blockId, ex);
                    }
                }
            }
        });
    }

    public void mountedDispense(ResourceLocation itemId, MountedDispenseCallback callback) {
        Item item = BuiltInRegistries.ITEM.get(itemId);
        SimpleRegistryHelper.registerOrReplace(MountedDispenseBehavior.REGISTRY, item, (stack, context, pos) -> {
            try {
                ItemStack result = callback.dispense(stack, context, pos);
                return result == null ? ItemStack.EMPTY : result;
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error in mountedDispense callback for {}", itemId, ex);
                return stack;
            }
        });
    }

    public static final class MovementCheckBuilder {
        public void preventMovement(BlockStatePredicate predicate) {
            BlockMovementChecks.registerMovementAllowedCheck((state, level, pos) ->
                    predicate.test(state) ? BlockMovementChecks.CheckResult.FAIL : BlockMovementChecks.CheckResult.PASS);
        }

        public void allowMovement(BlockStatePredicate predicate) {
            BlockMovementChecks.registerMovementAllowedCheck((state, level, pos) ->
                    predicate.test(state) ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS);
        }

        public void customMovable(BlockStateWorldCheck check) {
            BlockMovementChecks.registerMovementAllowedCheck((state, level, pos) ->
                    check.test(state, level, pos) ? BlockMovementChecks.CheckResult.PASS : BlockMovementChecks.CheckResult.FAIL);
        }

        public void makeBrittle(BlockStatePredicate predicate) {
            BlockMovementChecks.registerBrittleCheck(state ->
                    predicate.test(state) ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS);
        }

        public void makeSticky(BlockStatePredicate predicate) {
            BlockMovementChecks.registerAttachedCheck((state, level, pos, direction) ->
                    predicate.test(state) ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS);
        }

        public void customAttached(AttachedDirectionCheck check) {
            BlockMovementChecks.registerAttachedCheck((state, level, pos, direction) ->
                    check.test(state, level, pos, direction) ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS);
        }

        public void makeNecessary(BlockStatePredicate predicate) {
            BlockMovementChecks.registerMovementNecessaryCheck((state, level, pos) ->
                    predicate.test(state) ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS);
        }

        public void makeNotSupportive(BlockStatePredicate predicate) {
            BlockMovementChecks.registerNotSupportiveCheck((state, facing) ->
                    predicate.test(state) ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS);
        }
    }

    public static final class MovementBuilder {
        private @Nullable Consumer<MovementContext> onStartMoving;
        private @Nullable Consumer<MovementContext> onStopMoving;
        private @Nullable BiConsumer<MovementContext, BlockPos> onVisitNewPosition;

        public MovementBuilder onStartMoving(Consumer<MovementContext> callback) {
            this.onStartMoving = callback;
            return this;
        }

        public MovementBuilder onStopMoving(Consumer<MovementContext> callback) {
            this.onStopMoving = callback;
            return this;
        }

        public MovementBuilder onVisitNewPosition(BiConsumer<MovementContext, BlockPos> callback) {
            this.onVisitNewPosition = callback;
            return this;
        }

        private MovementBehaviour build() {
            return new MovementBehaviour() {
                @Override
                public void startMoving(MovementContext context) {
                    if (onStartMoving != null) {
                        onStartMoving.accept(context);
                    }
                }

                @Override
                public void stopMoving(MovementContext context) {
                    if (onStopMoving != null) {
                        onStopMoving.accept(context);
                    }
                }

                @Override
                public void visitNewPosition(MovementContext context, BlockPos pos) {
                    if (onVisitNewPosition != null) {
                        onVisitNewPosition.accept(context, pos);
                    }
                }
            };
        }
    }
}
