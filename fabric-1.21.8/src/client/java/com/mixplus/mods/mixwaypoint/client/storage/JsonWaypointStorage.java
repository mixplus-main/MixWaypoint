package com.mixplus.mods.mixwaypoint.client.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.WaypointStorage;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class JsonWaypointStorage implements WaypointStorage {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Type WAYPOINT_LIST_TYPE =
            new TypeToken<List<Waypoint>>() {}.getType();

    private final Path file = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("mixwaypoint")
            .resolve("waypoints.json");



    @Override
    public void save(List<Waypoint> waypoints) throws IOException {
        Files.createDirectories(file.getParent());

        try (Writer writer = Files.newBufferedWriter(file)) {
            GSON.toJson(waypoints, WAYPOINT_LIST_TYPE, writer);
        }
    }

    @Override
    public List<Waypoint> load() throws IOException {
        if (Files.notExists(file)) {
            return List.of();
        }

        try (Reader reader = Files.newBufferedReader(file)) {
            List<Waypoint> waypoints =
                    GSON.fromJson(reader, WAYPOINT_LIST_TYPE);

            return waypoints == null ? List.of() : List.copyOf(waypoints);
        } catch (JsonParseException e) {
            throw new IOException("Failed to load waypoints: " + file, e);
        }
    }
}
