package com.hp.createjs.mixin;

import com.hp.createjs.hook.CreateJSHooks;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 打包机发包与拆包离散节点挂钩（零局部变量依赖）。
 */
@Mixin(value = PackagerBlockEntity.class, remap = false)
public abstract class PackagerBlockEntityMixin {
    @Shadow
    public ItemStack heldBox;

    @Shadow
    public List<BigItemStack> queuedExitingPackages;

    @Unique
    private boolean createjs$wasHeldEmpty;

    @Unique
    private int createjs$prevQueueSize;

    @Inject(method = "attemptToSend", at = @At("HEAD"))
    private void createjs$beforeAttemptToSend(List<PackagingRequest> queuedRequests, CallbackInfo ci) {
        this.createjs$wasHeldEmpty = this.heldBox == null || this.heldBox.isEmpty();
        this.createjs$prevQueueSize = this.queuedExitingPackages == null ? 0 : this.queuedExitingPackages.size();
    }

    @Inject(method = "attemptToSend", at = @At("TAIL"))
    private void createjs$afterAttemptToSend(List<PackagingRequest> queuedRequests, CallbackInfo ci) {
        PackagerBlockEntity self = (PackagerBlockEntity) (Object) this;
        boolean fromQueue = queuedRequests != null;
        if (this.createjs$wasHeldEmpty && this.heldBox != null && !this.heldBox.isEmpty()) {
            CreateJSHooks.onPackagerSend(self, this.heldBox, fromQueue, true);
        } else if (this.queuedExitingPackages != null && this.queuedExitingPackages.size() > this.createjs$prevQueueSize) {
            BigItemStack last = this.queuedExitingPackages.get(this.queuedExitingPackages.size() - 1);
            if (last != null && !last.stack.isEmpty()) {
                CreateJSHooks.onPackagerSend(self, last.stack, fromQueue, false);
            }
        }
    }

    @Inject(method = "unwrapBox", at = @At("HEAD"), cancellable = true)
    private void createjs$onUnwrapBox(ItemStack box, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        if (!simulate && CreateJSHooks.onPackagerUnpack((PackagerBlockEntity) (Object) this, box)) {
            cir.setReturnValue(false);
        }
    }
}
