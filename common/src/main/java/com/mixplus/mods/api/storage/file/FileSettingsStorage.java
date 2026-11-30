package com.mixplus.mods.api.storage.file;

import com.google.gson.reflect.TypeToken;
import com.mixplus.mods.api.storage.SettingsStorage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class FileSettingsStorage extends FileStorage<Map<String, Object>> implements SettingsStorage {
    private static final Type type =
            new TypeToken<Map<String, Object>>() {}.getType();

    private final Path path;

    public FileSettingsStorage(Path path) {
        super(type);
        this.path = path;

    }

    private Map<String, Object> settings = new HashMap<>(
            Map.of("markerSize", 3)
    );

    @Override
    public void load() {
        try {
            Map<String, Object> loaded = loadFile(path);
            settings = loaded != null ? loaded : new HashMap<>();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load: " + path, e);
        }
    }

    @Override
    public void save() {
        try {
            saveFile(path, settings);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save: " + path, e);
        }
    }

    @Override
    public void setMarkerSize(int size) {
        settings.put("markerSize", size);

    }

    @Override
    public void setTextShadow(boolean value) {
        settings.put("textShadow", value);

    }

    @Override
    public void setBackground(boolean value) {
        settings.put("background", value);

    }

    @Override
    public void setDoubleClickInterval(long ms) {
        settings.put("doubleClickInterval", ms);

    }

    @Override
    public void setEnabled(boolean value) {
        settings.put("enabled", value);

    }


    @Override
    public int getMarkerSize() {
        return ((Number) settings.getOrDefault("markerSize", 3)).intValue();
    }

    @Override
    public boolean isTextShadow() {
        return (boolean) settings.getOrDefault("textShadow", false);
    }

    @Override
    public boolean isBackground() {
        return (boolean) settings.getOrDefault("background", false);
    }

    @Override
    public long getDoubleClickInterval() {
        return ((Number) settings.getOrDefault("doubleClickInterval", 300)).longValue();
    }

    @Override
    public boolean isEnabled() {
        return (boolean) settings.getOrDefault("enabled", true);
    }
}
