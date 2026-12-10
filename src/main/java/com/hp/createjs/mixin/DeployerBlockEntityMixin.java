package com.hp.createjs.mixin;

import com.hp.createjs.hook.CreateJSHooks;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 机械手激活瞬间离散节点挂钩（支持取消本次交互）。
 */
@Mixin(value = DeployerBlockEntity.class, remap = false)
public abstract class DeployerBlockEntityMixin {
    @Shadow
    protected ItemStack heldItem;

    @Shadow
    protected DeployerFakePlayer player;

    @Inject(method = "activate", at = @At("HEAD"), cancellable = true)
    private void createjs$onActivate(CallbackInfo ci) {
        if (CreateJSHooks.onDeployerActivate((DeployerBlockEntity) (Object) this, this.heldItem, this.player)) {
            ci.cancel();
        }
    }
}
