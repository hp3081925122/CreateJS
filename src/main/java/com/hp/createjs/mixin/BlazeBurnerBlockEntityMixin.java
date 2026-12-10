package com.hp.createjs.mixin;

import com.hp.createjs.kubejs.event.BlazeBurnerFuelEventJS;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 烈焰人燃烧室燃料热重载挂钩（1.20.1 Forge）：
 * 无脚本规则时零开销短路；存在 CreateEvents.blazeBurnerFuel 规则时，完整支持自定义普通/超级燃料、
 * 精确燃烧时长、标签匹配、移除默认燃料与全量替换，同时 1:1 保留原版叠加、上限、音效与粒子逻辑。
 */
@Mixin(value = BlazeBurnerBlockEntity.class, remap = false)
public abstract class BlazeBurnerBlockEntityMixin {
    @Shadow
    public boolean isCreative;

    @Shadow
    protected BlazeBurnerBlockEntity.FuelType activeFuel;

    @Shadow
    protected int remainingBurnTime;

    @Shadow
    public abstract BlazeBurnerBlock.HeatLevel getHeatLevelFromBlock();

    @Shadow
    public abstract void updateBlockState();

    @Shadow
    protected abstract void playSound();

    @Shadow
    public abstract void spawnParticleBurst(boolean soulFlame);

    @Inject(method = "tryUpdateFuel", at = @At("HEAD"), cancellable = true)
    private void createjs$onTryUpdateFuel(ItemStack itemStack, boolean forceOverflow, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        BlazeBurnerFuelEventJS.FuelResolution resolved = BlazeBurnerFuelEventJS.resolveFuel(itemStack);
        if (resolved == null) {
            return;
        }
        if (this.isCreative || !resolved.isValid()) {
            cir.setReturnValue(false);
            return;
        }

        BlazeBurnerBlockEntity.FuelType newFuel = resolved.superheated()
                ? BlazeBurnerBlockEntity.FuelType.SPECIAL
                : BlazeBurnerBlockEntity.FuelType.NORMAL;
        int newBurnTime = resolved.burnTime();

        if (newFuel.ordinal() < this.activeFuel.ordinal()) {
            cir.setReturnValue(false);
            return;
        }

        if (newFuel == this.activeFuel) {
            if (this.remainingBurnTime <= BlazeBurnerBlockEntity.INSERTION_THRESHOLD) {
                newBurnTime += this.remainingBurnTime;
            } else if (forceOverflow && newFuel == BlazeBurnerBlockEntity.FuelType.NORMAL) {
                if (this.remainingBurnTime < BlazeBurnerBlockEntity.MAX_HEAT_CAPACITY) {
                    newBurnTime = Math.min(this.remainingBurnTime + newBurnTime, BlazeBurnerBlockEntity.MAX_HEAT_CAPACITY);
                } else {
                    newBurnTime = this.remainingBurnTime;
                }
            } else {
                cir.setReturnValue(false);
                return;
            }
        }

        if (simulate) {
            cir.setReturnValue(true);
            return;
        }

        this.activeFuel = newFuel;
        this.remainingBurnTime = newBurnTime;

        BlazeBurnerBlockEntity self = (BlazeBurnerBlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level != null && level.isClientSide) {
            this.spawnParticleBurst(this.activeFuel == BlazeBurnerBlockEntity.FuelType.SPECIAL);
            cir.setReturnValue(true);
            return;
        }

        BlazeBurnerBlock.HeatLevel prev = this.getHeatLevelFromBlock();
        this.playSound();
        this.updateBlockState();

        if (level != null && prev != this.getHeatLevelFromBlock()) {
            level.playSound(
                    null,
                    self.getBlockPos(),
                    SoundEvents.BLAZE_AMBIENT,
                    SoundSource.BLOCKS,
                    0.125F + level.random.nextFloat() * 0.125F,
                    1.15F - level.random.nextFloat() * 0.25F
            );
        }

        cir.setReturnValue(true);
    }
}
