package com.hp.createjs.kubejs.event;

import com.simibubi.create.AllTags;
import dev.latvian.mods.kubejs.event.EventJS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeHooks;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 烈焰人燃烧室燃料热重载事件（1.20.1 Forge，server_scripts: CreateEvents.blazeBurnerFuel）：
 * 通过可热重载规则表 + BlazeBurnerBlockEntityMixin 100% 还原 1.21.1 DataMap 能力，
 * 完整支持新增普通/超级燃料、自定义燃烧时长、标签匹配、移除默认燃料与全量替换。
 */
public class BlazeBurnerFuelEventJS extends EventJS {
    private static volatile FuelRuleSet activeRules = FuelRuleSet.EMPTY;

    private boolean replaceRegular = false;
    private boolean replaceSuperheated = false;

    private final Map<String, Integer> regularFuels = new LinkedHashMap<>();
    private final Map<String, Integer> superheatedFuels = new LinkedHashMap<>();
    private final Set<String> removedRegular = new LinkedHashSet<>();
    private final Set<String> removedSuperheated = new LinkedHashSet<>();

    public void addRegular(String itemOrTag, int burnTimeTicks) {
        regularFuels.put(itemOrTag.trim(), Math.max(1, burnTimeTicks));
    }

    public void addSuperheated(String itemOrTag, int burnTimeTicks) {
        superheatedFuels.put(itemOrTag.trim(), Math.max(1, burnTimeTicks));
    }

    public void removeRegular(String itemOrTag) {
        removedRegular.add(itemOrTag.trim());
    }

    public void removeSuperheated(String itemOrTag) {
        removedSuperheated.add(itemOrTag.trim());
    }

    public void replaceAllRegular(boolean replace) {
        this.replaceRegular = replace;
    }

    public void replaceAllSuperheated(boolean replace) {
        this.replaceSuperheated = replace;
    }

    public void commitRules() {
        if (!replaceRegular && !replaceSuperheated
                && regularFuels.isEmpty() && superheatedFuels.isEmpty()
                && removedRegular.isEmpty() && removedSuperheated.isEmpty()) {
            activeRules = FuelRuleSet.EMPTY;
            return;
        }
        activeRules = FuelRuleSet.compile(
                replaceRegular,
                replaceSuperheated,
                regularFuels,
                superheatedFuels,
                removedRegular,
                removedSuperheated
        );
    }

    public static void clearRules() {
        activeRules = FuelRuleSet.EMPTY;
    }

    public static boolean hasActiveRules() {
        return activeRules != FuelRuleSet.EMPTY;
    }

    /**
     * 解析燃料种类与燃烧时长；若未配置任何脚本规则则返回 null，由原版逻辑零开销短路继续执行。
     */
    @Nullable
    public static FuelResolution resolveFuel(ItemStack stack) {
        FuelRuleSet rules = activeRules;
        if (rules == FuelRuleSet.EMPTY || stack == null || stack.isEmpty()) {
            return null;
        }
        return rules.resolve(stack);
    }

    public record FuelResolution(boolean superheated, int burnTime) {
        public static final FuelResolution NONE = new FuelResolution(false, 0);

        public boolean isValid() {
            return burnTime > 0;
        }
    }

    private static final class FuelRuleSet {
        private static final FuelRuleSet EMPTY = new FuelRuleSet(
                false, false, Map.of(), Map.of(), Map.of(), Map.of(), Set.of(), Set.of(), Set.of(), Set.of()
        );

        private final boolean replaceRegular;
        private final boolean replaceSuperheated;
        private final Map<ResourceLocation, Integer> regularItems;
        private final Map<TagKey<Item>, Integer> regularTags;
        private final Map<ResourceLocation, Integer> superheatedItems;
        private final Map<TagKey<Item>, Integer> superheatedTags;
        private final Set<ResourceLocation> removedRegularItems;
        private final Set<TagKey<Item>> removedRegularTags;
        private final Set<ResourceLocation> removedSuperheatedItems;
        private final Set<TagKey<Item>> removedSuperheatedTags;

        private FuelRuleSet(
                boolean replaceRegular,
                boolean replaceSuperheated,
                Map<ResourceLocation, Integer> regularItems,
                Map<TagKey<Item>, Integer> regularTags,
                Map<ResourceLocation, Integer> superheatedItems,
                Map<TagKey<Item>, Integer> superheatedTags,
                Set<ResourceLocation> removedRegularItems,
                Set<TagKey<Item>> removedRegularTags,
                Set<ResourceLocation> removedSuperheatedItems,
                Set<TagKey<Item>> removedSuperheatedTags
        ) {
            this.replaceRegular = replaceRegular;
            this.replaceSuperheated = replaceSuperheated;
            this.regularItems = regularItems;
            this.regularTags = regularTags;
            this.superheatedItems = superheatedItems;
            this.superheatedTags = superheatedTags;
            this.removedRegularItems = removedRegularItems;
            this.removedRegularTags = removedRegularTags;
            this.removedSuperheatedItems = removedSuperheatedItems;
            this.removedSuperheatedTags = removedSuperheatedTags;
        }

