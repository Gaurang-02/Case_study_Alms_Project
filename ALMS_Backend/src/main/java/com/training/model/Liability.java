package com.training.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="Liability")
public class Liability {
	
	@Id
    private int liabilityId;

    @ManyToOne
    @JoinColumn(name = "account_no", nullable = false)
    private Account account;

    @ManyToOne
    @JoinColumn(name = "rate_id", nullable = false)
    private InterestRate interestRateDefinition;

    private String liabilityName;
    private double amount;
    private double interestRate;
    private LocalDate maturityDate;
    private String currency;
    private String type;

    public Liability() {
    }

    public Liability(int liabilityId, Account account, InterestRate interestRateDefinition,
                     String liabilityName, double amount, double interestRate,
                     LocalDate maturityDate, String currency, String type) {
        this.liabilityId = liabilityId;
        this.account = account;
        this.interestRateDefinition = interestRateDefinition;
        this.liabilityName = liabilityName;
        this.amount = amount;
        this.interestRate = interestRate;
        this.maturityDate = maturityDate;
        this.currency = currency;
        this.type = type;
    }

    public int getLiabilityId() { return liabilityId; }
    public void setLiabilityId(int liabilityId) { this.liabilityId = liabilityId; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public InterestRate getInterestRateDefinition() { return interestRateDefinition; }
    public void setInterestRateDefinition(InterestRate interestRateDefinition) {
        this.interestRateDefinition = interestRateDefinition;
    }

    public String getLiabilityName() { return liabilityName; }
    public void setLiabilityName(String liabilityName) { this.liabilityName = liabilityName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public double getInterestRate() { return interestRate; }
    public void setInterestRate(double interestRate) { this.interestRate = interestRate; }

    public LocalDate getMaturityDate() { return maturityDate; }
    public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() {
        return "Liability{" +
                "liabilityId=" + liabilityId +
                ", liabilityName='" + liabilityName + 
                ", amount=" + amount +
                ", interestRate=" + interestRate +
                ", maturityDate=" + maturityDate +
                ", currency='" + currency + 
                ", type='" + type + 
                '}';
    }
}
