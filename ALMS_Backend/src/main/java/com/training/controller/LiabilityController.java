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
import com.training.dto.LiabilityRequest;
import com.training.exception.DuplicateResourceException;
import com.training.exception.ResourceNotFoundException;
import com.training.model.Liability;
import com.training.repository.LiabilityRepository;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/liabilities")
public class LiabilityController {
    private static final Object CREATE_LOCK = new Object();
    private final LiabilityRepository repo;
    private final PositionCrudService service;
    private final SessionEmployee employee;

    public LiabilityController(LiabilityRepository repo, PositionCrudService service, SessionEmployee employee) {
        this.repo = repo;
        this.service = service;
        this.employee = employee;
    }

    @GetMapping
    public List<Liability> all(HttpSession session) {
        employee.require(session);
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Liability one(@PathVariable int id, HttpSession session) {
        employee.require(session);
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Liability not found."));
    }

    @PostMapping
    public ResponseEntity<Liability> create(@RequestBody LiabilityRequest request, HttpSession session) {
        employee.requireAnyRole(session, "ALM_ANALYST", "RISK_MANAGER", "ADMIN");
        synchronized (CREATE_LOCK) {
            int id = request.liabilityId() != null ? request.liabilityId()
                    : repo.findAll().stream().mapToInt(Liability::getLiabilityId).max().orElse(0) + 1;
            if (repo.existsById(id)) throw new DuplicateResourceException("Liability already exists.");
            return ResponseEntity.status(HttpStatus.CREATED).body(service.saveLiability(id, request));
        }
    }

    @PutMapping("/{id}")
    public Liability update(@PathVariable int id, @RequestBody LiabilityRequest request, HttpSession session) {
        employee.requireAnyRole(session, "ALM_ANALYST", "RISK_MANAGER", "ADMIN");
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Liability not found.");
        return service.saveLiability(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id, HttpSession session) {
        employee.requireAnyRole(session, "ALM_ANALYST", "RISK_MANAGER", "ADMIN");
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Liability not found.");
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
