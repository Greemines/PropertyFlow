package com.propertyflow.propertyflow.dto;

import com.propertyflow.propertyflow.model.Property;

public class MatchResult {

    private final Property property;
    private final int score;
    private final Double distanceKm;

    public MatchResult(Property property, int score, Double distanceKm) {
        this.property = property;
        this.score = score;
        this.distanceKm = distanceKm;
    }

    public Property getProperty() {
        return property;
    }

    public int getScore() {
        return score;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public boolean hasDistance() {
        return distanceKm != null;
    }

    public String getDistanceLabel() {
        if (distanceKm == null) {
            return "";
        }
        return String.format("%.1f km away", distanceKm);
    }
}