package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.exception.VisitConflictException;
import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.LeadStage;
import com.propertyflow.propertyflow.model.NotificationType;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.model.Visit;
import com.propertyflow.propertyflow.repository.LeadRepository;
import com.propertyflow.propertyflow.repository.PropertyRepository;
import com.propertyflow.propertyflow.repository.VisitRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class VisitService {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private final VisitRepository visitRepository;
    private final PropertyRepository propertyRepository;
    private final LeadRepository leadRepository;
    private final ClientService clientService;
    private final NotificationService notificationService;

    public VisitService(VisitRepository visitRepository,
                        PropertyRepository propertyRepository,
                        LeadRepository leadRepository,
                        ClientService clientService,
                        NotificationService notificationService) {
        this.visitRepository = visitRepository;
        this.propertyRepository = propertyRepository;
        this.leadRepository = leadRepository;
        this.clientService = clientService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<Visit> findVisible(User actor) {
        if (isAdmin(actor)) {
            return visitRepository.findAllByOrderByStartTimeDesc();
        }
        return visitRepository.findByAgentOrderByStartTimeDesc(actor);
    }

    @Transactional(readOnly = true)
    public List<Visit> findUpcoming(User actor) {
        return findVisible(actor).stream()
                .filter(Visit::isUpcoming)
                .sorted((a, b) -> a.getStartTime().compareTo(b.getStartTime()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Visit findById(Long id, User actor) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Visit not found."));
        assertAccess(visit, actor);
        return visit;
    }

    @Transactional(readOnly = true)
    public List<Property> bookableProperties(User actor) {
        List<Property> properties = isAdmin(actor)
                ? propertyRepository.findAllByOrderByCreatedAtDesc()
                : propertyRepository.findByAgentOrderByCreatedAtDesc(actor);
        return properties.stream().filter(Property::isAvailable).toList();
    }

    @Transactional
    public Visit book(Long propertyId, Long clientId, LocalDateTime start, LocalDateTime end,
                      String notes, User actor) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found."));
        assertPropertyAccess(property, actor);
        Client client = clientService.findById(clientId, actor);

        Visit visit = new Visit(property, client, actor, start, end, notes);
        checkConflicts(actor, property, null, start, end);
        Visit saved = visitRepository.save(visit);

        leadRepository.findFirstByClientOrderByCreatedAtDesc(client).ifPresent(lead -> {
            if (lead.getStage() == LeadStage.CONTACTED) {
                lead.advanceTo(LeadStage.VISIT_SCHEDULED);
                leadRepository.save(lead);
            }
        });

        notifyParties(saved, "Visit booked");
        return saved;
    }

    @Transactional
    public Visit reschedule(Long id, LocalDateTime start, LocalDateTime end, User actor) {
        Visit visit = findById(id, actor);
        visit.reschedule(start, end);
        checkConflicts(visit.getAgent(), visit.getProperty(), visit.getId(), start, end);
        Visit saved = visitRepository.save(visit);
        notifyParties(saved, "Visit rescheduled");
        return saved;
    }

    @Transactional
    public Visit cancel(Long id, User actor) {
        Visit visit = findById(id, actor);
        visit.cancel();
        Visit saved = visitRepository.save(visit);
        notifyParties(saved, "Visit cancelled");
        return saved;
    }

    @Transactional
    public Visit complete(Long id, User actor) {
        Visit visit = findById(id, actor);
        visit.complete();
        return visitRepository.save(visit);
    }

    private void notifyParties(Visit visit, String prefix) {
        String text = prefix + ": " + visit.getProperty().getTitle()
                + " with " + visit.getClient().getFullName()
                + " on " + WHEN.format(visit.getStartTime());
        User agent = visit.getAgent();
        User owner = visit.getProperty().getAgent();
        notificationService.publish(agent, NotificationType.VISIT, text, "/visits");
        if (owner != null && owner.getId() != null && !owner.getId().equals(agent.getId())) {
            notificationService.publish(owner, NotificationType.VISIT, text, "/visits");
        }
    }

    private void checkConflicts(User agent, Property property, Long excludeId,
                                LocalDateTime start, LocalDateTime end) {
        List<Visit> agentClashes = visitRepository.findAgentConflicts(agent, excludeId, start, end);
        if (!agentClashes.isEmpty()) {
            Visit clash = agentClashes.get(0);
            throw new VisitConflictException("This agent", clash.getStartTime(), clash.getEndTime());
        }
        List<Visit> propertyClashes = visitRepository.findPropertyConflicts(property, excludeId, start, end);
        if (!propertyClashes.isEmpty()) {
            Visit clash = propertyClashes.get(0);
            throw new VisitConflictException("This property", clash.getStartTime(), clash.getEndTime());
        }
    }

    private void assertAccess(Visit visit, User actor) {
        if (isAdmin(actor)) {
            return;
        }
        Long ownerId = visit.getAgent().getId();
        if (ownerId == null || !ownerId.equals(actor.getId())) {
            throw new AccessDeniedException("You can only access your own visits.");
        }
    }

    private void assertPropertyAccess(Property property, User actor) {
        if (isAdmin(actor)) {
            return;
        }
        Long ownerId = property.getAgent().getId();
        if (ownerId == null || !ownerId.equals(actor.getId())) {
            throw new AccessDeniedException("You can only book visits on your own properties.");
        }
    }

    private boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }
}