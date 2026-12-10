package com.hp.createjs.kubejs.event;

import com.hp.createjs.CreateJS;
import com.hp.createjs.registry.CreateJSRegistryBridge;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

/**
 * 自定义鼓风机加工类型注册事件（startup_scripts: CreateEvents.fanProcessing）与热重载规则表支持。
 */
public class FanProcessingEventJS implements KubeEvent {
    private static final Map<ResourceLocation, List<FanRule>> RELOADABLE_RULES = new ConcurrentHashMap<>();

    public record FanRule(Ingredient input, List<ItemStack> outputs) {
    }

    public static void clearReloadableRules() {
        RELOADABLE_RULES.clear();
    }

    public static void addReloadableRule(ResourceLocation typeId, Ingredient input, List<ItemStack> outputs) {
        RELOADABLE_RULES.computeIfAbsent(typeId, ignored -> new ArrayList<>())
                .add(new FanRule(input, List.copyOf(outputs)));
    }

    public FanTypeBuilder create(ResourceLocation id) {
        FanTypeBuilder builder = new FanTypeBuilder(id);
        CreateJSRegistryBridge.registerFanProcessingType(id, builder.buildView());
        return builder;
    }

    @FunctionalInterface
    public interface CatalystPredicate {
        boolean test(Level level, BlockPos pos, BlockState state);
    }

    public static final class FanTypeBuilder {
        private final ResourceLocation id;
        private int priority = 100;
        private final List<ResourceLocation> catalystBlocks = new ArrayList<>();
        private final List<TagKey<Block>> catalystBlockTags = new ArrayList<>();
        private final List<ResourceLocation> catalystFluids = new ArrayList<>();
        private final List<TagKey<Fluid>> catalystFluidTags = new ArrayList<>();
        private @Nullable CatalystPredicate catalystPredicate;

        private int airFlowColor = 0xFFFFFF;
        private float airFlowAlpha = 0.75F;
        private @Nullable ResourceLocation extraParticleId;
        private float extraParticleSpeed = 0.25F;
        private @Nullable ResourceLocation processingParticleId;

        private @Nullable BiPredicate<ItemStack, Level> canProcessCallback;
        private @Nullable BiFunction<ItemStack, Level, List<ItemStack>> processCallback;
        private @Nullable BiConsumer<Entity, Level> affectEntityCallback;

        public FanTypeBuilder(ResourceLocation id) {
            this.id = id;
        }

        public FanTypeBuilder priority(int priority) {
            this.priority = priority;
            return this;
        }

        public FanTypeBuilder catalystBlock(ResourceLocation blockId) {
            this.catalystBlocks.add(blockId);
            return this;
        }

        public FanTypeBuilder catalystTag(String tagId) {
            String clean = tagId.startsWith("#") ? tagId.substring(1) : tagId;
            this.catalystBlockTags.add(TagKey.create(Registries.BLOCK, ResourceLocation.parse(clean)));
            return this;
        }

        public FanTypeBuilder catalystFluid(ResourceLocation fluidId) {
            this.catalystFluids.add(fluidId);
            return this;
        }

        public FanTypeBuilder catalystFluidTag(String tagId) {
            String clean = tagId.startsWith("#") ? tagId.substring(1) : tagId;
            this.catalystFluidTags.add(TagKey.create(Registries.FLUID, ResourceLocation.parse(clean)));
            return this;
        }

        public FanTypeBuilder catalystPredicate(CatalystPredicate predicate) {
            this.catalystPredicate = predicate;
            return this;
        }

        public FanTypeBuilder airFlowColor(int rgb) {
            this.airFlowColor = rgb;
            return this;
        }

        public FanTypeBuilder airFlowAlpha(float alpha) {
            this.airFlowAlpha = alpha;
            return this;
        }

        public FanTypeBuilder extraParticle(ResourceLocation particleId, float speedMultiplier) {
            this.extraParticleId = particleId;
            this.extraParticleSpeed = speedMultiplier;
            return this;
        }

        public FanTypeBuilder processingParticle(ResourceLocation particleId) {
            this.processingParticleId = particleId;
            return this;
        }

        public FanTypeBuilder canProcess(BiPredicate<ItemStack, Level> callback) {
            this.canProcessCallback = callback;
            return this;
        }

        public FanTypeBuilder process(BiFunction<ItemStack, Level, List<ItemStack>> callback) {
            this.processCallback = callback;
            return this;
        }

        public FanTypeBuilder affectEntity(BiConsumer<Entity, Level> callback) {
            this.affectEntityCallback = callback;
            return this;
        }

