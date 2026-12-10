package com.propertyflow.propertyflow.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "commission_settings")
@Getter
@NoArgsConstructor
public class CommissionSettings {

    public static final long SINGLETON_ID = 1L;

    @Id
    private Long id = SINGLETON_ID;

    private double residentialRate;

    private double commercialRate;

    private double plotRate;

    private double agentSharePercent;

    public CommissionSettings(double residentialRate, double commercialRate, double plotRate, double agentSharePercent) {
        this.id = SINGLETON_ID;
        update(residentialRate, commercialRate, plotRate, agentSharePercent);
    }

    public void update(double residentialRate, double commercialRate, double plotRate, double agentSharePercent) {
        requireRate(residentialRate, "Residential rate");
        requireRate(commercialRate, "Commercial rate");
        requireRate(plotRate, "Plot rate");
        if (agentSharePercent < 0 || agentSharePercent > 100) {
            throw new IllegalArgumentException("Agent share must be between 0 and 100");
        }
        this.residentialRate = residentialRate;
        this.commercialRate = commercialRate;
        this.plotRate = plotRate;
        this.agentSharePercent = agentSharePercent;
    }

    private static void requireRate(double value, String label) {
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException(label + " must be between 0 and 100");
        }
    }
}