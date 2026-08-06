package com.training.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.training.model.Scenario;

@Repository
public interface ScenarioRepository extends JpaRepository<Scenario, Integer> {
}
