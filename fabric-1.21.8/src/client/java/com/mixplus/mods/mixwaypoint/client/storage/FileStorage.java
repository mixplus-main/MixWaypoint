package com.mixplus.mods.mixwaypoint.client.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.Storage;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileStorage<T> implements Storage<T> {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    protected final Type TYPE;

    protected FileStorage(Type type) {
        this.TYPE = type;
    }

    @Override
    public void saveFile(Path path, T data) throws IOException {
        Files.createDirectories(path.getParent());

        try (Writer writer = Files.newBufferedWriter(path)) {
            GSON.toJson(data, TYPE, writer);
        }
    }

    @Override
    public T loadFile(Path path) throws IOException {
        if (!Files.notExists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                return GSON.fromJson(reader, TYPE);
            }
        }

        return null;
    }
}
