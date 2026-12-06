package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import com.propertyflow.propertyflow.exception.VisitConflictException;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.service.ClientService;
import com.propertyflow.propertyflow.service.VisitService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/visits")
public class VisitController {

    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final VisitService visitService;
    private final ClientService clientService;

    public VisitController(VisitService visitService, ClientService clientService) {
        this.visitService = visitService;
        this.clientService = clientService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("visits", visitService.findVisible(currentUser(model)));
        model.addAttribute("minStart", LocalDateTime.now().format(INPUT_FORMAT));
        return "visits";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long propertyId,
                          @RequestParam(required = false) Long clientId,
                          Model model) {
        prepareForm(model, propertyId, clientId, null, null, null);
        return "visit-form";
    }

    @PostMapping("/new")
    public String book(@RequestParam(required = false) Long propertyId,
                       @RequestParam(required = false) Long clientId,
                       @RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
                       @RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
                       @RequestParam(required = false) String notes,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (propertyId == null || clientId == null) {
            model.addAttribute("error", "Please choose a property and a client.");
            prepareForm(model, propertyId, clientId, start, end, notes);
            return "visit-form";
        }
        try {
            visitService.book(propertyId, clientId, start, end, blankToNull(notes), currentUser(model));
        } catch (VisitConflictException | PropertyUnavailableException | IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            prepareForm(model, propertyId, clientId, start, end, notes);
            return "visit-form";
        }
        redirectAttributes.addFlashAttribute("message", "Visit booked.");
        return "redirect:/visits";
    }

    @PostMapping("/{id}/reschedule")
    public String reschedule(@PathVariable Long id,
                             @RequestParam(required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
                             @RequestParam(required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        try {
            visitService.reschedule(id, start, end, currentUser(model));
            redirectAttributes.addFlashAttribute("message", "Visit rescheduled.");
        } catch (VisitConflictException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/visits";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            visitService.cancel(id, currentUser(model));
            redirectAttributes.addFlashAttribute("message", "Visit cancelled.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/visits";
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            visitService.complete(id, currentUser(model));
            redirectAttributes.addFlashAttribute("message", "Visit marked as completed.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/visits";
    }

    private void prepareForm(Model model, Long propertyId, Long clientId,
                             LocalDateTime start, LocalDateTime end, String notes) {
        User user = currentUser(model);
        model.addAttribute("properties", visitService.bookableProperties(user));
        model.addAttribute("clients", clientService.findVisible(user));
        model.addAttribute("selectedPropertyId", propertyId);
        model.addAttribute("selectedClientId", clientId);
        model.addAttribute("start", start == null ? null : start.format(INPUT_FORMAT));
        model.addAttribute("end", end == null ? null : end.format(INPUT_FORMAT));
        model.addAttribute("notes", notes);
        model.addAttribute("minStart", LocalDateTime.now().format(INPUT_FORMAT));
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