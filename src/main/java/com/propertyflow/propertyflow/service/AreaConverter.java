package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.model.AreaUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AreaConverter {

    private static final int MARLAS_PER_KANAL = 20;

    private final double marlaInSqft;

    public AreaConverter(@Value("${app.marla-sqft:272.25}") double marlaInSqft) {
        this.marlaInSqft = marlaInSqft;
    }

    public double toSqft(double value, AreaUnit unit) {
        if (value <= 0) {
            throw new IllegalArgumentException("Area must be greater than zero");
        }
        return switch (unit) {
            case SQFT -> value;
            case MARLA -> value * marlaInSqft;
            case KANAL -> value * MARLAS_PER_KANAL * marlaInSqft;
        };
    }
}