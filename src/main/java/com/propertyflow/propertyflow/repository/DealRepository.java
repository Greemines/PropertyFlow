package com.propertyflow.propertyflow.repository;

import com.propertyflow.propertyflow.model.Deal;
import com.propertyflow.propertyflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DealRepository extends JpaRepository<Deal, Long> {

    List<Deal> findAllByOrderByCreatedAtDesc();

    List<Deal> findByAgentOrderByCreatedAtDesc(User agent);
}