        private FanProcessingType buildView() {
            return new ScriptedFanProcessingType(this);
        }

        private boolean matchesCatalyst(Level level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            FluidState fluidState = level.getFluidState(pos);

            ResourceLocation blockKey = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            if (catalystBlocks.contains(blockKey)) {
                return true;
            }
            for (TagKey<Block> tag : catalystBlockTags) {
                if (state.is(tag)) {
                    return true;
                }
            }
            if (!fluidState.isEmpty()) {
                ResourceLocation fluidKey = BuiltInRegistries.FLUID.getKey(fluidState.getType());
                if (catalystFluids.contains(fluidKey)) {
                    return true;
                }
                for (TagKey<Fluid> tag : catalystFluidTags) {
                    if (fluidState.is(tag)) {
                        return true;
                    }
                }
            }
            return catalystPredicate != null && catalystPredicate.test(level, pos, state);
        }

        @Nullable
        private static ParticleOptions resolveSimpleParticle(@Nullable ResourceLocation particleId) {
            if (particleId == null) {
                return null;
            }
            ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(particleId);
            if (type instanceof ParticleOptions options) {
                return options;
            }
            return null;
        }
    }

    private static final class ScriptedFanProcessingType implements FanProcessingType {
        private final FanTypeBuilder config;

        private ScriptedFanProcessingType(FanTypeBuilder config) {
            this.config = config;
        }

        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            try {
                return config.matchesCatalyst(level, pos);
            } catch (Exception ex) {
                CreateJS.LOGGER.error("[CreateJS] Error in fan processing catalyst check for {}", config.id, ex);
                return false;
            }
        }

        @Override
        public int getPriority() {
            return config.priority;
        }

        @Override
        public boolean canProcess(ItemStack stack, Level level) {
            List<FanRule> rules = RELOADABLE_RULES.get(config.id);
            if (rules != null) {
                for (FanRule rule : rules) {
                    if (rule.input().test(stack)) {
                        return true;
                    }
                }
            }
            if (config.canProcessCallback != null) {
                try {
                    return config.canProcessCallback.test(stack, level);
                } catch (Exception ex) {
                    CreateJS.LOGGER.error("[CreateJS] Error in fan canProcess callback for {}", config.id, ex);
                }
            }
            return false;
        }

        @Override
        @Nullable
        public List<ItemStack> process(ItemStack stack, Level level) {
            List<FanRule> rules = RELOADABLE_RULES.get(config.id);
            if (rules != null) {
                for (FanRule rule : rules) {
                    if (rule.input().test(stack)) {
                        List<ItemStack> copies = new ArrayList<>(rule.outputs().size());
                        for (ItemStack out : rule.outputs()) {
                            if (!out.isEmpty()) {
                                copies.add(out.copy());
                            }
                        }
                        return copies;
                    }
                }
            }
            if (config.processCallback != null) {
                try {
                    List<ItemStack> result = config.processCallback.apply(stack, level);
                    if (result == null) {
                        return null;
                    }
                    List<ItemStack> copies = new ArrayList<>(result.size());
                    for (ItemStack out : result) {
                        if (out != null && !out.isEmpty()) {
                            copies.add(out.copy());
                        }
                    }
                    return copies;
                } catch (Exception ex) {
                    CreateJS.LOGGER.error("[CreateJS] Error in fan process callback for {}", config.id, ex);
                }
            }
            return null;
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            if (level.random.nextInt(8) != 0) {
                return;
            }
            ParticleOptions options = FanTypeBuilder.resolveSimpleParticle(config.processingParticleId);
            if (options != null) {
                level.addParticle(options, pos.x, pos.y + 0.25, pos.z, 0, 1 / 16.0, 0);
            }
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
            particleAccess.setColor(config.airFlowColor);
            particleAccess.setAlpha(config.airFlowAlpha);
            if (config.extraParticleId != null && random.nextFloat() < 1 / 32.0F) {
                ParticleOptions extra = FanTypeBuilder.resolveSimpleParticle(config.extraParticleId);
                if (extra != null) {
                    particleAccess.spawnExtraParticle(extra, config.extraParticleSpeed);
                }
            }
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
            if (config.affectEntityCallback != null) {
                try {
                    config.affectEntityCallback.accept(entity, level);
                } catch (Exception ex) {
                    CreateJS.LOGGER.error("[CreateJS] Error in fan affectEntity callback for {}", config.id, ex);
                }
            }
        }
    }
}
