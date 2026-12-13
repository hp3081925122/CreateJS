package dev.latvian.mods.kubejs.create.events;

import com.hp.createjs.kubejs.event.SpoutHandlerEventJS;
import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import com.simibubi.create.api.registry.SimpleRegistry;
import dev.latvian.mods.kubejs.block.state.BlockStatePredicate;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.level.LevelBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 原版 SpecialSpoutHandlerEvent 兼容转发类。
 */
public class SpecialSpoutHandlerEvent implements KubeEvent {
    private final SpoutHandlerEventJS delegate = new SpoutHandlerEventJS();

    @FunctionalInterface
    public interface SpoutHandler {
        long fillBlock(LevelBlock block, FluidStack fluid, boolean simulate);
    }

    public SpecialSpoutHandlerEvent() {
    }

    public void add(ResourceLocation id, BlockStatePredicate predicate, SpoutHandler handler) {
        delegate.add(id, predicate, handler::fillBlock);
    }

    static SimpleRegistry.Provider<Block, BlockSpoutingBehaviour> createSpoutingHandler(BlockStatePredicate predicate, SpoutHandler handler) {
        BlockSpoutingBehaviour behaviour = (world, pos, spout, availableFluid, simulate) -> {
            if (!predicate.test(world.getBlockState(pos))) {
                return 0;
            }
            return (int) Math.max(0L, handler.fillBlock(world.kjs$getBlock(pos), availableFluid, simulate));
        };
        return blockIn -> predicate.testBlock(blockIn) ? behaviour : null;
    }
}
