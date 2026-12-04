package com.propertyflow.propertyflow.repository;

import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.Lead;
import com.propertyflow.propertyflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    List<Lead> findAllByOrderByCreatedAtDesc();

    List<Lead> findByClientAgentOrderByCreatedAtDesc(User agent);

    Optional<Lead> findFirstByClientOrderByCreatedAtDesc(Client client);
}