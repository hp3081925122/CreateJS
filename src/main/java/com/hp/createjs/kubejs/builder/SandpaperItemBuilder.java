package com.hp.createjs.kubejs.builder;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;
import com.simibubi.create.foundation.item.ItemDescription;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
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
        tag(new ResourceLocation[]{AllTags.AllItemTags.SANDPAPER.tag.location()});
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
                private DataComponentMap overriddenComponents;

                @Override
                public DataComponentMap components() {
                    if (overriddenComponents == null) {
                        DataComponentMap override = DataComponentMap.builder()
                                .set(DataComponents.MAX_DAMAGE, customMaxDamage)
                                .set(DataComponents.DAMAGE, 0)
                                .build();
                        overriddenComponents = DataComponentMap.composite(super.components(), override);
                    }
                    return overriddenComponents;
                }

                @Override
                public int getMaxDamage(ItemStack stack) {
                    return stack.getOrDefault(DataComponents.MAX_DAMAGE, customMaxDamage);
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
