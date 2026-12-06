package com.propertyflow.propertyflow.repository;

import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findAllByOrderByCreatedAtDesc();

    List<Client> findByAgentOrderByCreatedAtDesc(User agent);
}