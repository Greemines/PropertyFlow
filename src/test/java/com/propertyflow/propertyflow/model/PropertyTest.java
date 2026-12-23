package com.propertyflow.propertyflow.model;

import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertyTest {

    private final CommissionRates rates = new CommissionRates(2.0, 2.5, 1.5);

    private void fillBase(Property property, PropertyType type) {
        property.setTitle("Test property");
        property.setType(type);
        property.setCity("Islamabad");
        property.setPrice(10_000_000L);
        property.setAreaSqft(2250.0);
        property.setLatitude(33.6844);
        property.setLongitude(73.0479);
    }

    private ResidentialProperty house() {
        ResidentialProperty house = new ResidentialProperty();
        fillBase(house, PropertyType.HOUSE);
        house.setBedrooms(4);
        house.setBathrooms(3);
        return house;
    }

    private CommercialProperty shop() {
        CommercialProperty shop = new CommercialProperty();
        fillBase(shop, PropertyType.SHOP);
        shop.setFloors(2);
        return shop;
    }

    private Plot plot() {
        Plot plot = new Plot();
        fillBase(plot, PropertyType.PLOT);
        plot.setPlotNumber("E-12/45");
        return plot;
    }

    @Test
    void eachSubclassReturnsItsOwnCommissionRate() {
        List<Property> properties = List.of(house(), shop(), plot());
        assertEquals(2.0, properties.get(0).commissionRate(rates));
        assertEquals(2.5, properties.get(1).commissionRate(rates));
        assertEquals(1.5, properties.get(2).commissionRate(rates));
    }

    @Test
    void validPropertiesPassValidation() {
        assertDoesNotThrow(() -> house().validate());
        assertDoesNotThrow(() -> shop().validate());
        assertDoesNotThrow(() -> plot().validate());
    }

    @Test
    void priceMustBeGreaterThanZero() {
        ResidentialProperty house = house();
        house.setPrice(0L);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, house::validate);
        assertEquals("Price must be greater than zero", error.getMessage());
    }

    @Test
    void locationIsRequired() {
        Plot plot = plot();
        plot.setLatitude(null);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, plot::validate);
        assertEquals("Please choose a location on the map", error.getMessage());
    }

    @Test
    void subclassRulesAreChecked() {
        ResidentialProperty house = house();
        house.setType(PropertyType.SHOP);
        assertThrows(IllegalArgumentException.class, house::validate);

        CommercialProperty shop = shop();
        shop.setFloors(0);
        assertThrows(IllegalArgumentException.class, shop::validate);

        Plot plot = plot();
        plot.setPlotNumber(" ");
        assertThrows(IllegalArgumentException.class, plot::validate);
    }

    @Test
    void newPropertyIsAvailableAndCanBeReservedThenSold() {
        ResidentialProperty house = house();
        assertTrue(house.isAvailable());
        house.reserve();
        assertEquals(PropertyStatus.RESERVED, house.getStatus());
        house.markSold();
        assertEquals(PropertyStatus.SOLD, house.getStatus());
        assertFalse(house.isAvailable());
    }

    @Test
    void releasingAReservedPropertyMakesItAvailableAgain() {
        Plot plot = plot();
        plot.reserve();
        plot.release();
        assertEquals(PropertyStatus.AVAILABLE, plot.getStatus());
    }

    @Test
    void soldPropertyCannotBeReservedAgain() {
        ResidentialProperty house = house();
        house.reserve();
        house.markSold();
        assertThrows(PropertyUnavailableException.class, house::reserve);
    }

    @Test
    void availablePropertyCannotBeSoldWithoutAReservation() {
        CommercialProperty shop = shop();
        assertThrows(PropertyUnavailableException.class, shop::markSold);
    }

    @Test
    void reservedPropertyCannotBeArchived() {
        Plot plot = plot();
        plot.reserve();
        assertThrows(PropertyUnavailableException.class, plot::archive);
    }
}