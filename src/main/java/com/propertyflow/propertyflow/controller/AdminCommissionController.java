package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.service.CommissionSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/commission")
@RequiredArgsConstructor
public class AdminCommissionController {

    private final CommissionSettingsService settingsService;

    @GetMapping
    public String show(Model model) {
        model.addAttribute("settings", settingsService.current());
        return "admin-commission";
    }

    @PostMapping
    public String save(@RequestParam double residentialRate,
                       @RequestParam double commercialRate,
                       @RequestParam double plotRate,
                       @RequestParam double agentSharePercent,
                       RedirectAttributes redirectAttributes) {
        try {
            settingsService.save(residentialRate, commercialRate, plotRate, agentSharePercent);
            redirectAttributes.addFlashAttribute("saved", "Commission settings saved");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/commission";
    }
}