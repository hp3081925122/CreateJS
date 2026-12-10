package com.hp.createjs.mixin;

import com.hp.createjs.hook.CreateJSHooks;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinOperatingBlockEntity;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * 工作盆配方执行前后离散节点挂钩（支持执行前取消）。
 */
@Mixin(value = BasinOperatingBlockEntity.class, remap = false)
public abstract class BasinOperatingBlockEntityMixin {
    @Shadow
    protected Recipe<?> currentRecipe;

    @Shadow
    protected abstract Optional<BasinBlockEntity> getBasin();

    @Inject(method = "applyBasinRecipe", at = @At("HEAD"), cancellable = true)
    private void createjs$beforeApplyBasinRecipe(CallbackInfo ci) {
        if (this.currentRecipe == null) {
            return;
        }
        Optional<BasinBlockEntity> basin = this.getBasin();
        if (basin.isPresent() && CreateJSHooks.onBasinRecipe((BasinOperatingBlockEntity) (Object) this, basin.get(), this.currentRecipe, true)) {
            ci.cancel();
        }
    }

    @Inject(method = "applyBasinRecipe", at = @At("TAIL"))
    private void createjs$afterApplyBasinRecipe(CallbackInfo ci) {
        if (this.currentRecipe == null) {
            return;
        }
        Optional<BasinBlockEntity> basin = this.getBasin();
        basin.ifPresent(b -> CreateJSHooks.onBasinRecipe((BasinOperatingBlockEntity) (Object) this, b, this.currentRecipe, false));
    }
}
