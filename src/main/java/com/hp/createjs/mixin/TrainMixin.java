package com.hp.createjs.mixin;

import com.hp.createjs.hook.CreateJSHooks;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.station.GlobalStation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 列车进站、离站与脱轨离散节点挂钩。
 */
@Mixin(value = Train.class, remap = false)
public abstract class TrainMixin {
    @Shadow
    public boolean derailed;

    @Shadow
    public abstract GlobalStation getCurrentStation();

    @Inject(method = "arriveAt", at = @At("TAIL"))
    private void createjs$onArriveAt(GlobalStation station, CallbackInfo ci) {
        CreateJSHooks.onTrainArrive((Train) (Object) this, station);
    }

    @Inject(method = "leaveStation", at = @At("HEAD"))
    private void createjs$onLeaveStation(CallbackInfo ci) {
        GlobalStation current = this.getCurrentStation();
        if (current != null) {
            CreateJSHooks.onTrainDepart((Train) (Object) this, current);
        }
    }

    @Inject(method = "crash", at = @At("HEAD"))
    private void createjs$onCrash(CallbackInfo ci) {
        if (!this.derailed) {
            CreateJSHooks.onTrainDerail((Train) (Object) this);
        }
    }
}
