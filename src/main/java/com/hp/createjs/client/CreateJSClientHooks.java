package com.hp.createjs.client;

import com.hp.createjs.CreateJS;
import com.hp.createjs.kubejs.CreateEvents;
import com.hp.createjs.kubejs.event.CreateTooltipEventJS;
import com.hp.createjs.kubejs.event.GoggleTooltipEventJS;
import com.hp.createjs.util.SimpleRegistryHelper;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * 客户端专用钩子与热重载管理器（仅在物理客户端执行，避免专用服务端触碰客户端类）。
 */
public final class CreateJSClientHooks {
    private static final SimpleRegistryHelper.ReloadableOverlay<Item, TooltipModifier> TOOLTIP_OVERLAY =
            new SimpleRegistryHelper.ReloadableOverlay<>(TooltipModifier.REGISTRY);

    private static final Map<Item, List<TooltipModifier>> SCRIPTED_TOOLTIPS = new ConcurrentHashMap<>();
    private static final Map<Block, List<GoggleEntry>> BLOCK_GOGGLE_ENTRIES = new ConcurrentHashMap<>();
    private static final Map<BlockEntityType<?>, List<GoggleEntry>> BE_GOGGLE_ENTRIES = new ConcurrentHashMap<>();

    private record GoggleEntry(boolean requireGoggles, Consumer<GoggleTooltipEventJS.GoggleContext> callback) {
    }

    private CreateJSClientHooks() {
    }

    public static void reloadClientScripts() {
        // 先还原上次客户端脚本覆写的 Tooltip 修饰器，再重新收集
        TOOLTIP_OVERLAY.restoreAll();
        SCRIPTED_TOOLTIPS.clear();

        if (CreateEvents.TOOLTIP.hasListeners()) {
            try {
                CreateEvents.TOOLTIP.post(ScriptType.CLIENT, new CreateTooltipEventJS(new CreateTooltipEventJS.TooltipRegistrar() {
                    @Override
                    public void describe(ResourceLocation itemId, String paletteName) {
                        Item item = BuiltInRegistries.ITEM.get(itemId);
                        addTooltipModifier(item, new ItemDescription.Modifier(item, resolvePalette(paletteName)));
                    }

                    @Override
                    public void useKey(ResourceLocation itemId, String translationKey, String paletteName) {
                        Item item = BuiltInRegistries.ITEM.get(itemId);
                        ItemDescription.useKey(item, translationKey);
                        addTooltipModifier(item, new ItemDescription.Modifier(item, resolvePalette(paletteName)));
                    }

                    @Override
                    public void referKey(ResourceLocation itemId, ResourceLocation targetItemId, String paletteName) {
                        Item item = BuiltInRegistries.ITEM.get(itemId);
                        Item target = BuiltInRegistries.ITEM.get(targetItemId);
                        ItemDescription.referKey(item, () -> target);
                        addTooltipModifier(item, new ItemDescription.Modifier(item, resolvePalette(paletteName)));
                    }

                    @Override
                    public void modify(ResourceLocation itemId, CreateTooltipEventJS.TooltipModifyCallback callback) {
                        Item item = BuiltInRegistries.ITEM.get(itemId);
                        addTooltipModifier(item, event -> callback.modify(event.getItemStack(), event.getToolTip(), event.getFlags()));
                    }
                }));
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.tooltip", ex);
            }
        }

        // 将本次脚本收集到的 TooltipModifier 与原版已有修饰器安全叠加并写入注册表
        for (Map.Entry<Item, List<TooltipModifier>> entry : SCRIPTED_TOOLTIPS.entrySet()) {
            Item item = entry.getKey();
            List<TooltipModifier> addedList = List.copyOf(entry.getValue());
            TooltipModifier base = TooltipModifier.REGISTRY.get(item);
            TooltipModifier combined = event -> {
                if (base != null) {
                    base.modify(event);
                }
                for (TooltipModifier modifier : addedList) {
                    try {
                        modifier.modify(event);
                    } catch (Exception ex) {
                        CreateJS.LOGGER.error("[CreateJS] Error in scripted Create tooltip modifier for {}", BuiltInRegistries.ITEM.getKey(item), ex);
                    }
                }
            };
            TOOLTIP_OVERLAY.set(item, combined);
        }

        // 重载护目镜悬停面板
        BLOCK_GOGGLE_ENTRIES.clear();
        BE_GOGGLE_ENTRIES.clear();
        if (CreateEvents.GOGGLE_TOOLTIP.hasListeners()) {
            try {
                CreateEvents.GOGGLE_TOOLTIP.post(ScriptType.CLIENT, new GoggleTooltipEventJS(new GoggleTooltipEventJS.GoggleRegistrar() {
                    @Override
                    public void registerBlock(ResourceLocation blockId, boolean requireGoggles, Consumer<GoggleTooltipEventJS.GoggleContext> callback) {
                        Block block = BuiltInRegistries.BLOCK.get(blockId);
                        BLOCK_GOGGLE_ENTRIES.computeIfAbsent(block, ignored -> new ArrayList<>())
                                .add(new GoggleEntry(requireGoggles, callback));
                    }

                    @Override
                    public void registerBlockEntity(ResourceLocation blockEntityTypeId, boolean requireGoggles, Consumer<GoggleTooltipEventJS.GoggleContext> callback) {
                        BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(blockEntityTypeId);
                        if (type != null) {
                            BE_GOGGLE_ENTRIES.computeIfAbsent(type, ignored -> new ArrayList<>())
                                    .add(new GoggleEntry(requireGoggles, callback));
                        }
                    }
                }));
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error while executing CreateEvents.goggleTooltip", ex);
            }
        }
    }

