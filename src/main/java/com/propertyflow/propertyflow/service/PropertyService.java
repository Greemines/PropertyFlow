package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.exception.ResourceNotFoundException;
import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.PropertyStatus;
import com.propertyflow.propertyflow.model.PropertyType;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.PropertyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;

    public PropertyService(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    @Transactional
    public Property create(Property property, User agent) {
        property.setAgent(agent);
        property.validate();
        return propertyRepository.save(property);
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

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}