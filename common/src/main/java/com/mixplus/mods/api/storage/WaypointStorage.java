package com.mixplus.mods.api.storage;

import com.mixplus.mods.api.model.Waypoint;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;

public interface WaypointStorage extends Storage<List<Waypoint>> {

    void save();

    void load();

    void setWaypoints(List<Waypoint> waypoints);

    List<Waypoint> getWaypoints();

}
