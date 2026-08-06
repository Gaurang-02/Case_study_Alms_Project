package com.training.dto;
import java.time.LocalDate;
public record LiabilityRequest(Integer liabilityId, Long accountNo, Integer rateId, String liabilityName, double amount, double interestRate, LocalDate maturityDate, String currency, String type) {}
