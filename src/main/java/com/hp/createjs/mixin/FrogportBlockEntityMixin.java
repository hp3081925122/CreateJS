package com.hp.createjs.mixin;

import com.hp.createjs.hook.CreateJSHooks;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 青蛙港包裹抓取与投递离散节点挂钩。
 */
@Mixin(value = FrogportBlockEntity.class, remap = false)
public abstract class FrogportBlockEntityMixin {
    @Inject(method = "startAnimation", at = @At("HEAD"))
    private void createjs$onStartAnimation(ItemStack box, boolean deposit, CallbackInfo ci) {
        CreateJSHooks.onFrogportTransfer((FrogportBlockEntity) (Object) this, box, deposit);
    }
}
