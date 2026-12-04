package com.propertyflow.propertyflow.model;

import java.util.List;

public enum LeadStage {
    NEW("New"),
    CONTACTED("Contacted"),
    VISIT_SCHEDULED("Visit Scheduled"),
    NEGOTIATION("Negotiation"),
    CLOSED_WON("Closed Won"),
    CLOSED_LOST("Closed Lost");

    private final String label;

    LeadStage(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public List<LeadStage> allowedNext() {
        return switch (this) {
            case NEW -> List.of(CONTACTED);
            case CONTACTED -> List.of(VISIT_SCHEDULED);
            case VISIT_SCHEDULED -> List.of(NEGOTIATION);
            case NEGOTIATION -> List.of(CLOSED_WON, CLOSED_LOST);
            case CLOSED_WON, CLOSED_LOST -> List.of();
        };
    }

    public boolean canMoveTo(LeadStage target) {
        return allowedNext().contains(target);
    }

    public boolean isClosed() {
        return this == CLOSED_WON || this == CLOSED_LOST;
    }
}