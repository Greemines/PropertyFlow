package com.propertyflow.propertyflow.model;

import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "properties")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "category", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
public abstract class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PropertyType type;

    @Column(nullable = false)
    private String city;

    private String sector;

    private String address;

    @Column(nullable = false)
    private Long price;

    @Column(nullable = false)
    private Double areaSqft;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Setter(AccessLevel.NONE)
    private PropertyStatus status = PropertyStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id")
    private User agent;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public abstract void validate();

    public abstract double commissionRate(CommissionRates rates);

    protected void validateBase() {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (type == null) {
            throw new IllegalArgumentException("Property type is required");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City is required");
        }
        if (price == null || price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        if (areaSqft == null || areaSqft <= 0) {
            throw new IllegalArgumentException("Area must be greater than zero");
        }
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Please choose a location on the map");
        }
    }

    public boolean isAvailable() {
        return status == PropertyStatus.AVAILABLE;
    }

    public void reserve() {
        if (status != PropertyStatus.AVAILABLE) {
            throw new PropertyUnavailableException("Property is " + status.name().toLowerCase() + " and cannot be reserved");
        }
        status = PropertyStatus.RESERVED;
    }

    public void markSold() {
        if (status != PropertyStatus.RESERVED) {
            throw new PropertyUnavailableException("Only a reserved property can be sold");
        }
        status = PropertyStatus.SOLD;
    }

    public void release() {
        if (status != PropertyStatus.RESERVED) {
            throw new PropertyUnavailableException("Only a reserved property can be released");
        }
        status = PropertyStatus.AVAILABLE;
    }

    public void archive() {
        if (status == PropertyStatus.RESERVED) {
            throw new PropertyUnavailableException("A reserved property cannot be archived");
        }
        status = PropertyStatus.ARCHIVED;
    }
}