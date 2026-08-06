package com.training.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="Customer")
public class Customer {
	
	@Id
    private int customerId;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String fullName;
    private String phoneNumber;
    private String email;
    private String address;
    private int creditScore;
    private String customerType;
    private double balance;

    public Customer() {
    }

    public Customer(int customerId, User user, String fullName, String phoneNumber, String email,
                    String address, int creditScore, String customerType,
                    double balance) {
        this.customerId = customerId;
        this.user = user;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.creditScore = creditScore;
        this.customerType = customerType;
        this.balance = balance;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getCreditScore() { return creditScore; }
    public void setCreditScore(int creditScore) { this.creditScore = creditScore; }

    public String getCustomerType() { return customerType; }
    public void setCustomerType(String customerType) { this.customerType = customerType; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    @Override
	public String toString() {
		return "Customer [customerId=" + customerId + ", fullName=" + fullName + ", phoneNumber="
				+ phoneNumber + ", email=" + email + ", address=" + address + ", creditScore=" + creditScore
				+ ", customerType=" + customerType + ", balance=" + balance + "]";
	}
}
