package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.service.ClientService;
import com.propertyflow.propertyflow.service.MatchingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class MatchController {

    private final ClientService clientService;
    private final MatchingService matchingService;

    public MatchController(ClientService clientService, MatchingService matchingService) {
        this.clientService = clientService;
        this.matchingService = matchingService;
    }

    @GetMapping("/clients/{id}/matches")
    public String matches(@PathVariable Long id, Model model) {
        User actor = (User) model.getAttribute("currentUser");
        Client client = clientService.findById(id, actor);
        model.addAttribute("client", client);
        model.addAttribute("matches", matchingService.matchesFor(client, actor));
        return "matches";
    }
}