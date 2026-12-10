package com.hp.createjs.kubejs.event;

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.level.BlockContainerJS;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 机械手实际激活瞬间的离散事件（server_scripts: CreateEvents.deployerActivate，可取消）。
 */
public class DeployerActivateEventJS extends EventJS {
    private final DeployerBlockEntity deployer;
    private final Direction facing;
    private final BlockPos targetPos;
    private final ItemStack heldItem;
    private final String modeName;
    private final @Nullable DeployerFakePlayer fakePlayer;

    public DeployerActivateEventJS(
            DeployerBlockEntity deployer,
            Direction facing,
            BlockPos targetPos,
            ItemStack heldItem,
            String modeName,
            @Nullable DeployerFakePlayer fakePlayer
    ) {
        this.deployer = deployer;
        this.facing = facing;
        this.targetPos = targetPos;
        this.heldItem = heldItem;
        this.modeName = modeName;
        this.fakePlayer = fakePlayer;
    }

    public DeployerBlockEntity getDeployer() {
        return deployer;
    }

    @Nullable
    public Level getLevel() {
        return deployer.getLevel();
    }

    public BlockPos getPos() {
        return deployer.getBlockPos();
    }

    public BlockPos getTargetPos() {
        return targetPos;
    }

    public Direction getFacing() {
        return facing;
    }

    @Nullable
    public BlockContainerJS getTargetBlock() {
        return deployer.getLevel() == null ? null : new BlockContainerJS(deployer.getLevel(), targetPos);
    }

    public ItemStack getHeldItem() {
        return heldItem;
    }

    public String getMode() {
        return modeName;
    }

    @Nullable
    public DeployerFakePlayer getFakePlayer() {
        return fakePlayer;
    }
}
