package com.propertyflow.propertyflow.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeoDistanceTest {

    @Test
    void samePointIsZeroKilometres() {
        assertEquals(0.0, GeoDistance.km(33.6844, 73.0479, 33.6844, 73.0479), 0.0001);
    }

    @Test
    void oneDegreeOfLatitudeIsAboutOneHundredElevenKilometres() {
        assertEquals(111.19, GeoDistance.km(0, 0, 1, 0), 0.1);
    }

    @Test
    void islamabadToRawalpindiIsAboutThirteenAndAHalfKilometres() {
        assertEquals(13.57, GeoDistance.km(33.6844, 73.0479, 33.5651, 73.0169), 0.1);
    }

    @Test
    void distanceIsTheSameInBothDirections() {
        double forward = GeoDistance.km(33.6844, 73.0479, 31.5204, 74.3587);
        double backward = GeoDistance.km(31.5204, 74.3587, 33.6844, 73.0479);
        assertEquals(forward, backward, 0.0001);
    }
}