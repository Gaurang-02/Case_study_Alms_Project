package com.training.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="Account")
public class Account {
	
	@Id
    private long accountNo;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private String accountType;
    private double balance;
    private String currency;
    private LocalDate openDate;
    private String status;

    public Account() {
    }

    public Account(long accountNo, Customer customer, String accountType, double balance,
                   String currency, LocalDate openDate, String status) {
        this.accountNo = accountNo;
        this.customer = customer;
        this.accountType = accountType;
        this.balance = balance;
        this.currency = currency;
        this.openDate = openDate;
        this.status = status;
    }

    public long getAccountNo() { return accountNo; }
    public void setAccountNo(long accountNo) { this.accountNo = accountNo; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public LocalDate getOpenDate() { return openDate; }
    public void setOpenDate(LocalDate openDate) { this.openDate = openDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Account{" +
                "accountNo=" + accountNo +
                ", accountType='" + accountType +
                ", balance=" + balance +
                ", currency='" + currency + 
                ", openDate=" + openDate +
                ", status='" + status + 
                '}';
    }
}
