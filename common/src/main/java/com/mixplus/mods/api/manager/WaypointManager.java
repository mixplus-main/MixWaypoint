package com.mixplus.mods.api.manager;

import com.mixplus.mods.api.model.Location;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.WaypointStorage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.*;

public class WaypointManager {
    private final Set<Waypoint> waypoints = new LinkedHashSet<>();
    private final WaypointStorage storage;


    public WaypointManager(WaypointStorage storage) {
        this.storage = storage;

    }


    public void save() {
        storage.setWaypoints(waypoints);
        storage.save();

    }

    public void load() {
        waypoints.clear();
        waypoints.addAll(storage.getWaypoints());

    }

    public void add(Waypoint waypoint) {
        if (waypoint.name().isEmpty()) {
            return;
        }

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
                old.color(),
                old.enabled()
        );

        return this.update(old, updated);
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
                newColor,
                old.enabled()
        );

        return this.update(old, updated);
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
                old.color(),
                old.enabled()
        );
        return this.update(old, updated);
    }

    public boolean setEnabled(String name, boolean enabled) {
        Optional<Waypoint> optional = findByName(name);

        if (optional.isEmpty()) {
            return false;
        }


        Waypoint old = optional.get();
        Waypoint updated = new Waypoint(
                old.name(),
                old.location(),
                old.color(),
                enabled
        );


        return this.update(old, updated);
    }

    public boolean update(Waypoint old, Waypoint updated) {
        Set<Waypoint> newSet = new LinkedHashSet<>();

        for (Waypoint waypoint : waypoints) {
            if (waypoint.name().equals(old.name())) {
                newSet.add(updated);
                continue;
            }

            newSet.add(waypoint);
        }

        waypoints.clear();
        waypoints.addAll(newSet);

        return true;
    }
}
