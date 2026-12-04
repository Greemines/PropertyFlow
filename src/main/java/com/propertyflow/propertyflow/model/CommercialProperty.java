package com.propertyflow.propertyflow.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("COMMERCIAL")
@Getter
@Setter
@NoArgsConstructor
public class CommercialProperty extends Property {

    private Integer floors;

    @Override
    public void validate() {
        validateBase();
        if (getType() != PropertyType.SHOP && getType() != PropertyType.PLAZA) {
            throw new IllegalArgumentException("Commercial property must be a shop or a plaza");
        }
        if (floors == null || floors < 1) {
            throw new IllegalArgumentException("Floors must be at least 1");
        }
    }

    @Override
    public double commissionRate(CommissionRates rates) {
        return rates.commercial();
    }
}