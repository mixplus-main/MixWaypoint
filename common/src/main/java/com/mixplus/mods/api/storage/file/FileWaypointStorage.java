package com.mixplus.mods.api.storage.file;

import com.google.gson.reflect.TypeToken;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.WaypointStorage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.*;

public class FileWaypointStorage extends FileStorage<Set<Waypoint>> implements WaypointStorage {
    private static final Type type =
            new TypeToken<Set<Waypoint>>() {}.getType();

    private final Path path;

    public FileWaypointStorage(Path path) {
        super(type);
        this.path = path;

    }


    private Set<Waypoint> waypoints = new LinkedHashSet<>();

    @Override
    public void load() {
        try {
            Set<Waypoint> loaded = loadFile(path);
            waypoints = loaded != null ? loaded : new LinkedHashSet<>();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load: " + path, e);
        }
    }

    @Override
    public void save() {
        try {
            saveFile(path, waypoints);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save: " + path, e);
        }
    }

    @Override
    public void add(Waypoint waypoint) {
        if (waypoint.name().isEmpty()) {
            return;
        }

        waypoints.removeIf(existing ->
                existing.name().equals(waypoint.name()));

        waypoints.add(waypoint);
    }

    @Override
    public void remove(Waypoint waypoint) {
        this.waypoints.remove(waypoint);
    }

    @Override
    public void setEnabled(String name, boolean enabled) {
        Optional<Waypoint> optional = findByName(name);

        if (optional.isEmpty()) {
            return;
        }

        Waypoint old = optional.get();
        Waypoint updated = new Waypoint(
                old.name(),
                old.location(),
                old.color(),
                enabled
        );

        this.update(old, updated);
    }

    @Override
    public void update(Waypoint old, Waypoint updated) {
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
    }

    @Override
    public Optional<Waypoint> findByName(String name) {
        return waypoints.stream()
                .filter(waypoint -> waypoint.name().equals(name))
                .findFirst();
    }

    @Override
    public void setWaypoints(Set<Waypoint> waypoints) {
        this.waypoints = new LinkedHashSet<>(waypoints);
    }

    @Override
    public Set<Waypoint> getWaypoints() {
        return this.waypoints;
    }

}
