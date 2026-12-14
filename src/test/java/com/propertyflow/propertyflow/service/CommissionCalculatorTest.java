package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.model.CommercialProperty;
import com.propertyflow.propertyflow.model.Plot;
import com.propertyflow.propertyflow.model.ResidentialProperty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommissionCalculatorTest {

    private CommissionCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new CommissionCalculator(2.0, 2.5, 1.5, 50.0);
    }

    @Test
    void residentialUsesTheResidentialRate() {
        assertEquals(200_000L, calculator.totalFor(new ResidentialProperty(), 10_000_000L));
    }

    @Test
    void commercialUsesTheCommercialRate() {
        assertEquals(250_000L, calculator.totalFor(new CommercialProperty(), 10_000_000L));
    }

    @Test
    void plotUsesThePlotRate() {
        assertEquals(150_000L, calculator.totalFor(new Plot(), 10_000_000L));
    }

    @Test
    void agentAndAgencySharesAddUpToTheTotal() {
        long total = calculator.totalFor(new ResidentialProperty(), 10_000_000L);
        assertEquals(100_000L, calculator.agentShare(total));
        assertEquals(total, calculator.agentShare(total) + calculator.agencyShare(total));
    }

    @Test
    void oddTotalsAreRoundedWithoutLosingAnyRupee() {
        assertEquals(167L, calculator.agentShare(333L));
        assertEquals(166L, calculator.agencyShare(333L));
    }

    @Test
    void newSettingsChangeTheNextCalculation() {
        calculator.apply(3.0, 3.5, 2.5, 60.0);
        long total = calculator.totalFor(new ResidentialProperty(), 10_000_000L);
        assertEquals(300_000L, total);
        assertEquals(180_000L, calculator.agentShare(total));
        assertEquals(120_000L, calculator.agencyShare(total));
    }
}