package com.hp.createjs.kubejs.event;

import com.hp.createjs.util.SimpleRegistryHelper;
import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import dev.latvian.mods.kubejs.block.state.BlockStatePredicate;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.level.LevelBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 注液器方块填充行为启动期注册事件（CreateEvents.spoutHandler）：兼容原版 add 并新增按方块实体类型注册。
 */
public class SpoutHandlerEventJS implements KubeEvent {
    @FunctionalInterface
    public interface SpoutHandler {
        long fillBlock(LevelBlock block, FluidStack fluid, boolean simulate);
    }

    public void add(ResourceLocation id, BlockStatePredicate predicate, SpoutHandler handler) {
        BlockSpoutingBehaviour behaviour = (world, pos, spout, availableFluid, simulate) -> {
            if (!predicate.test(world.getBlockState(pos))) {
                return 0;
            }
            return (int) Math.max(0L, handler.fillBlock(world.kjs$getBlock(pos), availableFluid, simulate));
        };
        BlockSpoutingBehaviour.BY_BLOCK.registerProvider(blockIn -> predicate.testBlock(blockIn) ? behaviour : null);
    }

    public void addByBlockEntity(ResourceLocation blockEntityTypeId, SpoutHandler handler) {
        BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(blockEntityTypeId);
        if (type == null) {
            throw new IllegalArgumentException("Unknown block entity type: " + blockEntityTypeId);
        }
        BlockSpoutingBehaviour behaviour = (world, pos, spout, availableFluid, simulate) ->
                (int) Math.max(0L, handler.fillBlock(world.kjs$getBlock(pos), availableFluid, simulate));
        SimpleRegistryHelper.registerOrReplace(BlockSpoutingBehaviour.BY_BLOCK_ENTITY, type, behaviour);
    }
}
