package com.propertyflow.propertyflow.model;

import com.propertyflow.propertyflow.exception.InvalidLeadStageException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "leads")
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeadStage stage = LeadStage.NEW;

    private LocalDate followUpDate;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Lead() {
    }

    public Lead(Client client, LocalDate followUpDate, String notes) {
        if (client == null) {
            throw new IllegalArgumentException("A lead needs a client.");
        }
        this.client = client;
        this.notes = notes;
        scheduleFollowUp(followUpDate);
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void advanceTo(LeadStage target) {
        if (target == null) {
            throw new IllegalArgumentException("Choose a stage.");
        }
        if (!stage.canMoveTo(target)) {
            throw new InvalidLeadStageException(stage, target);
        }
        this.stage = target;
        if (target.isClosed()) {
            this.followUpDate = null;
        }
    }

    public void scheduleFollowUp(LocalDate date) {
        if (date != null && date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Follow-up date cannot be in the past.");
        }
        if (date != null && stage.isClosed()) {
            throw new IllegalArgumentException("A closed lead cannot have a follow-up.");
        }
        this.followUpDate = date;
    }

    public boolean isOverdue() {
        return followUpDate != null
                && !stage.isClosed()
                && followUpDate.isBefore(LocalDate.now());
    }

    public boolean isDueToday() {
        return followUpDate != null
                && !stage.isClosed()
                && followUpDate.isEqual(LocalDate.now());
    }

    public User getAgent() {
        return client.getAgent();
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public LeadStage getStage() {
        return stage;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}