    public static void appendGoggleTooltip(List<Component> tooltip) {
        if (BLOCK_GOGGLE_ENTRIES.isEmpty() && BE_GOGGLE_ENTRIES.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || !(mc.hitResult instanceof BlockHitResult hit)) {
            return;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        BlockEntity be = level.getBlockEntity(pos);

        List<GoggleEntry> blockEntries = BLOCK_GOGGLE_ENTRIES.get(state.getBlock());
        List<GoggleEntry> beEntries = be == null ? null : BE_GOGGLE_ENTRIES.get(be.getType());
        if ((blockEntries == null || blockEntries.isEmpty()) && (beEntries == null || beEntries.isEmpty())) {
            return;
        }

        boolean wearingGoggles = GogglesItem.isWearingGoggles(mc.player);
        boolean sneaking = mc.player.isShiftKeyDown();

        List<Component> added = new ArrayList<>();
        GoggleTooltipEventJS.GoggleContext ctx = new GoggleTooltipEventJS.GoggleContext(
                level, pos, state, be, wearingGoggles, sneaking, added
        );

        runEntries(blockEntries, wearingGoggles, ctx);
        runEntries(beEntries, wearingGoggles, ctx);

        if (!added.isEmpty()) {
            if (!tooltip.isEmpty()) {
                tooltip.add(CommonComponents.EMPTY);
            }
            tooltip.addAll(added);
        }
    }

    private static void runEntries(@Nullable List<GoggleEntry> entries, boolean wearingGoggles, GoggleTooltipEventJS.GoggleContext ctx) {
        if (entries == null) {
            return;
        }
        for (GoggleEntry entry : entries) {
            if (entry.requireGoggles() && !wearingGoggles) {
                continue;
            }
            try {
                entry.callback().accept(ctx);
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error in CreateEvents.goggleTooltip callback", ex);
            }
        }
    }

    private static void addTooltipModifier(Item item, TooltipModifier modifier) {
        SCRIPTED_TOOLTIPS.computeIfAbsent(item, ignored -> new ArrayList<>()).add(modifier);
    }

    private static FontHelper.Palette resolvePalette(@Nullable String name) {
        if (name == null || name.isBlank()) {
            return FontHelper.Palette.STANDARD_CREATE;
        }
        return switch (name.toLowerCase(Locale.ROOT).trim()) {
            case "blue" -> FontHelper.Palette.BLUE;
            case "green" -> FontHelper.Palette.GREEN;
            case "yellow" -> FontHelper.Palette.YELLOW;
            case "red" -> FontHelper.Palette.RED;
            case "purple" -> FontHelper.Palette.PURPLE;
            case "gray" -> FontHelper.Palette.GRAY;
            case "all_gray" -> FontHelper.Palette.ALL_GRAY;
            case "gray_and_blue" -> FontHelper.Palette.GRAY_AND_BLUE;
            case "gray_and_white" -> FontHelper.Palette.GRAY_AND_WHITE;
            case "gray_and_gold" -> FontHelper.Palette.GRAY_AND_GOLD;
            case "gray_and_red" -> FontHelper.Palette.GRAY_AND_RED;
            default -> FontHelper.Palette.STANDARD_CREATE;
        };
    }
}
