package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.service.DealService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/deals")
public class AdminDealController {

    private final DealService dealService;

    public AdminDealController(DealService dealService) {
        this.dealService = dealService;
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            dealService.approve(id);
            redirectAttributes.addFlashAttribute("message", "Deal approved and property marked as sold");
        } catch (IllegalStateException | PropertyUnavailableException | ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/deals";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            dealService.reject(id);
            redirectAttributes.addFlashAttribute("message", "Deal rejected and property is available again");
        } catch (IllegalStateException | PropertyUnavailableException | ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/deals";
    }
}