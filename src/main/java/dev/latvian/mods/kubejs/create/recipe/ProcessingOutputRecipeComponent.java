package dev.latvian.mods.kubejs.create.recipe;

import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.SimpleRecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.rhino.type.TypeInfo;

/**
 * 原版 ProcessingOutputRecipeComponent 兼容转发类：直接复用 CreateJS 的 ProcessingOutput 组件实现与 TYPE 实例。
 */
public class ProcessingOutputRecipeComponent extends SimpleRecipeComponent<ProcessingOutput> {
    public static final TypeInfo TYPE_INFO = com.hp.createjs.kubejs.recipe.ProcessingOutputRecipeComponent.TYPE_INFO;
    public static final RecipeComponentType<ProcessingOutput> TYPE = com.hp.createjs.kubejs.recipe.ProcessingOutputRecipeComponent.TYPE;

    private final com.hp.createjs.kubejs.recipe.ProcessingOutputRecipeComponent delegate;

    public ProcessingOutputRecipeComponent(RecipeComponentType<?> type) {
        super(type, com.hp.createjs.kubejs.recipe.ProcessingOutputRecipeComponent.COMPAT_CODEC, TYPE_INFO);
        this.delegate = new com.hp.createjs.kubejs.recipe.ProcessingOutputRecipeComponent(type);
    }

    @Override
    public boolean hasPriority(RecipeMatchContext cx, Object from) {
        return delegate.hasPriority(cx, from);
    }

    @Override
    public ProcessingOutput wrap(RecipeScriptContext cx, Object from) {
        return delegate.wrap(cx, from);
    }

    @Override
    public boolean matches(RecipeMatchContext cx, ProcessingOutput value, ReplacementMatchInfo match) {
        return delegate.matches(cx, value, match);
    }

    @Override
    public ProcessingOutput replace(RecipeScriptContext cx, ProcessingOutput original, ReplacementMatchInfo match, Object with) {
        return delegate.replace(cx, original, match, with);
    }

    @Override
    public boolean isEmpty(ProcessingOutput value) {
        return delegate.isEmpty(value);
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, ProcessingOutput value) {
        delegate.buildUniqueId(builder, value);
    }
}
