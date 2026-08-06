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
import com.training.dto.AssetRequest;
import com.training.exception.DuplicateResourceException;
import com.training.exception.ResourceNotFoundException;
import com.training.model.Asset;
import com.training.repository.AssetRepository;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/assets")
public class AssetController {
    private static final Object CREATE_LOCK = new Object();
    private final AssetRepository repo;
    private final PositionCrudService service;
    private final SessionEmployee employee;

    public AssetController(AssetRepository repo, PositionCrudService service, SessionEmployee employee) {
        this.repo = repo;
        this.service = service;
        this.employee = employee;
    }

    @GetMapping
    public List<Asset> all(HttpSession session) {
        employee.require(session);
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Asset one(@PathVariable int id, HttpSession session) {
        employee.require(session);
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Asset not found."));
    }

    @PostMapping
    public ResponseEntity<Asset> create(@RequestBody AssetRequest request, HttpSession session) {
        employee.requireAnyRole(session, "ALM_ANALYST", "RISK_MANAGER", "ADMIN");
        synchronized (CREATE_LOCK) {
            int id = request.assetId() != null ? request.assetId()
                    : repo.findAll().stream().mapToInt(Asset::getAssetId).max().orElse(0) + 1;
            if (repo.existsById(id)) throw new DuplicateResourceException("Asset already exists.");
            return ResponseEntity.status(HttpStatus.CREATED).body(service.saveAsset(id, request));
        }
    }

    @PutMapping("/{id}")
    public Asset update(@PathVariable int id, @RequestBody AssetRequest request, HttpSession session) {
        employee.requireAnyRole(session, "ALM_ANALYST", "RISK_MANAGER", "ADMIN");
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Asset not found.");
        return service.saveAsset(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id, HttpSession session) {
        employee.requireAnyRole(session, "ALM_ANALYST", "RISK_MANAGER", "ADMIN");
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Asset not found.");
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