        private static FuelRuleSet compile(
                boolean replaceRegular,
                boolean replaceSuperheated,
                Map<String, Integer> regRaw,
                Map<String, Integer> supRaw,
                Set<String> remRegRaw,
                Set<String> remSupRaw
        ) {
            Map<ResourceLocation, Integer> regItems = new LinkedHashMap<>();
            Map<TagKey<Item>, Integer> regTags = new LinkedHashMap<>();
            splitEntries(regRaw, regItems, regTags);

            Map<ResourceLocation, Integer> supItems = new LinkedHashMap<>();
            Map<TagKey<Item>, Integer> supTags = new LinkedHashMap<>();
            splitEntries(supRaw, supItems, supTags);

            Set<ResourceLocation> remRegItems = new LinkedHashSet<>();
            Set<TagKey<Item>> remRegTags = new LinkedHashSet<>();
            splitSet(remRegRaw, remRegItems, remRegTags);

            Set<ResourceLocation> remSupItems = new LinkedHashSet<>();
            Set<TagKey<Item>> remSupTags = new LinkedHashSet<>();
            splitSet(remSupRaw, remSupItems, remSupTags);

            return new FuelRuleSet(
                    replaceRegular,
                    replaceSuperheated,
                    regItems,
                    regTags,
                    supItems,
                    supTags,
                    remRegItems,
                    remRegTags,
                    remSupItems,
                    remSupTags
            );
        }

        private static void splitEntries(Map<String, Integer> src, Map<ResourceLocation, Integer> items, Map<TagKey<Item>, Integer> tags) {
            for (Map.Entry<String, Integer> entry : src.entrySet()) {
                String raw = entry.getKey();
                if (raw.startsWith("#")) {
                    ResourceLocation id = ResourceLocation.tryParse(raw.substring(1));
                    if (id != null) {
                        tags.put(TagKey.create(Registries.ITEM, id), entry.getValue());
                    }
                } else {
                    ResourceLocation id = ResourceLocation.tryParse(raw);
                    if (id != null) {
                        items.put(id, entry.getValue());
                    }
                }
            }
        }

        private static void splitSet(Set<String> src, Set<ResourceLocation> items, Set<TagKey<Item>> tags) {
            for (String raw : src) {
                if (raw.startsWith("#")) {
                    ResourceLocation id = ResourceLocation.tryParse(raw.substring(1));
                    if (id != null) {
                        tags.add(TagKey.create(Registries.ITEM, id));
                    }
                } else {
                    ResourceLocation id = ResourceLocation.tryParse(raw);
                    if (id != null) {
                        items.add(id);
                    }
                }
            }
        }

        private FuelResolution resolve(ItemStack stack) {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());

            // 1. 优先判定超级加热燃料（脚本移除项优先拦截）
            if (!isMatched(stack, itemId, removedSuperheatedItems, removedSuperheatedTags)) {
                Integer customSuper = findDuration(stack, itemId, superheatedItems, superheatedTags);
                if (customSuper != null) {
                    return new FuelResolution(true, customSuper);
                }
                if (!replaceSuperheated && AllTags.AllItemTags.BLAZE_BURNER_FUEL_SPECIAL.matches(stack)) {
                    return new FuelResolution(true, 3200);
                }
            }

            // 2. 判定普通燃料（脚本自定义优先，其次沿用原版熔炉燃烧值与 REGULAR 标签）
            if (!isMatched(stack, itemId, removedRegularItems, removedRegularTags)) {
                Integer customRegular = findDuration(stack, itemId, regularItems, regularTags);
                if (customRegular != null) {
                    return new FuelResolution(false, customRegular);
                }
                if (!replaceRegular) {
                    int vanillaBurn = ForgeHooks.getBurnTime(stack, null);
                    if (vanillaBurn > 0) {
                        return new FuelResolution(false, vanillaBurn);
                    }
                    if (AllTags.AllItemTags.BLAZE_BURNER_FUEL_REGULAR.matches(stack)) {
                        return new FuelResolution(false, 1600);
                    }
                }
            }

            return FuelResolution.NONE;
        }

        @Nullable
        private static Integer findDuration(
                ItemStack stack,
                ResourceLocation itemId,
                Map<ResourceLocation, Integer> itemMap,
                Map<TagKey<Item>, Integer> tagMap
        ) {
            Integer direct = itemMap.get(itemId);
            if (direct != null) {
                return direct;
            }
            for (Map.Entry<TagKey<Item>, Integer> entry : tagMap.entrySet()) {
                if (stack.is(entry.getKey())) {
                    return entry.getValue();
                }
            }
            return null;
        }

        private static boolean isMatched(
                ItemStack stack,
                ResourceLocation itemId,
                Set<ResourceLocation> itemSet,
                Set<TagKey<Item>> tagSet
        ) {
            if (itemSet.contains(itemId)) {
                return true;
            }
            for (TagKey<Item> tag : tagSet) {
                if (stack.is(tag)) {
                    return true;
                }
            }
            return false;
        }
    }
}
