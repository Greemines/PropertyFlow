package com.propertyflow.propertyflow.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("PLOT")
@Getter
@Setter
@NoArgsConstructor
public class Plot extends Property {

    private String plotNumber;

    @Override
    public void validate() {
        validateBase();
        if (getType() != PropertyType.PLOT && getType() != PropertyType.FILE) {
            throw new IllegalArgumentException("Plot must be of type plot or file");
        }
        if (plotNumber == null || plotNumber.isBlank()) {
            throw new IllegalArgumentException("Plot number is required");
        }
    }

    @Override
    public double commissionRate(CommissionRates rates) {
        return rates.plot();
    }
}