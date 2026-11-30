package com.mixplus.mods.api.storage;

import com.mixplus.mods.api.model.Waypoint;

import java.util.List;
import java.util.Set;

public interface WaypointStorage extends Storage<List<Waypoint>> {

    void save();

    void load();

    void setWaypoints(Set<Waypoint> waypoints);

    List<Waypoint> getWaypoints();

}
