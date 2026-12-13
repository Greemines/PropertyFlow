package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.model.AreaUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AreaConverterTest {

    private final AreaConverter converter = new AreaConverter(272.25);

    @Test
    void squareFeetStayTheSame() {
        assertEquals(1000.0, converter.toSqft(1000.0, AreaUnit.SQFT), 0.001);
    }

    @Test
    void marlaUsesTheConfiguredMarlaSize() {
        assertEquals(1361.25, converter.toSqft(5.0, AreaUnit.MARLA), 0.001);
    }

    @Test
    void oneKanalIsTwentyMarla() {
        assertEquals(5445.0, converter.toSqft(1.0, AreaUnit.KANAL), 0.001);
    }

    @Test
    void aDifferentMarlaSizeChangesTheResult() {
        AreaConverter custom = new AreaConverter(225.0);

        assertEquals(900.0, custom.toSqft(4.0, AreaUnit.MARLA), 0.001);
    }

    @Test
    void zeroAreaIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> converter.toSqft(0.0, AreaUnit.MARLA));
    }

    @Test
    void negativeAreaIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> converter.toSqft(-3.0, AreaUnit.SQFT));
    }
}