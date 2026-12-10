package com.hp.createjs.mixin;

import com.hp.createjs.hook.CreateJSHooks;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 动态结构组装完成校验挂钩：取消时抛出 AssemblyException，在护目镜中原生呈现原因。
 */
@Mixin(value = Contraption.class, remap = false)
public abstract class ContraptionMixin {
    @Inject(method = "searchMovedStructure", at = @At("RETURN"))
    private void createjs$onSearchMovedStructure(Level world, BlockPos pos, @Nullable Direction forcedDirection, CallbackInfoReturnable<Boolean> cir) throws AssemblyException {
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            CreateJSHooks.onContraptionAssemble((Contraption) (Object) this, world, pos);
        }
    }
}
