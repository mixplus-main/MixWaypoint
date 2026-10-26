package com.mixplus.mods.api.manager;

import com.mixplus.mods.api.model.Location;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.WaypointStorage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WaypointManager {
    private final List<Waypoint> waypoints = new ArrayList<>();
    private final WaypointStorage storage;

    public WaypointManager(WaypointStorage storage) {
        this.storage = storage;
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
        try {
            storage.save(waypoints);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save the waypoint.", e);
        }
    }

    public void load() {
        try {
            waypoints.clear();
            waypoints.addAll(storage.load());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load waypoints.", e);
        }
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
