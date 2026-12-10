package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.model.CommissionRates;
import com.propertyflow.propertyflow.model.Property;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CommissionCalculator {

    private volatile CommissionRates rates;
    private volatile double agentSharePercent;

    public CommissionCalculator(@Value("${app.commission.residential:2.0}") double residentialRate,
                                @Value("${app.commission.commercial:2.5}") double commercialRate,
                                @Value("${app.commission.plot:1.5}") double plotRate,
                                @Value("${app.commission.agent-share:50.0}") double agentSharePercent) {
        this.rates = new CommissionRates(residentialRate, commercialRate, plotRate);
        this.agentSharePercent = agentSharePercent;
    }

    public void apply(double residentialRate, double commercialRate, double plotRate, double agentSharePercent) {
        this.rates = new CommissionRates(residentialRate, commercialRate, plotRate);
        this.agentSharePercent = agentSharePercent;
    }

    public CommissionRates getRates() {
        return rates;
    }

    public double getAgentSharePercent() {
        return agentSharePercent;
    }

    public long totalFor(Property property, long salePrice) {
        return Math.round(salePrice * property.commissionRate(rates) / 100.0);
    }

    public long agentShare(long total) {
        return Math.round(total * agentSharePercent / 100.0);
    }

    public long agencyShare(long total) {
        return total - agentShare(total);
    }
}