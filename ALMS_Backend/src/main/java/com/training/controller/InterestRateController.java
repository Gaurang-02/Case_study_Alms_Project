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

import com.training.model.InterestRate;
import com.training.config.SessionEmployee;
import com.training.repository.InterestRateRepository;
import com.training.exception.DuplicateResourceException;
import com.training.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/interest-rates")
public class InterestRateController {

    private final InterestRateRepository interestRateRepository;
    private final SessionEmployee employee;

    public InterestRateController(InterestRateRepository interestRateRepository, SessionEmployee employee) {
        this.interestRateRepository = interestRateRepository;
        this.employee = employee;
    }

    @GetMapping
    public ResponseEntity<List<InterestRate>> getAllInterestRates() {
        return ResponseEntity.ok(interestRateRepository.findAll());
    }

    @GetMapping("/{rateId}")
    public ResponseEntity<InterestRate> getInterestRateById(@PathVariable int rateId) {
        return interestRateRepository.findById(rateId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Interest rate " + rateId + " was not found."));
    }

    @PostMapping
    public ResponseEntity<InterestRate> createInterestRate(@RequestBody InterestRate interestRate, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        if (interestRateRepository.existsById(interestRate.getRateId())) {
            throw new DuplicateResourceException("Interest rate " + interestRate.getRateId() + " already exists.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(interestRateRepository.save(interestRate));
    }

    @PutMapping("/{rateId}")
    public ResponseEntity<InterestRate> updateInterestRate(@PathVariable int rateId,
            @RequestBody InterestRate interestRate, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        if (!interestRateRepository.existsById(rateId)) {
            throw new ResourceNotFoundException("Interest rate " + rateId + " was not found.");
        }
        interestRate.setRateId(rateId);
        return ResponseEntity.ok(interestRateRepository.save(interestRate));
    }

    @DeleteMapping("/{rateId}")
    public ResponseEntity<Void> deleteInterestRate(@PathVariable int rateId, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        if (!interestRateRepository.existsById(rateId)) {
            throw new ResourceNotFoundException("Interest rate " + rateId + " was not found.");
        }
        interestRateRepository.deleteById(rateId);
        return ResponseEntity.noContent().build();
    }
}
