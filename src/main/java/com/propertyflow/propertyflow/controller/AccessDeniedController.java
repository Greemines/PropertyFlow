package com.propertyflow.propertyflow.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class AccessDeniedController {

    @GetMapping("/access-denied")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String show(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("heading", "Access denied");
        model.addAttribute("message", "You do not have permission to open this page. Admin pages are only available to the agency admin.");
        return "error-page";
    }
}