package com.mixplus.mods.api;

public enum FormMode {
    EDIT("Edit Waypoint:", "Save"),
    CREATE("Create Waypoint", "Create");

    private final String title;
    private final String completionMessage;

    FormMode(String title, String completionMessage) {
        this.title = title;
        this.completionMessage = completionMessage;

    }

    public String getTitle() {
        return this.title;
    }

    public String getCompletionMessage() {
        return this.completionMessage;
    }
}
