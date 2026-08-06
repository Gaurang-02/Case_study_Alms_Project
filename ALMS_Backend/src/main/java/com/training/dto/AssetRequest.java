package com.training.dto;
import java.time.LocalDate;
public record AssetRequest(Integer assetId, Long accountNo, Integer rateId, String assetName, double principal, double interestRate, LocalDate maturityDate, String currency, String type) {}
