package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.dto.ClientForm;
import com.propertyflow.propertyflow.model.AreaUnit;
import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.PropertyType;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.service.AreaConverter;
import com.propertyflow.propertyflow.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;
    private final AreaConverter areaConverter;

    public ClientController(ClientService clientService, AreaConverter areaConverter) {
        this.clientService = clientService;
        this.areaConverter = areaConverter;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("clients", clientService.findVisible(currentUser(model)));
        return "clients";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        prepareForm(model, new ClientForm(), "/clients/new", "Add client");
        return "client-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") ClientForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            prepareForm(model, form, "/clients/new", "Add client");
            return "client-form";
        }
        try {
            clientService.create(toClient(form), currentUser(model));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            prepareForm(model, form, "/clients/new", "Add client");
            return "client-form";
        }
        redirectAttributes.addFlashAttribute("message", "Client saved.");
        return "redirect:/clients";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Client client = clientService.findById(id, currentUser(model));
        prepareForm(model, ClientForm.from(client), "/clients/" + id + "/edit", "Edit client");
        return "client-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") ClientForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        String action = "/clients/" + id + "/edit";
        if (result.hasErrors()) {
            prepareForm(model, form, action, "Edit client");
            return "client-form";
        }
        try {
            clientService.update(id, toClient(form), currentUser(model));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            prepareForm(model, form, action, "Edit client");
            return "client-form";
        }
        redirectAttributes.addFlashAttribute("message", "Client updated.");
        return "redirect:/clients";
    }

    private Client toClient(ClientForm form) {
        Client client = new Client(
                form.getFullName().trim(),
                form.getPhone().trim(),
                blankToNull(form.getEmail()),
                form.getBudget(),
                null);
        client.setPreferredType(form.getPreferredType());
        client.setPreferredCity(blankToNull(form.getPreferredCity()));
        if (form.getMinArea() != null) {
            AreaUnit unit = form.getAreaUnit() == null ? AreaUnit.SQFT : form.getAreaUnit();
            client.setMinAreaSqft(areaConverter.toSqft(form.getMinArea(), unit));
        }
        client.setPreferredLatitude(form.getPreferredLatitude());
        client.setPreferredLongitude(form.getPreferredLongitude());
        client.setRadiusKm(form.getRadiusKm());
        client.setNotes(blankToNull(form.getNotes()));
        return client;
    }

    private void prepareForm(Model model, ClientForm form, String action, String title) {
        model.addAttribute("form", form);
        model.addAttribute("types", PropertyType.values());
        model.addAttribute("units", AreaUnit.values());
        model.addAttribute("formAction", action);
        model.addAttribute("formTitle", title);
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