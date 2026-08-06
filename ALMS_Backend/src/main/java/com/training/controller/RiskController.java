package com.training.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.training.dao.AlmService;
import com.training.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/risk")
public class RiskController {

    private final AlmService almService;

    public RiskController(AlmService almService) {
        this.almService = almService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(almService.getDashboard());
    }

    @GetMapping("/interest-rate")
    public ResponseEntity<Map<String, Object>> getInterestRateRisk(
            @RequestParam(defaultValue = "1.0") double shock) {
        return ResponseEntity.ok(almService.getInterestRateRisk(shock));
    }

    @GetMapping("/liquidity")
    public ResponseEntity<Map<String, Object>> getLiquidityRisk() {
        return ResponseEntity.ok(almService.getLiquidityRisk());
    }

    @GetMapping("/credit")
    public ResponseEntity<Map<String, Object>> getCreditRisk() {
        return ResponseEntity.ok(almService.getCreditRisk());
    }

    @GetMapping("/data-quality")
    public ResponseEntity<Map<String, Object>> getDataQualityReport() {
        return ResponseEntity.ok(almService.getDataQualityReport());
    }

    @GetMapping("/scenarios/{scenarioId}")
    public ResponseEntity<Map<String, Object>> runScenario(@PathVariable int scenarioId) {
        return almService.getScenarioAnalysis(scenarioId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Scenario " + scenarioId + " was not found."));
    }
}
