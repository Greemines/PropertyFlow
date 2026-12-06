package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.NotificationType;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.PropertyStatus;
import com.propertyflow.propertyflow.model.PropertyType;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.ClientRepository;
import com.propertyflow.propertyflow.repository.PropertyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final ClientRepository clientRepository;
    private final MatchingService matchingService;
    private final NotificationService notificationService;

    public PropertyService(PropertyRepository propertyRepository,
                           ClientRepository clientRepository,
                           MatchingService matchingService,
                           NotificationService notificationService) {
        this.propertyRepository = propertyRepository;
        this.clientRepository = clientRepository;
        this.matchingService = matchingService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Property create(Property property, User agent) {
        property.setAgent(agent);
        property.validate();
        Property saved = propertyRepository.save(property);
        alertMatchingClients(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Property> findAll() {
        return propertyRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Property> search(String keyword, PropertyType type, PropertyStatus status,
                                 Long minPrice, Long maxPrice) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        return propertyRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(p -> q.isEmpty() || contains(p.getTitle(), q) || contains(p.getCity(), q) || contains(p.getSector(), q))
                .filter(p -> type == null || p.getType() == type)
                .filter(p -> status == null ? p.getStatus() != PropertyStatus.ARCHIVED : p.getStatus() == status)
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Property> findByAgent(User agent) {
        return propertyRepository.findByAgentOrderByCreatedAtDesc(agent);
    }

    @Transactional(readOnly = true)
    public Property findById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));
    }

    @Transactional
    public Property update(Long id, Property changes) {
        Property existing = findById(id);
        existing.setTitle(changes.getTitle());
        existing.setDescription(changes.getDescription());
        existing.setCity(changes.getCity());
        existing.setSector(changes.getSector());
        existing.setAddress(changes.getAddress());
        existing.setPrice(changes.getPrice());
        existing.setAreaSqft(changes.getAreaSqft());
        existing.setLatitude(changes.getLatitude());
        existing.setLongitude(changes.getLongitude());
        existing.validate();
        return propertyRepository.save(existing);
    }

    @Transactional
    public Property reserve(Long id) {
        Property property = findById(id);
        property.reserve();
        return propertyRepository.save(property);
    }

    @Transactional
    public Property release(Long id) {
        Property property = findById(id);
        property.release();
        return propertyRepository.save(property);
    }

    @Transactional
    public Property markSold(Long id) {
        Property property = findById(id);
        property.markSold();
        return propertyRepository.save(property);
    }

    @Transactional
    public Property archive(Long id) {
        Property property = findById(id);
        property.archive();
        return propertyRepository.save(property);
    }

    private void alertMatchingClients(Property property) {
        Long propertyAgentId = property.getAgent().getId();
        List<Client> clients = clientRepository.findAllByOrderByCreatedAtDesc();
        for (Client client : matchingService.clientsMatching(property, clients)) {
            User clientAgent = client.getAgent();
            boolean admin = clientAgent.getRole() == Role.ADMIN;
            boolean sameAgent = clientAgent.getId() != null && clientAgent.getId().equals(propertyAgentId);
            if (admin || sameAgent) {
                notificationService.publish(clientAgent, NotificationType.MATCH,
                        "New match: " + property.getTitle() + " fits " + client.getFullName(),
                        "/clients/" + client.getId() + "/matches");
            }
        }
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}