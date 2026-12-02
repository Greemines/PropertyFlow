package com.propertyflow.propertyflow.repository;

import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findAllByOrderByCreatedAtDesc();

    List<Property> findByAgentOrderByCreatedAtDesc(User agent);
}