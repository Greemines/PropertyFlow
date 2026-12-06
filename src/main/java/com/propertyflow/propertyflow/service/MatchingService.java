package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.dto.MatchResult;
import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.PropertyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class MatchingService {

    private static final double NEARBY_FALLBACK_KM = 50.0;

    private final PropertyRepository propertyRepository;

    public MatchingService(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    @Transactional(readOnly = true)
    public List<MatchResult> matchesFor(Client client, User actor) {
        List<Property> candidates = actor.getRole() == Role.ADMIN
                ? propertyRepository.findAllByOrderByCreatedAtDesc()
                : propertyRepository.findByAgentOrderByCreatedAtDesc(actor);

        List<MatchResult> results = new ArrayList<>();
        for (Property property : candidates) {
            MatchResult result = evaluate(client, property);
            if (result != null) {
                results.add(result);
            }
        }

        results.sort(Comparator
                .comparingInt(MatchResult::getScore).reversed()
                .thenComparing(result -> result.getProperty().getPrice()));
        return results;
    }

    @Transactional(readOnly = true)
    public List<Client> clientsMatching(Property property, List<Client> clients) {
        List<Client> matched = new ArrayList<>();
        for (Client client : clients) {
            if (evaluate(client, property) != null) {
                matched.add(client);
            }
        }
        return matched;
    }

    MatchResult evaluate(Client client, Property property) {
        if (!property.isAvailable()) {
            return null;
        }

        long price = property.getPrice();
        if (price > client.getBudget()) {
            return null;
        }

        if (client.getPreferredType() != null && property.getType() != client.getPreferredType()) {
            return null;
        }

        String wantedCity = client.getPreferredCity();
        if (wantedCity != null && !wantedCity.isBlank()) {
            String city = property.getCity();
            if (city == null || !city.trim().equalsIgnoreCase(wantedCity.trim())) {
                return null;
            }
        }

        Double minArea = client.getMinAreaSqft();
        Double area = property.getAreaSqft();
        if (minArea != null && minArea > 0) {
            if (area == null || area < minArea) {
                return null;
            }
        }

        Double distance = null;
        Double propertyLat = property.getLatitude();
        Double propertyLng = property.getLongitude();
        boolean propertyHasSpot = propertyLat != null && propertyLng != null;

        if (client.hasPreferredSpot() && propertyHasSpot) {
            distance = GeoDistance.km(
                    client.getPreferredLatitude(), client.getPreferredLongitude(),
                    propertyLat, propertyLng);
        }

        if (client.hasRadius()) {
            if (distance == null || distance > client.getRadiusKm()) {
                return null;
            }
        }

        int score = score(client, price, area, distance);
        return new MatchResult(property, score, distance);
    }

    private int score(Client client, long price, Double area, Double distance) {
        double total = 40;

        double budget = client.getBudget();
        double priceRatio = Math.min(1.0, Math.max(0.0, price / budget));
        total += 30 * (1.0 - priceRatio);

        Double minArea = client.getMinAreaSqft();
        if (minArea != null && minArea > 0 && area != null) {
            double surplus = Math.min(1.0, (area - minArea) / minArea);
            total += 15 * surplus;
        } else {
            total += 7;
        }

        if (distance != null) {
            double reach = client.hasRadius() ? client.getRadiusKm() : NEARBY_FALLBACK_KM;
            double closeness = Math.max(0.0, 1.0 - distance / reach);
            total += 15 * closeness;
        }

        return (int) Math.round(Math.min(100.0, Math.max(0.0, total)));
    }
}