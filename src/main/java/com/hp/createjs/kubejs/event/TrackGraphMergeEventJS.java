package com.hp.createjs.kubejs.event;

import com.simibubi.create.api.event.TrackGraphMergeEvent;
import com.simibubi.create.content.trains.graph.TrackGraph;
import dev.latvian.mods.kubejs.event.KubeEvent;

/**
 * 铁路网络合并事件（零 Mixin 桥接 Create 原生 TrackGraphMergeEvent）。
 */
public class TrackGraphMergeEventJS implements KubeEvent {
    private final TrackGraphMergeEvent nativeEvent;

    public TrackGraphMergeEventJS(TrackGraphMergeEvent nativeEvent) {
        this.nativeEvent = nativeEvent;
    }

    public TrackGraph getGraphMergedInto() {
        return nativeEvent.getGraphMergedInto();
    }

    public TrackGraph getGraphMergedFrom() {
        return nativeEvent.getGraphMergedFrom();
    }

    public String getMergedIntoId() {
        return nativeEvent.getGraphMergedInto().id.toString();
    }

    public String getMergedFromId() {
        return nativeEvent.getGraphMergedFrom().id.toString();
    }
}
