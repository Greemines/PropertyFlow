package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.exception.InvalidLeadStageException;
import com.propertyflow.propertyflow.model.Lead;
import com.propertyflow.propertyflow.model.LeadStage;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.service.ClientService;
import com.propertyflow.propertyflow.service.LeadService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/leads")
public class LeadController {

    private final LeadService leadService;
    private final ClientService clientService;

    public LeadController(LeadService leadService, ClientService clientService) {
        this.leadService = leadService;
        this.clientService = clientService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) LeadStage stage,
                       @RequestParam(defaultValue = "false") boolean overdueOnly,
                       Model model) {
        User user = currentUser(model);
        List<Lead> leads = overdueOnly
                ? leadService.findOverdue(user)
                : leadService.findVisible(user);
        if (stage != null) {
            leads = leads.stream().filter(lead -> lead.getStage() == stage).toList();
        }
        model.addAttribute("leads", leads);
        model.addAttribute("stages", LeadStage.values());
        model.addAttribute("stageCounts", leadService.countByStage(user));
        model.addAttribute("overdueCount", leadService.findOverdue(user).size());
        model.addAttribute("selectedStage", stage);
        model.addAttribute("overdueOnly", overdueOnly);
        return "leads";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long clientId, Model model) {
        prepareForm(model, clientId, null, null);
        return "lead-form";
    }

    @PostMapping("/new")
    public String create(@RequestParam(required = false) Long clientId,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate followUpDate,
                         @RequestParam(required = false) String notes,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (clientId == null) {
            model.addAttribute("error", "Please choose a client.");
            prepareForm(model, null, followUpDate, notes);
            return "lead-form";
        }
        try {
            leadService.create(clientId, followUpDate, blankToNull(notes), currentUser(model));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            prepareForm(model, clientId, followUpDate, notes);
            return "lead-form";
        }
        redirectAttributes.addFlashAttribute("message", "Lead created.");
        return "redirect:/leads";
    }

    @PostMapping("/{id}/advance")
    public String advance(@PathVariable Long id,
                          @RequestParam LeadStage stage,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        try {
            leadService.advance(id, stage, currentUser(model));
            redirectAttributes.addFlashAttribute("message", "Lead moved to " + stage.getLabel() + ".");
        } catch (InvalidLeadStageException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/leads";
    }

    @PostMapping("/{id}/reschedule")
    public String reschedule(@PathVariable Long id,
                             @RequestParam(required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate followUpDate,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        try {
            leadService.reschedule(id, followUpDate, currentUser(model));
            redirectAttributes.addFlashAttribute("message", "Follow-up updated.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/leads";
    }

    private void prepareForm(Model model, Long clientId, LocalDate followUpDate, String notes) {
        model.addAttribute("clients", clientService.findVisible(currentUser(model)));
        model.addAttribute("selectedClientId", clientId);
        model.addAttribute("followUpDate", followUpDate);
        model.addAttribute("notes", notes);
        model.addAttribute("today", LocalDate.now());
    }

    private User currentUser(Model model) {
        return (User) model.getAttribute("currentUser");
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}