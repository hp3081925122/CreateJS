package com.hp.createjs.kubejs.wrapper;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.station.GlobalStation;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Create 列车与铁路网全局脚本绑定（CreateRailways）：
 * 提供安全的列车查询、车站查询与只读/可控状态包装。
 */
public final class CreateRailwaysWrapper {
    private CreateRailwaysWrapper() {
    }

    public static List<TrainJS> getTrains() {
        List<TrainJS> list = new ArrayList<>();
        for (Train train : Create.RAILWAYS.trains.values()) {
            list.add(new TrainJS(train));
        }
        return list;
    }

    @Nullable
    public static TrainJS getTrain(String uuid) {
        if (uuid == null || uuid.isBlank()) {
            return null;
        }
        try {
            Train train = Create.RAILWAYS.trains.get(UUID.fromString(uuid.trim()));
            return train == null ? null : new TrainJS(train);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public static List<TrainJS> findTrainsByName(String name) {
        List<TrainJS> list = new ArrayList<>();
        if (name == null) {
            return list;
        }
        for (Train train : Create.RAILWAYS.trains.values()) {
            if (train.name != null && train.name.getString().equalsIgnoreCase(name)) {
                list.add(new TrainJS(train));
            }
        }
        return list;
    }

    public static List<StationJS> getStations() {
        List<StationJS> stations = new ArrayList<>();
        for (TrackGraph graph : Create.RAILWAYS.trackNetworks.values()) {
            for (GlobalStation station : graph.getPoints(EdgePointType.STATION)) {
                stations.add(new StationJS(station));
            }
        }
        return stations;
    }

    @Nullable
    public static StationJS findStation(String stationName) {
        if (stationName == null) {
            return null;
        }
        for (TrackGraph graph : Create.RAILWAYS.trackNetworks.values()) {
            for (GlobalStation station : graph.getPoints(EdgePointType.STATION)) {
                if (stationName.equalsIgnoreCase(station.name)) {
                    return new StationJS(station);
                }
            }
        }
        return null;
    }

    /**
     * 列车脚本安全包装器。
     */
    public static final class TrainJS {
        private final Train train;

        public TrainJS(Train train) {
            this.train = train;
        }

        public String getId() {
            return train.id.toString();
        }

        public String getName() {
            return train.name == null ? "" : train.name.getString();
        }

        public void setName(String name) {
            train.name = Component.literal(name == null ? "" : name);
            Create.RAILWAYS.markTracksDirty();
        }

        public double getSpeed() {
            return train.speed;
        }

        public boolean isDerailed() {
            return train.derailed;
        }

        public boolean isInvalid() {
            return train.invalid;
        }

        public int getFuelTicks() {
            return train.fuelTicks;
        }

        public void addFuel(int ticks) {
            train.fuelTicks = Math.max(0, train.fuelTicks + ticks);
        }

        public int getCarriageCount() {
            return train.carriages.size();
        }

        @Nullable
        public String getCurrentStationName() {
            GlobalStation station = train.getCurrentStation();
            return station == null ? null : station.name;
        }

        public void honk() {
            train.honk = true;
        }

        public boolean isPaused() {
            return train.runtime != null && train.runtime.paused;
        }

        public void setPaused(boolean paused) {
            if (train.runtime != null) {
                train.runtime.paused = paused;
            }
        }

        public Train getRaw() {
            return train;
        }
    }

    /**
     * 车站脚本安全包装器。
     */
    public static final class StationJS {
        private final GlobalStation station;

        public StationJS(GlobalStation station) {
            this.station = station;
        }

        public String getId() {
            return station.id.toString();
        }

        public String getName() {
            return station.name;
        }

        @Nullable
        public BlockPos getPos() {
            return station.getBlockEntityPos();
        }

        @Nullable
        public String getDimension() {
            return station.getBlockEntityDimension() == null
                    ? null
                    : station.getBlockEntityDimension().location().toString();
        }

        public boolean isAssembling() {
            return station.assembling;
        }

        @Nullable
        public TrainJS getPresentTrain() {
            Train train = station.getPresentTrain();
            return train == null ? null : new TrainJS(train);
        }

        @Nullable
        public TrainJS getImminentTrain() {
            Train train = station.getImminentTrain();
            return train == null ? null : new TrainJS(train);
        }

        public GlobalStation getRaw() {
            return station;
        }
    }
}
