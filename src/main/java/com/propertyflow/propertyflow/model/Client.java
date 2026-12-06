package com.propertyflow.propertyflow.model;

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
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String phone;

    private String email;

    @Column(nullable = false)
    private long budget;

    @Enumerated(EnumType.STRING)
    private PropertyType preferredType;

    private String preferredCity;

    private Double minAreaSqft;

    private Double preferredLatitude;

    private Double preferredLongitude;

    private Double radiusKm;

    @Column(length = 1000)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id")
    private User agent;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Client() {
    }

    public Client(String fullName, String phone, String email, long budget, User agent) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.budget = budget;
        this.agent = agent;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public void validate() {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Client name is required.");
        }
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Client phone is required.");
        }
        if (budget <= 0) {
            throw new IllegalArgumentException("Budget must be greater than zero.");
        }
        if (minAreaSqft != null && minAreaSqft < 0) {
            throw new IllegalArgumentException("Minimum area cannot be negative.");
        }
        if (radiusKm != null) {
            if (radiusKm <= 0) {
                throw new IllegalArgumentException("Radius must be greater than zero.");
            }
            if (preferredLatitude == null || preferredLongitude == null) {
                throw new IllegalArgumentException("Choose a preferred spot on the map to use a radius.");
            }
        }
    }

    public boolean hasPreferredSpot() {
        return preferredLatitude != null && preferredLongitude != null;
    }

    public boolean hasRadius() {
        return hasPreferredSpot() && radiusKm != null;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public long getBudget() {
        return budget;
    }

    public void setBudget(long budget) {
        this.budget = budget;
    }

    public PropertyType getPreferredType() {
        return preferredType;
    }

    public void setPreferredType(PropertyType preferredType) {
        this.preferredType = preferredType;
    }

    public String getPreferredCity() {
        return preferredCity;
    }

    public void setPreferredCity(String preferredCity) {
        this.preferredCity = preferredCity;
    }

    public Double getMinAreaSqft() {
        return minAreaSqft;
    }

    public void setMinAreaSqft(Double minAreaSqft) {
        this.minAreaSqft = minAreaSqft;
    }

    public Double getPreferredLatitude() {
        return preferredLatitude;
    }

    public void setPreferredLatitude(Double preferredLatitude) {
        this.preferredLatitude = preferredLatitude;
    }

    public Double getPreferredLongitude() {
        return preferredLongitude;
    }

    public void setPreferredLongitude(Double preferredLongitude) {
        this.preferredLongitude = preferredLongitude;
    }

    public Double getRadiusKm() {
        return radiusKm;
    }

    public void setRadiusKm(Double radiusKm) {
        this.radiusKm = radiusKm;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public User getAgent() {
        return agent;
    }

    public void setAgent(User agent) {
        this.agent = agent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}