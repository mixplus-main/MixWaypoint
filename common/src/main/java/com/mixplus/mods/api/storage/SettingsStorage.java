package com.mixplus.mods.api.storage;


import java.util.Map;

public interface SettingsStorage  extends Storage<Map<String, Object>> {

    void save();

    void load();

    void setMarkerSize(int size);

    void setTextShadow(boolean value);

    void setBackground(boolean value);

    void setDoubleClickInterval(long ms);

    void setEnabled(boolean value);


    int getMarkerSize();

    boolean isTextShadow();

    boolean isBackground();

    long getDoubleClickInterval();

    boolean isEnabled();
}
