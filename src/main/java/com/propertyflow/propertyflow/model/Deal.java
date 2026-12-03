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
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "deals")
@Getter
@Setter
@NoArgsConstructor
public class Deal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id")
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id")
    private User agent;

    @Column(nullable = false)
    private String buyerName;

    private String buyerPhone;

    @Column(nullable = false)
    private Long salePrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Setter(AccessLevel.NONE)
    private DealStatus status = DealStatus.PENDING;

    @Column(nullable = false)
    private Long commissionTotal;

    @Column(nullable = false)
    private Long agentShare;

    @Column(nullable = false)
    private Long agencyShare;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime decidedAt;

    public void validate() {
        if (buyerName == null || buyerName.isBlank()) {
            throw new IllegalArgumentException("Buyer name is required");
        }
        if (salePrice == null || salePrice <= 0) {
            throw new IllegalArgumentException("Sale price must be greater than zero");
        }
    }

    public void approve() {
        requirePending();
        property.markSold();
        status = DealStatus.APPROVED;
        decidedAt = LocalDateTime.now();
    }

    public void reject() {
        requirePending();
        property.release();
        status = DealStatus.REJECTED;
        decidedAt = LocalDateTime.now();
    }

    private void requirePending() {
        if (status != DealStatus.PENDING) {
            throw new IllegalStateException("Deal is already " + status.name().toLowerCase());
        }
    }
}