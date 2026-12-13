package com.hp.createjs.mixin;

import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.latvian.mods.kubejs.create.wrapper.KubeCreateOutput;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 为 Create 的 ProcessingOutput 注入旧版 KubeCreateOutput 标记接口，保持与原版 kubejs_create 的类型兼容。
 */
@Mixin(ProcessingOutput.class)
public class ProcessingOutputMixin implements KubeCreateOutput {
}
