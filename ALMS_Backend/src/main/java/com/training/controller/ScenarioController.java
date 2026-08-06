package com.training.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.training.config.SessionEmployee;
import com.training.dao.PositionCrudService;
import com.training.dto.ScenarioRequest;
import com.training.exception.DuplicateResourceException;
import com.training.exception.ResourceNotFoundException;
import com.training.model.Scenario;
import com.training.model.User;
import com.training.repository.ScenarioRepository;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/scenarios")
public class ScenarioController {
    private static final Object CREATE_LOCK = new Object();

    private final ScenarioRepository repo;
    private final PositionCrudService service;
    private final SessionEmployee employee;

    public ScenarioController(ScenarioRepository repo, PositionCrudService service, SessionEmployee employee) {
        this.repo = repo;
        this.service = service;
        this.employee = employee;
    }

    @GetMapping
    public List<Scenario> all(HttpSession session) {
        employee.require(session);
        return repo.findAll();
    }

    @PostMapping
    public ResponseEntity<Scenario> create(@RequestBody ScenarioRequest request, HttpSession session) {
        User creator = employee.requireAnyRole(session, "ALM_ANALYST", "RISK_MANAGER", "ADMIN");
        synchronized (CREATE_LOCK) {
            int id = request.scenarioId() != null ? request.scenarioId()
                    : repo.findAll().stream().mapToInt(Scenario::getScenarioId).max().orElse(0) + 1;
            if (repo.existsById(id)) throw new DuplicateResourceException("Scenario already exists.");
            return ResponseEntity.status(HttpStatus.CREATED).body(service.saveScenario(id, request, creator));
        }
    }

    @PutMapping("/{id}")
    public Scenario update(@PathVariable int id, @RequestBody ScenarioRequest request, HttpSession session) {
        Scenario existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scenario not found."));
        employee.requireOwnerOrAdmin(session, existing.getCreatedBy());
        return service.saveScenario(id, request, existing.getCreatedBy());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id, HttpSession session) {
        Scenario existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scenario not found."));
        employee.requireOwnerOrAdmin(session, existing.getCreatedBy());
        repo.delete(existing);
        return ResponseEntity.noContent().build();
    }
}
