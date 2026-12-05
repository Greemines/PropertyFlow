package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.model.Deal;
import com.propertyflow.propertyflow.model.DealStatus;
import com.propertyflow.propertyflow.model.Lead;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.PropertyStatus;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.model.Visit;
import com.propertyflow.propertyflow.service.DealService;
import com.propertyflow.propertyflow.service.LeadService;
import com.propertyflow.propertyflow.service.PropertyService;
import com.propertyflow.propertyflow.service.VisitService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Controller
public class HomeController {

    private static final DateTimeFormatter VISIT_TIME = DateTimeFormatter.ofPattern("dd MMM, HH:mm");
    private static final DateTimeFormatter DUE_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final PropertyService propertyService;
    private final DealService dealService;
    private final VisitService visitService;
    private final LeadService leadService;

    public HomeController(PropertyService propertyService, DealService dealService,
                          VisitService visitService, LeadService leadService) {
        this.propertyService = propertyService;
        this.dealService = dealService;
        this.visitService = visitService;
        this.leadService = leadService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User currentUser = (User) model.getAttribute("currentUser");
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

        List<Visit> upcoming = visitService.findUpcoming(currentUser);
        List<VisitRow> upcomingRows = upcoming.stream()
                .limit(5)
                .map(v -> new VisitRow(
                        VISIT_TIME.format(v.getStartTime()),
                        v.getProperty().getTitle(),
                        v.getClient().getFullName()))
                .toList();

        List<Lead> openLeads = leadService.findVisible(currentUser).stream()
                .filter(l -> !l.getStage().isClosed())
                .toList();
        List<Lead> overdueLeads = openLeads.stream().filter(Lead::isOverdue).toList();
        List<Lead> dueTodayLeads = openLeads.stream().filter(Lead::isDueToday).toList();

        List<LeadRow> attentionRows = java.util.stream.Stream
                .concat(overdueLeads.stream().map(l -> toLeadRow(l, true)),
                        dueTodayLeads.stream().map(l -> toLeadRow(l, false)))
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
        model.addAttribute("upcomingCount", upcoming.size());
        model.addAttribute("upcomingRows", upcomingRows);
        model.addAttribute("overdueCount", overdueLeads.size());
        model.addAttribute("dueTodayCount", dueTodayLeads.size());
        model.addAttribute("attentionRows", attentionRows);
        return "dashboard";
    }

    private LeadRow toLeadRow(Lead lead, boolean overdue) {
        String due = lead.getFollowUpDate() == null ? "" : DUE_DATE.format(lead.getFollowUpDate());
        return new LeadRow(lead.getClient().getFullName(), due, overdue);
    }

    public record VisitRow(String when, String property, String client) {
    }

    public record LeadRow(String client, String due, boolean overdue) {
    }
}