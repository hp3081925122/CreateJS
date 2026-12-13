package dev.latvian.mods.kubejs.create.wrapper;

import com.hp.createjs.kubejs.wrapper.CreateItemWrapper;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.latvian.mods.rhino.Context;
import net.minecraft.world.item.ItemStack;

/**
 * 原版 KubeCreateOutput 兼容接口：将所有概率输出包装调用转发至 CreateItemWrapper。
 */
public interface KubeCreateOutput {
    static ProcessingOutput of(ItemStack item) {
        return CreateItemWrapper.of(item);
    }

    static ProcessingOutput of(ItemStack item, double chance) {
        return CreateItemWrapper.of(item, chance);
    }

    static ProcessingOutput wrapProcessingOutput(Context cx, Object from) {
        return CreateItemWrapper.wrapProcessingOutput(cx, from);
    }
}
