package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.exception.PropertyUnavailableException;
import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.CommercialProperty;
import com.propertyflow.propertyflow.model.Deal;
import com.propertyflow.propertyflow.model.DealStatus;
import com.propertyflow.propertyflow.model.Plot;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.PropertyStatus;
import com.propertyflow.propertyflow.model.ResidentialProperty;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.DealRepository;
import com.propertyflow.propertyflow.repository.PropertyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DealServiceTest {

    private DealRepository dealRepository;
    private PropertyRepository propertyRepository;
    private DealService service;
    private User agent;

    @BeforeEach
    void setUp() {
        dealRepository = mock(DealRepository.class);
        propertyRepository = mock(PropertyRepository.class);
        CommissionCalculator calculator = new CommissionCalculator(2.0, 2.5, 1.5, 50.0);
        service = new DealService(dealRepository, propertyRepository, calculator);
        agent = mock(User.class);
        when(dealRepository.save(any(Deal.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void stubProperty(Property property) {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));
    }

    @Test
    void createReservesTheProperty() {
        ResidentialProperty property = new ResidentialProperty();
        stubProperty(property);

        Deal deal = service.create(1L, "Ali Khan", "03001234567", 10_000_000L, agent);

        assertEquals(PropertyStatus.RESERVED, property.getStatus());
        assertEquals(DealStatus.PENDING, deal.getStatus());
    }

    @Test
    void createFailsWhenThePropertyDoesNotExist() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.create(1L, "Ali Khan", "03001234567", 10_000_000L, agent));
    }

    @Test
    void createRefusesAPropertyThatIsNotAvailable() {
        ResidentialProperty property = new ResidentialProperty();
        property.reserve();
        stubProperty(property);

        assertThrows(PropertyUnavailableException.class,
                () -> service.create(1L, "Ali Khan", "03001234567", 10_000_000L, agent));

        verify(dealRepository, never()).save(any(Deal.class));
    }

    @Test
    void createRefusesASalePriceOfZero() {
        ResidentialProperty property = new ResidentialProperty();
        stubProperty(property);

        assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, "Ali Khan", "03001234567", 0L, agent));

        assertEquals(PropertyStatus.AVAILABLE, property.getStatus());
    }

    @Test
    void createRefusesABlankBuyerName() {
        ResidentialProperty property = new ResidentialProperty();
        stubProperty(property);

        assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, "  ", "03001234567", 10_000_000L, agent));

        assertEquals(PropertyStatus.AVAILABLE, property.getStatus());
    }

    @Test
    void residentialCommissionUsesTwoPercentAndSplitsEvenly() {
        ResidentialProperty property = new ResidentialProperty();
        stubProperty(property);

        Deal deal = service.create(1L, "Ali Khan", "03001234567", 10_000_000L, agent);

        assertEquals(200_000L, deal.getCommissionTotal());
        assertEquals(100_000L, deal.getAgentShare());
        assertEquals(100_000L, deal.getAgencyShare());
    }

    @Test
    void commercialCommissionUsesTwoAndAHalfPercent() {
        CommercialProperty property = new CommercialProperty();
        stubProperty(property);

        Deal deal = service.create(1L, "Ali Khan", "03001234567", 10_000_000L, agent);

        assertEquals(250_000L, deal.getCommissionTotal());
        assertEquals(125_000L, deal.getAgentShare());
        assertEquals(125_000L, deal.getAgencyShare());
    }

    @Test
    void plotCommissionUsesOneAndAHalfPercent() {
        Plot property = new Plot();
        stubProperty(property);

        Deal deal = service.create(1L, "Ali Khan", "03001234567", 10_000_000L, agent);

        assertEquals(150_000L, deal.getCommissionTotal());
        assertEquals(75_000L, deal.getAgentShare());
        assertEquals(75_000L, deal.getAgencyShare());
    }

    @Test
    void approveMarksThePropertySold() {
        ResidentialProperty property = new ResidentialProperty();
        stubProperty(property);
        Deal deal = service.create(1L, "Ali Khan", "03001234567", 10_000_000L, agent);
        when(dealRepository.findById(5L)).thenReturn(Optional.of(deal));

        Deal approved = service.approve(5L);

        assertEquals(DealStatus.APPROVED, approved.getStatus());
        assertEquals(PropertyStatus.SOLD, property.getStatus());
    }

    @Test
    void rejectReturnsThePropertyToAvailable() {
        ResidentialProperty property = new ResidentialProperty();
        stubProperty(property);
        Deal deal = service.create(1L, "Ali Khan", "03001234567", 10_000_000L, agent);
        when(dealRepository.findById(5L)).thenReturn(Optional.of(deal));

        Deal rejected = service.reject(5L);

        assertEquals(DealStatus.REJECTED, rejected.getStatus());
        assertEquals(PropertyStatus.AVAILABLE, property.getStatus());
    }

    @Test
    void aDealCannotBeApprovedTwice() {
        ResidentialProperty property = new ResidentialProperty();
        stubProperty(property);
        Deal deal = service.create(1L, "Ali Khan", "03001234567", 10_000_000L, agent);
        when(dealRepository.findById(5L)).thenReturn(Optional.of(deal));
        service.approve(5L);

        assertThrows(IllegalStateException.class, () -> service.approve(5L));
    }

    @Test
    void approveFailsForAnUnknownDeal() {
        when(dealRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.approve(99L));
    }
}