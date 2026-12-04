package com.propertyflow.propertyflow.exception;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class VisitConflictException extends RuntimeException {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public VisitConflictException(String who, LocalDateTime start, LocalDateTime end) {
        super(who + " already has a visit on " + DAY.format(start)
                + " from " + TIME.format(start) + " to " + TIME.format(end) + ".");
    }
}