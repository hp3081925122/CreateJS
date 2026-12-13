package dev.latvian.mods.kubejs.create;

import com.hp.createjs.kubejs.CreateJSPlugin;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.rhino.util.wrap.TypeWrappers;

/**
 * 原版 KubeJSCreatePlugin 兼容转发类（不重复写入 kubejs.plugins.txt，仅向直接引用该类的第三方代码提供兼容）。
 */
public class KubeJSCreatePlugin extends KubeJSPlugin {
    private final CreateJSPlugin delegate = new CreateJSPlugin(true);

    public KubeJSCreatePlugin() {
    }

    @Override
    public void init() {
        delegate.init();
    }

    @Override
    public void registerEvents() {
        delegate.registerEvents();
    }

    @Override
    public void afterInit() {
        delegate.afterInit();
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        delegate.registerBindings(event);
    }

    @Override
    public void registerTypeWrappers(ScriptType type, TypeWrappers typeWrappers) {
        delegate.registerTypeWrappers(type, typeWrappers);
    }

    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        delegate.registerRecipeSchemas(event);
    }
}
