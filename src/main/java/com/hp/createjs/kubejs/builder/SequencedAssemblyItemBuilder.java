package com.hp.createjs.kubejs.builder;

import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * 序列组装半成品物品构建器（create:sequenced_assembly）。
 */
public class SequencedAssemblyItemBuilder extends ItemBuilder {
    public SequencedAssemblyItemBuilder(ResourceLocation id) {
        super(id);
    }

    @Override
    public Item createObject() {
        return new SequencedAssemblyItem(createItemProperties());
    }
}
