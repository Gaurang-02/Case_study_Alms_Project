package com.training.model;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="Asset")
public class Asset {
	
	@Id
    private int assetId;

    @ManyToOne
    @JoinColumn(name = "account_no", nullable = false)
    private Account account;

    @ManyToOne
    @JoinColumn(name = "rate_id", nullable = false)
    private InterestRate interestRateDefinition;

    private String assetName;
    private double principal;
    private double interestRate;
    private LocalDate maturityDate;
    private String currency;
    private String type;

    public Asset() {
    }

    public Asset(int assetId, Account account, InterestRate interestRateDefinition,
                 String assetName, double principal, double interestRate,
                 LocalDate maturityDate, String currency, String type) {
        this.assetId = assetId;
        this.account = account;
        this.interestRateDefinition = interestRateDefinition;
        this.assetName = assetName;
        this.principal = principal;
        this.interestRate = interestRate;
        this.maturityDate = maturityDate;
        this.currency = currency;
        this.type = type;
    }

    public int getAssetId() { return assetId; }
    public void setAssetId(int assetId) { this.assetId = assetId; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public InterestRate getInterestRateDefinition() { return interestRateDefinition; }
    public void setInterestRateDefinition(InterestRate interestRateDefinition) {
        this.interestRateDefinition = interestRateDefinition;
    }

    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }

    public double getPrincipal() { return principal; }
    public void setPrincipal(double principal) { this.principal = principal; }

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
		return "Asset [assetId=" + assetId + ", assetName=" + assetName + ", principal=" + principal + ", interestRate="
				+ interestRate + ", maturityDate=" + maturityDate + ", currency=" + currency + ", type=" + type + "]";
	}

  
}
