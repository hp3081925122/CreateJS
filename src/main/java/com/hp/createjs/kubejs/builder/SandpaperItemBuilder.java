package com.hp.createjs.kubejs.builder;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;
import com.simibubi.create.foundation.item.ItemDescription;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 砂纸物品构建器（create:sandpaper）：自动附带砂纸标签、复用原版说明键，并支持自定义最大耐久覆盖原版硬编码的 8 点耐久。
 */
public class SandpaperItemBuilder extends ItemBuilder {
    private transient boolean referVanillaTooltip = true;

    public SandpaperItemBuilder(ResourceLocation id) {
        super(id);
        tag(AllTags.AllItemTags.SANDPAPER.tag.location());
    }

    public SandpaperItemBuilder referVanillaTooltip(boolean refer) {
        this.referVanillaTooltip = refer;
        return this;
    }

    @Override
    public Item createObject() {
        int customMaxDamage = this.maxDamage;
        SandPaperItem item;
        if (customMaxDamage > 0) {
            item = new SandPaperItem(createItemProperties()) {
                @Override
                public int getMaxDamage(ItemStack stack) {
                    return customMaxDamage;
                }

                @Override
                public boolean isDamageable(ItemStack stack) {
                    return true;
                }
            };
        } else {
            item = new SandPaperItem(createItemProperties());
        }
        if (referVanillaTooltip) {
            ItemDescription.referKey(item, AllItems.SAND_PAPER);
        }
        return item;
    }
}
