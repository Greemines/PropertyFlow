package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.dto.PropertyForm;
import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.AreaUnit;
import com.propertyflow.propertyflow.model.CommercialProperty;
import com.propertyflow.propertyflow.model.Plot;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.PropertyStatus;
import com.propertyflow.propertyflow.model.PropertyType;
import com.propertyflow.propertyflow.model.ResidentialProperty;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.UserRepository;
import com.propertyflow.propertyflow.service.AreaConverter;
import com.propertyflow.propertyflow.service.PropertyService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/properties")
public class PropertyController {

    private final PropertyService propertyService;
    private final UserRepository userRepository;
    private final AreaConverter areaConverter;

    public PropertyController(PropertyService propertyService,
                              UserRepository userRepository,
                              AreaConverter areaConverter) {
        this.propertyService = propertyService;
        this.userRepository = userRepository;
        this.areaConverter = areaConverter;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) PropertyType type,
                       @RequestParam(required = false) PropertyStatus status,
                       @RequestParam(required = false) Long minPrice,
                       @RequestParam(required = false) Long maxPrice,
                       Principal principal,
                       Model model) {
        User user = currentUser(principal);
        List<Property> visible = propertyService.search(q, type, status, minPrice, maxPrice).stream()
                .filter(p -> isAdmin(user) || p.getAgent().getId().equals(user.getId()))
                .toList();
        model.addAttribute("properties", visible);
        model.addAttribute("types", PropertyType.values());
        model.addAttribute("statuses", PropertyStatus.values());
        model.addAttribute("q", q);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "properties";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new PropertyForm());
        model.addAttribute("editing", false);
        model.addAttribute("formAction", "/properties/new");
        addFormOptions(model);
        return "property-form";
    }

    @PostMapping("/new")
    public String create(@ModelAttribute("form") PropertyForm form,
                         Principal principal,
                         Model model) {
        try {
            User agent = currentUser(principal);
            Property property = buildProperty(form);
            propertyService.create(property, agent);
            return "redirect:/properties?created";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("editing", false);
            model.addAttribute("formAction", "/properties/new");
            addFormOptions(model);
            return "property-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Principal principal, Model model) {
        User user = currentUser(principal);
        Property property = propertyService.findById(id);
        assertAccess(property, user);
        model.addAttribute("form", toForm(property));
        model.addAttribute("editing", true);
        model.addAttribute("formAction", "/properties/" + id + "/edit");
        addFormOptions(model);
        return "property-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @ModelAttribute("form") PropertyForm form,
                         Principal principal,
                         Model model) {
        User user = currentUser(principal);
        Property existing = propertyService.findById(id);
        assertAccess(existing, user);
        try {
            Property changes = buildProperty(form);
            propertyService.update(id, changes);
            return "redirect:/properties?updated";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("editing", true);
            model.addAttribute("formAction", "/properties/" + id + "/edit");
            addFormOptions(model);
            return "property-form";
        }
    }

    @PostMapping("/{id}/reserve")
    public String reserve(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        checkOwner(id, principal);
        return changeStatus(redirectAttributes, () -> propertyService.reserve(id), "Property reserved");
    }

    @PostMapping("/{id}/release")
    public String release(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        checkOwner(id, principal);
        return changeStatus(redirectAttributes, () -> propertyService.release(id), "Property released");
    }

    @PostMapping("/{id}/sold")
    public String sold(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        checkOwner(id, principal);
        return changeStatus(redirectAttributes, () -> propertyService.markSold(id), "Property marked as sold");
    }

    @PostMapping("/{id}/archive")
    public String archive(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        checkOwner(id, principal);
        return changeStatus(redirectAttributes, () -> propertyService.archive(id), "Property archived");
    }

    private String changeStatus(RedirectAttributes redirectAttributes, Runnable action, String successMessage) {
        try {
            action.run();
            redirectAttributes.addFlashAttribute("message", successMessage);
        } catch (PropertyUnavailableException | ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/properties";
    }

    private User currentUser(Principal principal) {
        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }

    private void checkOwner(Long id, Principal principal) {
        assertAccess(propertyService.findById(id), currentUser(principal));
    }

    private void assertAccess(Property property, User user) {
        if (!isAdmin(user) && !property.getAgent().getId().equals(user.getId())) {
            throw new AccessDeniedException("You can only manage your own properties");
        }
    }

    private void addFormOptions(Model model) {
        model.addAttribute("types", PropertyType.values());
        model.addAttribute("units", AreaUnit.values());
    }

    private PropertyForm toForm(Property property) {
        PropertyForm form = new PropertyForm();
        form.setType(property.getType());
        form.setTitle(property.getTitle());
        form.setDescription(property.getDescription());
        form.setCity(property.getCity());
        form.setSector(property.getSector());
        form.setAddress(property.getAddress());
        form.setPrice(property.getPrice());
        form.setAreaValue(property.getAreaSqft());
        form.setAreaUnit(Arrays.stream(AreaUnit.values())
                .filter(u -> u.name().toUpperCase().contains("SQ"))
                .findFirst()
                .orElse(AreaUnit.values()[0]));
        form.setLatitude(property.getLatitude());
        form.setLongitude(property.getLongitude());
        if (property instanceof ResidentialProperty residential) {
            form.setCategory("RESIDENTIAL");
            form.setBedrooms(residential.getBedrooms());
            form.setBathrooms(residential.getBathrooms());
        } else if (property instanceof CommercialProperty commercial) {
            form.setCategory("COMMERCIAL");
            form.setFloors(commercial.getFloors());
        } else if (property instanceof Plot plot) {
            form.setCategory("PLOT");
            form.setPlotNumber(plot.getPlotNumber());
        }
        return form;
    }

    private Property buildProperty(PropertyForm form) {
        if (form.getCategory() == null || form.getCategory().isBlank()) {
            throw new IllegalArgumentException("Please choose a category");
        }
        if (form.getAreaValue() == null || form.getAreaUnit() == null) {
            throw new IllegalArgumentException("Area is required");
        }

        Property property;
        switch (form.getCategory()) {
            case "RESIDENTIAL" -> {
                ResidentialProperty residential = new ResidentialProperty();
                residential.setBedrooms(form.getBedrooms());
                residential.setBathrooms(form.getBathrooms());
                property = residential;
            }
            case "COMMERCIAL" -> {
                CommercialProperty commercial = new CommercialProperty();
                commercial.setFloors(form.getFloors());
                property = commercial;
            }
            case "PLOT" -> {
                Plot plot = new Plot();
                plot.setPlotNumber(form.getPlotNumber());
                property = plot;
            }
            default -> throw new IllegalArgumentException("Please choose a valid category");
        }

        property.setType(form.getType());
        property.setTitle(form.getTitle());
        property.setDescription(form.getDescription());
        property.setCity(form.getCity());
        property.setSector(form.getSector());
        property.setAddress(form.getAddress());
        property.setPrice(form.getPrice());
        property.setAreaSqft(areaConverter.toSqft(form.getAreaValue(), form.getAreaUnit()));
        property.setLatitude(form.getLatitude());
        property.setLongitude(form.getLongitude());
        return property;
    }
}