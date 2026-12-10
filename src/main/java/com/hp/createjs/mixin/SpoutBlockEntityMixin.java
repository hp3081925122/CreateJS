package com.hp.createjs.mixin;

import com.hp.createjs.hook.CreateJSHooks;
import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 注液器完成单次物品或方块注液时的离散节点挂钩（1.20.1 Forge）。
 */
@Mixin(value = SpoutBlockEntity.class, remap = false)
public abstract class SpoutBlockEntityMixin {
    @Shadow
    public BlockSpoutingBehaviour customProcess;

    @Shadow
    SmartFluidTankBehaviour tank;

    @Inject(
            method = "whenItemHeld",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/content/fluids/spout/FillingBySpout;fillItem(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/item/ItemStack;Lnet/minecraftforge/fluids/FluidStack;)Lnet/minecraft/world/item/ItemStack;"
            ),
            cancellable = true
    )
    private void createjs$onItemFill(
            TransportedItemStack transported,
            TransportedItemStackHandlerBehaviour handler,
            CallbackInfoReturnable<BeltProcessingBehaviour.ProcessingResult> cir
    ) {
        SpoutBlockEntity self = (SpoutBlockEntity) (Object) this;
        FluidStack fluid = this.tank == null ? FluidStack.EMPTY : this.tank.getPrimaryHandler().getFluid();
        if (CreateJSHooks.onSpoutFill(self, fluid, transported.stack, self.getBlockPos().below(2), false)) {
            cir.setReturnValue(BeltProcessingBehaviour.ProcessingResult.PASS);
        }
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/api/behaviour/spouting/BlockSpoutingBehaviour;fillBlock(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/simibubi/create/content/fluids/spout/SpoutBlockEntity;Lnet/minecraftforge/fluids/FluidStack;Z)I",
                    ordinal = 1
            ),
            cancellable = true
    )
    private void createjs$onBlockFill(CallbackInfo ci) {
        SpoutBlockEntity self = (SpoutBlockEntity) (Object) this;
        FluidStack fluid = this.tank == null ? FluidStack.EMPTY : this.tank.getPrimaryHandler().getFluid();
        if (CreateJSHooks.onSpoutFill(self, fluid, ItemStack.EMPTY, self.getBlockPos().below(2), true)) {
            this.customProcess = null;
            ci.cancel();
        }
    }
}
