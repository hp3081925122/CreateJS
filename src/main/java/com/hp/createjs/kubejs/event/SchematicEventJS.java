package com.hp.createjs.kubejs.event;

import com.hp.createjs.util.SimpleRegistryHelper;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.api.schematic.state.SchematicStateFilterRegistry;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * 蓝图大炮安全 NBT 净化、材料需求与状态过滤启动期注册事件（startup_scripts: CreateEvents.schematic）。
 */
public class SchematicEventJS implements KubeEvent {
    @FunctionalInterface
    public interface SafeNbtCallback {
        void writeSafe(BlockEntity blockEntity, CompoundTag tag, HolderLookup.Provider registries);
    }

    public void safeNbt(ResourceLocation blockEntityTypeId, SafeNbtCallback callback) {
        BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(blockEntityTypeId);
        if (type == null) {
            throw new IllegalArgumentException("Unknown block entity type: " + blockEntityTypeId);
        }
        SimpleRegistryHelper.registerOrReplace(SafeNbtWriterRegistry.REGISTRY, type, callback::writeSafe);
    }

    public void blockRequirement(ResourceLocation blockId, BiFunction<BlockState, @Nullable BlockEntity, List<ItemStack>> callback) {
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        SimpleRegistryHelper.registerOrReplace(SchematicRequirementRegistries.BLOCKS, block, (state, be) -> toRequirement(callback.apply(state, be)));
    }

    public void blockEntityRequirement(ResourceLocation blockEntityTypeId, BiFunction<BlockEntity, BlockState, List<ItemStack>> callback) {
        BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(blockEntityTypeId);
        if (type == null) {
            throw new IllegalArgumentException("Unknown block entity type: " + blockEntityTypeId);
        }
        SimpleRegistryHelper.registerOrReplace(SchematicRequirementRegistries.BLOCK_ENTITIES, type, (be, state) -> toRequirement(callback.apply(be, state)));
    }

    public void entityRequirement(ResourceLocation entityTypeId, Function<Entity, List<ItemStack>> callback) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(entityTypeId);
        SimpleRegistryHelper.registerOrReplace(SchematicRequirementRegistries.ENTITIES, type, entity -> toRequirement(callback.apply(entity)));
    }

    public void stateFilter(ResourceLocation blockId, BiFunction<@Nullable BlockEntity, BlockState, BlockState> callback) {
        Block block = BuiltInRegistries.BLOCK.get(blockId);
        SimpleRegistryHelper.registerOrReplace(SchematicStateFilterRegistry.REGISTRY, block, callback::apply);
    }

    private static ItemRequirement toRequirement(@Nullable List<ItemStack> stacks) {
        if (stacks == null || stacks.isEmpty()) {
            return ItemRequirement.NONE;
        }
        return new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, stacks);
    }
}
