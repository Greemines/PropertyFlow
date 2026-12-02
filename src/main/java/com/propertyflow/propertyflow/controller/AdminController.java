package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("agents", userService.findAgents());
        return "admin-users";
    }

    @PostMapping("/{id}/activate")
    public String activate(@PathVariable Long id) {
        userService.setActive(id, true);
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id) {
        userService.setActive(id, false);
        return "redirect:/admin/users";
    }
}