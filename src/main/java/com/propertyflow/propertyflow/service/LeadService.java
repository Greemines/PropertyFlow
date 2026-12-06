package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.Lead;
import com.propertyflow.propertyflow.model.LeadStage;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.LeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class LeadService {

    private final LeadRepository leadRepository;
    private final ClientService clientService;

    public LeadService(LeadRepository leadRepository, ClientService clientService) {
        this.leadRepository = leadRepository;
        this.clientService = clientService;
    }

    @Transactional(readOnly = true)
    public List<Lead> findVisible(User actor) {
        if (isAdmin(actor)) {
            return leadRepository.findAllByOrderByCreatedAtDesc();
        }
        return leadRepository.findByClientAgentOrderByCreatedAtDesc(actor);
    }

    @Transactional(readOnly = true)
    public List<Lead> findOverdue(User actor) {
        return findVisible(actor).stream()
                .filter(Lead::isOverdue)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<LeadStage, Long> countByStage(User actor) {
        Map<LeadStage, Long> counts = new EnumMap<>(LeadStage.class);
        for (LeadStage stage : LeadStage.values()) {
            counts.put(stage, 0L);
        }
        for (Lead lead : findVisible(actor)) {
            counts.merge(lead.getStage(), 1L, Long::sum);
        }
        return counts;
    }

    @Transactional(readOnly = true)
    public Lead findById(Long id, User actor) {
        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
        clientService.assertAccess(lead.getClient(), actor);
        return lead;
    }

    @Transactional
    public Lead create(Long clientId, LocalDate followUpDate, String notes, User actor) {
        Client client = clientService.findById(clientId, actor);
        Lead lead = new Lead(client, followUpDate, notes);
        return leadRepository.save(lead);
    }

    @Transactional
    public Lead advance(Long id, LeadStage target, User actor) {
        Lead lead = findById(id, actor);
        lead.advanceTo(target);
        return leadRepository.save(lead);
    }

    @Transactional
    public Lead reschedule(Long id, LocalDate date, User actor) {
        Lead lead = findById(id, actor);
        lead.scheduleFollowUp(date);
        return leadRepository.save(lead);
    }

    private boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }
}