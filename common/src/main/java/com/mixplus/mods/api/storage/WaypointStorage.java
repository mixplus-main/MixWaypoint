package com.mixplus.mods.api.storage;

import com.mixplus.mods.api.model.Waypoint;

import java.io.IOException;
import java.util.List;

public interface WaypointStorage {

    void save(List<Waypoint> waypoints) throws IOException;

    List<Waypoint> load() throws IOException;
}
