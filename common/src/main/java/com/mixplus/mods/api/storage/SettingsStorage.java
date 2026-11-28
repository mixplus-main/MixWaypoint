package com.mixplus.mods.api.storage;


import java.util.Map;

public interface SettingsStorage  extends Storage<Map<String, Object>> {

    void save();

    void load();

    void setMarkerSize(int size);

    void setTextShadow(boolean value);

    void setBackground(boolean value);


    int getMarkerSize();

    boolean isTextShadow();

    boolean isBackground();
}
