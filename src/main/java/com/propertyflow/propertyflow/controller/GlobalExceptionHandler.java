package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        return render(model, 404, "Record not found",
                "The record you are looking for does not exist or was removed.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUnknownPage(NoResourceFoundException ex, Model model) {
        return render(model, 404, "Page not found",
                "This address does not exist in PropertyFlow. Check the link or go back to the dashboard.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        return render(model, 403, "Access denied",
                "You do not have permission to open this record. Agents can only see their own clients, leads, visits and properties.");
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleDatabase(DataAccessException ex, Model model) {
        log.error("Database error", ex);
        return render(model, 500, "Database problem",
                "Something went wrong while reading or saving data. Please try again in a moment.");
    }

    private String render(Model model, int status, String heading, String message) {
        model.addAttribute("status", status);
        model.addAttribute("heading", heading);
        model.addAttribute("message", message);
        return "error-page";
    }
}