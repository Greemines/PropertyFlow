package com.propertyflow.propertyflow.model;

import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "visits", indexes = @Index(name = "idx_visit_agent_start", columnList = "agent_id, start_time"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id")
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id")
    private User agent;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VisitStatus status = VisitStatus.SCHEDULED;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Visit(Property property, Client client, User agent,
                 LocalDateTime startTime, LocalDateTime endTime, String notes) {
        if (property == null || client == null || agent == null) {
            throw new IllegalArgumentException("Property, client and agent are required.");
        }
        if (!property.isAvailable()) {
            throw new PropertyUnavailableException(
                    "Property is " + property.getStatus().name().toLowerCase() + " and cannot be booked for a visit");
        }
        validateSlot(startTime, endTime);
        this.property = property;
        this.client = client;
        this.agent = agent;
        this.startTime = startTime;
        this.endTime = endTime;
        this.notes = notes;
    }

    public void reschedule(LocalDateTime newStart, LocalDateTime newEnd) {
        requireScheduled("rescheduled");
        validateSlot(newStart, newEnd);
        this.startTime = newStart;
        this.endTime = newEnd;
    }

    public void cancel() {
        requireScheduled("cancelled");
        this.status = VisitStatus.CANCELLED;
    }

    public void complete() {
        requireScheduled("completed");
        this.status = VisitStatus.COMPLETED;
    }

    public boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
        return startTime.isBefore(otherEnd) && endTime.isAfter(otherStart);
    }

    public boolean isUpcoming() {
        return status == VisitStatus.SCHEDULED && startTime.isAfter(LocalDateTime.now());
    }

    public long getDurationMinutes() {
        return Duration.between(startTime, endTime).toMinutes();
    }

    public String getDirectionsUrl() {
        return "https://www.google.com/maps/dir/?api=1&destination="
                + property.getLatitude() + "," + property.getLongitude();
    }

    private void requireScheduled(String action) {
        if (status != VisitStatus.SCHEDULED) {
            throw new IllegalArgumentException("Only a scheduled visit can be " + action + ".");
        }
    }

    private static void validateSlot(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Choose a start and an end time.");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("The visit must end after it starts.");
        }
        if (start.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("A visit cannot start in the past.");
        }
        if (Duration.between(start, end).toHours() >= 8) {
            throw new IllegalArgumentException("A visit cannot be longer than 8 hours.");
        }
    }
}