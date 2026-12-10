package com.hp.createjs.hook;

import com.hp.createjs.CreateJS;
import com.hp.createjs.kubejs.CreateEvents;
import com.hp.createjs.kubejs.event.BasinRecipeEventJS;
import com.hp.createjs.kubejs.event.ContraptionLifecycleEventJS;
import com.hp.createjs.kubejs.event.DeployerActivateEventJS;
import com.hp.createjs.kubejs.event.FrogportTransferEventJS;
import com.hp.createjs.kubejs.event.PackagerEventJS;
import com.hp.createjs.kubejs.event.SpoutFillEventJS;
import com.hp.createjs.kubejs.event.TrainEventJS;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinOperatingBlockEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.foundation.item.ItemHelper;
import dev.latvian.mods.kubejs.event.EventResult;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.List;

/**
 * 离散运行时事件统一分发器（位于普通包，供 Mixin 轻量调用）：
 * 所有入口在无脚本监听器时立即短路返回，保证零监听零额外开销。
 */
public final class CreateJSHooks {
    private static @Nullable Field deployerModeField;
    private static boolean deployerModeResolved = false;

    private CreateJSHooks() {
    }

    public static boolean onPackagerSend(PackagerBlockEntity packager, ItemStack createdBox, boolean fromQueue, boolean heldSlot) {
        if (!CreateEvents.PACKAGER_SEND.hasListeners()) {
            return false;
        }
        Level level = packager.getLevel();
        if (level == null || level.isClientSide() || createdBox == null || createdBox.isEmpty()) {
            return false;
        }
        PackagerEventJS.Send event = new PackagerEventJS.Send(packager, createdBox, fromQueue);
        EventResult result = CreateEvents.PACKAGER_SEND.post(ScriptType.SERVER, event);
        if (result.interruptFalse()) {
            // 取消发包时将包裹内物品安全归还至目标容器，放不下则就地掉落，避免吞物品
            returnPackageContentsSafely(packager, createdBox);
            if (heldSlot) {
                packager.heldBox = ItemStack.EMPTY;
                packager.animationTicks = 0;
            } else if (!packager.queuedExitingPackages.isEmpty()) {
                List<BigItemStack> queue = packager.queuedExitingPackages;
                queue.remove(queue.size() - 1);
            }
            packager.notifyUpdate();
            return true;
        }
        return false;
    }

