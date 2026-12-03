package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.model.Deal;
import com.propertyflow.propertyflow.model.DealStatus;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.PropertyStatus;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.service.DealService;
import com.propertyflow.propertyflow.service.PropertyService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Comparator;
import java.util.List;

@Controller
public class HomeController {

    private final PropertyService propertyService;
    private final DealService dealService;

    public HomeController(PropertyService propertyService, DealService dealService) {
        this.propertyService = propertyService;
        this.dealService = dealService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication,
                            @ModelAttribute("currentUser") User currentUser,
                            Model model) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<Property> properties = admin
                ? propertyService.findAll()
                : propertyService.findByAgent(currentUser);
        List<Deal> deals = admin
                ? dealService.findAll()
                : dealService.findByAgent(currentUser);

        long available = properties.stream().filter(p -> p.getStatus() == PropertyStatus.AVAILABLE).count();
        long reserved = properties.stream().filter(p -> p.getStatus() == PropertyStatus.RESERVED).count();
        long sold = properties.stream().filter(p -> p.getStatus() == PropertyStatus.SOLD).count();
        long archived = properties.stream().filter(p -> p.getStatus() == PropertyStatus.ARCHIVED).count();

        long pendingDeals = deals.stream().filter(d -> d.getStatus() == DealStatus.PENDING).count();

        List<Deal> approved = deals.stream().filter(d -> d.getStatus() == DealStatus.APPROVED).toList();
        long commission = admin
                ? approved.stream().mapToLong(Deal::getCommissionTotal).sum()
                : approved.stream().mapToLong(Deal::getAgentShare).sum();

        List<Deal> recentDeals = deals.stream()
                .sorted(Comparator.comparing(Deal::getCreatedAt).reversed())
                .limit(5)
                .toList();

        model.addAttribute("admin", admin);
        model.addAttribute("available", available);
        model.addAttribute("reserved", reserved);
        model.addAttribute("sold", sold);
        model.addAttribute("archived", archived);
        model.addAttribute("totalProperties", available + reserved + sold + archived);
        model.addAttribute("pendingDeals", pendingDeals);
        model.addAttribute("commission", commission);
        model.addAttribute("recentDeals", recentDeals);
        return "dashboard";
    }
}