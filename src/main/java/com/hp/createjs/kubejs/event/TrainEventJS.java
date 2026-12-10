package com.hp.createjs.kubejs.event;

import com.hp.createjs.kubejs.wrapper.CreateRailwaysWrapper;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.station.GlobalStation;
import dev.latvian.mods.kubejs.event.KubeEvent;
import org.jetbrains.annotations.Nullable;

/**
 * 列车离散生命周期事件集合（CreateEvents.trainArrive / trainDepart / trainDerail）。
 */
public final class TrainEventJS {
    private TrainEventJS() {
    }

    public static final class Arrive implements KubeEvent {
        private final CreateRailwaysWrapper.TrainJS train;
        private final CreateRailwaysWrapper.StationJS station;

        public Arrive(Train train, GlobalStation station) {
            this.train = new CreateRailwaysWrapper.TrainJS(train);
            this.station = new CreateRailwaysWrapper.StationJS(station);
        }

        public CreateRailwaysWrapper.TrainJS getTrain() {
            return train;
        }

        public CreateRailwaysWrapper.StationJS getStation() {
            return station;
        }

        public String getStationName() {
            return station.getName();
        }
    }

    public static final class Depart implements KubeEvent {
        private final CreateRailwaysWrapper.TrainJS train;
        private final @Nullable CreateRailwaysWrapper.StationJS station;

        public Depart(Train train, @Nullable GlobalStation station) {
            this.train = new CreateRailwaysWrapper.TrainJS(train);
            this.station = station == null ? null : new CreateRailwaysWrapper.StationJS(station);
        }

        public CreateRailwaysWrapper.TrainJS getTrain() {
            return train;
        }

        @Nullable
        public CreateRailwaysWrapper.StationJS getStation() {
            return station;
        }

        public String getStationName() {
            return station == null ? "" : station.getName();
        }
    }

    public static final class Derail implements KubeEvent {
        private final CreateRailwaysWrapper.TrainJS train;

        public Derail(Train train) {
            this.train = new CreateRailwaysWrapper.TrainJS(train);
        }

        public CreateRailwaysWrapper.TrainJS getTrain() {
            return train;
        }
    }
}
