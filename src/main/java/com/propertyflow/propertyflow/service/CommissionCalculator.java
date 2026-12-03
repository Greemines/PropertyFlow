package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.model.CommercialProperty;
import com.propertyflow.propertyflow.model.Plot;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.ResidentialProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CommissionCalculator {

    private final double residentialRate;
    private final double commercialRate;
    private final double plotRate;
    private final double agentSharePercent;

    public CommissionCalculator(@Value("${app.commission.residential:2.0}") double residentialRate,
                                @Value("${app.commission.commercial:2.5}") double commercialRate,
                                @Value("${app.commission.plot:1.5}") double plotRate,
                                @Value("${app.commission.agent-share:50.0}") double agentSharePercent) {
        this.residentialRate = residentialRate;
        this.commercialRate = commercialRate;
        this.plotRate = plotRate;
        this.agentSharePercent = agentSharePercent;
    }

    public long totalFor(Property property, long salePrice) {
        double rate;
        if (property instanceof ResidentialProperty) {
            rate = residentialRate;
        } else if (property instanceof CommercialProperty) {
            rate = commercialRate;
        } else if (property instanceof Plot) {
            rate = plotRate;
        } else {
            throw new IllegalArgumentException("Unknown property category");
        }
        return Math.round(salePrice * rate / 100.0);
    }

    public long agentShare(long total) {
        return Math.round(total * agentSharePercent / 100.0);
    }

    public long agencyShare(long total) {
        return total - agentShare(total);
    }
}