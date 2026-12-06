package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.exception.VisitConflictException;
import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.model.Visit;
import com.propertyflow.propertyflow.service.ClientService;
import com.propertyflow.propertyflow.service.MatchingService;
import com.propertyflow.propertyflow.service.VisitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
public class ApiController {

    private final ClientService clientService;
    private final MatchingService matchingService;
    private final VisitService visitService;

    public ApiController(ClientService clientService, MatchingService matchingService, VisitService visitService) {
        this.clientService = clientService;
        this.matchingService = matchingService;
        this.visitService = visitService;
    }

    @GetMapping("/api/clients/{id}/matches")
    public List<MatchView> matches(@PathVariable Long id, Model model) {
        User actor = (User) model.getAttribute("currentUser");
        Client client = clientService.findById(id, actor);
        return matchingService.matchesFor(client, actor).stream()
                .map(m -> new MatchView(
                        m.getProperty().getId(),
                        m.getProperty().getTitle(),
                        m.getProperty().getType().name(),
                        m.getProperty().getCity(),
                        m.getProperty().getPrice(),
                        m.getProperty().getAreaSqft(),
                        m.getScore(),
                        m.getDistanceKm()))
                .toList();
    }

    @PostMapping("/api/visits")
    @ResponseStatus(HttpStatus.CREATED)
    public VisitView book(@RequestBody VisitRequest request, Model model) {
        User actor = (User) model.getAttribute("currentUser");
        Visit visit = visitService.book(request.propertyId(), request.clientId(),
                request.start(), request.end(), request.notes(), actor);
        return new VisitView(
                visit.getId(),
                visit.getProperty().getTitle(),
                visit.getClient().getFullName(),
                visit.getStartTime(),
                visit.getEndTime(),
                visit.getStatus().name());
    }

    @ExceptionHandler({VisitConflictException.class, PropertyUnavailableException.class})
    public ResponseEntity<ApiError> conflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiError(ex.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiError(ex.getMessage()));
    }

    public record MatchView(Long propertyId, String title, String type, String city, long price,
                            Double areaSqft, int score, Double distanceKm) {
    }

    public record VisitRequest(Long propertyId, Long clientId, LocalDateTime start,
                               LocalDateTime end, String notes) {
    }

    public record VisitView(Long id, String property, String client, LocalDateTime start,
                            LocalDateTime end, String status) {
    }

    public record ApiError(String error) {
    }
}