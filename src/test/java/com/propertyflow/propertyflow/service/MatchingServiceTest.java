package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.PropertyType;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.dto.MatchResult;
import com.propertyflow.propertyflow.repository.PropertyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MatchingServiceTest {

    private PropertyRepository repository;
    private MatchingService service;
    private User admin;

    @BeforeEach
    void setUp() {
        repository = mock(PropertyRepository.class);
        service = new MatchingService(repository);
        admin = mock(User.class);
        when(admin.getRole()).thenReturn(Role.ADMIN);
    }

    private Property property(long price, double area, PropertyType type, String city, boolean available) {
        Property property = mock(Property.class);
        when(property.isAvailable()).thenReturn(available);
        when(property.getPrice()).thenReturn(price);
        when(property.getAreaSqft()).thenReturn(area);
        when(property.getType()).thenReturn(type);
        when(property.getCity()).thenReturn(city);
        when(property.getLatitude()).thenReturn(null);
        when(property.getLongitude()).thenReturn(null);
        return property;
    }

    private Client client(long budget) {
        return new Client("Ali Khan", "03001234567", "ali@example.com", budget, admin);
    }

    @Test
    void returnsOnlyAvailablePropertiesWithinBudget() {
        Property fits = property(10_000_000L, 3000, PropertyType.PLOT, "Islamabad", true);
        Property tooExpensive = property(20_000_000L, 3000, PropertyType.PLOT, "Islamabad", true);
        Property reserved = property(9_000_000L, 3000, PropertyType.PLOT, "Islamabad", false);
        when(repository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(fits, tooExpensive, reserved));

        List<MatchResult> matches = service.matchesFor(client(15_000_000L), admin);

        assertEquals(1, matches.size());
        assertSame(fits, matches.get(0).getProperty());
    }

    @Test
    void returnsEmptyListWhenBudgetIsBelowEveryPrice() {
        Property first = property(10_000_000L, 3000, PropertyType.PLOT, "Islamabad", true);
        Property second = property(12_000_000L, 3500, PropertyType.HOUSE, "Lahore", true);
        when(repository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(first, second));

        List<MatchResult> matches = service.matchesFor(client(1_000_000L), admin);

        assertTrue(matches.isEmpty());
    }

    @Test
    void typeAndCityMustMatchPreferences() {
        Property plotInIslamabad = property(10_000_000L, 3000, PropertyType.PLOT, "islamabad", true);
        Property houseInIslamabad = property(10_000_000L, 3000, PropertyType.HOUSE, "Islamabad", true);
        Property plotInLahore = property(10_000_000L, 3000, PropertyType.PLOT, "Lahore", true);
        when(repository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(plotInIslamabad, houseInIslamabad, plotInLahore));

        Client client = client(15_000_000L);
        client.setPreferredType(PropertyType.PLOT);
        client.setPreferredCity("Islamabad");

        List<MatchResult> matches = service.matchesFor(client, admin);

        assertEquals(1, matches.size());
        assertSame(plotInIslamabad, matches.get(0).getProperty());
    }

    @Test
    void areaMustMeetTheMinimum() {
        Property small = property(10_000_000L, 1500, PropertyType.PLOT, "Islamabad", true);
        Property big = property(10_000_000L, 2500, PropertyType.PLOT, "Islamabad", true);
        when(repository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(small, big));

        Client client = client(15_000_000L);
        client.setMinAreaSqft(2000.0);

        List<MatchResult> matches = service.matchesFor(client, admin);

        assertEquals(1, matches.size());
        assertSame(big, matches.get(0).getProperty());
    }

    @Test
    void radiusExcludesFarPropertiesAndReportsDistance() {
        Property near = property(10_000_000L, 3000, PropertyType.PLOT, "Islamabad", true);
        when(near.getLatitude()).thenReturn(33.6900);
        when(near.getLongitude()).thenReturn(73.0500);
        Property far = property(10_000_000L, 3000, PropertyType.PLOT, "Lahore", true);
        when(far.getLatitude()).thenReturn(31.5497);
        when(far.getLongitude()).thenReturn(74.3436);
        when(repository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(near, far));

        Client client = client(15_000_000L);
        client.setPreferredLatitude(33.6844);
        client.setPreferredLongitude(73.0479);
        client.setRadiusKm(5.0);

        List<MatchResult> matches = service.matchesFor(client, admin);

        assertEquals(1, matches.size());
        assertSame(near, matches.get(0).getProperty());
        assertTrue(matches.get(0).hasDistance());
        assertTrue(matches.get(0).getDistanceKm() < 5.0);
    }

    @Test
    void cheaperPropertyRanksHigher() {
        Property expensive = property(14_000_000L, 3000, PropertyType.PLOT, "Islamabad", true);
        Property cheap = property(5_000_000L, 3000, PropertyType.PLOT, "Islamabad", true);
        when(repository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(expensive, cheap));

        List<MatchResult> matches = service.matchesFor(client(15_000_000L), admin);

        assertEquals(2, matches.size());
        assertSame(cheap, matches.get(0).getProperty());
        assertTrue(matches.get(0).getScore() > matches.get(1).getScore());
    }

    @Test
    void agentIsMatchedOnlyAgainstOwnProperties() {
        User agent = mock(User.class);
        when(agent.getRole()).thenReturn(Role.AGENT);
        Property own = property(10_000_000L, 3000, PropertyType.PLOT, "Islamabad", true);
        when(repository.findByAgentOrderByCreatedAtDesc(agent)).thenReturn(List.of(own));

        List<MatchResult> matches = service.matchesFor(client(15_000_000L), agent);

        assertEquals(1, matches.size());
        verify(repository, never()).findAllByOrderByCreatedAtDesc();
    }
}