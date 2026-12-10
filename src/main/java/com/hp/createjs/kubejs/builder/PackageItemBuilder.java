package com.hp.createjs.kubejs.builder;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.box.PackageStyles;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * Create 6.0 自定义包裹物品构建器（create:package）：
 * 复用原版 PackageItem 打包/拆包/运输能力，支持自定义尺寸、挂钩偏移、稀有池与独立语言键。
 */
public class PackageItemBuilder extends ItemBuilder {
    private transient String styleType;
    private transient int width = 12;
    private transient int height = 10;
    private transient float riggingOffset = 21F;
    private transient boolean rare = false;
    private transient boolean customTranslationKey = true;

    public PackageItemBuilder(ResourceLocation id) {
        super(id);
        this.styleType = id.getPath();
        this.maxStackSize = 1;
    }

    public PackageItemBuilder styleType(String styleType) {
        this.styleType = styleType;
        return this;
    }

    public PackageItemBuilder dimensions(int width, int height) {
        this.width = Math.max(4, width);
        this.height = Math.max(4, height);
        return this;
    }

    public PackageItemBuilder riggingOffset(float offset) {
        this.riggingOffset = offset;
        return this;
    }

    public PackageItemBuilder rare(boolean rare) {
        this.rare = rare;
        return this;
    }

    public PackageItemBuilder useOwnTranslationKey(boolean ownKey) {
        this.customTranslationKey = ownKey;
        return this;
    }

    @Override
    public Item createObject() {
        PackageStyles.PackageStyle style = new PackageStyles.PackageStyle(styleType, width, height, riggingOffset, rare);
        if (!customTranslationKey) {
            return new PackageItem(createItemProperties(), style);
        }
        String ownDescId = "item." + id.getNamespace() + "." + id.getPath();
        return new PackageItem(createItemProperties(), style) {
            @Override
            public String getDescriptionId() {
                return ownDescId;
            }
        };
    }
}
