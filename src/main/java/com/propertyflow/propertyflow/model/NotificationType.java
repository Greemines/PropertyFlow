package com.propertyflow.propertyflow.model;

public enum NotificationType {
    MATCH("New match"),
    VISIT("Visit"),
    DEAL("Deal"),
    FOLLOW_UP("Follow-up"),
    SYSTEM("System");

    private final String label;

    NotificationType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}