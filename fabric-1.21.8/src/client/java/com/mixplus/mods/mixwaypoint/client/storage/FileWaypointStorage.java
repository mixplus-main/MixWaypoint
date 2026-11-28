package com.mixplus.mods.mixwaypoint.client.storage;

import com.google.gson.reflect.TypeToken;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.WaypointStorage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.*;

public class FileWaypointStorage extends FileStorage<List<Waypoint>> implements WaypointStorage {
    private static final Type type =
            new TypeToken<List<Waypoint>>() {}.getType();

    private final Path path;

    public FileWaypointStorage(Path path) {
        super(type);
        this.path = path;

    }


    private List<Waypoint> waypoints = new ArrayList<>();

    @Override
    public void load() {
        try {
            List<Waypoint> loaded = loadFile(path);
            waypoints = loaded != null ? loaded : new ArrayList<>();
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
    public void setWaypoints(List<Waypoint> waypoints) {
        this.waypoints = new ArrayList<>(waypoints);
    }

    @Override
    public List<Waypoint> getWaypoints() {
        return this.waypoints;
    }

}
