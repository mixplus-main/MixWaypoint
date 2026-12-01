package com.mixplus.mods.api.storage;

import com.mixplus.mods.api.model.Waypoint;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface WaypointStorage extends Storage<Set<Waypoint>> {

    void save();

    void load();

    void add(Waypoint waypoint);

    void remove(Waypoint waypoint);

    void setEnabled(String name, boolean value);

    void update(Waypoint old, Waypoint updated);

    Optional<Waypoint> findByName(String name);

    void setWaypoints(Set<Waypoint> waypoints);

    Set<Waypoint> getWaypoints();

}
