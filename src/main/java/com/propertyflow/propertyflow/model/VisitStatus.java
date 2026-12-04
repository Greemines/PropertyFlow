package com.propertyflow.propertyflow.model;

public enum VisitStatus {
    SCHEDULED("Scheduled"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    VisitStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean blocksSlot() {
        return this == SCHEDULED;
    }
}