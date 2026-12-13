package dev.latvian.mods.kubejs.create;

import com.hp.createjs.kubejs.CreateJSPlugin;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.DataComponentTypeInfoRegistry;
import dev.latvian.mods.kubejs.script.TypeWrapperRegistry;

/**
 * 原版 KubeJSCreatePlugin 兼容转发类（不重复写入 kubejs.plugins.txt，仅向直接引用该类的第三方代码提供兼容）。
 */
public class KubeJSCreatePlugin implements KubeJSPlugin {
    private final CreateJSPlugin delegate = new CreateJSPlugin(true);

    public KubeJSCreatePlugin() {
    }

    @Override
    public void afterInit() {
        delegate.afterInit();
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        delegate.registerBuilderTypes(registry);
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        delegate.registerEvents(registry);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        delegate.registerBindings(bindings);
    }

    @Override
    public void registerTypeWrappers(TypeWrapperRegistry registry) {
        delegate.registerTypeWrappers(registry);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        delegate.registerRecipeSchemas(registry);
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        delegate.registerRecipeComponents(registry);
    }

    @Override
    public void registerDataComponentTypeDescriptions(DataComponentTypeInfoRegistry registry) {
        delegate.registerDataComponentTypeDescriptions(registry);
    }
}
