package com.hp.createjs.kubejs.event;

import com.hp.createjs.util.SimpleRegistryHelper;
import com.simibubi.create.api.contraption.train.PortalTrackProvider;
import dev.latvian.mods.kubejs.event.EventJS;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * 列车跨维度传送门轨道启动期注册事件（1.20.1 Forge，startup_scripts: CreateEvents.portalTrack）：
 * 允许为模组自定义维度传送门方块接入 Create 列车轨道通行能力。
 */
public class PortalTrackEventJS extends EventJS {
    @FunctionalInterface
    public interface CustomPortalExitFinder {
        @Nullable
        PortalTrackProvider.Exit findExit(ServerLevel level, BlockFace inboundTrack);
    }

    public void addPortal(ResourceLocation portalBlockId, ResourceLocation firstDimensionId, ResourceLocation secondDimensionId) {
        Block block = BuiltInRegistries.BLOCK.get(portalBlockId);
        ResourceKey<Level> firstDim = ResourceKey.create(Registries.DIMENSION, firstDimensionId);
        ResourceKey<Level> secondDim = ResourceKey.create(Registries.DIMENSION, secondDimensionId);
        SimpleRegistryHelper.registerOrReplace(PortalTrackProvider.REGISTRY, block, (level, face) ->
                PortalTrackProvider.fromTeleporter(level, face, firstDim, secondDim, ServerLevel::getPortalForcer));
    }

    public void addCustom(ResourceLocation portalBlockId, CustomPortalExitFinder finder) {
        Block block = BuiltInRegistries.BLOCK.get(portalBlockId);
        SimpleRegistryHelper.registerOrReplace(PortalTrackProvider.REGISTRY, block, finder::findExit);
    }
}
