package com.mixplus.mods.api.manager;

import com.mixplus.mods.api.model.Location;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.WaypointStorage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WaypointManager {
    private final List<Waypoint> waypoints = new ArrayList<>();
    private final WaypointStorage storage;

    private final Path path;

    public WaypointManager(WaypointStorage storage, Path path) {
        this.storage = storage;
        this.path = path;
    }


    public void add(Waypoint waypoint) {
        waypoints.removeIf(existing ->
                existing.name().equals(waypoint.name()));

        waypoints.add(waypoint);
    }

    public boolean removeByName(String name) {
        return waypoints.removeIf(
                waypoint -> waypoint.name().equals(name)
        );
    }

    public boolean remove(Waypoint waypoint) {
        return waypoints.remove(waypoint);
    }

    public List<Waypoint> getAll() {
        return List.copyOf(waypoints);
    }

    public void save() {
        storage.setWaypoints(waypoints);
        storage.save();

    }

    public void load() {
        waypoints.clear();
        waypoints.addAll(storage.getWaypoints());

    }

    public Optional<Waypoint> findByName(String name) {
        return waypoints.stream()
                .filter(waypoint -> waypoint.name().equals(name))
                .findFirst();
    }

    public boolean rename(String currentName, String newName) {
        Optional<Waypoint> optional = findByName(currentName);

        if (optional.isEmpty()) {
            return false;
        }

        Waypoint old = optional.get();
        Waypoint updated = new Waypoint(
                newName,
                old.location(),
                old.color()
        );

        removeByName(currentName);
        add(updated);
        return true;
    }

    public boolean recolor(String name, String newColor) {
        Optional<Waypoint> optional = findByName(name);
        if (optional.isEmpty()) {
            return false;
        }

        Waypoint old = optional.get();

        Waypoint updated = new Waypoint(
                old.name(),
                old.location(),
                newColor
        );

        add(updated);
        return true;
    }

    public boolean relocate(String name, Location location) {
        Optional<Waypoint> optional = findByName(name);
        if (optional.isEmpty()) {
            return false;
        }

        Waypoint old = optional.get();
        Waypoint updated = new Waypoint(
                old.name(),
                location,
                old.color()
        );
        add(updated);
        return true;
    }
}