    private static void returnPackageContentsSafely(PackagerBlockEntity packager, ItemStack box) {
        Level level = packager.getLevel();
        if (level == null || !PackageItem.isPackage(box)) {
            return;
        }
        List<ItemStack> items = ItemHelper.getNonEmptyStacks(PackageItem.getContents(box));
        IItemHandler target = packager.targetInventory == null ? null : packager.targetInventory.getInventory();
        BlockPos pos = packager.getBlockPos();
        for (ItemStack stack : items) {
            ItemStack remainder = target != null ? ItemHandlerHelper.insertItemStacked(target, stack.copy(), false) : stack.copy();
            if (!remainder.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, remainder);
            }
        }
    }

    public static boolean onPackagerUnpack(PackagerBlockEntity packager, ItemStack box) {
        if (!CreateEvents.PACKAGER_UNPACK.hasListeners()) {
            return false;
        }
        Level level = packager.getLevel();
        if (level == null || level.isClientSide() || box == null || box.isEmpty()) {
            return false;
        }
        EventResult result = CreateEvents.PACKAGER_UNPACK.post(ScriptType.SERVER, new PackagerEventJS.Unpack(packager, box));
        return result.interruptFalse();
    }

    public static void onFrogportTransfer(FrogportBlockEntity frogport, ItemStack box, boolean deposit) {
        if (!CreateEvents.FROGPORT_TRANSFER.hasListeners()) {
            return;
        }
        Level level = frogport.getLevel();
        if (level == null || level.isClientSide() || box == null || box.isEmpty()) {
            return;
        }
        CreateEvents.FROGPORT_TRANSFER.post(ScriptType.SERVER, new FrogportTransferEventJS(frogport, box, deposit));
    }

    public static void onTrainArrive(Train train, GlobalStation station) {
        if (!CreateEvents.TRAIN_ARRIVE.hasListeners() || station == null) {
            return;
        }
        CreateEvents.TRAIN_ARRIVE.post(ScriptType.SERVER, new TrainEventJS.Arrive(train, station));
    }

    public static void onTrainDepart(Train train, @Nullable GlobalStation station) {
        if (!CreateEvents.TRAIN_DEPART.hasListeners()) {
            return;
        }
        CreateEvents.TRAIN_DEPART.post(ScriptType.SERVER, new TrainEventJS.Depart(train, station));
    }

    public static void onTrainDerail(Train train) {
        if (!CreateEvents.TRAIN_DERAIL.hasListeners()) {
            return;
        }
        CreateEvents.TRAIN_DERAIL.post(ScriptType.SERVER, new TrainEventJS.Derail(train));
    }

    public static boolean onBasinRecipe(BasinOperatingBlockEntity operator, @Nullable BasinBlockEntity basin, @Nullable Recipe<?> recipe, boolean beforeApply) {
        if (!CreateEvents.BASIN_RECIPE_COMPLETE.hasListeners() || basin == null || recipe == null) {
            return false;
        }
        Level level = basin.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        EventResult result = CreateEvents.BASIN_RECIPE_COMPLETE.post(
                ScriptType.SERVER,
                new BasinRecipeEventJS(operator, basin, recipe, beforeApply)
        );
        return beforeApply && result.interruptFalse();
    }

    public static boolean onDeployerActivate(DeployerBlockEntity deployer, ItemStack heldItem, @Nullable DeployerFakePlayer fakePlayer) {
        if (!CreateEvents.DEPLOYER_ACTIVATE.hasListeners()) {
            return false;
        }
        Level level = deployer.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        Direction facing = deployer.getBlockState().hasProperty(DeployerBlock.FACING)
                ? deployer.getBlockState().getValue(DeployerBlock.FACING)
                : Direction.NORTH;
        BlockPos targetPos = deployer.getBlockPos().relative(facing, 2);
        String modeName = resolveDeployerMode(deployer);
        EventResult result = CreateEvents.DEPLOYER_ACTIVATE.post(
                ScriptType.SERVER,
                new DeployerActivateEventJS(deployer, facing, targetPos, heldItem == null ? ItemStack.EMPTY : heldItem, modeName, fakePlayer)
        );
        return result.interruptFalse();
    }

    private static String resolveDeployerMode(DeployerBlockEntity deployer) {
        if (!deployerModeResolved) {
            deployerModeResolved = true;
            try {
                Field f = DeployerBlockEntity.class.getDeclaredField("mode");
                f.setAccessible(true);
                deployerModeField = f;
            } catch (Exception ex) {
                CreateJS.LOGGER.warn("[CreateJS] Unable to reflect DeployerBlockEntity.mode field", ex);
            }
        }
        if (deployerModeField != null) {
            try {
                Object val = deployerModeField.get(deployer);
                if (val != null) {
                    return val.toString();
                }
            } catch (Exception ignored) {
            }
        }
        return "USE";
    }

    public static boolean onSpoutFill(SpoutBlockEntity spout, FluidStack fluid, ItemStack targetItem, BlockPos targetPos, boolean blockMode) {
        if (!CreateEvents.SPOUT_FILL.hasListeners()) {
            return false;
        }
        Level level = spout.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        EventResult result = CreateEvents.SPOUT_FILL.post(
                ScriptType.SERVER,
                new SpoutFillEventJS(spout, fluid == null ? FluidStack.EMPTY : fluid.copy(), targetItem == null ? ItemStack.EMPTY : targetItem, targetPos, blockMode)
        );
        return result.interruptFalse();
    }

    public static void onContraptionAssemble(Contraption contraption, Level level, BlockPos anchorPos) throws AssemblyException {
        if (!CreateEvents.CONTRAPTION_ASSEMBLE.hasListeners() || level.isClientSide()) {
            return;
        }
        ContraptionLifecycleEventJS.Assemble event = new ContraptionLifecycleEventJS.Assemble(contraption, level, anchorPos);
        EventResult result = CreateEvents.CONTRAPTION_ASSEMBLE.post(ScriptType.SERVER, event);
        if (result.interruptFalse()) {
            String reason = event.getCancelReason();
            if (reason == null && result.value() instanceof CharSequence cs && !cs.toString().isBlank()) {
                reason = cs.toString();
            }
            Component message = reason != null && !reason.isBlank()
                    ? Component.literal(reason)
                    : Component.translatable("createjs.contraption.assemble_cancelled");
            throw new AssemblyException(message);
        }
    }

    public static void onContraptionDisassemble(AbstractContraptionEntity entity, Contraption contraption) {
        if (!CreateEvents.CONTRAPTION_DISASSEMBLE.hasListeners() || entity.level().isClientSide()) {
            return;
        }
        CreateEvents.CONTRAPTION_DISASSEMBLE.post(ScriptType.SERVER, new ContraptionLifecycleEventJS.Disassemble(entity, contraption));
    }
}
