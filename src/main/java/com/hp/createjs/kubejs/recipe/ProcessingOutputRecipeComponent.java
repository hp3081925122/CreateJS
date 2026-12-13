package com.hp.createjs.kubejs.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.Create;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.hp.createjs.kubejs.wrapper.CreateItemWrapper;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.ItemWrapper;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.SimpleRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.ItemMatch;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/**
 * Create 加工输出配方组件：支持概率与组件保留的 replaceOutput 以及概率简写解析。
 */
public final class ProcessingOutputRecipeComponent extends SimpleRecipeComponent<ProcessingOutput> {
    public static final TypeInfo TYPE_INFO = TypeInfo.of(ProcessingOutput.class);
    // 兼容 Create: Garnished 等附属使用的 {"item":{"id":"..."},"count":1,"chance":0.1} 嵌套输出格式
    private static final Codec<ProcessingOutput> NESTED_ITEM_ID_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("id").codec().fieldOf("item").forGetter(out -> out.getStack().getItem()),
            Codec.INT.optionalFieldOf("count", 1).forGetter(out -> out.getStack().getCount()),
            Codec.FLOAT.optionalFieldOf("chance", 1F).forGetter(ProcessingOutput::getChance)
    ).apply(instance, ProcessingOutput::new));

    // 同时兼容 Create 6 新版扁平格式 (id)、旧版格式 (CODEC_OLD) 与附属嵌套格式 (item.id)，写出仍保持新版格式
    public static final Codec<ProcessingOutput> COMPAT_CODEC = Codec.withAlternative(
            ProcessingOutput.CODEC_NEW,
            Codec.withAlternative(ProcessingOutput.CODEC_OLD, NESTED_ITEM_ID_CODEC)
    );
    public static final RecipeComponentType<ProcessingOutput> TYPE = RecipeComponentType.unit(
            Create.asResource("processing_output"),
            ProcessingOutputRecipeComponent::new
    );

    public ProcessingOutputRecipeComponent(RecipeComponentType<?> type) {
        super(type, COMPAT_CODEC, TYPE_INFO);
    }

    @Override
    public boolean hasPriority(RecipeMatchContext cx, Object from) {
        return from instanceof ProcessingOutput || ItemWrapper.isItemStackLike(from);
    }

    @Override
    public ProcessingOutput wrap(RecipeScriptContext cx, Object from) {
        return CreateItemWrapper.wrapProcessingOutput(cx.cx(), from);
    }

    @Override
    public boolean matches(RecipeMatchContext cx, ProcessingOutput value, ReplacementMatchInfo match) {
        return match.match() instanceof ItemMatch itemMatch && itemMatch.matches(cx, value.getStack(), match.exact());
    }

    @Override
    public ProcessingOutput replace(RecipeScriptContext cx, ProcessingOutput original, ReplacementMatchInfo match, Object with) {
        if (!matches(cx, original, match)) {
            return original;
        }
        if (with instanceof ProcessingOutput output) {
            return output;
        }
        if (with instanceof ItemStack stack) {
            return new ProcessingOutput(stack, original.getChance());
        }
        ProcessingOutput wrapped = CreateItemWrapper.wrapProcessingOutput(cx.cx(), with);
        if (wrapped == ProcessingOutput.EMPTY) {
            return original;
        }
        // 若替换目标显式写了概率（不等于 1F），使用新概率；否则保留原配方概率
        float chance = wrapped.getChance() != 1F ? wrapped.getChance() : original.getChance();
        if (!ItemStack.isSameItemSameComponents(wrapped.getStack(), original.getStack()) || chance != original.getChance()) {
            return new ProcessingOutput(wrapped.getStack(), chance);
        }
        return original;
    }

    @Override
    public boolean isEmpty(ProcessingOutput value) {
        return value == null || value == ProcessingOutput.EMPTY || value.getStack().isEmpty();
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, ProcessingOutput value) {
        if (!isEmpty(value)) {
            builder.append(value.getStack().kjs$getIdLocation());
        }
    }
}
