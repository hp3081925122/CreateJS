package dev.latvian.mods.kubejs.create.item;

import net.minecraft.resources.ResourceLocation;

/**
 * 原版 SequencedAssemblyItemBuilder 兼容转发类。
 */
public class SequencedAssemblyItemBuilder extends com.hp.createjs.kubejs.builder.SequencedAssemblyItemBuilder {
    public SequencedAssemblyItemBuilder(ResourceLocation id) {
        super(id);
    }
}
