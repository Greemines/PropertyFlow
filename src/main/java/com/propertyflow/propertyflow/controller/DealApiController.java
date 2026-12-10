package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.Deal;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.service.DealService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DealApiController {

    private final DealService dealService;

    public DealApiController(DealService dealService) {
        this.dealService = dealService;
    }

    @PatchMapping("/api/deals/{id}/approve")
    public DealView approve(@PathVariable Long id, Model model) {
        User actor = (User) model.getAttribute("currentUser");
        if (actor == null || actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only an admin can approve a deal");
        }
        Deal deal = dealService.approve(id);
        return new DealView(
                deal.getId(),
                deal.getProperty().getTitle(),
                deal.getBuyerName(),
                deal.getSalePrice(),
                deal.getCommissionTotal(),
                deal.getAgentShare(),
                deal.getAgencyShare(),
                deal.getStatus().name(),
                deal.getProperty().getStatus().name());
    }

    @ExceptionHandler({IllegalStateException.class, PropertyUnavailableException.class})
    public ResponseEntity<ApiError> conflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(ex.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiError(ex.getMessage()));
    }

    public record DealView(Long id, String property, String buyer, long salePrice, long commission,
                           long agentShare, long agencyShare, String status, String propertyStatus) {
    }

    public record ApiError(String error) {
    }
}