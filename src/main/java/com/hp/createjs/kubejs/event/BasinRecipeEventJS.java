package com.hp.createjs.kubejs.event;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinOperatingBlockEntity;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.level.BlockContainerJS;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 工作盆（搅拌机/压块机等）执行配方时的离散事件（server_scripts: CreateEvents.basinRecipeComplete）。
 */
public class BasinRecipeEventJS extends EventJS {
    private final BasinOperatingBlockEntity operator;
    private final BasinBlockEntity basin;
    private final Recipe<?> recipe;
    private final boolean beforeApply;

    public BasinRecipeEventJS(BasinOperatingBlockEntity operator, BasinBlockEntity basin, Recipe<?> recipe, boolean beforeApply) {
        this.operator = operator;
        this.basin = basin;
        this.recipe = recipe;
        this.beforeApply = beforeApply;
    }

    public BasinOperatingBlockEntity getOperator() {
        return operator;
    }

    public BasinBlockEntity getBasin() {
        return basin;
    }

    public Recipe<?> getRecipe() {
        return recipe;
    }

    public boolean isBefore() {
        return beforeApply;
    }

    public boolean isAfter() {
        return !beforeApply;
    }

    @Nullable
    public Level getLevel() {
        return basin.getLevel();
    }

    public BlockPos getPos() {
        return basin.getBlockPos();
    }

    @Nullable
    public BlockContainerJS getBlock() {
        return basin.getLevel() == null ? null : new BlockContainerJS(basin.getLevel(), basin.getBlockPos());
    }
}
