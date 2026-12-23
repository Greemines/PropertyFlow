package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.Deal;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.DealRepository;
import com.propertyflow.propertyflow.repository.PropertyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DealService {

    private final DealRepository dealRepository;
    private final PropertyRepository propertyRepository;
    private final CommissionCalculator commissionCalculator;

    @Autowired(required = false)
    private NotificationService notificationService;

    public DealService(DealRepository dealRepository,
                       PropertyRepository propertyRepository,
                       CommissionCalculator commissionCalculator) {
        this.dealRepository = dealRepository;
        this.propertyRepository = propertyRepository;
        this.commissionCalculator = commissionCalculator;
    }

    @Transactional
    public Deal create(Long propertyId, String buyerName, String buyerPhone, Long salePrice, User agent) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        Deal deal = new Deal();
        deal.setProperty(property);
        deal.setAgent(agent);
        deal.setBuyerName(buyerName);
        deal.setBuyerPhone(buyerPhone);
        deal.setSalePrice(salePrice);
        deal.setCommissionTotal(0L);
        deal.setAgentShare(0L);
        deal.setAgencyShare(0L);
        deal.validate();

        property.reserve();

        long total = commissionCalculator.totalFor(property, salePrice);
        deal.setCommissionTotal(total);
        deal.setAgentShare(commissionCalculator.agentShare(total));
        deal.setAgencyShare(commissionCalculator.agencyShare(total));

        propertyRepository.save(property);
        announce(property);
        return dealRepository.save(deal);
    }

    @Transactional(readOnly = true)
    public List<Deal> findAll() {
        return dealRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Deal> findByAgent(User agent) {
        return dealRepository.findByAgentOrderByCreatedAtDesc(agent);
    }

    @Transactional(readOnly = true)
    public Deal findById(Long id) {
        return dealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found"));
    }

    @Transactional
    public Deal approve(Long id) {
        Deal deal = findById(id);
        deal.approve();
        propertyRepository.save(deal.getProperty());
        announce(deal.getProperty());
        return dealRepository.save(deal);
    }

    @Transactional
    public Deal reject(Long id) {
        Deal deal = findById(id);
        deal.reject();
        propertyRepository.save(deal.getProperty());
        announce(deal.getProperty());
        return dealRepository.save(deal);
    }

    private void announce(Property property) {
        if (notificationService != null) {
            notificationService.broadcastPropertyStatus(property.getId(), property.getStatus().name());
        }
    }
}