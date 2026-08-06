package com.training.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.training.dao.AlmRiskService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final AlmRiskService almRiskService;

    public DashboardController(AlmRiskService almRiskService) {
        this.almRiskService = almRiskService;
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> summary() {
        return ResponseEntity.ok(almRiskService.getDashboard());
    }
}
