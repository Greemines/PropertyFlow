package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.dto.DealForm;
import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.PropertyStatus;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.UserRepository;
import com.propertyflow.propertyflow.service.DealService;
import com.propertyflow.propertyflow.service.PropertyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/deals")
public class DealController {

    private final DealService dealService;
    private final PropertyService propertyService;
    private final UserRepository userRepository;

    public DealController(DealService dealService,
                          PropertyService propertyService,
                          UserRepository userRepository) {
        this.dealService = dealService;
        this.propertyService = propertyService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(Principal principal, Model model) {
        User user = currentUser(principal);
        boolean admin = user.getRole() == Role.ADMIN;
        model.addAttribute("deals", admin ? dealService.findAll() : dealService.findByAgent(user));
        model.addAttribute("isAdmin", admin);
        return "deals";
    }

    @GetMapping("/new")
    public String newForm(Principal principal, Model model) {
        model.addAttribute("form", new DealForm());
        model.addAttribute("properties", availableProperties(currentUser(principal)));
        return "deal-form";
    }

    @PostMapping("/new")
    public String create(@ModelAttribute("form") DealForm form,
                         Principal principal,
                         Model model) {
        User user = currentUser(principal);
        try {
            if (form.getPropertyId() == null) {
                throw new IllegalArgumentException("Please choose a property");
            }
            Property property = propertyService.findById(form.getPropertyId());
            boolean admin = user.getRole() == Role.ADMIN;
            if (!admin && !property.getAgent().getId().equals(user.getId())) {
                throw new IllegalArgumentException("You can only record deals on your own properties");
            }
            dealService.create(form.getPropertyId(), form.getBuyerName(), form.getBuyerPhone(),
                    form.getSalePrice(), user);
            return "redirect:/deals?created";
        } catch (IllegalArgumentException | PropertyUnavailableException | ResourceNotFoundException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("properties", availableProperties(user));
            return "deal-form";
        }
    }

    private User currentUser(Principal principal) {
        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private List<Property> availableProperties(User user) {
        List<Property> available = propertyService.search(null, null, PropertyStatus.AVAILABLE, null, null);
        if (user.getRole() == Role.ADMIN) {
            return available;
        }
        return available.stream()
                .filter(p -> p.getAgent().getId().equals(user.getId()))
                .toList();
    }
}