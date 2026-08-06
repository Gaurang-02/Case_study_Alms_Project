package com.training.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="InterestRate")
public class InterestRate {
	@Id
    private int rateId;
    private String productType;
    private String rateType;
    private double baseRate;
    private int minScore;
    private int maxScore;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    public InterestRate() {
    }

    public InterestRate(int rateId, String productType, String rateType, double baseRate,
                        int minScore, int maxScore, LocalDate effectiveFrom, LocalDate effectiveTo) {
        this.rateId = rateId;
        this.productType = productType;
        this.rateType = rateType;
        this.baseRate = baseRate;
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
    }

    public int getRateId() { return rateId; }
    public void setRateId(int rateId) { this.rateId = rateId; }

    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; }

    public String getRateType() { return rateType; }
    public void setRateType(String rateType) { this.rateType = rateType; }

    public double getBaseRate() { return baseRate; }
    public void setBaseRate(double baseRate) { this.baseRate = baseRate; }

    public int getMinScore() { return minScore; }
    public void setMinScore(int minScore) { this.minScore = minScore; }

    public int getMaxScore() { return maxScore; }
    public void setMaxScore(int maxScore) { this.maxScore = maxScore; }

    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }

    public LocalDate getEffectiveTo() { return effectiveTo; }
    public void setEffectiveTo(LocalDate effectiveTo) { this.effectiveTo = effectiveTo; }

    @Override
    public String toString() {
        return "InterestRate{" +
                "rateId=" + rateId +
                ", productType='" + productType + 
                ", rateType='" + rateType + 
                ", baseRate=" + baseRate +
                ", minScore=" + minScore +
                ", maxScore=" + maxScore +
                ", effectiveFrom=" + effectiveFrom +
                ", effectiveTo=" + effectiveTo +
                '}';
    }
}
