package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.service.PropertyService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PropertyApiController {

    private final PropertyService propertyService;

    public PropertyApiController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @GetMapping("/api/properties/map")
    public List<MapPoint> map(Model model) {
        User actor = (User) model.getAttribute("currentUser");
        List<Property> properties = actor.getRole() == Role.ADMIN
                ? propertyService.findAll()
                : propertyService.findByAgent(actor);
        return properties.stream()
                .filter(p -> p.getLatitude() != null && p.getLongitude() != null)
                .map(p -> new MapPoint(
                        p.getId(),
                        p.getTitle(),
                        p.getType().name(),
                        p.getStatus().name(),
                        p.getCity(),
                        p.getPrice(),
                        p.getLatitude(),
                        p.getLongitude()))
                .toList();
    }

    public record MapPoint(Long id, String title, String type, String status, String city,
                           long price, double latitude, double longitude) {
    }
}