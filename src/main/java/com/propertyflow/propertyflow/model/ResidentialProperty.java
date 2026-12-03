package com.propertyflow.propertyflow.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("RESIDENTIAL")
@Getter
@Setter
@NoArgsConstructor
public class ResidentialProperty extends Property {

    private Integer bedrooms;

    private Integer bathrooms;

    @Override
    public void validate() {
        validateBase();
        if (getType() != PropertyType.HOUSE && getType() != PropertyType.FLAT) {
            throw new IllegalArgumentException("Residential property must be a house or a flat");
        }
        if (bedrooms == null || bedrooms < 0) {
            throw new IllegalArgumentException("Bedrooms cannot be negative");
        }
        if (bathrooms == null || bathrooms < 0) {
            throw new IllegalArgumentException("Bathrooms cannot be negative");
        }
    }

    @Override
    public double commissionRate(CommissionRates rates) {
        return rates.residential();
    }
}