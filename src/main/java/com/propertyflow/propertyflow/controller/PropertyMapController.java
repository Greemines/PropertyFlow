package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.UserRepository;
import com.propertyflow.propertyflow.service.PropertyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/properties/map")
public class PropertyMapController {

    private final PropertyService propertyService;
    private final UserRepository userRepository;

    public PropertyMapController(PropertyService propertyService, UserRepository userRepository) {
        this.propertyService = propertyService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String map(Principal principal, Model model) {
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        boolean admin = user.getRole() == Role.ADMIN;
        List<Property> visible = propertyService.search(null, null, null, null, null).stream()
                .filter(p -> admin || p.getAgent().getId().equals(user.getId()))
                .toList();
        long located = visible.stream()
                .filter(p -> p.getLatitude() != null)
                .filter(p -> p.getLongitude() != null)
                .count();
        model.addAttribute("properties", visible);
        model.addAttribute("located", located);
        return "property-map";
    }
}